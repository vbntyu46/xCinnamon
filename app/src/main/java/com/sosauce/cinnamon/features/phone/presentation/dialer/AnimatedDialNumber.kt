package com.sosauce.cinnamon.features.phone.presentation.dialer

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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

/** Delay before dropping a retired cell so its vertical exit slide finishes cleanly. */
private const val RETIRE_DELAY_MILLIS = 350L

/**
 * Dialed number using the same vertical digit slide animation as `AnimatedCounter`
 * (used in DM conversation search):
 *
 * - adding digits slides them vertically up from below (`slideInVertically { it } togetherWith slideOutVertically { -it }`);
 * - removing digits slides them vertically down out of view (`slideInVertically { -it } togetherWith slideOutVertically { it }`);
 * - replacing digits (paste) rolls changed slots vertically in place;
 * - text shrinks smoothly for long numbers and scrolls to keep the end visible;
 * - long press pastes a number from the clipboard.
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
    val digits = remember { DialedDigits(number) }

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
    val slotHeight = with(LocalDensity.current) { (fontSize * 1.15f).sp.toDp() }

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
                    height = slotHeight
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
                modifier = Modifier.horizontalScroll(scrollState)
            ) {
                digits.cells.forEach { cell ->
                    key(cell.id) {
                        AnimatedDigit(
                            cell = cell,
                            style = style,
                            slotHeight = slotHeight
                        )
                    }
                }
                Spacer(Modifier.width(2.dp))
                BlinkingCursor(
                    trigger = number,
                    color = cursorColor,
                    height = slotHeight
                )
            }
        }
    }
}

private class DigitCell(
    val id: Int,
    initialChar: Char?,
    targetChar: Char?,
    isIncreasing: Boolean = true
) {
    var displayedChar by mutableStateOf(initialChar)
    var targetChar by mutableStateOf(targetChar)
    var isIncreasing by mutableStateOf(isIncreasing)

    val isActive: Boolean
        get() = targetChar != null

    fun replaceWith(char: Char, increasing: Boolean) {
        isIncreasing = increasing
        targetChar = char
        displayedChar = char
    }

    fun retire() {
        isIncreasing = false
        targetChar = null
        displayedChar = null
    }
}

private class DialedDigits(initial: String) {
    val cells = mutableStateListOf<DigitCell>()
    private var number = initial
    private var nextId = 0

    init {
        initial.forEach { ch ->
            cells.add(DigitCell(id = nextId++, initialChar = ch, targetChar = ch))
        }
    }

    fun sync(target: String, scope: CoroutineScope) {
        if (target == number) return

        val activeCells = cells.filter { it.isActive }
        val increasing = target.length >= number.length

        when {
            // Appending digits at the end
            target.startsWith(number) -> {
                target.substring(number.length).forEach { ch ->
                    cells.add(
                        DigitCell(
                            id = nextId++,
                            initialChar = null,
                            targetChar = ch,
                            isIncreasing = true
                        )
                    )
                }
            }

            // Deleting digits from the end (backspace)
            number.startsWith(target) -> {
                val removeCount = number.length - target.length
                retire(activeCells.takeLast(removeCount), scope)
            }

            // Replacing the number (paste / edit): roll overlapping positions vertically in place
            else -> {
                val common = minOf(activeCells.size, target.length)
                for (i in 0 until common) {
                    val cell = activeCells[i]
                    if (cell.targetChar != target[i]) {
                        cell.replaceWith(target[i], increasing = increasing)
                    }
                }
                if (target.length > activeCells.size) {
                    for (i in activeCells.size until target.length) {
                        cells.add(
                            DigitCell(
                                id = nextId++,
                                initialChar = null,
                                targetChar = target[i],
                                isIncreasing = true
                            )
                        )
                    }
                } else if (target.length < activeCells.size) {
                    retire(activeCells.drop(target.length), scope)
                }
            }
        }
        number = target
    }

    private fun retire(doomed: List<DigitCell>, scope: CoroutineScope) {
        if (doomed.isEmpty()) return
        doomed.forEach { it.retire() }
        scope.launch {
            delay(RETIRE_DELAY_MILLIS)
            doomed.forEach { cells.remove(it) }
        }
    }
}

@Composable
private fun AnimatedDigit(
    cell: DigitCell,
    style: TextStyle,
    slotHeight: Dp
) {
    LaunchedEffect(cell.id, cell.targetChar) {
        cell.displayedChar = cell.targetChar
    }

    AnimatedContent(
        targetState = cell.displayedChar,
        transitionSpec = {
            if (cell.isIncreasing) {
                slideInVertically { it } togetherWith slideOutVertically { -it }
            } else {
                slideInVertically { -it } togetherWith slideOutVertically { it }
            }
        },
        label = "dialDigit"
    ) { char ->
        if (char != null) {
            Text(
                text = char.toString(),
                style = style,
                maxLines = 1
            )
        } else {
            Spacer(Modifier.height(slotHeight))
        }
    }
}

/** Smoothly blinking text caret (solid while typing, no bounce/stretch). */
@Composable
private fun BlinkingCursor(
    trigger: Any,
    color: Color,
    height: Dp
) {
    val cursorAlpha = remember { Animatable(1f) }

    LaunchedEffect(trigger) {
        cursorAlpha.snapTo(1f)
        delay(500)
        while (true) {
            cursorAlpha.animateTo(0f, tween(durationMillis = 380, easing = LinearEasing))
            cursorAlpha.animateTo(1f, tween(durationMillis = 380, easing = LinearEasing))
            delay(240)
        }
    }

    Box(
        modifier = Modifier
            .graphicsLayer { alpha = cursorAlpha.value }
            .size(width = 2.dp, height = height)
            .background(color, RoundedCornerShape(1.dp))
    )
}
