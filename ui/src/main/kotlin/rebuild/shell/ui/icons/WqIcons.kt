@file:Suppress("DEPRECATION")
package rebuild.shell.ui.icons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * 官方 Compose Material Icons（`androidx.compose.material:material-icons-core/extended`）：
 * 除品牌图标 QQ（[QqLogo]，原版界面 SVG 转出）与 GitHub（[GitHub]，Simple Icons CC0）外，
 * 所有图标均为官方 `Icons.Outlined` / `Icons.AutoMirrored.Outlined` / `Icons.Filled` 的别名；
 * 对外的 `WqIcons.X` 名称保持不变，避免调用点改动。
 * material-icons 1.7.8 已被 Google 标记 deprecated，但仍是官方完整图标集（Apache-2.0）。
 */
object WqIcons {
    /** 24 视框品牌图标 path（仅 GitHub 使用；避免 960 视框下缩成不可见）。 */
    private fun symbol24(name: String, pathData: String): ImageVector =
        ImageVector.Builder(
            name = name, defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).addPath(
            pathData = addPathNodes(pathData),
            fill = SolidColor(Color.Black),
        ).build()



    

    /** 原版 drawable/qq（QQ 企鹅，9 个 path；viewport 256x307）—— 从原版 res/drawable/qq.xml 1:1 转出。 */
    val QqLogo: ImageVector by lazy {
        ImageVector.Builder(
            name = "WqIcons.QqLogo", defaultWidth = 256.dp, defaultHeight = 307.dp,
            viewportWidth = 256f, viewportHeight = 307f,
        )
            .addPath(pathData = addPathNodes("""M127.99,302.55C101.47,302.55 77.11,293.64 61.42,280.3C53.47,282.7 43.28,286.54 36.86,291.32C31.37,295.4 32.05,299.55 33.04,301.24C37.39,308.6 107.71,305.94 128.02,303.65V302.55H127.99Z"""), fill = SolidColor(Color(0xFFF9AE08)))
            .addPath(pathData = addPathNodes("""M127.99,302.55C154.5,302.55 178.86,293.64 194.54,280.3C202.51,282.7 212.69,286.54 219.12,291.32C224.61,295.4 223.93,299.55 222.93,301.24C218.57,308.6 148.26,305.94 127.96,303.65V302.55H127.99Z"""), fill = SolidColor(Color(0xFFF9AE08)))
            .addPath(pathData = addPathNodes("""M128.16,140.32C171.97,140.01 207.07,133.95 218.99,130.68C220.58,130.28 222.06,129.53 223.34,128.5C223.34,128.1 223.51,121.33 223.51,117.84C223.48,59.07 195.89,0 127.99,0C60.07,0 32.48,59.05 32.48,117.84C32.48,121.33 32.65,128.11 32.65,128.5C32.65,128.5 33.9,129.81 36.15,130.44C47.14,133.5 82.91,140.01 127.84,140.32H128.16ZM247.21,191.74C244.48,182.97 240.78,172.73 237.03,162.86C237.03,162.86 234.52,162.8 233.22,163.08C202.02,169.81 159.1,174.71 128.16,174.34H127.84C96.9,174.71 52.44,169.57 22.79,163.09C21.47,162.81 18.97,162.86 18.97,162.86C15.22,172.7 11.5,182.95 8.8,191.74C-3.16,229.03 -0.71,249.72 3.27,251.24C8.93,253.42 29.91,219.82 29.91,219.82C29.91,252.71 59.46,303.18 127.11,303.66H128.91C196.56,303.18 226.11,252.71 226.11,219.82C226.11,219.82 247.09,253.39 252.75,251.24C256.7,249.72 259.15,229.03 247.25,191.74H247.21Z"""), fill = SolidColor(Color(0xFF000000)))
            .addPath(pathData = addPathNodes("""M128.16,121.05C150.65,121.05 171.91,113.06 181.78,106.1C185.24,103.66 184.31,100.04 180.68,98.33C176.53,96.37 172.18,95.18 167.23,94.02C154.41,91.12 141.32,89.63 128.18,89.58H127.85C115.35,89.58 101.35,91.11 88.8,94.02C83.85,95.16 79.5,96.37 75.36,98.33C71.73,100.04 70.81,103.66 74.26,106.1C84.13,113.06 105.39,121.05 127.88,121.05H128.2H128.16Z"""), fill = SolidColor(Color(0xFFF9AE08)))
            .addPath(pathData = addPathNodes("""M128.14,174.16H127.82C106.81,174.43 81.35,173.45 56.67,168.58C54.13,183.83 53.36,199.33 54.37,214.76C57.14,261.3 84.65,290.57 127.13,291H128.85C171.31,290.57 198.84,261.3 201.61,214.76C202.62,199.33 201.85,183.83 199.31,168.58C174.63,173.48 149.17,174.43 128.14,174.16Z"""), fill = SolidColor(Color(0xFFFFFFFF)))
            .addPath(pathData = addPathNodes("""M67.88,216.46C67.88,217.62 68.72,218.64 69.89,218.8C81.35,220.54 94.84,221.18 107.84,220.19C108.43,220.14 108.99,219.87 109.39,219.42C109.79,218.98 110.01,218.4 110.01,217.81V172.36C96.66,171.61 82.27,170.48 67.89,168.04L67.88,216.46Z"""), fill = SolidColor(Color(0xFFF10824)))
            .addPath(pathData = addPathNodes("""M127.84,176.2C93.97,176.2 55.23,172.26 18.97,162.89L32.68,128.51C32.68,128.51 73.03,138.63 127.84,138.63H128.16C182.96,138.63 223.32,128.52 223.32,128.52L237.03,162.89C200.76,172.29 162.03,176.2 128.16,176.2H127.84Z"""), fill = SolidColor(Color(0xFFF10824)))
            .addPath(pathData = addPathNodes("""M103.82,85.29C94.63,85.71 86.75,75.17 86.26,61.79C85.76,48.37 92.82,37.15 102.03,36.72C111.23,36.32 119.08,46.86 119.59,60.27C120.09,73.69 113.05,84.91 103.82,85.31M169.72,61.79C169.22,75.19 161.35,85.74 152.15,85.31C142.94,84.91 135.89,73.69 136.38,60.27C136.88,46.86 144.75,36.31 153.95,36.71C163.15,37.11 170.21,48.36 169.72,61.79Z"""), fill = SolidColor(Color(0xFFFFFFFF)))
            .addPath(pathData = addPathNodes("""M114.87,62.5C115.32,68.27 112.18,73.41 107.84,73.96C103.49,74.52 99.61,70.3 99.14,64.52C98.68,58.73 101.83,53.61 106.14,53.04C110.5,52.48 114.41,56.71 114.87,62.5ZM141.27,63.74C145.35,56.69 154.93,54.46 161.93,58.29C166.93,60.97 163.35,67.09 158.82,64.62C154.54,62.32 148.59,62.48 145.46,66.49C142.98,69.63 139.35,67.03 141.27,63.71V63.74Z"""), fill = SolidColor(Color(0xFF000000)))
            .build()
    }

