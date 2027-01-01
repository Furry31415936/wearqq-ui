package rebuild.shell.ui.main

import rebuild.shell.ui.main.model.ContactKind
import rebuild.shell.ui.main.model.WqContact

/** 好友群聊筛选用的纯逻辑（ContactsPage 与多选共用，便于 JVM 单测）。 */

fun contactsForFilter(all: List<WqContact>, filter: ContactFilter): List<WqContact> = when (filter) {
    ContactFilter.All -> all
    ContactFilter.Friends -> all.filter { it.kind == ContactKind.Friend }
    ContactFilter.Groups -> all.filter { it.kind == ContactKind.Group }
}

fun toggleSelected(selected: Set<String>, id: String): Set<String> =
    if (id in selected) selected - id else selected + id

fun allVisibleSelected(visible: List<WqContact>, selected: Set<String>): Boolean =
    visible.isNotEmpty() && visible.all { it.id in selected }

/** 点「全选」时选中当前筛选可见的全部；点「取消全选」时只移除当前筛选可见项（其他筛选项的选中保留）。 */
fun toggleAllVisible(visible: List<WqContact>, selected: Set<String>): Set<String> {
    val visibleIds = visible.map { it.id }.toSet()
    return if (allVisibleSelected(visible, selected)) selected - visibleIds else selected + visibleIds
}

fun selectedIdsOfKind(all: List<WqContact>, selected: Set<String>, kind: ContactKind): Set<String> =
    all.filter { it.kind == kind && it.id in selected }.map { it.id }.toSet()
