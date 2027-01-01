package rebuild.shell.ui.main

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ConfirmationDialogDefaults
import androidx.wear.compose.material3.FailureConfirmationDialog
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SuccessConfirmationDialog
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.confirmationDialogCurvedText
import rebuild.shell.ui.StatementKind
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.about.ABOUT_CHANGELOG
import rebuild.shell.ui.main.about.ABOUT_DESCRIPTION
import rebuild.shell.ui.main.about.ABOUT_DEV_ORIGINAL
import rebuild.shell.ui.main.about.ABOUT_DEV_SELF
import rebuild.shell.ui.main.about.ABOUT_LICENSES
import rebuild.shell.ui.main.about.ABOUT_PRODUCT_NAME
import rebuild.shell.ui.main.about.ABOUT_REPO_SUBTITLE
import rebuild.shell.ui.main.about.ABOUT_REPO_TITLE
import rebuild.shell.ui.main.about.ABOUT_REPO_URL
import rebuild.shell.ui.main.about.ABOUT_SPONSORS
import rebuild.shell.ui.main.about.ABOUT_STATEMENTS
import rebuild.shell.ui.main.about.ABOUT_STOP_NOTICE
import rebuild.shell.ui.main.about.ABOUT_STOP_NOTICE_TITLE
import rebuild.shell.ui.main.about.AboutChangelog
import rebuild.shell.ui.main.about.AboutPerson
import rebuild.shell.ui.main.about.MIT_LICENSE_TEXT
import rebuild.shell.ui.main.components.LocalWqLinkOpener
import rebuild.shell.ui.main.components.WqAvatar
import rebuild.shell.ui.main.components.WqBackEscapeChip
import rebuild.shell.ui.main.components.WqEdgeScaffold
import rebuild.shell.ui.main.components.WqOptionRow
import rebuild.shell.ui.main.settings.LocalWqSettings
import rebuild.shell.ui.screens.StatementScreen

/**
 * 关于（原版 `about` → `j1`）：关于软件 / 软件简介 / 停更说明 / 声明（含本项目仓库行）/
 * 开发者 / 原开发者 / 特别鸣谢 / 版本记录（自有更新历史）/ 开源许可（MIT + 组件清单）。
 */
