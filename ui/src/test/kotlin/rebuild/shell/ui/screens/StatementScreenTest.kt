package rebuild.shell.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Test

/** 关于页三项声明：按原版 zu7/xu7 解析正文行。 */
class StatementScreenTest {

    @Test
    fun parsesBlankLinesBulletsAndChineseHeadings() {
        val raw = "第一段\r\n\r\n* 项目一\n* 项目二\n一、使用风险\n正文行\n  \n二、其他"
        assertEquals(
            listOf(
                StatementLine("第一段", heading = false),
                StatementLine("• 项目一", heading = false),
                StatementLine("• 项目二", heading = false),
                StatementLine("一、使用风险", heading = true),
                StatementLine("正文行", heading = false),
                StatementLine("二、其他", heading = true),
            ),
            parseStatementLines(raw),
        )
    }

    @Test
    fun doesNotTreatArabicNumberOrPartialHeadingAsHeading() {
        assertEquals(
            listOf(StatementLine("1、不是中文序号", false), StatementLine("一缺顿号", false)),
            parseStatementLines("1、不是中文序号\n一缺顿号"),
        )
    }
}
