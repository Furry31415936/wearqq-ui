package rebuild.shell.ui.main

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import rebuild.shell.ui.main.model.ContactKind
import rebuild.shell.ui.main.model.WqAvatar
import rebuild.shell.ui.main.model.WqContact

/** 好友群聊筛选与多选纯逻辑。 */
class ContactsSelectionTest {

    private val contacts = listOf(
        WqContact(id = "g0", name = "群A", subtitle = "", kind = ContactKind.Group, avatar = WqAvatar("A", 0)),
        WqContact(id = "f0", name = "友A", subtitle = "", kind = ContactKind.Friend, avatar = WqAvatar("B", 1)),
        WqContact(id = "g1", name = "群B", subtitle = "", kind = ContactKind.Group, avatar = WqAvatar("C", 2)),
    )

    @Test
    fun filterSelectsVisibleContacts() {
        assertEquals(listOf("g0", "f0", "g1"), contactsForFilter(contacts, ContactFilter.All).map { it.id })
        assertEquals(listOf("f0"), contactsForFilter(contacts, ContactFilter.Friends).map { it.id })
        assertEquals(listOf("g0", "g1"), contactsForFilter(contacts, ContactFilter.Groups).map { it.id })
    }

    @Test
    fun toggleSelectedAddsAndRemoves() {
        val a = toggleSelected(emptySet(), "g0")
        assertEquals(setOf("g0"), a)
        assertEquals(emptySet<String>(), toggleSelected(a, "g0"))
        assertEquals(setOf("g0", "f0"), toggleSelected(a, "f0"))
    }

    @Test
    fun allVisibleSelectedRequiresNonEmptyAndFullCoverage() {
        val groups = contactsForFilter(contacts, ContactFilter.Groups)
        assertFalse(allVisibleSelected(emptyList(), setOf("g0")))
        assertFalse(allVisibleSelected(groups, setOf("g0")))
        assertTrue(allVisibleSelected(groups, setOf("g0", "g1")))
        assertTrue(allVisibleSelected(groups, setOf("g0", "g1", "f0")))
    }

    @Test
    fun toggleAllVisibleOnlyTouchesVisibleIds() {
        val groups = contactsForFilter(contacts, ContactFilter.Groups)
        val selected = toggleAllVisible(groups, setOf("f0"))
        assertEquals(setOf("f0", "g0", "g1"), selected)
        // 当前筛选全选后再次点击：只移除可见项，其他筛选项的选中保留
        assertEquals(setOf("f0"), toggleAllVisible(groups, selected))
        // 部分选中 → 补全当前筛选
        assertEquals(setOf("g0", "g1"), toggleAllVisible(groups, setOf("g0")))
    }

    @Test
    fun selectedIdsOfKindSplitsGroupsAndFriends() {
        val sel = setOf("g0", "f0", "g1", "missing")
        assertEquals(setOf("g0", "g1"), selectedIdsOfKind(contacts, sel, ContactKind.Group))
        assertEquals(setOf("f0"), selectedIdsOfKind(contacts, sel, ContactKind.Friend))
    }
}