@Composable
fun AboutScreen(onBack: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val linkOpener = LocalWqLinkOpener.current
    val blockBack = LocalWqSettings.current.settings.blockBackButton
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    var historyExpanded by rememberSaveable { mutableStateOf(false) }
    var readerName by rememberSaveable { mutableStateOf("") }
    var linkResult by remember { mutableStateOf<Boolean?>(null) }
    var linkBusy by remember { mutableStateOf(false) }
    val reader = StatementKind.entries.firstOrNull { it.name == readerName }

    BackHandler(enabled = !blockBack && reader != null) { readerName = "" }

    val versionText = remember {
        runCatching {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            @Suppress("DEPRECATION")
            val code = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong()
            "${info.versionName}.$code"
        }.getOrNull() ?: "—"
    }

    val openRepo: () -> Unit = {
        if (!linkBusy) {
            linkBusy = true
            linkOpener.openOnPhone(ABOUT_REPO_URL) { ok ->
                linkBusy = false
                linkResult = ok
            }
        }
    }

    if (reader != null) {
        Box(Modifier.fillMaxSize()) {
            StatementScreen(reader)
            // 仅「屏蔽返回键」开启时才需要可见退路，居中放在圆屏安全区，不挤占声明标题。
            if (blockBack) {
                Box(Modifier.align(Alignment.TopCenter).padding(top = 10.dp)) {
                    WqBackEscapeChip(onBack = { readerName = "" })
                }
            }
        }
        return
    }

    Box(Modifier.fillMaxSize()) {
        WqEdgeScaffold(
            listState = listState,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item(key = "about_title") { SectionTitle("关于软件") }
            item(key = "about_app") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // 原版：80dp 浅色圆底 + 64dp QQ 企鹅图标。
                    Box(
                        modifier = Modifier.size(80.dp).clip(CircleShape).background(Color.White),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(WqIcons.QqLogo, contentDescription = "App Icon", tint = Color.Unspecified, modifier = Modifier.size(64.dp))
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        ABOUT_PRODUCT_NAME,
                        color = cs.primary,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        versionText,
                        color = cs.secondary,
                        style = MaterialTheme.typography.titleSmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        Build.MODEL,
                        color = cs.onSurfaceVariant.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                    )
                }
            }
            item(key = "about_desc") {
                AboutCard("软件简介") {
                    Text(ABOUT_DESCRIPTION, color = cs.onSurface, style = MaterialTheme.typography.bodySmall)
                }
            }
            item(key = "about_stop") {
                AboutCard(ABOUT_STOP_NOTICE_TITLE) {
                    Text(ABOUT_STOP_NOTICE, color = cs.onSurface, style = MaterialTheme.typography.bodySmall)
                }
            }
            // 本项目仓库行：非商业化声明上方；GitHub 图标 + primary（莫奈取色）标题 + 仓库路径。
            item(key = "about_repo") {
                RowOption(
                    title = ABOUT_REPO_TITLE,
                    subtitle = ABOUT_REPO_SUBTITLE,
                    icon = WqIcons.GitHub,
                    onClick = openRepo,
                )
            }
            items(ABOUT_STATEMENTS, key = { "stmt_${it.kind.name}" }) { st ->
                RowOption(
                    title = st.title,
                    subtitle = st.subtitle,
                    icon = st.icon,
                    onClick = { readerName = st.kind.name },
                )
            }
            item(key = "about_dev_title") { SectionTitle("开发者") }
            items(ABOUT_DEV_SELF, key = { "dev_${it.name}" }) { PersonRow(it) }
            item(key = "about_orig_title") { SectionTitle("原开发者") }
            items(ABOUT_DEV_ORIGINAL, key = { "orig_${it.name}" }) { PersonRow(it) }
            item(key = "about_thanks_title") { SectionTitle("特别鸣谢") }
            items(ABOUT_SPONSORS, key = { "sponsor_${it.name}" }) { PersonRow(it) }
            item(key = "about_changelog_title") { SectionTitle("版本记录") }
            item(key = "about_changelog_card") {
                ChangelogCard(
                    current = ABOUT_CHANGELOG.first(),
                    expanded = historyExpanded,
                    onToggle = { historyExpanded = !historyExpanded },
                )
            }
            if (historyExpanded) {
                items(ABOUT_CHANGELOG.drop(1), key = { "history_${it.version}" }) { section ->
                    Column(Modifier.fillMaxWidth()) {
                        VersionLabel(section.version)
                        ChangelogBullets(section.items)
                    }
                }
            }
            item(key = "about_license_title") { SectionTitle("开源许可") }
            item(key = "about_mit") {
                AboutCard("MIT 协议") {
                    Text(MIT_LICENSE_TEXT, color = cs.onSurface, style = MaterialTheme.typography.bodySmall)
                }
            }
            item(key = "about_licenses") {
                AboutCard("开源组件与开发库") {
                    Column(Modifier.fillMaxWidth()) {
                        ABOUT_LICENSES.forEach { lic ->
                            Column(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                Text(lic.name, color = cs.onSurface, style = MaterialTheme.typography.labelMedium)
                                Text(lic.detail, color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyExtraSmall)
                            }
                        }
                    }
                }
            }
            item(key = "about_tail") { Spacer(Modifier.height(20.dp)) }
        }
        // 仅在「屏蔽返回键」开启时可见的返回退路（不改变原版布局）。
        Box(Modifier.align(Alignment.TopStart).padding(start = 8.dp, top = 8.dp)) {
            WqBackEscapeChip(onBack)
        }
    }

    // 官方 Wear M3 全屏确认动画：发送到手机成功 / 失败（不再自动回退本机浏览器）。
    val curvedStyle = ConfirmationDialogDefaults.curvedTextStyle
    when (linkResult) {
        true -> SuccessConfirmationDialog(
            visible = true,
            onDismissRequest = { linkResult = null },
            curvedText = { confirmationDialogCurvedText("已发送到手机", curvedStyle) },
        )
        false -> FailureConfirmationDialog(
            visible = true,
            onDismissRequest = { linkResult = null },
            curvedText = { confirmationDialogCurvedText("发送失败", curvedStyle) },
        )
        null -> Unit
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        title,
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
}

/** 原版 w71 卡片（Wear M3 CardDefaults：12dp 内容边距、extraLarge 圆角、surfaceContainerLow）。 */
@Composable
private fun AboutCard(
    title: String,
    content: @Composable () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge)
            .background(cs.surfaceContainerLow).padding(12.dp),
    ) {
        Text(title, color = cs.onSurfaceVariant, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        content()
    }
}

@Composable
private fun RowOption(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    WqOptionRow(
        title = title,
        subtitle = subtitle,
        icon = icon,
        titleStyle = MaterialTheme.typography.titleSmall,
        subtitleStyle = MaterialTheme.typography.bodySmall,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.primary,
        subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.clickable(onClick = onClick),
    )
}

@Composable
private fun PersonRow(person: AboutPerson) {
    WqOptionRow(
        title = person.name,
        subtitle = person.role,
        leading = { WqAvatar(person.avatar, 32.dp) },
        titleStyle = MaterialTheme.typography.titleSmall,
        subtitleStyle = MaterialTheme.typography.bodySmall,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.primary,
        subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun VersionLabel(version: String) {
    Text(
        version,
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.labelMedium,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
    )
}

@Composable
private fun ChangelogBullets(items: List<String>) {
    val cs = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth()) {
        items.forEach { item ->
            Row(Modifier.fillMaxWidth().padding(bottom = 2.dp), verticalAlignment = Alignment.Top) {
                Text("• ", color = cs.primary, style = MaterialTheme.typography.bodySmall)
                Text(item, color = cs.onSurface, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun ChangelogCard(
    current: AboutChangelog,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge)
            .background(cs.surfaceContainerLow).padding(12.dp),
    ) {
        Text("更新内容", color = cs.onSurfaceVariant, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        VersionLabel(current.version)
        ChangelogBullets(current.items)
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50))
                .clickable(onClick = onToggle).padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                if (expanded) "收起历史版本" else "查看历史更新",
                color = cs.primary,
                style = MaterialTheme.typography.labelSmall,
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                if (expanded) WqIcons.ExpandLess else WqIcons.ExpandMore,
                contentDescription = null,
                tint = cs.primary,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}
