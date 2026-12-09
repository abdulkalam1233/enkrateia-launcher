package com.minimal.launcher.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.minimal.launcher.R
import com.minimal.launcher.domain.TodayTask
import com.minimal.launcher.domain.TodayTasks

@Composable
fun TodayList(
    tasks: TodayTasks,
    style: TextStyle,
    onAdd: (String) -> Unit,
    onEdit: (index: Int, text: String) -> Unit,
    onDelete: (Int) -> Unit,
    onToggle: (Int) -> Unit,
) {
    var editingIndex by remember { mutableStateOf<Int?>(null) }
    var adding by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        TodayHeader(tasks)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = MAX_LIST_HEIGHT)
                .verticalScroll(rememberScrollState()),
        ) {
            tasks.items.forEachIndexed { index, task ->
                TaskRow(
                    task = task,
                    style = style,
                    editing = editingIndex == index,
                    onToggle = { onToggle(index) },
                    onStartEditing = { adding = false; editingIndex = index },
                    onFinishEditing = { text -> editingIndex = null; onEdit(index, text) },
                    onDelete = { editingIndex = null; onDelete(index) },
                )
            }
        }
        when {
            adding -> AddTaskRow(style = style, onAdd = onAdd, onClose = { adding = false })
            tasks.canAdd() -> AddTaskButton(style = style) { editingIndex = null; adding = true }
        }
    }
}

private val MAX_LIST_HEIGHT = 288.dp
private val CHECK_SIZE = 18.dp
private val LEADING_WIDTH = 36.dp
private val ROW_PADDING = 6.dp
private val MIN_ROW_HEIGHT = 36.dp
private val FALLBACK_LINE_HEIGHT = 24.dp
private val DELETE_BUTTON_SIZE = 32.dp
private val CLOSE_GLYPH_SIZE = 10.dp
private const val CHECK_ANIMATION_MS = 200

@Composable
private fun TodayHeader(tasks: TodayTasks) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
    ) {
        Text(
            text = stringResource(R.string.today).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = muted,
            modifier = Modifier.weight(1f),
        )
        if (tasks.items.isNotEmpty()) {
            Text(
                text = stringResource(R.string.today_progress, tasks.items.count { it.isDone }, tasks.items.size),
                style = MaterialTheme.typography.labelMedium,
                color = muted,
            )
        }
    }
}

@Composable
private fun TaskRow(
    task: TodayTask,
    style: TextStyle,
    editing: Boolean,
    onToggle: () -> Unit,
    onStartEditing: () -> Unit,
    onFinishEditing: (String) -> Unit,
    onDelete: () -> Unit,
) {
    val textColor by animateColorAsState(
        targetValue = if (task.isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onBackground,
        animationSpec = tween(CHECK_ANIMATION_MS),
        label = "taskColor",
    )
    TodayRowLayout(
        style = style,
        leading = { TaskCheck(done = task.isDone) },
        leadingModifier = Modifier.toggleable(value = task.isDone, role = Role.Checkbox, onValueChange = { onToggle() }),
    ) {
        val taskStyle = style.copy(
            color = textColor,
            textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
        )
        if (editing) {
            InlineTaskField(
                initial = task.text,
                style = taskStyle,
                placeholder = "",
                onDone = { text -> onFinishEditing(text); false },
                onClose = onFinishEditing,
                onDelete = onDelete,
            )
        } else {
            Text(
                text = task.text,
                style = taskStyle,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClickLabel = stringResource(R.string.edit_task), onClick = onStartEditing)
                    .padding(vertical = ROW_PADDING),
            )
        }
    }
}

@Composable
private fun AddTaskButton(style: TextStyle, onClick: () -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    TodayRowLayout(
        style = style,
        leading = { AddGlyph(muted) },
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Text(
            text = stringResource(R.string.add_today_task),
            style = style.copy(color = muted),
            modifier = Modifier.padding(vertical = ROW_PADDING),
        )
    }
}

@Composable
private fun AddTaskRow(style: TextStyle, onAdd: (String) -> Unit, onClose: () -> Unit) {
    TodayRowLayout(style = style, leading = { TaskCheck(done = false) }) {
        InlineTaskField(
            initial = "",
            style = style.copy(color = MaterialTheme.colorScheme.onBackground),
            placeholder = stringResource(R.string.today_task_placeholder),
            onDone = { text ->
                val keepOpen = text.isNotBlank()
                if (keepOpen) onAdd(text) else onClose()
                keepOpen
            },
            onClose = { text -> if (text.isNotBlank()) onAdd(text); onClose() },
        )
    }
}