    /** 官方图标别名（Autorenew）。 */
    val Autorenew: ImageVector get() = Icons.Outlined.Autorenew

    /** 官方图标别名（Watch）。 */
    val Watch: ImageVector get() = Icons.Outlined.Watch

    /** 官方图标别名（CropSquare）。 */
    val CropSquare: ImageVector get() = Icons.Outlined.CropSquare

    /** 官方图标别名（ChatBubble）。 */
    val ChatBubble: ImageVector get() = Icons.Outlined.ChatBubble

    /** 官方图标别名（Group）。 */
    val Group: ImageVector get() = Icons.Outlined.Group

    /** 官方图标别名（Public）。 */
    val Public: ImageVector get() = Icons.Outlined.Public

    /** 官方图标别名（Person）。 */
    val Person: ImageVector get() = Icons.Outlined.Person

    /** 官方图标别名（ArrowBack）。 */
    val ArrowBack: ImageVector get() = Icons.AutoMirrored.Outlined.ArrowBack

    /** 官方图标别名（ArrowForward）。 */
    val ArrowForward: ImageVector get() = Icons.AutoMirrored.Outlined.ArrowForward

    /** 官方图标别名（Search）。 */
    val Search: ImageVector get() = Icons.Outlined.Search

    /** 官方图标别名（Favorite）。 */
    val Favorite: ImageVector get() = Icons.Outlined.Favorite

