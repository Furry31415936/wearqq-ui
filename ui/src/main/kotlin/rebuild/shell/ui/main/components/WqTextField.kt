package rebuild.shell.ui.main.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.placeCursorAtEnd
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle

/**
 * 输出变换：把显示内容替换成等长的「•」（密码/API Key 遮罩）。
 * 仅影响显示；TextFieldState 里的真实文本、光标与选择位置都不变。
 */
val WqObscureOutputTransformation = object : OutputTransformation {
    override fun TextFieldBuffer.transformOutput() {
        val n = length
        if (n > 0) replace(0, n, "•".repeat(n))
    }
}

/**
 * 文本输入封装（Compose 1.14 起旧 `BasicTextField(value, onValueChange, ...)` 已弃用，统一改用
 * `TextFieldState` 版本；见 androidx 弃用提示）。
 *
 * - [WqBasicTextField]：直接使用传入的 [TextFieldState]；调用方以 `state.text` 为唯一数据源，
 *   在 IME 动作处理里读到的永远是最新文本（旧写法"组合时捕获的旧值"问题不再存在）。
 * - [WqControlledTextField]：保留 `value` / `onValueChange` 的受控写法（供 SettingTextField 等
 *   外部持有字符串状态的调用方）；内部用 `rememberTextFieldState` + snapshotFlow 双向同步。
 */
@Composable
fun WqBasicTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = TextStyle.Default,
    singleLine: Boolean = false,
    maxLines: Int = Int.MAX_VALUE,
    cursorBrush: Brush = SolidColor(Color.Black),
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onImeAction: (() -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    showPlaceholder: Boolean = true,
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
) {
    // 占位用 TextFieldDecorator（旧 decorationBox 的替代）；不满足显示条件时不套装饰器。
    val decorator: TextFieldDecorator? = if (placeholder != null && showPlaceholder) {
        val ph = placeholder
        TextFieldDecorator { inner ->
            Box {
                ph()
                inner()
            }
        }
    } else {
        null
    }
    BasicTextField(
        state = state,
        modifier = modifier,
        textStyle = textStyle,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onImeAction?.let { action -> KeyboardActionHandler { action() } },
        lineLimits = if (singleLine) {
            TextFieldLineLimits.SingleLine
        } else {
            TextFieldLineLimits.MultiLine(minHeightInLines = 1, maxHeightInLines = maxLines)
        },
        cursorBrush = cursorBrush,
        inputTransformation = inputTransformation,
        outputTransformation = outputTransformation,
        decorator = decorator,
    )
}

/**
 * 受控文本输入（[value] + [onValueChange]）：外部值变化（如恢复默认/程序改写）回写内部状态；
 * 用户输入经 snapshotFlow 同步给外部。[maxLength] 通过 InputTransformation 截断超长输入。
 */
@Composable
fun WqControlledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = TextStyle.Default,
    singleLine: Boolean = false,
    maxLines: Int = Int.MAX_VALUE,
    cursorBrush: Brush = SolidColor(Color.Black),
    placeholder: (@Composable () -> Unit)? = null,
    maxLength: Int? = null,
    obscure: Boolean = false,
) {
    val state = rememberTextFieldState(initialText = value)
    val currentValue by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    // 最近由本输入框产生（或已回写）过的文本：用于把「父层把 onValueChange 的值原样传回来」的回声
    // 与真正的外部程序改写区分开。没有这层判断时，快速输入下旧的回声值会在重组时写回 state，
    // 把已经敲进去的新字符截掉（TextFieldState 与 value 双向同步的典型回声竞态）。
    val echoes = remember { ArrayDeque<String>() }
    // 外部受控值变化 → 回写内部状态（仅当它不是自身回声时）。
    LaunchedEffect(value) {
        if (state.text.toString() != value && value !in echoes) {
            state.edit {
                replace(0, length, value)
                placeCursorAtEnd()
            }
        }
    }
    // 用户输入（或截断后的结果）→ 同步给外部 onValueChange。
    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }.collect { text ->
            echoes.addLast(text)
            while (echoes.size > 64) echoes.removeFirst()
            if (text != currentValue) currentOnValueChange(text)
        }
    }
    WqBasicTextField(
        state = state,
        modifier = modifier,
        textStyle = textStyle,
        singleLine = singleLine,
        maxLines = maxLines,
        cursorBrush = cursorBrush,
        placeholder = placeholder,
        showPlaceholder = value.isEmpty(),
        inputTransformation = maxLength?.let { InputTransformation.maxLengthTrim(it) },
        outputTransformation = if (obscure) WqObscureOutputTransformation else null,
    )
}
