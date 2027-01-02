package rebuild.shell.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.WqActionRow
import rebuild.shell.ui.main.components.WqAvatar
import rebuild.shell.ui.main.components.WqBackEscapeChip
import rebuild.shell.ui.main.components.WqBasicTextField
import rebuild.shell.ui.main.components.WqEmptyState
import rebuild.shell.ui.main.components.WqPillButton
import rebuild.shell.ui.main.model.WqFriendCandidate
import rebuild.shell.ui.main.settings.LocalWqSettings
import rebuild.shell.ui.main.components.WqListScaffold
import rebuild.shell.ui.main.components.wqScreenHorizontalPadding

/** 添加好友页的子页（M2-4，仿原版 addFriendMenu：碰一碰 / 搜索加好友 / 创建群聊）。 */
private enum class AddFriendSub { Search, Bump, CreateGroup }

/**
 * 添加好友（M2-4，仿原版 addFriendMenu）。
 * 菜单 3 个入口；Demo 包做不了的真实能力（蓝牙碰一碰、真实群创建、真实搜索）只做「演示框架」：
 * 页面与状态流转可看可点，但不请求权限、不连接蓝牙、不联网、不写内核。
 */
@Composable
fun AddFriendScreen(
    candidates: List<WqFriendCandidate>,
    onSendRequest: (String) -> Unit,
    onBack: () -> Unit,
) {
    var sub by remember { mutableStateOf<AddFriendSub?>(null) }
    val blockBack = LocalWqSettings.current.settings.blockBackButton
    BackHandler(enabled = sub != null && !blockBack) { sub = null }
    when (sub) {
        null -> AddFriendMenu(onBack = onBack, onOpen = { sub = it })
        AddFriendSub.Search -> AddFriendSearch(candidates, onSendRequest, onBack = { sub = null })
        AddFriendSub.Bump -> AddFriendBumpDemo(onBack = { sub = null })
        AddFriendSub.CreateGroup -> AddFriendCreateGroupDemo(candidates, onBack = { sub = null })
    }
}

@Composable
private fun AddFriendMenu(onBack: () -> Unit, onOpen: (AddFriendSub) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    WqListScaffold(listState) { _ ->
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = wqScreenHorizontalPadding(), end = wqScreenHorizontalPadding(), top = 30.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            autoCentering = null,
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WqBackEscapeChip(onBack)
                    Spacer(Modifier.width(8.dp))
                    Text("添加好友", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                }
            }
            item { WqActionRow(icon = WqIcons.Watch, title = "碰一碰", onClick = { onOpen(AddFriendSub.Bump) }, trailingText = "演示") }
            item { WqActionRow(icon = WqIcons.Search, title = "搜索加好友", onClick = { onOpen(AddFriendSub.Search) }, trailingText = "QQ号/手机号") }
            item { WqActionRow(icon = WqIcons.Group, title = "创建群聊", onClick = { onOpen(AddFriendSub.CreateGroup) }, trailingText = "演示") }
        }
    }
}

