package rebuild.shell.ui.main.storage

/**
 * 存储页两行动作的纯逻辑（对齐原版 1.8.7 `enb.c`）：
 * - 四类缓存全选 = 「全部清除，包含聊天文字」模式：需先选会话，清所选会话的聊天记录与该会话媒体缓存；
 * - 未全选类型 = 只清所选类型缓存（所有会话），聊天文字保留，会话行与全选行禁用；
 * - 全选行标题在「选择全部会话 / 取消全选」间切换，副标题显示 `已选/总数 个会话`。
 */
internal fun wqStorageAllTypesSelected(selectedTypes: Set<WqStorageCategory>): Boolean =
    selectedTypes.size == WqStorageCategory.entries.size

internal fun wqStorageCleanTitle(cleaning: Boolean): String =
    if (cleaning) "正在清理…" else "清理所选内容"

internal fun wqStorageCleanSubtitle(allTypesSelected: Boolean): String =
    if (allTypesSelected) "全部清除，包含聊天文字"
    else "仅清理全部会话中所选类型的缓存，保留聊天文字"

internal fun wqStorageCleanEnabled(
    allTypesSelected: Boolean,
    selectedTypes: Set<WqStorageCategory>,
    selectedChatIds: Set<String>,
    cleaning: Boolean,
): Boolean {
    if (cleaning) return false
    return if (allTypesSelected) selectedChatIds.isNotEmpty() else selectedTypes.isNotEmpty()
}

internal fun wqStorageSelectAllTitle(allChatsSelected: Boolean): String =
    if (allChatsSelected) "取消全选" else "选择全部会话"

internal fun wqStorageSelectAllSubtitle(
    allTypesSelected: Boolean,
    selectedCount: Int,
    totalCount: Int,
): String =
    if (allTypesSelected) "$selectedCount/$totalCount 个会话" else "按类型清理时无需选择会话"

internal fun wqStorageSelectAllEnabled(
    allTypesSelected: Boolean,
    totalCount: Int,
    cleaning: Boolean,
): Boolean = allTypesSelected && totalCount > 0 && !cleaning

internal fun wqStorageChatsSelectable(allTypesSelected: Boolean, cleaning: Boolean): Boolean =
    allTypesSelected && !cleaning

internal fun wqStorageConfirmTitle(allTypesSelected: Boolean): String =
    if (allTypesSelected) "确认清理聊天记录" else "确认清理缓存"

internal fun wqStorageConfirmText(allTypesSelected: Boolean, chatCount: Int): String =
    if (allTypesSelected) {
        "将清理 $chatCount 个会话的全部内容，包含聊天文字。请等待 3 秒后再次确认。\n" +
            "清理后本地聊天记录与媒体缓存无法恢复，确定继续吗？"
    } else {
        "将清理全部会话中所选类型的缓存文件，聊天文字会保留。请等待 3 秒后再次确认。\n" +
            "清理后已下载的图片、视频等媒体缓存可能无法恢复，确定继续吗？"
    }