    /** 官方图标别名（Comment）。 */
    val Comment: ImageVector get() = Icons.AutoMirrored.Outlined.Comment

    /** 官方图标别名（Settings）。 */
    val Settings: ImageVector get() = Icons.Outlined.Settings

    /** 官方图标别名（ChevronRight）。 */
    val ChevronRight: ImageVector get() = Icons.Outlined.ChevronRight

    /** 官方图标别名（Send）。 */
    val Send: ImageVector get() = Icons.AutoMirrored.Outlined.Send

    /** 官方图标别名（PushPin）。 */
    val PushPin: ImageVector get() = Icons.Outlined.PushPin

    /** 官方图标别名（NotificationsOff）。 */
    val NotificationsOff: ImageVector get() = Icons.Outlined.NotificationsOff

    /** 官方图标别名（Logout）。 */
    val Logout: ImageVector get() = Icons.AutoMirrored.Outlined.Logout

    /** 官方图标别名（Info）。 */
    val Info: ImageVector get() = Icons.Outlined.Info

    /** 官方图标别名（Add）。 */
    val Add: ImageVector get() = Icons.Outlined.Add

    /** 官方图标别名（Close）。 */
    val Close: ImageVector get() = Icons.Outlined.Close

    /** 官方图标别名（Check）。 */
    val Check: ImageVector get() = Icons.Outlined.Check

    /** 官方图标别名（Notifications）。 */
    val Notifications: ImageVector get() = Icons.Outlined.Notifications

    /** 官方图标别名（PersonAdd）。 */
    val PersonAdd: ImageVector get() = Icons.Outlined.PersonAdd

    /** 官方图标别名（Mood）。 */
    val Mood: ImageVector get() = Icons.Outlined.Mood

    /** 官方图标别名（Mic）。 */
    val Mic: ImageVector get() = Icons.Outlined.Mic

    /** 官方图标别名（KeyboardTab）。 */
    val KeyboardTab: ImageVector get() = Icons.AutoMirrored.Outlined.KeyboardTab

    /** 官方图标别名（EmojiEvents）。 */
    val Trophy: ImageVector get() = Icons.Outlined.EmojiEvents

    /** 官方图标别名（AccessibilityNew）。 */
    val AccessibilityNew: ImageVector get() = Icons.Outlined.AccessibilityNew

    /** 官方图标别名（AccountBox）。 */
    val AccountBox: ImageVector get() = Icons.Outlined.AccountBox

    /** 官方图标别名（AccountCircle）。 */
    val AccountCircle: ImageVector get() = Icons.Outlined.AccountCircle

    /** 官方图标别名（AddReaction）。 */
    val AddReaction: ImageVector get() = Icons.Outlined.AddReaction

    /** 官方图标别名（AdsClick）。 */
    val AdsClick: ImageVector get() = Icons.Outlined.AdsClick

    /** 官方图标别名（AlternateEmail）。 */
    val AlternateEmail: ImageVector get() = Icons.Outlined.AlternateEmail

    /** 官方图标别名（Animation）。 */
    val Animation: ImageVector get() = Icons.Outlined.Animation

    /** 官方图标别名（AspectRatio）。 */
    val AspectRatio: ImageVector get() = Icons.Outlined.AspectRatio

    /** 官方图标别名（AutoAwesome）。 */
    val AutoAwesome: ImageVector get() = Icons.Outlined.AutoAwesome

    /** 官方图标别名（BatteryChargingFull）。 */
    val BatteryChargingFull: ImageVector get() = Icons.Outlined.BatteryChargingFull

