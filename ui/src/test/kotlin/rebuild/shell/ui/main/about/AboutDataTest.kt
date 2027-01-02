package rebuild.shell.ui.main.about

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import rebuild.shell.ui.StatementKind
import rebuild.shell.ui.main.components.wqAvatarLabel
import rebuild.shell.ui.main.model.WqFavoriteType

/** 关于页数据与「开源组件全部写上」校验（解析 ui/build.gradle.kts 直接依赖）。 */
class AboutDataTest {

    private fun uiBuildFile(): File {
        var dir: File? = File(System.getProperty("user.dir") ?: ".").absoluteFile
        while (dir != null) {
            for (candidate in listOf(File(dir, "ui/build.gradle.kts"), File(dir, "build.gradle.kts"))) {
                if (candidate.isFile && candidate.readText().contains("namespace = \"rebuild.shell.ui\"")) {
                    return candidate
                }
            }
            dir = dir.parentFile
        }
        error("未找到 :ui 的 build.gradle.kts（user.dir=${System.getProperty("user.dir")}）")
    }

    @Test
    fun everyDirectGradleDependencyIsListedInAboutLicenses() {
        val text = uiBuildFile().readText()
        val direct = Regex("""(?:api|implementation|testImplementation)\("([^":\s]+:[^":\s]+):[^"]+"\)""")
            .findAll(text).map { it.groupValues[1] }.toSet()
        assertTrue("未解析到任何直接依赖（build.gradle.kts 解析失败）", direct.isNotEmpty())
        val licenseNames = ABOUT_LICENSES.map { it.name }.toSet()
        for (coord in direct) {
            val entry = ABOUT_DEPENDENCY_COVERAGE[coord]
            assertNotNull("ui/build.gradle.kts 依赖 $coord 未登记到 ABOUT_DEPENDENCY_COVERAGE", entry)
            assertTrue("ABOUT_LICENSES 缺少条目：$entry", entry in licenseNames)
        }
    }

    @Test
    fun licensesHaveUniqueNonBlankEntriesWithKnownLicenseTags() {
        assertTrue(ABOUT_LICENSES.isNotEmpty())
        assertEquals(ABOUT_LICENSES.size, ABOUT_LICENSES.map { it.name }.toSet().size)
        val tags = listOf("MIT", "Apache-2.0", "OFL", "EPL", "CC0")
        for (lic in ABOUT_LICENSES) {
            assertTrue("条目名称为空", lic.name.isNotBlank())
            assertTrue("条目详情为空：${lic.name}", lic.detail.isNotBlank())
            assertTrue("条目缺少许可标识：${lic.name} → ${lic.detail}", tags.any { lic.detail.contains(it) })
        }
        assertTrue(ABOUT_DEPENDENCY_COVERAGE.isNotEmpty())
        val names = ABOUT_LICENSES.map { it.name }.toSet()
        assertTrue(ABOUT_DEPENDENCY_COVERAGE.values.all { it in names })
    }

    @Test
    fun demoHostDependenciesAreListedInAboutLicenses() {
        val demoBuild = File(uiBuildFile().parentFile?.parentFile, "demo/build.gradle.kts")
        if (!demoBuild.isFile) return
        val direct = Regex("""(?:api|implementation|testImplementation)\("([^":\s]+:[^":\s]+):[^"]+"\)""")
            .findAll(demoBuild.readText()).map { it.groupValues[1] }.toSet()
        val licenseNames = ABOUT_LICENSES.map { it.name }.toSet()
        for (coord in direct) {
            val entry = ABOUT_DEPENDENCY_COVERAGE[coord]
            assertNotNull("demo/build.gradle.kts 依赖 $coord 未登记到 ABOUT_DEPENDENCY_COVERAGE", entry)
            assertTrue("ABOUT_LICENSES 缺少条目：$entry", entry in licenseNames)
        }
    }

