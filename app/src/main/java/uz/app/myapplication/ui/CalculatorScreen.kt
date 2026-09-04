package uz.app.myapplication.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.app.myapplication.calculator.CalcKey
import uz.app.myapplication.calculator.CalculatorState
import uz.app.myapplication.calculator.rememberCalculatorState
import uz.app.myapplication.ui.theme.MyApplicationTheme

@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
    val state = rememberCalculatorState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Display(
            state = state,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )
        Keypad(
            onKey = state::onKey,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun Display(state: CalculatorState, modifier: Modifier = Modifier) {
    val inputScroll = rememberScrollState()
    LaunchedEffect(state.input) { inputScroll.scrollTo(inputScroll.maxValue) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.End,
    ) {
        Text(
            text = state.history,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            maxLines = 1,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = state.input.ifEmpty { "0" },
            fontSize = inputFontSize(state.input.length),
            lineHeight = inputFontSize(state.input.length) * 1.15f,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .horizontalScroll(inputScroll),
        )
        Text(
            text = state.error ?: state.preview.let { if (it.isEmpty()) "" else "= $it" },
            style = MaterialTheme.typography.headlineSmall,
            color = if (state.error != null) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.primary
            },
            maxLines = 1,
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
        )
    }
}

/** Uzun ifoda ekranga sig'ishi uchun shrift o'lchamini kichraytiradi. */
private fun inputFontSize(length: Int) = when {
    length <= 9 -> 56.sp
    length <= 13 -> 44.sp
    length <= 18 -> 36.sp
    else -> 28.sp
}

@Composable
private fun Keypad(onKey: (CalcKey) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (row in CalcKey.keypad) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (key in row) {
                    KeyButton(
                        key = key,
                        onClick = { onKey(key) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun KeyButton(key: CalcKey, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val background: Color
    val content: Color
    when {
        key == CalcKey.CLEAR -> {
            background = colors.errorContainer
            content = colors.onErrorContainer
        }
        key.kind == CalcKey.Kind.EQUALS -> {
            background = colors.primary
            content = colors.onPrimary
        }
        key.kind == CalcKey.Kind.OPERATOR -> {
            background = colors.primaryContainer
            content = colors.onPrimaryContainer
        }
        key.kind == CalcKey.Kind.ACTION -> {
            background = colors.secondaryContainer
            content = colors.onSecondaryContainer
        }
        else -> {
            background = colors.surfaceVariant
            content = colors.onSurfaceVariant
        }
    }

    Box(
        modifier = modifier
            .aspectRatio(1.15f)
            .clip(RoundedCornerShape(percent = 30))
            .background(background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = key.label,
            fontSize = if (key.kind == CalcKey.Kind.DIGIT) 28.sp else 24.sp,
            color = content,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CalculatorScreenPreview() {
    MyApplicationTheme {
        CalculatorScreen()
    }
}
