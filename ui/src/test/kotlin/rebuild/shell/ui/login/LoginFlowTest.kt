package rebuild.shell.ui.login

import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 登录前流程的纯逻辑：返回链、声明段落拆分、倒计时文案、ZXing 本地演示二维码。 */
class LoginFlowTest {

    @Test
    fun backChainMatchesOriginal() {
        assertEquals(PreLoginPage.Welcome, PreLoginPage.StutterNotice.backTarget())
        assertEquals(PreLoginPage.StutterNotice, PreLoginPage.ScreenFit.backTarget())
        assertEquals(PreLoginPage.ScreenFit, PreLoginPage.Privacy.backTarget())
        assertEquals(PreLoginPage.Privacy, PreLoginPage.NonCommercial.backTarget())
        assertEquals(PreLoginPage.NonCommercial, PreLoginPage.Disclaimer.backTarget())
        assertEquals(PreLoginPage.Disclaimer, PreLoginPage.Qr.backTarget())
        assertNull(PreLoginPage.Welcome.backTarget())
    }

    @Test
    fun statementParagraphsSplitsOnBlankLines() {
        val body = "第一段\n继续第一段\n\n 第二段 \r\n\r\n\r\n第三段"
        assertEquals(listOf("第一段\n继续第一段", "第二段", "第三段"), statementParagraphs(body))
        assertEquals(emptyList<String>(), statementParagraphs(" \n\n \r\n"))
        assertEquals(listOf("单段"), statementParagraphs("单段"))
    }

    @Test
    fun waitAndActionLabels() {
        assertEquals("请等待 5 秒", LoginFlowTexts.waitButton(5))
        assertEquals("等待 5 秒", LoginFlowTexts.waitSub(5))
        assertEquals("下一步", LoginFlowTexts.ACTION_NEXT)
        assertEquals("已了解", LoginFlowTexts.ACTION_ACK)
    }

    @Test
    fun qrDemoEncodesLocally() {
        val m = QRCodeWriter().encode("WearQQ-UI-DEMO-QR", BarcodeFormat.QR_CODE, 0, 0)
        assertTrue(m.width > 0 && m.height > 0)
        var dark = 0
        for (y in 0 until m.height) for (x in 0 until m.width) if (m.get(x, y)) dark++
        assertTrue(dark > 0)
    }
}
