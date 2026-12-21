package com.sosauce.cinnamon.features.phone.presentation.dialer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Characters that make sense in a dialed number (pasted text is filtered with it). */
private val DIALABLE = Regex("[^0-9+*#,;]")

/** How long a digit takes to join / leave the number, and how it behaves. */
private const val DIGIT_MILLIS = 190
private const val DIGIT_FADE_MILLIS = DIGIT_MILLIS / 2

/**
 * Dialed number with an animation per digit and an animated cursor:
 *
 * - every new digit fades in, rises from below, unfolds horizontally and pops slightly (spring),
 * - every removed digit flies up, folds away and fades out, and the rest of the number slides
 *   into the space it leaves,
 * - the caret blinks after the last digit, stays solid while you type and pops (it stretches
 *   sideways and grows a little) on every added or removed digit, so it tracks the edits,
 * - the text shrinks for long numbers so they keep fitting,
 * - long press pastes a number from the clipboard.
 *
 * It only displays [number]: the ViewModel's TextFieldState stays the single source of truth.
 */
@Composable
fun AnimatedDialNumber(
    number: String,
    placeholder: String,
    textStyle: TextStyle,
    textColor: Color,
    cursorColor: Color,
    placeholderColor: Color,
    onPaste: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboard.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val latestOnPaste by rememberUpdatedState(onPaste)
    val scrollState = rememberScrollState()
    val digits = remember { DialedDigits() }

    // mirror the typed number into cells that survive their own removal, so deleted digits can animate out
    LaunchedEffect(number) {
        digits.sync(number, scope)
    }

    val targetSize = when {
        number.length > 17 -> 20f
        number.length > 13 -> 24f
        else -> 30f
    }
    val fontSize by animateFloatAsState(
        targetValue = targetSize,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "dialFontSize"
    )
    val style = textStyle.copy(fontSize = fontSize.sp, color = textColor)
    val cursorHeight = with(LocalDensity.current) { (fontSize * 1.15f).sp.toDp() }

    // keep the last digit (and the cursor) in view for very long input
    LaunchedEffect(number.length) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .semantics { contentDescription = number.ifEmpty { placeholder } }
            .pointerInput(Unit) {
                detectTapGestures(
                    // the field is drawn over the contact list, and with no tap handler the gesture
                    // stayed unconsumed: a tap on the background beside the digits fell through and
                    // opened the row behind it. swallow it here so the field owns its whole area
                    onTap = { },
                    onLongPress = {
                        scope.launch {
                            val pasted = clipboard.getClipEntry()
                                ?.clipData
                                ?.takeIf { it.itemCount > 0 }
                                ?.getItemAt(0)
                                ?.text
                                ?.toString()
                                ?.replace(DIALABLE, "")
                                .orEmpty()
                            if (pasted.isNotEmpty()) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                latestOnPaste(pasted)
                            }
                        }
                    }
                )
            }
    ) {
        if (number.isEmpty() && digits.cells.isEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BlinkingCursor(
                    trigger = number,
                    color = cursorColor,
                    height = cursorHeight
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = placeholder,
                    style = textStyle.copy(fontSize = 18.sp, color = placeholderColor),
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .horizontalScroll(scrollState)
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
            ) {
                digits.cells.forEach { cell ->
                    // a stable id per digit: the cell stays composed while it animates out
                    key(cell.id) {
                        AnimatedDigit(cell = cell, style = style)
                    }
                }
                Spacer(Modifier.width(2.dp))
                BlinkingCursor(
                    trigger = number,
                    color = cursorColor,
                    height = cursorHeight
                )
            }
        }
    }
}

/**
 * One digit of the dialed number. Visible while it belongs to the number, then animates out
 * (it keeps its slot in the row until the exit is over, so the neighbours slide after it).
 */
private class DigitCell(val id: Int, val char: Char) {
    var visible by mutableStateOf(true)
        private set

    fun retire() {
        visible = false
    }
}

/**
 * The animated cells behind the dialed number. [cells] always holds one visible cell per character
 * of the last synced number (plus the ones still animating out), so the row can animate both ways.
 *
 * A retired cell is dropped once its exit animation had time to finish: [AnimatedVisibility] has no
 * "exited" callback, so the timing is tracked here instead of in the layout.
 */