@Composable
private fun InlineTaskField(
    initial: String,
    style: TextStyle,
    placeholder: String,
    onDone: (String) -> Boolean,
    onClose: (String) -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    var value by remember { mutableStateOf(TextFieldValue(initial, TextRange(initial.length))) }
    var focused by remember { mutableStateOf(false) }
    var closed by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    fun close(text: String) {
        if (closed) return
        closed = true
        onClose(text)
    }

    fun deleteOrClose() {
        if (closed) return
        if (onDelete == null) return close("")
        closed = true
        onDelete()
    }

    Row(verticalAlignment = Alignment.Top) {
        BasicTextField(
            value = value,
            onValueChange = { value = it },
            textStyle = style,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.onBackground),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = {
                    if (onDone(value.text)) value = TextFieldValue("") else closed = true
                },
            ),
            modifier = Modifier
                .weight(1f)
                .padding(vertical = ROW_PADDING)
                .focusRequester(focusRequester)
                .onPreviewKeyEvent { event ->
                    val emptyBackspace = event.key == Key.Backspace && event.type == KeyEventType.KeyDown && value.text.isEmpty()
                    if (emptyBackspace) deleteOrClose()
                    emptyBackspace
                }
                .onFocusChanged { state ->
                    if (focused && !state.isFocused) close(value.text)
                    focused = state.isFocused
                },
            decorationBox = { field ->
                Box {
                    if (value.text.isEmpty() && placeholder.isNotEmpty()) {
                        Text(placeholder, style = style.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    }
                    field()
                }
            },
        )
        if (onDelete != null) {
            IconButton(
                onClick = { deleteOrClose() },
                modifier = Modifier.size(DELETE_BUTTON_SIZE),
            ) {
                CloseGlyph(MaterialTheme.colorScheme.onSurfaceVariant, stringResource(R.string.delete_task))
            }
        }
    }
}

@Composable
private fun TodayRowLayout(
    style: TextStyle,
    leading: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    leadingModifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val lineHeight = with(LocalDensity.current) {
        if (style.lineHeight.isSpecified) style.lineHeight.toDp() else FALLBACK_LINE_HEIGHT
    }
    Row(
        verticalAlignment = Alignment.Top,
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .heightIn(min = MIN_ROW_HEIGHT),
    ) {
        Box(
            contentAlignment = Alignment.TopStart,
            modifier = Modifier
                .width(LEADING_WIDTH)
                .fillMaxHeight()
                .then(leadingModifier)
                .padding(top = ROW_PADDING + (lineHeight - CHECK_SIZE) / 2),
        ) { leading() }
        Box(modifier = Modifier.weight(1f)) { content() }
    }
}

@Composable
private fun TaskCheck(done: Boolean) {
    val fill by animateFloatAsState(if (done) 1f else 0f, tween(CHECK_ANIMATION_MS), label = "check")
    val ring = if (done) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
    val tick = MaterialTheme.colorScheme.background
    Canvas(modifier = Modifier.size(CHECK_SIZE)) {
        val stroke = 1.5.dp.toPx()
        drawCircle(color = ring, radius = size.minDimension / 2 - stroke / 2, style = Stroke(stroke))
        if (fill == 0f) return@Canvas
        drawCircle(color = ring.copy(alpha = fill), radius = size.minDimension / 2)
        val path = Path().apply {
            moveTo(size.width * 0.28f, size.height * 0.52f)
            lineTo(size.width * 0.44f, size.height * 0.67f)
            lineTo(size.width * 0.73f, size.height * 0.36f)
        }
        drawPath(path, tick.copy(alpha = fill), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun AddGlyph(color: Color) {
    Canvas(modifier = Modifier.size(CHECK_SIZE)) {
        val stroke = 1.5.dp.toPx()
        val arm = size.minDimension * 0.3f
        val c = center
        drawLine(color, Offset(c.x - arm, c.y), Offset(c.x + arm, c.y), stroke, StrokeCap.Round)
        drawLine(color, Offset(c.x, c.y - arm), Offset(c.x, c.y + arm), stroke, StrokeCap.Round)
    }
}

@Composable
private fun CloseGlyph(color: Color, description: String) {
    Canvas(
        modifier = Modifier
            .size(CLOSE_GLYPH_SIZE)
            .semantics { contentDescription = description },
    ) {
        val stroke = 1.5.dp.toPx()
        drawLine(color, Offset.Zero, Offset(size.width, size.height), stroke, StrokeCap.Round)
        drawLine(color, Offset(size.width, 0f), Offset(0f, size.height), stroke, StrokeCap.Round)
    }
}