@Composable
private fun AddFriendSearch(
    candidates: List<WqFriendCandidate>,
    onSendRequest: (String) -> Unit,
    onBack: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    val focus = LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf<String?>(null) }
    // Compose 1.14：改用 TextFieldState（旧 BasicTextField(value,onValueChange) 已弃用）。
    // 文本变化时清除已提交的筛选（与原 onValueChange 的行为一致）。
    val queryState = rememberTextFieldState(onTextChanged = { if (submitted != null) submitted = null })
    val query = queryState.text.toString()
    val q = query.trim()
    val filtering = submitted != null
    val shown = if (filtering) {
        candidates.filter { it.uin.contains(submitted!!, ignoreCase = true) || it.name.contains(submitted!!, ignoreCase = true) }
    } else candidates

    fun doSearch() {
        // 注意：必须在此处读最新的 state 文本（IME 提交文本后立即触发 onSearch，
        // 组合时捕获的 val q 还是旧值）。
        val t = queryState.text.toString().trim()
        if (t.isNotEmpty()) {
            submitted = t
            focus.clearFocus()
        }
    }

    WqListScaffold(listState) { _ ->
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().imePadding(),
            contentPadding = PaddingValues(start = wqScreenHorizontalPadding(), end = wqScreenHorizontalPadding(), top = 30.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            autoCentering = null,
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WqBackEscapeChip(onBack)
                    Spacer(Modifier.width(8.dp))
                    Text("搜索加好友", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WqBasicTextField(
                        state = queryState,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = cs.onSurface),
                        cursorBrush = SolidColor(cs.primary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        onImeAction = { doSearch() },
                        modifier = Modifier.weight(1f).clip(MaterialTheme.shapes.extraLarge)
                            .background(cs.surfaceContainerHigh).padding(horizontal = 12.dp, vertical = 9.dp)
                            .onFocusChanged { focused = it.isFocused },
                        placeholder = {
                            Text("QQ号/手机号", color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        },
                        showPlaceholder = query.isEmpty() && !focused,
                    )
                    Spacer(Modifier.width(4.dp))
                    Box(
                        // 可点区域 ≥44dp（原 34dp 偏小）。
                        modifier = Modifier.size(44.dp).clip(CircleShape)
                            .background(if (q.isNotEmpty()) cs.primary else cs.surfaceContainerHigh)
                            .clickable(enabled = q.isNotEmpty()) { doSearch() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            WqIcons.Search,
                            contentDescription = "搜索",
                            tint = if (q.isNotEmpty()) cs.onPrimary else cs.outline,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
            if (filtering && shown.isEmpty()) {
                item {
                    Text(
                        "未找到该账号",
                        color = cs.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 6.dp, start = 4.dp),
                    )
                }
            } else if (!filtering) {
                item {
                    Text(
                        "可能认识的人",
                        color = cs.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp),
                    )
                }
                if (candidates.isEmpty()) {
                    item { WqEmptyState("暂无可添加的好友", WqIcons.PersonAdd) }
                }
            }
            items(shown, key = { it.id }) { c -> CandidateRow(c, onAdd = { onSendRequest(c.id) }) }
        }
    }
}

@Composable
private fun CandidateRow(c: WqFriendCandidate, onAdd: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge)
            .background(cs.surfaceContainerLow).padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WqAvatar(c.avatar, 32.dp)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(
                c.name,
                color = cs.onSurface,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "${c.uin} · ${c.subtitle}",
                color = cs.onSurfaceVariant,
                style = MaterialTheme.typography.bodyExtraSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(4.dp))
        Box(
            modifier = Modifier.clip(RoundedCornerShape(50))
                .background(if (c.requested) cs.surfaceContainerHigh else cs.primary)
                .clickable(enabled = !c.requested, onClick = onAdd)
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Text(
                if (c.requested) "已发送" else "添加",
                color = if (c.requested) cs.onSurfaceVariant else cs.onPrimary,
                style = MaterialTheme.typography.bodyExtraSmall,
            )
        }
    }
}

/** 碰一碰：演示框架（原版为蓝牙近场搜索；Demo 不接蓝牙、不请求权限）。 */
@Composable
private fun AddFriendBumpDemo(onBack: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    var searched by remember { mutableStateOf(false) }
    WqListScaffold(listState) { _ ->
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = wqScreenHorizontalPadding(), end = wqScreenHorizontalPadding(), top = 30.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            autoCentering = null,
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WqBackEscapeChip(onBack)
                    Spacer(Modifier.width(8.dp))
                    Text("碰一碰", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                }
            }
            item {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(WqIcons.Watch, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(36.dp))
                    Spacer(Modifier.height(6.dp))
                    Text("将手表靠近好友手表", color = cs.onSurface, style = MaterialTheme.typography.bodySmall)
                    Text(
                        "演示框架：不连接蓝牙、不请求权限",
                        color = cs.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyExtraSmall,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    WqPillButton(label = if (searched) "重新搜索" else "搜索", onClick = { searched = true })
                }
            }
            if (searched) {
                item {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            "搜索完成：暂无结果（演示）",
                            color = cs.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }
}

/** 创建群聊：演示框架（选择好友 + 立即创建；不真正建群/不改会话）。 */
@Composable
private fun AddFriendCreateGroupDemo(candidates: List<WqFriendCandidate>, onBack: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    var selected by remember { mutableStateOf(setOf<String>()) }
    var created by remember { mutableStateOf(false) }
    WqListScaffold(listState) { _ ->
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = wqScreenHorizontalPadding(), end = wqScreenHorizontalPadding(), top = 30.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            autoCentering = null,
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WqBackEscapeChip(onBack)
                    Spacer(Modifier.width(8.dp))
                    Text("创建群聊", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                }
            }
            item {
                Text(
                    "选择好友立即创建（演示）",
                    color = cs.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyExtraSmall,
                    modifier = Modifier.padding(start = 4.dp),
                )
            }
            if (candidates.isEmpty()) {
                item { WqEmptyState("暂无可选好友", WqIcons.Group) }
            }
            items(candidates, key = { it.id }) { c ->
                val sel = c.id in selected
                Row(
                    modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge)
                        .background(if (sel) cs.secondaryContainer else cs.surfaceContainerLow)
                        .clickable { selected = if (sel) selected - c.id else selected + c.id }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WqAvatar(c.avatar, 30.dp)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(c.name, color = cs.onSurface, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                        Text(c.uin, color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyExtraSmall, maxLines = 1)
                    }
                    if (sel) {
                        Icon(
                            WqIcons.Check,
                            contentDescription = "已选择",
                            tint = cs.onSecondaryContainer,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    WqPillButton(
                        label = "立即创建（${selected.size}）",
                        onClick = { created = true },
                        enabled = selected.isNotEmpty(),
                    )
                }
            }
            if (created) {
                item {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            "演示：已创建群聊（示例）",
                            color = cs.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }
}
