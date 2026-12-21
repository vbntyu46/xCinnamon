package com.sosauce.cinnamon.features.incall.presentation

import android.annotation.SuppressLint
import android.content.Context
import android.telecom.PhoneAccountHandle
import android.telephony.SubscriptionManager
import com.sosauce.cinnamon.core.repository.SimsRepository
import com.sosauce.cinnamon.core.utils.beautifyNumber
import com.sosauce.cinnamon.features.incall.CallAudio
import com.sosauce.cinnamon.features.incall.CallInfo
import com.sosauce.cinnamon.features.incall.CallState
import com.sosauce.cinnamon.features.incall.InCallRepository
import com.sosauce.cinnamon.features.incall.InCallState
import com.sosauce.cinnamon.features.phone.domain.CuteSimCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlin.time.Duration.Companion.seconds

/**
 * Turns [InCallRepository]'s state into the [CallingState] shown by the call screen
 */
class CallingStateMapper(
    private val context: Context,
    private val inCallRepository: InCallRepository,
    private val simsRepository: SimsRepository
) {

    companion object {
        /**
         * How long the ended call keeps its name, number and photo on screen. The call screen is
         * dismissed as soon as the state is [CallUiState.ENDED], so this only has to outlast that.
         */
        const val CALL_ENDED_GRACE_MILLIS = 1500L
    }

    private val sims = mutableMapOf<PhoneAccountHandle, CuteSimCard>()

    /**
     * The last state of a live call and the moment it ended.
     *
     * Telecom drops the call from [InCallState] the instant it disconnects, while the call screen
     * stays on screen for a moment longer. Without this, the name, number, photo and timer vanish
     * during that moment and the screen reads "Unknown" for a call that wasn't unknown at all.
     */
    private var lastLive: CallingState? = null
    private var endedAt = 0L

    // Re-maps every second, so the call timers move
    private val ticker = flow {
        while (true) {
            emit(Unit)
            delay(1.seconds)
        }
    }

    val callingState: Flow<CallingState> = combine(
        inCallRepository.inCallState,
        inCallRepository.callAudio,
        ticker
    ) { state, audio, _ -> map(state, audio) }
        .distinctUntilChanged()

    fun currentCallingState(): CallingState =
        map(inCallRepository.inCallState.value, inCallRepository.callAudio.value)

    private fun map(
        state: InCallState,
        audio: CallAudio,
        now: Long = System.currentTimeMillis()
    ): CallingState {
        if (state !is InCallState.Active) return endedState(now)

        val primary = state.primaryCall
        val participants = state.conferenceParticipants(now)
        val isInConference = participants.isNotEmpty()
        val mapped = CallingState(
            callState = primary.state.toUiState(),
            number = primary.number?.beautifyNumber().orEmpty(),
            callStartMillis = primary.creationTimeMillis,
            displayName = primary.contactName ?: primary.carrierName,
            isMuted = audio.isMuted,
            isHolding = primary.state == CallState.HOLDING,
            timeSpentInCall = primary.elapsedSeconds(now),
            availableAudioRoutes = audio.availableRoutes,
            currentAudioRoute = audio.currentRoute,
            photo = primary.contactPhotoUri,
            activeSim = simFor(primary.phoneAccountHandle),
            isHdAudio = primary.capabilities.isHd,
            isWifiCall = primary.capabilities.isWifi,
            otherCall = state.secondaryCall?.let { other ->
                OtherCall(
                    number = other.number?.beautifyNumber().orEmpty(),
                    displayName = other.contactName ?: other.carrierName,
                    isHolding = other.state == CallState.HOLDING,
                    timeSpentInCall = other.elapsedSeconds(now)
                )
            },
            canAddCall = (primary.state == CallState.ACTIVE || primary.state == CallState.HOLDING) &&
                    (state.calls.size < 2 || isInConference),
            canSwapCalls = state.calls.size >= 2 && !isInConference,
            canMergeConference = state.calls.any { it.state == CallState.ACTIVE && it.capabilities.canMerge } &&
                    state.calls.any { it.state == CallState.HOLDING && it.capabilities.canMerge },
            conferenceParticipants = participants
        )
        // remember who we were talking to, for the "call ended" moment right after
        lastLive = mapped
        endedAt = 0L
        return mapped
    }

    /**
     * The call is gone: keep showing its name, number, photo and duration while the call screen
     * winds down, instead of collapsing to an empty "Unknown" state for a moment.
     */
    private fun endedState(now: Long): CallingState {
        val last = lastLive ?: return CallingState(callState = CallUiState.ENDED)
        if (endedAt == 0L) endedAt = now
        if (now - endedAt > CALL_ENDED_GRACE_MILLIS) {
            lastLive = null
            endedAt = 0L
            return CallingState(callState = CallUiState.ENDED)
        }
        return last.copy(
            callState = CallUiState.ENDED,
            isHolding = false,
            isMuted = false,
            otherCall = null
        )
    }

    private fun InCallState.Active.conferenceParticipants(now: Long): List<ConferenceParticipant> {
        val parent = calls.firstOrNull { it.childCallIds.isNotEmpty() }
            ?: calls.firstOrNull { it.parentCallId != null }
                ?.let { child -> calls.firstOrNull { it.id == child.parentCallId } }
            ?: return emptyList()
        val children = calls.filter { it.parentCallId == parent.id }
        if (children.isEmpty()) return emptyList()
        return (listOf(parent) + children).map { it.toConferenceParticipant(now) }
    }

    private fun CallInfo.toConferenceParticipant(now: Long) = ConferenceParticipant(
        id = id,
        number = number?.beautifyNumber().orEmpty(),
        displayName = contactName ?: carrierName,
        isHolding = state == CallState.HOLDING,
        timeSpentInCall = elapsedSeconds(now),
        canSplit = parentCallId != null
    )

    private fun CallState.toUiState(): CallUiState = when (this) {
        CallState.RINGING -> CallUiState.RINGING
        CallState.ACTIVE, CallState.HOLDING -> CallUiState.ONGOING
        else -> CallUiState.DIALING
    }

    private fun CallInfo.elapsedSeconds(now: Long): Long {
        if (state != CallState.ACTIVE && state != CallState.HOLDING) return 0L
        val connectTime = connectTimeMillis ?: return 0L
        return ((now - connectTime) / 1000).coerceAtLeast(0L)
    }

    @SuppressLint("MissingPermission")
    private fun simFor(handle: PhoneAccountHandle?): CuteSimCard {
        if (handle == null) return CuteSimCard()
        return sims.getOrPut(handle) {
            val subId = simsRepository.subIdFor(handle) ?: -1
            val activeSubInfo = try {
                context.getSystemService(SubscriptionManager::class.java).getActiveSubscriptionInfo(subId)
            } catch (_: SecurityException) {
                null
            }
            CuteSimCard(
                subId = activeSubInfo?.subscriptionId ?: subId,
                name = activeSubInfo?.displayName?.toString() ?: "SIM $subId",
                carrierName = activeSubInfo?.carrierName?.toString() ?: "",
                color = activeSubInfo?.iconTint ?: 0
            )
        }
    }
}
