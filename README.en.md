[简体中文](README.md) | **English**

# WearQQ Nova

> [!NOTE]
> **AI assistance**: AI was used in building this project (code, documentation and testing). If you prefer not to use AI-assisted projects, you are free not to use it.

> [!NOTE]
> **Maintenance schedule**: the author boards during the week and can only maintain this project on weekends, so Issue / PR replies and updates may be delayed until the weekend. Thanks for your understanding.

> A standalone Wear OS chat / social client UI kit built with Kotlin, Jetpack Compose for Wear OS and Wear Material 3 Expressive.

<p align="center">
  <img src="docs/screenshots/chats.png" width="150" alt="chats" />
  <img src="docs/screenshots/contacts.png" width="150" alt="contacts" />
  <img src="docs/screenshots/qzone.png" width="150" alt="qzone" />
  <img src="docs/screenshots/me.png" width="150" alt="me" />
  <br/>
  <img src="docs/screenshots/chat-detail.png" width="150" alt="chat detail" />
  <img src="docs/screenshots/chat-info.png" width="150" alt="chat info page (swipe left from chat)" />
  <img src="docs/screenshots/compose-message.png" width="150" alt="compose message" />
  <img src="docs/screenshots/compose-message-bottom.png" width="150" alt="compose message with the official EdgeButton" />
  <img src="docs/screenshots/compose-reply.png" width="150" alt="reply card in the compose page" />
  <img src="docs/screenshots/contacts-select.png" width="150" alt="multi-select on the contacts page" />
  <img src="docs/screenshots/about.png" width="150" alt="about page (WearQQ Nova)" />
  <img src="docs/screenshots/about-licenses.png" width="150" alt="open-source components and libraries" />
  <img src="docs/screenshots/accounts.png" width="150" alt="account management" />
  <img src="docs/screenshots/favorites.png" width="150" alt="my favorites" />
  <img src="docs/screenshots/voice-input.png" width="150" alt="voice input with the official EdgeButton" />
  <img src="docs/screenshots/voice-ready.png" width="150" alt="voice recording ready with the official EdgeButton" />
  <img src="docs/screenshots/voice-playing.png" width="150" alt="voice recording playing" />
  <img src="docs/screenshots/media-picker.png" width="150" alt="image picker with the official EdgeButton" />
  <img src="docs/screenshots/audio-picker.png" width="150" alt="audio picker" />
  <img src="docs/screenshots/chat-voice.png" width="150" alt="voice message in chat" />
  <img src="docs/screenshots/chat-reply.png" width="150" alt="reply message in chat" />
  <img src="docs/screenshots/chat-empty.png" width="150" alt="empty chat" />
  <img src="docs/screenshots/emoji.png" width="150" alt="emoji panel" />
  <img src="docs/screenshots/sticker-chat.png" width="150" alt="animated sticker in chat" />
  <img src="docs/screenshots/sticker-emoji.png" width="150" alt="animated sticker panel" />
  <img src="docs/screenshots/appearance.png" width="150" alt="appearance" />
  <img src="docs/screenshots/appearance-dark.png" width="150" alt="appearance dark" />
  <br/>
  <img src="docs/screenshots/login-welcome.png" width="150" alt="welcome (WearQQ Nova)" />
  <img src="docs/screenshots/login-statement.png" width="150" alt="statement page with the official EdgeButton" />
  <img src="docs/screenshots/login-privacy.png" width="150" alt="privacy statement with the official EdgeButton" />
  <img src="docs/screenshots/login-qr.png" width="150" alt="local demo QR code" />
</p>

## What is this

This is the **standalone UI part** rebuilt by re-creating WearQQ Next (a third-party QQ client for Wear OS), with some changes made while recreating the UI；a self-contained, reusable UI kit for circular smartwatches — chat & social screens built with Kotlin and Jetpack Compose for Wear OS. (The app is now called **WearQQ Nova**; the GitHub repository is still `wearqq-ui`.)

The demo package presents the interface as it appears in real use, including storage usage, feature support and interaction. It is a UI-only demo. Network features remain disabled and no network requests are made.