    @Test
    fun productDescriptionAndStopNoticeFollowUserRevisions() {
        assertTrue(ABOUT_DESCRIPTION.contains("WearQQ Nova"))
        assertFalse(ABOUT_DESCRIPTION.contains("WearQQ Next"))
        assertTrue(ABOUT_DESCRIPTION.contains("腾讯公司的商标"))
        assertEquals("WearQQ Next 停更说明", ABOUT_STOP_NOTICE_TITLE)
        assertEquals(
            "鉴于项目可能涉及法律及合规风险，为避免对相关权利方造成影响，WearQQ Next 已中断维护。\n" +
                "如您自行获取、修改或以其他方式改动 WearQQ Next 项目，请自行承担由此产生的一切法律责任与风险。\n" +
                "但这里是 WearQQ Nova，Nova 项目没有停更哦~ 您可以自行获取、修改或以其他方式改动 Nova 项目。",
            ABOUT_STOP_NOTICE,
        )
        assertEquals("本项目仓库", ABOUT_REPO_TITLE)
        assertEquals("Furry31415936/wearqq-ui", ABOUT_REPO_SUBTITLE)
        assertEquals("https://github.com/Furry31415936/wearqq-ui", ABOUT_REPO_URL)
    }

    @Test
    fun statementsDevelopersAndSponsorMatchOriginal() {
        assertEquals(
            listOf("非商业化声明", "免责声明", "CN Wear Overlay 1.3.0 · Star_ZER0"),
            ABOUT_STATEMENTS.map { it.title },
        )
        assertEquals(
            listOf("永久免费与非商业化原则", "使用风险与第三方权利", "Apache-2.0 WITH LLVM-exception"),
            ABOUT_STATEMENTS.map { it.subtitle },
        )
        assertEquals(
            listOf(StatementKind.NonCommercial, StatementKind.Disclaimer, StatementKind.CnWearOverlay),
            ABOUT_STATEMENTS.map { it.kind },
        )
        assertEquals(listOf("Furry31415936"), ABOUT_DEV_SELF.map { it.name })
        assertEquals(listOf("爅峫", "琴弦上的小医生"), ABOUT_DEV_ORIGINAL.map { it.name })
        assertEquals(
            listOf("项目发起者/内核通信实现/大部分核心功能", "联合开发者/前端开发/部分功能实现"),
            ABOUT_DEV_ORIGINAL.map { it.role },
        )
        assertEquals(1, ABOUT_SPONSORS.size)
        assertEquals("Ryokuryuneko", ABOUT_SPONSORS[0].name)
        assertEquals("QQ 2411273874", ABOUT_SPONSORS[0].role)
    }

    @Test
    fun originalDeveloperAvatarsAndSponsorTextMatchOriginal() {
        assertEquals("avatars/original/moye.jpg", ABOUT_DEV_ORIGINAL[0].avatar.image)
        assertEquals("avatars/original/qinxian.webp", ABOUT_DEV_ORIGINAL[1].avatar.image)
        assertTrue(ABOUT_DEV_ORIGINAL.all { it.avatar.text.isNotBlank() })
        // 原版 jp0.a：取前 2 字符，空白时 "Q"；鸣谢给文字头像 "Ry"。
        assertEquals("Ry", wqAvatarLabel(ABOUT_SPONSORS[0].avatar.text))
        assertEquals("爅", wqAvatarLabel("爅"))
        assertEquals("Q", wqAvatarLabel(""))
        assertEquals("Ry", wqAvatarLabel("Ryokuryuneko"))
        assertTrue(ABOUT_SPONSORS[0].avatar.image == null)
    }

    @Test
    fun changelogAndMitAreOurs() {
        assertTrue(ABOUT_CHANGELOG.size >= 4)
        assertTrue(ABOUT_CHANGELOG.first().version.startsWith("当前版本"))
        assertTrue(ABOUT_CHANGELOG.first().items.any { it.contains("WearQQ Nova") })
        assertTrue(ABOUT_CHANGELOG.drop(1).all { it.version.startsWith("v") && it.items.isNotEmpty() })
        assertTrue(ABOUT_CHANGELOG.all { it.items.isNotEmpty() })
        assertTrue(MIT_LICENSE_TEXT.startsWith("MIT License"))
        assertTrue(MIT_LICENSE_TEXT.contains("Copyright (c) 2026 Furry31415936"))
        assertTrue(MIT_LICENSE_TEXT.contains("THE SOFTWARE IS PROVIDED \"AS IS\""))
        // 收藏类型标签保持原版 s24 文案（这里顺带覆盖 9 种类型）
        assertEquals(
            listOf("文字", "链接", "图片", "位置", "视频", "文件", "语音", "聊天记录", "其他"),
            WqFavoriteType.entries.map { it.label },
        )
    }
}