    /** 官方图标别名（Block）。 */
    val Block: ImageVector get() = Icons.Outlined.Block

    /** 官方图标别名（BlurOn）。 */
    val BlurOn: ImageVector get() = Icons.Outlined.BlurOn

    /** 官方图标别名（BugReport）。 */
    val BugReport: ImageVector get() = Icons.Outlined.BugReport

    /** 官方图标别名（Build）。 */
    val Build: ImageVector get() = Icons.Outlined.Build

    /** 官方图标别名（Call）。 */
    val Call: ImageVector get() = Icons.Outlined.Call

    /** 官方图标别名（Chat）。 */
    val Chat: ImageVector get() = Icons.AutoMirrored.Outlined.Chat

    /** 官方图标别名（Contacts）。 */
    val Contacts: ImageVector get() = Icons.Outlined.Contacts

    /** 官方图标别名（DarkMode）。 */
    val DarkMode: ImageVector get() = Icons.Outlined.DarkMode

    /** 官方图标别名（Description）。 */
    val Description: ImageVector get() = Icons.Outlined.Description

    /** 官方图标别名（DisplaySettings）。 */
    val DisplaySettings: ImageVector get() = Icons.Outlined.DisplaySettings

    /** 官方图标别名（Edit）。 */
    val Edit: ImageVector get() = Icons.Outlined.Edit

    /** 官方图标别名（Extension）。 */
    val Extension: ImageVector get() = Icons.Outlined.Extension

    /** 官方图标别名（FindReplace）。 */
    val FindReplace: ImageVector get() = Icons.Outlined.FindReplace

    /** 官方图标别名（Folder）。 */
    val Folder: ImageVector get() = Icons.Outlined.Folder

    /** 官方图标别名（FormatListNumbered）。 */
    val FormatListNumbered: ImageVector get() = Icons.Outlined.FormatListNumbered

    /** 官方图标别名（FormatSize）。 */
    val FormatSize: ImageVector get() = Icons.Outlined.FormatSize

    /** 官方图标别名（GifBox）。 */
    val GifBox: ImageVector get() = Icons.Outlined.GifBox

    /** 官方图标别名（Hd）。 */
    val Hd: ImageVector get() = Icons.Outlined.Hd

    /** 官方图标别名（Hub）。 */
    val Hub: ImageVector get() = Icons.Outlined.Hub

    /** 官方图标别名（Image）。 */
    val Image: ImageVector get() = Icons.Outlined.Image

    /** 官方图标别名（Keyboard）。 */
    val Keyboard: ImageVector get() = Icons.Outlined.Keyboard

    /** 官方图标别名（LightMode）。 */
    val LightMode: ImageVector get() = Icons.Outlined.LightMode

    /** 官方图标别名（Link）。 */
    val Link: ImageVector get() = Icons.Outlined.Link

    /** 官方图标别名（MarkChatUnread）。 */
    val MarkChatUnread: ImageVector get() = Icons.Outlined.MarkChatUnread

    /** 官方图标别名（Merge）。 */
    val Merge: ImageVector get() = Icons.Outlined.Merge

    /** 官方图标别名（MicOff）。 */
    val MicOff: ImageVector get() = Icons.Outlined.MicOff

    /** 官方图标别名（ModelTraining）。 */
    val ModelTraining: ImageVector get() = Icons.Outlined.ModelTraining

    /** 官方图标别名（MonitorHeart）。 */
    val MonitorHeart: ImageVector get() = Icons.Outlined.MonitorHeart

    /** 官方图标别名（NotificationsActive）。 */
    val NotificationsActive: ImageVector get() = Icons.Outlined.NotificationsActive

    /** 官方图标别名（Palette）。 */
    val Palette: ImageVector get() = Icons.Outlined.Palette

    /** 官方图标别名（Palette）。 */
    val PaletteFilled: ImageVector get() = Icons.Filled.Palette

    /** 官方图标别名（Image）。 */
    val ImageFilled: ImageVector get() = Icons.Filled.Image