private class DialedDigits {
    val cells = mutableStateListOf<DigitCell>()
    private var number = ""
    private var nextId = 0

    fun sync(target: String, scope: CoroutineScope) {
        if (target == number) return

        when {
            // digits were appended (typing, pasting onto an empty field)
            target.startsWith(number) ->
                target.substring(number.length).forEach { cells.add(DigitCell(nextId++, it)) }

            // digits were removed from the end (backspace)
            number.startsWith(target) ->
                retire(cells.filter { it.visible }.takeLast(number.length - target.length), scope)

            // the number was replaced (paste over existing digits, clearing it)
            else -> {
                retire(cells.toList(), scope)
                target.forEach { cells.add(DigitCell(nextId++, it)) }
            }
        }
        number = target
    }

    private fun retire(doomed: List<DigitCell>, scope: CoroutineScope) {
        if (doomed.isEmpty()) return
        doomed.forEach { it.retire() }
        scope.launch {
            delay(DIGIT_MILLIS + 80L)
            doomed.forEach { cells.remove(it) }
        }
    }
}

@Composable
private fun AnimatedDigit(
    cell: DigitCell,
    style: TextStyle
) {
    AnimatedVisibility(
        visible = cell.visible,
        enter = expandHorizontally(
            animationSpec = tween(durationMillis = DIGIT_MILLIS, easing = FastOutSlowInEasing)
        ) +
                fadeIn(animationSpec = tween(durationMillis = DIGIT_FADE_MILLIS)) +
                slideInVertically(
                    animationSpec = tween(durationMillis = DIGIT_MILLIS, easing = FastOutSlowInEasing)
                ) { it / 2 },
        exit = shrinkHorizontally(
            animationSpec = tween(durationMillis = DIGIT_MILLIS, easing = FastOutSlowInEasing),
            shrinkTowards = Alignment.Start
        ) +
                fadeOut(animationSpec = tween(durationMillis = DIGIT_FADE_MILLIS)) +
                slideOutVertically(
                    animationSpec = tween(durationMillis = DIGIT_MILLIS, easing = FastOutSlowInEasing)
                ) { -it / 2 },
        label = "dialDigit"
    ) {
        // the springy pop on top of the layout animation
        val pop = remember { Animatable(0f) }
        LaunchedEffect(cell.visible) {
            if (cell.visible) {
                pop.snapTo(0f)
                pop.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
        }

        Text(
            text = cell.char.toString(),
            style = style,
            maxLines = 1,
            modifier = Modifier.graphicsLayer {
                val p = pop.value
                val scale = 0.6f + 0.4f * p
                scaleX = scale
                scaleY = scale
            }
        )
    }
}

/**
 * Text caret: solid while [trigger] keeps changing, then blinks (smooth fade). On every added or
 * removed digit it stretches sideways and grows a touch, so it reads as moving with the number.
 */
@Composable
private fun BlinkingCursor(
    trigger: Any,
    color: Color,
    height: Dp
) {
    val cursorAlpha = remember { Animatable(1f) }
    val pop = remember { Animatable(0f) }

    LaunchedEffect(trigger) {
        cursorAlpha.snapTo(1f)
        pop.snapTo(0f)
        launch {
            pop.animateTo(1f, tween(80, easing = FastOutSlowInEasing))
            pop.animateTo(
                0f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }
        delay(500)
        while (true) {
            cursorAlpha.animateTo(0f, tween(durationMillis = 380, easing = LinearEasing))
            cursorAlpha.animateTo(1f, tween(durationMillis = 380, easing = LinearEasing))
            delay(240)
        }
    }

    Box(
        modifier = Modifier
            .graphicsLayer {
                transformOrigin = TransformOrigin(0.5f, 0.5f)
                alpha = cursorAlpha.value
                scaleX = 1f + 0.9f * pop.value
                scaleY = 1f + 0.18f * pop.value
            }
            .size(width = 2.dp, height = height)
            .background(color, RoundedCornerShape(1.dp))
    )
}
