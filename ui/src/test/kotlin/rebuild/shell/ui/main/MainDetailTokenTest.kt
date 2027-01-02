package rebuild.shell.ui.main

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import rebuild.shell.ui.main.model.WqAvatar

/** 导航详情 token 的编码/解码往返（rememberSaveable 保存详情与嵌套 returnTo 链）。 */
class MainDetailTokenTest {

    private fun roundTrip(d: MainDetail?) {
        assertEquals(d, d.encodeToken().decodeDetailToken())
    }

    @Test
    fun emptyAndUnknownTokensDecodeToNull() {
        assertNull("".decodeDetailToken())
        assertNull("unknown".decodeDetailToken())
        assertEquals("", null.encodeToken())
    }

    @Test
    fun roundTripsAllDetailTypes() {
        roundTrip(MainDetail.Chat("c0"))
        roundTrip(MainDetail.Contact("f0"))
        roundTrip(MainDetail.QzonePost("p1"))
        roundTrip(MainDetail.QzonePublish)
        roundTrip(MainDetail.QzoneUserSpace("20011", "林可", WqAvatar("林", 1)))
        roundTrip(MainDetail.QzoneUserSpace("20011", "", null))
        roundTrip(MainDetail.QzoneNotifications)
        roundTrip(MainDetail.About)
        roundTrip(MainDetail.AccountManagement)
        roundTrip(MainDetail.MyFavorites)
        roundTrip(MainDetail.Settings)
        roundTrip(MainDetail.Notifications)
        roundTrip(MainDetail.AddFriend)
    }

    @Test
    fun roundTripsNestedReturnToChains() {
        roundTrip(MainDetail.Chat("c1", returnTo = MainDetail.Contact("f0")))
        val space = MainDetail.QzoneUserSpace(
            "20011", "林可", WqAvatar("林", 1), returnTo = MainDetail.QzoneNotifications,
        )
        roundTrip(space)
        roundTrip(MainDetail.QzonePost("p1", returnTo = space))
        roundTrip(MainDetail.Chat("c2", returnTo = MainDetail.QzonePost("p9", returnTo = space)))
    }

    @Test
    fun chatOpenedFromContactKeepsContactAsReturnTarget() {
        val contact = MainDetail.Contact("f0")
        val restored = MainDetail.Chat("c1", returnTo = contact).encodeToken().decodeDetailToken()
        assertTrue(restored is MainDetail.Chat)
        assertEquals(contact, (restored as MainDetail.Chat).returnTo)
    }

    @Test
    fun contactRoundTripsWithReturnToAndLegacyTokenStillDecodes() {
        roundTrip(MainDetail.Contact("f0", returnTo = MainDetail.Chat("c1", returnTo = MainDetail.Contact("f2"))))
        val legacy = "contact|f0".decodeDetailToken()
        assertEquals(MainDetail.Contact("f0"), legacy)
        assertNull((legacy as MainDetail.Contact).returnTo)
    }
}