    /** 官方图标别名（Delete）。 */
    val DeleteFilled: ImageVector get() = Icons.Filled.Delete

    /** 官方图标别名（PersonSearch）。 */
    val PersonSearch: ImageVector get() = Icons.Outlined.PersonSearch

    /** 官方图标别名（Pets）。 */
    val Pets: ImageVector get() = Icons.Outlined.Pets

    /** 官方图标别名（PhotoLibrary）。 */
    val PhotoLibrary: ImageVector get() = Icons.Outlined.PhotoLibrary

    /** 官方图标别名（Quickreply）。 */
    val Quickreply: ImageVector get() = Icons.Outlined.Quickreply

    /** 官方图标别名（RecordVoiceOver）。 */
    val RecordVoiceOver: ImageVector get() = Icons.Outlined.RecordVoiceOver

    /** 官方图标别名（Reorder）。 */
    val Reorder: ImageVector get() = Icons.Outlined.Reorder

    /** 官方图标别名（Reply）。 */
    val Reply: ImageVector get() = Icons.AutoMirrored.Outlined.Reply

    /** 官方图标别名（ReplyAll）。 */
    val ReplyAll: ImageVector get() = Icons.AutoMirrored.Outlined.ReplyAll

    /** 官方图标别名（School）。 */
    val School: ImageVector get() = Icons.Outlined.School

    /** 官方图标别名（Segment）。 */
    val Segment: ImageVector get() = Icons.AutoMirrored.Outlined.Segment

    /** 官方图标别名（Sensors）。 */
    val Sensors: ImageVector get() = Icons.Outlined.Sensors

    /** 官方图标别名（SentimentVerySatisfied）。 */
    val SentimentVerySatisfied: ImageVector get() = Icons.Outlined.SentimentVerySatisfied

    /** 官方图标别名（SmartToy）。 */
    val SmartToy: ImageVector get() = Icons.Outlined.SmartToy

    /** 官方图标别名（Storage）。 */
    val Storage: ImageVector get() = Icons.Outlined.Storage

    /** 官方图标别名（Subtitles）。 */
    val Subtitles: ImageVector get() = Icons.Outlined.Subtitles

    /** 官方图标别名（Summarize）。 */
    val Summarize: ImageVector get() = Icons.Outlined.Summarize

    /** 官方图标别名（SwapHoriz）。 */
    val SwapHoriz: ImageVector get() = Icons.Outlined.SwapHoriz

    /** 官方图标别名（Swipe）。 */
    val Swipe: ImageVector get() = Icons.Outlined.Swipe

    /** 官方图标别名（TouchApp）。 */
    val TouchApp: ImageVector get() = Icons.Outlined.TouchApp

    /** 官方图标别名（Translate）。 */
    val Translate: ImageVector get() = Icons.Outlined.Translate

    /** 官方图标别名（Tune）。 */
    val Tune: ImageVector get() = Icons.Outlined.Tune

    /** 官方图标别名（VerticalAlignBottom）。 */
    val VerticalAlignBottom: ImageVector get() = Icons.Outlined.VerticalAlignBottom

    /** 官方图标别名（VerticalAlignTop）。 */
    val VerticalAlignTop: ImageVector get() = Icons.Outlined.VerticalAlignTop

    /** 官方图标别名（VideoLibrary）。 */
    val VideoLibrary: ImageVector get() = Icons.Outlined.VideoLibrary

    /** 官方图标别名（VolumeOff）。 */
    val VolumeOff: ImageVector get() = Icons.AutoMirrored.Outlined.VolumeOff

    /** 官方图标别名（Widgets）。 */
    val Widgets: ImageVector get() = Icons.Outlined.Widgets

    /** 官方图标别名（MusicNote）。 */
    val MusicNote: ImageVector get() = Icons.Outlined.MusicNote

    /** 官方图标别名（ContentPaste）。 */
    val ContentPaste: ImageVector get() = Icons.Outlined.ContentPaste

    /** 官方图标别名（KeyboardReturn）。 */
    val KeyboardReturn: ImageVector get() = Icons.AutoMirrored.Outlined.KeyboardReturn

