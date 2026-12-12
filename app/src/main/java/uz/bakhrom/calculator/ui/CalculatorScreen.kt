package uz.bakhrom.calculator.ui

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.bakhrom.calculator.CalcKey
import uz.bakhrom.calculator.CalculatorState
import uz.bakhrom.calculator.rememberCalculatorState
import uz.bakhrom.calculator.data.HistoryEntry
import uz.bakhrom.calculator.ui.theme.CalculatorTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CalculatorScreen(
    modifier: Modifier = Modifier,
    viewModel: CalculatorViewModel = viewModel(),
) {
    val history by viewModel.history.collectAsStateWithLifecycle()
    CalculatorScreen(
        history = history,
        onEvaluated = viewModel::save,
        onDeleteEntry = viewModel::remove,
        onClearHistory = viewModel::clear,
        modifier = modifier,
    )
}

@Composable
fun CalculatorScreen(
    history: List<HistoryEntry>,
    onEvaluated: (expression: String, result: String) -> Unit,
    onDeleteEntry: (HistoryEntry) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberCalculatorState(onEvaluated = onEvaluated)
    var showHistory by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        TopBar(
            showHistory = showHistory,
            canClear = history.isNotEmpty(),
            onToggleHistory = { showHistory = !showHistory },
            onClearHistory = onClearHistory,
            modifier = Modifier.fillMaxWidth(),
        )
        if (showHistory) {
            HistoryList(
                entries = history,
                onSelect = { entry ->
                    state.restore(entry.expression, entry.result)
                    showHistory = false
                },
                onDelete = onDeleteEntry,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        } else {
            Display(
                state = state,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        }
        Keypad(
            onKey = state::onKey,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun TopBar(
    showHistory: Boolean,
    canClear: Boolean,
    onToggleHistory: () -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (showHistory) "Tarix" else "Kalkulyator",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(1f)
                .padding(start = 4.dp),
        )
        if (showHistory && canClear) {
            TextButton(onClick = onClearHistory) {
                Text(text = "Tozalash", color = MaterialTheme.colorScheme.error)
            }
        }
        TextButton(onClick = onToggleHistory) {
            Text(text = if (showHistory) "Yopish" else "Tarix")
        }
    }
}

@Composable
private fun HistoryList(
    entries: List<HistoryEntry>,
    onSelect: (HistoryEntry) -> Unit,
    onDelete: (HistoryEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (entries.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                text = "Tarix hozircha bo‘sh",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    val formatter = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }
    LazyColumn(modifier = modifier) {
        items(items = entries, key = { it.id }) { entry ->
            HistoryRow(
                entry = entry,
                time = formatter.format(Date(entry.createdAt)),
                onSelect = { onSelect(entry) },
                onDelete = { onDelete(entry) },
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun HistoryRow(
    entry: HistoryEntry,
    time: String,
    onSelect: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.expression,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Text(
                text = "= ${entry.result}",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(
                text = time,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(percent = 50))
                .clickable(onClick = onDelete),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "✕",
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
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
    val haptics = LocalHapticFeedback.current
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
            .clip(RoundedCornerShape(percent = 34))
            .background(background)
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = key.label,
            fontSize = when (key.kind) {
                CalcKey.Kind.DIGIT -> 28.sp
                CalcKey.Kind.OPERATOR, CalcKey.Kind.EQUALS -> 30.sp
                else -> 24.sp
            },
            fontWeight = if (key.kind == CalcKey.Kind.DIGIT) FontWeight.Normal else FontWeight.Medium,
            color = content,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CalculatorScreenPreview() {
    CalculatorTheme {
        CalculatorScreen(
            history = listOf(
                HistoryEntry(id = 1, expression = "12+8×2", result = "28"),
                HistoryEntry(id = 2, expression = "144÷12", result = "12"),
            ),
            onEvaluated = { _, _ -> },
            onDeleteEntry = {},
            onClearHistory = {},
        )
    }
}