- **UI demo only**: no QQ engine, protocol or account capability; no original APK code/engine; the few original visual assets needed by the UI (the launcher icon matching the original, the About page's original-developer avatars, and upstream statement texts) are used with attribution. The About page's original-developer avatars (`avatars/original/moye.jpg` / `qinxian.webp`) now ship with the public demo and fall back to text avatars when a host omits them. Every screen is our own Compose code. Demo data is synthetic (`DemoBackend`). The interface follows real usage. Network features remain disabled.
- **One interface to the world**: the UI only talks to `WqBackend` (`StateFlow<WqMainData>` plus action methods). The bundled `demo` module runs offline with `DemoBackend`; implement your own backend to feed real data.
- **Made for small round screens**: 456×456, Wear Material You dynamic color, Wear M3 Expressive motion.
- **Differences & improvements vs. the original**: see [docs/vs-original.en.md](docs/vs-original.en.md) (Material You dynamic colour (including the pre-login welcome/onboarding flow), Roboto Flex, official Material Icons, the empty-state trophy, the **new dark-mode three-way choice**, the original launcher icon, official Wear M3 components, the scroll-to-top EdgeButton, Wear OS 7 one-handed gestures, and what is not yet implemented / demo boundaries).

## Download

The signed demo APK (package `rebuild.shell.demo`) is published on GitHub Releases: <https://github.com/Furry31415936/wearqq-ui/releases> (latest **v0.3.0**). Each release lists the package, version, ABIs, signing certificate and SHA-256.

## Features

- **Four main tabs**: Chats / Contacts & Groups / Qzone / Me — `HorizontalPager` with a header that scrolls & scales, pill buttons, unread badges, page dots. The page dots fade like the original: the official `AnimatedIndicator` fades them out after ~2 s of screen idleness and in again while paging (`pageIndicatorAnimationSpec = spring(1f, 400f)`).
- **Navigation**: system Back steps back one level at a time (settings page stack, detail routes with nested return chains, contact filter and drafts are all saved and survive UI recreation). No top-left Back button by default; a small 「返回」 escape chip appears only while the 「屏蔽返回键」 (block back button) setting is on.
- **List scroll indicator**: every list page uses the official Wear M3 `ScreenScaffold` default `ScrollIndicator` (a curved track + thumb at the centre-right edge; it shows the current list position and visible proportion while scrolling and fades out through the official `AnimatedIndicator` after scrolling stops; colours follow the light / dark / dynamic theme; not touchable). Covered: the 7 pre-login pages, the compose / voice input / image picker pages with the bottom `EdgeButton`, the audio picker page, the four main tabs, chat detail, the chat long-press action page, notifications, Qzone notices, user space, add-friend subpages, all settings pages + choice sheet and the emoji page; `verticalScroll` pages (Qzone post detail, publish, statement reader) use the official `ScrollIndicator(ScrollState)`. The custom `WqScrollThumb` was removed.
- **Edge buttons**: follow the original page policy — Chats and Contacts & Groups show the scroll-to-top `EdgeButton` (up arrow, `回到顶部`, `scrollToItem(0, 0)`) at the list end; Qzone and the chat info page show none (original `r7a.b`), while Me keeps the scroll-to-top EdgeButton; settings subpages use a 「返回」 EdgeButton as in the original `s5b.s`, Storage keeps scroll-to-top, and the settings choice sheet has none (original `tpa.a`); the 7 pre-login pages, account add, contacts multi-select and compose / voice / media-picker send keep their primary action. Every click-type EdgeButton registers the Wear OS 7 one-handed Primary click gesture and shows the official pinch hint by default (except `holdGesture` and disabled states). The main page dots follow the original `AnimatedIndicator` behaviour (~2 s idle fade-out, fade-in while paging); an unfolded EdgeButton may cover the bottom dots, as in the original, with no hiding.
- **Wear OS 7 one-handed gestures**: `ScalingLazyColumn` lists in both `WqEdgeScaffold` and `WqListScaffold` register the official `onehandedgesture` Primary + Scrollable (`OneHandedGestureDefaults.scrollDown`, 50% viewport, wrap-around; the chat page is included even though it has no EdgeButton), and their scroll indicator is the official `OneHandedGestureScrollIndicator`. Every click-type `EdgeButton` (welcome / long text / QR, chat and contacts scroll-to-top, settings back, account add, contacts multi-select, compose / voice / media-picker send, Storage scroll-to-top) registers Primary + Clickable with the official `OneHandedGestureClickIndicator` hint by default; the parent list Scrollable and the button Clickable combine per the official priority (scroll the button into view, then trigger it). Dismiss (WristTurn) is not subscribed — the system back / existing BackHandler handles it. The library no-ops on unsupported devices. Off-screen pager pages, outgoing AnimatedContent pages, lists under a full-screen overlay and chat recording are disabled via `LocalOneHandedGestureEnabled`.
- **Chat list**: pin, mute, mark-all-read, full-screen long-press action page (pin / mute / mark read / cancel), notification capsule, unread badges.
- **Chat screen**:
  - **Chat info page (swipe left)**: replicates the original `chat/{chatId}` two-page horizontal Pager — page 0 is the chat, swiping left opens the chat info page (page 1), swiping right returns to the chat; emoji / input / voice / media / audio / insert-emoji remain full-screen secondary panes. The chat page's top title bar is removed, with 5.2% of screen width left/right and the **round-safe top inset** computed from the arc and the message start x (about 56dp on a 228dp round screen; falls back to 10% of screen height on square screens) as the list's initial `contentPadding` top spacing, so older messages scroll up to the screen's top edge and fade out naturally like the original, keeping the fixed composer clearance at the bottom; it scrolls to the newest message on first entry only when that message is not already visible, so short chats stay complete from the top; the top 「返回」 escape chip remains only while the 「屏蔽返回键」 setting is on. The info page has no title bar and no bottom EdgeButton (original `r7a.b`): 60dp avatar + name (`TitleMedium`, centered, up to 2 lines) + number (`LabelSmall`, single line; 「暂未获取」 when blank), then rounded card rows (36dp circular icon container + 24dp icon + 16dp gap + `LabelSmall` title + `BodySmall` subtitle + chevron; 52dp minimum height when the subtitle scrolls on one line, 64dp when wrapping (up to 2 lines)); by default the subtitle scrolls horizontally on a single line; all row subtitles in the app share the global 「副标题滚动」 switch in Settings → Display & scale (on by default; the scrolling parameters match the original info-page subtitle: Compose `basicMarquee`, `iterations = 3`, `animationMode = Immediately`, initial/repeat delay 1200ms, spacing = 1/3 of the content width, velocity 30dp; the title does not scroll); friends have 8 rows — 查找聊天记录 / 总结历史 / 个人资料 / TA 的空间 / 语音通话 / 视频通话 / 删除好友 / 清空聊天记录; groups have 7 rows — 查找聊天记录 / AI总结 / 群成员列表 / 群公告 / 精华消息 / 群设置 / 清空聊天记录 (order, copy and icons match the original `us1.d`). The info page list carries no bottom scroll-to-top EdgeButton (original `r7a.b`), while keeping the Wear OS 7 one-handed scroll gesture (gated by the current pager page). 个人资料 opens contact detail and TA 的空间 opens the other user's Qzone; returning lands back on the info page; 语音通话/视频通话, 删除好友 and 清空聊天记录 show confirmation dialogs (original copy) and then toast / delete / clear (cleared chats show the empty state); 查找聊天记录, AI总结/总结历史, 群成员列表, 群公告, 精华消息 and 群设置 are toast-only demo placeholders.
  - Left/right message bubbles and long scrollable histories; a new message auto-scrolls to the bottom only when you sent it or are already at the newest message, so reading history is not interrupted.
  - Empty state: `暂无消息` / `发条消息，和大家打个招呼吧` + a little trophy (the Pixel Watch "You're all caught up!" trophy gag; official Material Icons `EmojiEvents`).
  - **Bottom bar**: three pills — emoji / hold-to-record / open-input (49.3×40dp, 24dp icons, 4dp gaps, 36dp horizontal padding, 16dp from the bottom). Colours follow the original `pf1.h`: emoji `secondaryContainer` / `onSecondaryContainer`, open-input `primaryContainer` / `onPrimaryContainer`, hold-to-record `primary` / `onPrimary` (turns `errorContainer` / `onErrorContainer` and expands into the full-width waveform capsule while recording).
  - **Hold to record**: the whole row expands into a capsule with a 26-bar live waveform (`spring(0.5, 400)`, side buttons fade out in 160ms; real amplitudes from `MediaRecorder`). Releasing before **800ms** shows the toast 「录音时间太短」 and sends nothing; releasing at **≥800ms** opens the 「语音输入」 page with this real recording; sliding the finger out of the button before releasing cancels (「已取消发送」, nothing sent); screen-reader users can toggle start/end via the semantic click action. The first recording asks for the `RECORD_AUDIO` runtime permission.
  - **Collapse on scroll**: dragging down into history by 16dp slides the bar down by its own height, scales it to 0.8 and fades it out; scrolling toward the newest (or reaching the latest message) brings it back; it stays visible while the newest message is visible.
  - Emoji panel (4×4, tap to send); the **compose page** (「发消息」, replicated from the original `chatActions` route): centered title 「发消息」, an input card (label 「消息」 + 「N 字」 counter + multiline field / placeholder 「输入消息」), a closable reply card (long-press a chat message → 「回复消息」 → 「回复 名字」 and the excerpt), three icon+label pills (表情 / 按住录音 / 图片), 「插入语音文件」, 「粘贴」 (reads the system clipboard; a toast 「剪贴板为空」 when empty), 「换行」 (inserts a newline at the cursor) and, in groups without an @all token yet, 「@全体成员」; the input is composed of text, image, sticker and @all tokens (shown as `[图片]` / `[动态表情]` / `@全体成员 `, excluded from the 「N 字」 count); the bottom send key is the **official Wear M3 `EdgeButton`** (disabled while blank, enabled otherwise) and unfolds along the curved bottom edge only when the list is scrolled to the end; with the 「快速发送按钮」 setting on, a small send key also appears at the card's bottom-right, and 「隐藏输入工具语音入口」 hides 按住录音. Holding 按住录音 for ≥800ms and releasing opens the voice input page; the compose page and Qzone composer keep drafts per chat / post (tokens and reply included) — they survive leaving and re-entering, and are cleared on send / publish. The compose page layout and colours follow the original `ky1`: primary title, 4dp list spacing, 20dp-rounded input card with the 28dp quick-send button (30dp trailing inset), icon-above-label keys (side keys `surfaceContainer`, record key `primaryContainer`; recording expands to 58↔84dp as a full-width `errorContainer` waveform capsule), 18dp-rounded `secondaryContainer` reply card, half-width paste / newline pills with a 6dp gap, disabled EdgeButton in `surfaceContainerHigh` + `onSurfaceVariant`.
  - **Voice input page** (「语音输入」, replicated from the original `voiceInput` route): seven states (Idle / Recording / Stopping / Ready / Transcribing / TranscriptReady / Error), all sharing the official `EdgeButton` at the bottom — Idle 「按住录音」, Recording (real capture, auto-stops at 2 minutes) with a live waveform and `m:ss` and 「松开完成」 in the error tone, Stopping 「处理中」 disabled, Ready 「发送语音」, Transcribing 「取消转换」, TranscriptReady 「发送文字」, Error 「按住重录」. The Ready card toggles real playback / pause (`MediaPlayer`) and shows the duration and waveform; below it the equal-width 「转文字 / 重录」 pills appear. 「转文字」 finishes after 1.6s with a sample transcript; on the chat route the original default `autoInsert=true` inserts it back into the input page and returns, while `autoInsert=false` shows an editable 「识别结果」. Sending a voice message returns to the chat and posts this real recording (duration + waveform) as a voice message; transcription is demo text (no network ASR); chat voice bubbles are not playable in place. The page's scroll indicator is the official `ScreenScaffold` default `ScrollIndicator` (shows the list position while scrolling, fades when idle).
  - **Animated stickers** (new): below the 4×4 emoji grid the emoji panel has an 「动态表情」 section with three original looping GIF stickers (heartbeat / bouncing ball / spinning star, under `assets/stickers/`). Tapping one sends it as a chat message (96dp, drawn directly on the chat page background with no bubble, so transparent areas show the page background); the sticker and the panel thumbnail (46dp) are rendered and looped by Coil 3 (`coil-compose` + `coil-gif` 3.7.0) `AsyncImage` / `AnimatedImageDecoder`. The chat-list preview shows 「[动态表情]」.
  - **Local images** (new): static image messages (the cover in the 陈屿 sample chat), Qzone post thumbnails and avatars are all loaded by Coil 3 `AsyncImage` from local original assets (`assets/avatars/`, `assets/photos/`); avatars without an image fall back to a text placeholder (first 2 characters as in the original, `Q` when blank).
- **Contact multi-select** (new; the original contacts page has none): the header pill 「多选」 enters selection mode (header shows 「全选 / 取消全选」 plus a round 「退出多选」 chip; rows show a 22dp selection circle and selected rows are highlighted in `primaryContainer`); the bottom `EdgeButton` 「操作 (N)」 opens a full-screen action sheet: mute / unmute (shown according to the selection), leave groups (N), delete friends (N); leaving groups / deleting friends asks for confirmation, shows a RoundToast and exits selection mode. Mute stays in sync with the linked chat DND; leaving / deleting also removes the linked chat and its local messages.
- **Me page bottom**: five icon-and-label capsule rows as in the original — My Favorites / Account Management / Settings / About / Log out (`errorContainer` red); the old 「WearQQ Next · UI 预览版」 footer was removed.
- **About** (upgraded from 「声明与许可」, original `j1` structure): About software (QQ icon, WearQQ Nova, versionName.versionCode, device model) → description → 「WearQQ Next 停更说明」 (keeps the original discontinuation notice, retitled / reworded, with a new closing line for WearQQ Nova) → repository row (GitHub icon, primary-coloured title + `Furry31415936/wearqq-ui`; tapping sends the link to the paired phone through the official `RemoteActivityHelper` and then shows the official Wear M3 full-screen `SuccessConfirmationDialog` 「已发送到手机」 / `FailureConfirmationDialog` 「发送失败」) → three statement rows (non-commercial / disclaimer / CN Wear Overlay 1.3.0 · Star_ZER0) opening reader pages (original `zu7` layout: title, one line per item, Chinese-numbered subheadings, `•` list bullets, no bottom button) → Developers (Furry31415936, text avatar) / original developers (爅峫, 琴弦上的小医生; original avatars `avatars/original/moye.jpg` / `qinxian.webp` by default, text fallback when missing) / special thanks (Ryokuryuneko, QQ 2411273874; per the original `jp0.a` a text avatar 「Ry」 on `primaryContainer`) → version history 「更新内容」 card with show/hide older versions → MIT license card + open-source components & libraries list (with version / license / note; a unit test checks all direct dependency coordinates of `:ui` and `:demo`).
- **Account management** (original `o6`): the current account row is highlighted (`primaryContainer`) and not clickable; other accounts (`surfaceContainer`) switch on tap (the Me page updates); swiping a row to the right reveals an `errorContainer` 「删除」 background → confirmation dialog (with a note when deleting the current account) → delete + toast; swiping is disabled when only one account remains; the 「添加账号」 EdgeButton toasts 「演示版本不支持添加账号」 in the demo.
- **My Favorites** (original `fm7`): five local sample items (text / link / image types); cards show type · starred / time / title / summary / cover image with a 「+N」 badge / source; tapping a card opens details (type label, title, summary, meta line, 1:1 image, original-link card); tapping the image opens a full-screen viewer (fit + title + i/N); empty list shows 「暂无收藏」.friend & group notices, mark read, accept/decline; bump demo, search-add, create-group demo (all UI-only; the search button's touch target is 44dp).
- **Contacts & groups**; **Qzone** with the three header options 「发布动态」/「我的动态」/「动态消息」, feed, text-only posting demo, likes, post detail, user space and Qzone notices (reply is a stub); **Me** profile / settings / statements & licenses / logout confirmation; and a **pre-login onboarding** flow (7 pages rebuilt as lists with the official `ScreenScaffold` / `EdgeButton`; the crown or mouse wheel scrolls the list): welcome → stutter notice (5s) → screen-fit (auto / round / square) → privacy statement → non-commercial statement → disclaimer (10s) → QR code. Welcome / screen-fit / QR use an icon-only `EdgeButton` (下一步 / 刷新二维码); the three long statements use a labelled `EdgeButton` (「下一步」/「已了解」; during the countdown it shows 「等待 N 秒」 with semantics 「请等待 N 秒」 and stays disabled); the QR page also has a compact 「进入主界面（演示）」 pill (offline demo entry). The QR code is generated locally by ZXing (payload `WearQQ-UI-DEMO-QR`, not usable for a real login); the privacy statement is adapted to this project: no ANDROID_ID read, no network requests. The login screen follows real usage. Network login remains disabled.
- **Settings**: 17 pages rebuilt from the original 1.8.7 settings sub-graph (home's 10 rows + General / Appearance / Keep-alive / Notifications / Chat / Display & scale / AI features / Groups / Storage / Developer / Miao assistant + scope); persisted in `wq_ui_settings` (disk writes throttled to 300ms). Really effective: haptic feedback, keep screen on, block back button (with confirmation), return to chats on back, custom accent color, swap input/voice buttons, hide chat voice button, hide input voice button, quick send button, UI scale, chat bottom-bar offset, chat text size, subtitle scrolling (global, on by default: row subtitles in `WqActionRow` (info page), `WqOptionRow` (settings/about/storage etc.) and `SettingSwitchRow` scroll on a single line with the original info-page marquee parameters; off wraps them all: up to 3 lines on settings/switch rows and 2 lines on the info page, with ellipsis; persisted as `wq_subtitle_scroll`, migrating the old `wq_info_subtitle_wrap`), group avatars, merge consecutive message headers, etc.; the rest are operable and persisted. Each settings page is topped with a note saying which rows really take effect and which are demo-only (value saved); **Storage reports real usage of the app's cacheDir / filesDir** (top 「WearQQ Nova 当前占用」 card + cache/local-files split); the four category rows (image / video / voice / other, each with a trailing standard Material 3 system Checkbox) are all selected by default; the two action rows below follow the original 1.8.7 `enb.c`: with all four types selected, the 「清理所选内容」 row shows the subtitle 「全部清除，包含聊天文字」 and, once at least one chat is selected, clears those chats' messages via `WqBackend.clearChatLocalData` and removes their `cacheDir/chat_media/<chatId>/` media cache (other chats untouched); when not all types are selected, the same row shows 「仅清理全部会话中所选类型的缓存，保留聊天文字」 and only deletes cache files of the selected types, while the chat rows and the 「选择全部会话 / N/M 个会话」 row are disabled; settings subpages follow the original `s5b.s` with a bottom 「返回」 EdgeButton (Storage keeps scroll-to-top), and the settings choice sheet follows the original `tpa.a` with no EdgeButton. Per-category sizes are no longer shown. In the AI service editor the API key is masked with 「•」 and clearing the field does not overwrite a saved key; a saved custom service can be set as the current service in 「服务商与模型」. Network features remain disabled.
- **Appearance**: reproduces the original `o50.a` accent section (「跟随系统强调色」 radio row, 12-color 3-column pill swatches with an 18dp rounded + 2dp outline + check selected state, always-visible custom color input and 「应用自定义颜色」 row) and chat background section (pick/clear background, darken slider); adds a **dark-mode three-row choice** not present in the original (a follow-system M3 switch plus dark-mode / light-mode radio circles; while follow-system is on both rows are greyed out and disabled, and become clickable again when turned off; persisted). In chat, when 「合并连续消息头」 is on, consecutive messages use the original 18/6dp bubble corners (isolated messages keep the previous style); entering/leaving detail pages uses the Wear OS navigation slide + scale + fade transition.
- **Theme**: single `Wear MaterialTheme`; Wear `dynamicColorScheme()` when available (API 35+ with watch dynamic color enabled; the pre-login welcome/onboarding flow follows it as well and also applies the custom accent), otherwise built-in light/dark schemes (MCU seed `#4285F4`; the pre-login theme falls back to the original dark palette); the Appearance dark-mode choice can force dark/light explicitly (falling back to the built-in palette when the dynamic scheme's light/dark differs; a custom accent still applies); **in light mode custom/preset accents are darkened automatically to ≥4.5:1 against light surfaces (WCAG AA contrast)**; Roboto Flex (`assets/fonts`); `MotionScheme.expressive()`.
- **Icons & launcher icon**: all icons now use official Compose Material Icons (`androidx.compose.material:material-icons-core` + `material-icons-extended` 1.7.8, Apache-2.0): `WqIcons.X` keeps its name and maps to `Icons.Outlined` / `Icons.AutoMirrored.Outlined`; the Appearance page uses `Icons.Filled` (Palette / Image / Delete) like the original; the trophy is `Icons.Outlined.EmojiEvents`. Only brand icons remain custom: the QQ logo is a hand-drawn approximation (`WqIcons.QqLogo`) and GitHub comes from Simple Icons (CC0). The **app launcher icon uses the original QQ penguin adaptive icon** (`ui/src/main/res/mipmap-*`, taken from the original APK — see [THIRD_PARTY_NOTICES.en.md](THIRD_PARTY_NOTICES.en.md)).

### Wear OS 7 one-handed gestures (emulator / ADB testing)

Requires Wear OS 7 (API 37) and hardware/emulator support for the framework (emulators typically map `PrimaryAction=DoublePinch`, `DismissAction=WristTurn`; the library no-ops on unsupported devices). Simulate gestures through the `IWearGestureService` system service over `adb`:

```bash
adb shell getprop ro.build.version.sdk           # should be 37+
adb shell cmd IWearGestureService get-supported-actions -readable
adb shell cmd IWearGestureService override-constraints offbody-state  # off-body / charging override
adb shell input keyevent KEYCODE_WAKEUP          # screen must be awake, app foregrounded; ambient doesn't dispatch
adb shell cmd IWearGestureService get-active-gestures -readable       # should include DoublePinch
adb shell cmd IWearGestureService gesture DoublePinch                 # scroll the list / click the primary button
adb shell cmd IWearGestureService gesture WristTurn                   # system back
adb shell cmd IWearGestureService hint clear <applicationId>          # userdebug/emulator hint-history reset
adb shell cmd IWearGestureService override-constraints reset          # restore overrides
```

On retail builds `hint clear` is blocked; clear the app's local data (`adb shell pm clear <applicationId>`) instead. In the app, lists register `Primary+Scrollable`, primary action buttons register `Primary+Clickable`, and `Dismiss` is not registered (system back / existing `BackHandler`). Only one `Primary` registration is active per screen: off-screen pager pages, outgoing AnimatedContent pages and lists under a full-screen overlay disable it via `LocalOneHandedGestureEnabled`.

## Repository layout

```
.
├─ ui/      :ui   Android library — all UI sources (rebuild.shell.ui.*) + launcher icon resources (src/main/res/mipmap-*)
├─ demo/    :demo Demo app (applicationId rebuild.shell.demo, assets: Roboto Flex, statement texts, stickers, avatars, photos, audio samples)
├─ docs/screenshots/
└─ gradlew, settings.gradle.kts, build.gradle.kts
```

## Build & run

**Requirements**

- JDK 17+ (verified on JDK 27);
- Gradle 9.9.4 (the `./gradlew` wrapper downloads it);
- Android SDK Platform **API 37.2** (`compileSdk = 37.2`, AGP 9.5.3);
- Device/emulator: Wear OS (minSdk 26 / targetSdk 37)
  - Minimum Android 8.0 (API 26): installable on Wear OS 2.x (based on Android 8.1 / API 27) and later; Wear OS 1.x (Android 7.1 / API 25) is not supported. Material You dynamic colour requires Android 15+ (API 35+) with dynamic colour enabled on the watch face; older versions fall back to the built-in light/dark palettes.
  - Ships both 32-bit and 64-bit ABIs: `arm64-v8a`, `armeabi-v7a`, `x86_64`, `x86`. Verified on a Wear OS 7.1 AVD (API 37.2, x86_64); not yet tested on a Wear OS 2.x (around API 27) device/emulator.

**Setting up from scratch (no existing Android environment)**

1. **JDK**: install JDK 17 or newer (verified on JDK 27) and set `JAVA_HOME` (or make sure `java` is on PATH).
2. **Android SDK**: install Android Studio (its first-run wizard installs the SDK), or just the Android SDK Command-line Tools (unzip to `<sdk>/cmdline-tools/latest`; `sdkmanager` lives in `bin/`).
3. **SDK packages** (Android Studio: Settings → Languages & Frameworks → Android SDK; command line: `sdkmanager`):
   - SDK Platform: **Android API 37.2** (`platforms;android-37.2`, required by `compileSdk = 37.2`);
   - Android SDK Platform-Tools (`platform-tools`, provides `adb`);
   - Android SDK Build-Tools **36.0.0** (`build-tools;36.0.0`; AGP also downloads it automatically on the first build);
   - Accept the licences: `sdkmanager --licenses`.
4. **Point Gradle at the SDK** (either one):
   - set the `ANDROID_HOME` environment variable (e.g. `C:\Users\<you>\AppData\Local\Android\Sdk` on Windows, `$HOME/Android/Sdk` on macOS/Linux);
   - or create `local.properties` in the repository root (already ignored by `.gitignore`) containing `sdk.dir=<SDK path>` (on Windows escape `C:\...` as `C\:\\...` or use forward slashes `C:/...`).
5. **Gradle**: no separate install needed; the repository ships Gradle Wrapper 9.9.4 and `./gradlew` downloads it on first use (network required). The first build also downloads dependencies from Google Maven / Maven Central (including Coil 3 and JUnit 4).
6. **Emulator (optional)**: create a Wear OS virtual device with Android Studio's Device Manager (or `avdmanager`). The verified environment is **Wear OS 7.1, API 37.2, x86_64, round 454×454** (e.g. Pixel Watch 3 45mm); a real Wear OS device on API 26+ also works. The first emulator start downloads the system image.

```bash
./gradlew :demo:assembleDebug
# -> demo/build/outputs/apk/debug/demo-debug.apk
adb install -r demo/build/outputs/apk/debug/demo-debug.apk

./gradlew :demo:assembleRelease
# -> demo/build/outputs/apk/release/demo-release-unsigned.apk (zipalign + apksigner before distribution)
```

Or open the repository root in Android Studio and run the `demo` configuration.

> Note: the Compose dependencies are recent alpha/beta versions (`compose 1.14.0-alpha03`, `wear-compose 1.8.0-beta01`, `material3 1.6.0-alpha03`) and require the matching compileSdk — see `ui/build.gradle.kts`. Animated stickers use Coil 3 (`io.coil-kt.coil3:coil-compose` + `coil-gif` 3.7.0, Apache-2.0): only GIF decoding and Compose rendering are pulled in, no Coil network components, and the demo does not request the `INTERNET` permission. The pre-login QR page generates its demo code locally with ZXing core (`com.google.zxing:core` 3.6.0, Apache-2.0); `androidx.wear.compose:compose-navigation` 1.8.0-beta01, `com.google.android.horologist:horologist-compose-layout` 0.7.15 and `androidx.media3:media3-exoplayer` 1.11.2 are also pre-fetched for later features (not referenced by the current code).

> On Windows, replace `./gradlew` with `.\gradlew.bat`.

**Build check (local)**

```bash
./scripts/build-check.sh          # macOS / Linux
```

```powershell
pwsh -File scripts/build-check.ps1   # Windows PowerShell
```

The script runs `:ui:testDebugUnitTest` (`:ui` unit tests, 71 currently) → `:demo:assembleDebug` → `:demo:assembleRelease`. CI is configured in `.github/workflows/build.yml` (same Gradle tasks on GitHub-hosted runners; if the runner's SDK repository does not carry API 37.2 yet, treat the local script as the acceptance check).

## Plug in your own backend

1. Implement `rebuild.shell.ui.backend.WqBackend`:
   - `val main: StateFlow<WqMainData>` — chats, messages, contacts, qzone posts, notifications, profile, stickers;
   - actions (no-op defaults): `refreshMain`, `toggleChatPinned`, `toggleChatMuted`, `markChatRead`, `markAllChatsRead`, `setContactsMuted`, `removeContacts`, `switchAccount`, `deleteAccount`, `sendChatMessage`, `sendChatSticker`, `sendChatContent`, `sendChatVoice`, `toggleQzoneLike`, `publishQzonePost`, `markQzoneNoticesRead`, `markNoticeRead`, `markAllNoticesRead`, `handleNotice`, `sendFriendRequest`, `clearChatLocalData`, `classExists`.
2. See `ui/.../main/demo/DemoBackend.kt` for a local `MutableStateFlow` reference implementation and `ui/.../main/model/MainModels.kt` for the models.
3. Call `WearQQApp(backend = YourBackend, startInMain = true)` (or `startInMain = false` to begin with onboarding).

Recording uses `MediaRecorder` (`RECORD_AUDIO`); a host app must declare that permission in its own `AndroidManifest.xml` (the `demo` module does), and the UI requests it at runtime. Transcription is demo text and does not connect to a real ASR; networking, accounts and Bluetooth are out of scope for this repository.

> Assets are supplied by the host app: the font `assets/fonts/RobotoFlex.ttf` (Google Fonts, OFL-1.1, `OFL.txt` included), statement/licence texts `assets/wq/*.txt` (upstream UI copy), self-drawn assets `assets/{stickers,avatars,photos}/` and demo voice clips `assets/audio/*.wav` (original, `scripts/gen-demo-assets.py` / `scripts/gen-voice-assets.py` regenerate them). The `:ui` library does not bundle them; the host app must package them in its own assets (see `demo/src/main/assets/` for an example). The About page's original-developer avatars come from upstream 1.8.7 `moye.jpg` / `qinxian.webp` and are shipped in the public demo's `assets/avatars/original/`; when a host omits them the page falls back to text avatars.

## Scope & notes

- The demo package presents the interface as it appears in real use, including storage usage, feature support and interaction. It is a UI-only demo. Network features remain disabled and no network requests are made.
- Demo data is synthetic and does not represent a real account. Login, emoji, bump and create-group follow the interface and interaction of real use. Features that depend on the network remain disabled.
- **Multi-select / accounts / favorites** (new): multi-select and its batch actions only touch demo data; account management has 3 sample accounts, switching / deleting only updates `me` (all share the same sample chats), and adding an account only shows a toast; favorites are local sample data (images from `assets/photos/`) with no network loading / paging / retry.
- **Voice / compose**: recording and playback are real (`MediaRecorder` / `MediaPlayer`, AAC 16 kHz mono), while **transcription is demo text** (after 1.6s it returns the fixed sample 「明天上午十点开会，记得带上项目资料。」, offline, no ASR); chat voice bubbles only show the waveform and duration and do not play when tapped; 「插入语音文件」 and 「图片」 pick from 3 built-in demo audio clips (`assets/audio/`) and 4 sample images (`assets/photos/`) without reading the system gallery / audio library or requesting storage permission (the original has a gallery permission flow); 「@全体成员」 is available in any group without an @all token yet (the original restricts it to the owner / admins).
- **Compose / voice page simplifications**: the original `useSingleSendButton` (single-send-key chat bar variant) is not wired; reply quotes are not carried with voice or text sent from the voice page (the original's page callbacks do not carry reply either); the backend's `sendChatContent` / `sendChatVoice` default to no-op and must be implemented for a real data source.
- **Pre-login flow**: the QR code is a locally generated demo code (ZXing, fixed payload `WearQQ-UI-DEMO-QR`) and cannot be used to log in; login remains disabled. The 7 pre-login pages and the compose / voice pages use the official `EdgeButton` as the bottom main button, with the official `ScreenScaffold` as the list scaffold (matching the original `mm3` / `r7a`); on long-text pages the confirm button sits in the `ScreenScaffold.edgeButton` slot (original `zu7`/`r7a.c`), revealed by the official component at the list end along the round bottom edge. `compose-navigation`, `horologist-compose-layout` and `media3-exoplayer` are pre-fetched for later features (not referenced by the current code); `media3-exoplayer`'s manifest merges `ACCESS_NETWORK_STATE` and `WAKE_LOCK` into the APK — there is no `INTERNET` permission. `:demo` uses `wear-remote-interactions` for the About page's remote link handoff.
- `demo/src/main/assets/wq/*.txt` are the on-screen texts for the non-commercial statement / disclaimer / CN Wear Overlay license (kept from the upstream app; rights belong to their author); `RobotoFlex.ttf` is from Google Fonts (OFL-1.1, `OFL.txt` included); `demo/src/main/assets/stickers/*.gif` are original stickers drawn by this project; `demo/src/main/assets/avatars/*.png` and `photos/*.jpg` are original demo avatars / sample images drawn by this project (`scripts/gen-demo-assets.py`); `demo/src/main/assets/audio/*.wav` are original demo voice clips generated by a pure-tone synthesis script (`scripts/gen-voice-assets.py`). `avatars/original/` holds the original 1.8.7 developer avatars (rights belong to their authors; used only for attribution on the About page and not covered by this project's MIT licence). See [THIRD_PARTY_NOTICES.en.md](THIRD_PARTY_NOTICES.en.md).
- A personal, non-commercial UI recreation. Not affiliated with Tencent QQ or the original WearQQ author; no QQ protocol/account capability is provided.
- **Not included**: QQ engine/protocol, original APK code, real user data. A few original visual assets are included: the original app launcher icon (`ui/src/main/res/mipmap-*`), the About page's original-developer avatars (`demo/src/main/assets/avatars/original/`) and upstream UI/statement texts; see [THIRD_PARTY_NOTICES.en.md](THIRD_PARTY_NOTICES.en.md) for rights.

## License

[MIT](LICENSE). Third-party components/assets: see [THIRD_PARTY_NOTICES.en.md](THIRD_PARTY_NOTICES.en.md).