    /** 官方图标别名（PlayArrow）。 */
    val PlayArrow: ImageVector get() = Icons.Outlined.PlayArrow

    /** 官方图标别名（Pause）。 */
    val Pause: ImageVector get() = Icons.Outlined.Pause

    /** 官方图标别名（ZoomIn）。 */
    val ZoomIn: ImageVector get() = Icons.Outlined.ZoomIn

    /** 官方图标别名（Stop）。 */
    val Stop: ImageVector get() = Icons.Outlined.Stop

    /** 官方图标别名（Refresh）。 */
    val Refresh: ImageVector get() = Icons.Outlined.Refresh

    /** 官方图标别名（GraphicEq）。 */
    val GraphicEq: ImageVector get() = Icons.Outlined.GraphicEq

    /** 官方图标别名（Bookmarks）。 */
    val Bookmarks: ImageVector get() = Icons.Outlined.Bookmarks

    /** 官方图标别名（Checklist）。 */
    val Checklist: ImageVector get() = Icons.Outlined.Checklist

    /** 官方图标别名（VolunteerActivism）。 */
    val VolunteerActivism: ImageVector get() = Icons.Outlined.VolunteerActivism

    /** 官方图标别名（Policy）。 */
    val Policy: ImageVector get() = Icons.Outlined.Policy

    /** 官方图标别名（ExpandMore）。 */
    val ExpandMore: ImageVector get() = Icons.Outlined.ExpandMore

    /** 官方图标别名（ExpandLess）。 */
    val ExpandLess: ImageVector get() = Icons.Outlined.ExpandLess

    /** 官方图标别名（DeleteSweep）。 */
    val DeleteSweep: ImageVector get() = Icons.Outlined.DeleteSweep

    /** 官方图标别名（SelectAll）。 */
    val SelectAll: ImageVector get() = Icons.Outlined.SelectAll

    /** 官方图标别名（KeyboardArrowUp）。 */
    val KeyboardArrowUp: ImageVector get() = Icons.Outlined.KeyboardArrowUp

    /** 官方图标别名（Campaign）。 */
    val Campaign: ImageVector get() = Icons.Outlined.Campaign

    /** 官方图标别名（Videocam）。 */
    val Videocam: ImageVector get() = Icons.Outlined.Videocam

    /** 官方图标别名（PersonRemove）。 */
    val PersonRemove: ImageVector get() = Icons.Outlined.PersonRemove

    /** 官方图标别名（Star）。 */
    val Star: ImageVector get() = Icons.Outlined.Star

    /** Simple Icons github（24 视框；CC0-1.0；GitHub 标志为 GitHub, Inc. 商标） */
    val GitHub: ImageVector by lazy {
        symbol24(
            "WqIcons.GitHub",
            "M12 .297c-6.63 0-12 5.373-12 12 0 5.303 3.438 9.8 8.205 11.385.6.113.82-.258.82-.577 0-.285-.01-1.04-.015-2.04-3.338.724-4.042-1.61-4.042-1.61C4.422 18.07 3.633 17.7 3.633 17.7c-1.087-.744.084-.729.084-.729 1.205.084 1.838 1.236 1.838 1.236 1.07 1.835 2.809 1.305 3.495.998.108-.776.417-1.305.76-1.605-2.665-.3-5.466-1.332-5.466-5.93 0-1.31.465-2.38 1.235-3.22-.135-.303-.54-1.523.105-3.176 0 0 1.005-.322 3.3 1.23.96-.267 1.98-.399 3-.405 1.02.006 2.04.138 3 .405 2.28-1.552 3.285-1.23 3.285-1.23.645 1.653.24 2.873.12 3.176.765.84 1.23 1.91 1.23 3.22 0 4.61-2.805 5.625-5.475 5.92.42.36.81 1.096.81 2.22 0 1.606-.015 2.896-.015 3.286 0 .315.21.69.825.57C20.565 22.092 24 17.592 24 12.297c0-6.627-5.373-12-12-12",
        )
    }
}
