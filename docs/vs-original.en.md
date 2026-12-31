[简体中文](vs-original.md) | **English**

# Differences & Improvements vs. the Original App

> Compared with: the UI of WearQQ Next 1.8.7 (a third-party QQ client for Wear OS). This repository is a reimplementation of its **standalone UI part** (no engine, protocol or account logic).  
> Principle: we reference the original's capability surface, dimensions and motion parameters, while all layout, components, visuals and demo data are our own original work — no original code or assets are copied.

## 1. Scope

| | Original WearQQ Next | This project (WearQQ UI) |
|---|---|---|
| Form | Full client: 72 routes + QQ engine / login / messaging / keep-alive / notifications | Pure UI library (`:ui`) + offline demo app (`:demo`) |
| Data | Real QQ account & service data | Single `WqBackend` interface; `DemoBackend` synthetic data for the demo |
| Code | Compose UI coupled with business logic, shipped inside the APK, obfuscated | Standalone, unobfuscated Kotlin/Compose sources; MIT-licensed |

## 2. Improvements & new design (differences from the original)

1. **Design system migrated to Wear Material 3 / Material You (Expressive)**
   - Original: own colour constants, typography and corner radii (`li8/j12`, `ntc/ltc/mtc`, `v9b`), many hand-written sizes and colours.
   - Now: a single Wear `MaterialTheme` with the official ColorScheme tokens; **dynamic colour** (`dynamicColorScheme()` on API 35+ with watch dynamic colour enabled, otherwise the light/dark static palette seeded from `#4285F4`); `MotionScheme.expressive()` spring motion; no hard-coded colours/font sizes inside components (everything via `MaterialTheme.colorScheme.*` / typography slots).
   - Result: light / dark / watch-dynamic colours unified — a modern Wear OS + Material You look (the original uses a fixed palette).

2. **Icons and font switched to Google's public resources**
   - Icons: original uses Material Icons (Filled style, e.g. `EmojiEmotions`, `Mic`, `KeyboardTab`); this app uses **Material Symbols Outlined** (24px paths inlined as `ImageVector`s — no material-icons library or resource IDs; the Appearance page uses Filled variants like the original); the QQ logo is a hand-drawn approximation; the **app launcher icon now matches the original** (QQ penguin adaptive icon copied from the original APK, see section 3).
   - Font: original brings its own type scale; this app uses **Roboto Flex** (OFL-1.1) + Wear typography slots; Chinese falls back to system Noto.

3. **A 「深色模式」 (dark mode) three-way choice in Appearance** (new; not in the original)
   - First row of 「设置 → 外观主题」 (`SettingActionRow` + option sheet: follow system / always dark / always light); defaults to `null` (follow the system light/dark mode — no change for fresh installs or upgrades); the subtitle shows the effective mode and a choice persists an explicit override in `wq_dark_mode_override`.
   - Theme: `WearQQTheme` supports the explicit light/dark override; the dynamic colour scheme (`dynamicColorScheme()`) is used only when its own light/dark matches the requested mode, otherwise the app's static light/dark palette is used (a custom accent still applies), so forced modes are reliable; the pre-login `WearQQLoginTheme` stays dark as in the original.

4. **A little trophy in the empty chat state** (new; not in the original)
   - The original empty state has only 「暂无消息」 + 「发条消息，和大家打个招呼吧」.
   - This app adds Material Symbols `trophy` (28dp, primary) below the subtitle — a nod to Pixel Watch's *You're all caught up!* trophy.

5. **Our own Material 3 components and interactions**
   - All shared components are self-written and token-based: `WqPillButton`, `WqPillTabs`, `WqTopCapsule`, `WqAvatar`, `WqPageHeader`, `WqUnreadBadge`, `WqActionRow`, `WqOptionRow`, `WqEmptyState`, …
   - Four main tabs: Wear `HorizontalPager` + `HorizontalPagerScaffold` (page dots); header and top capsule are the first list items and scale as you scroll; `autoCentering = null` top anchor + round-screen safe-area padding; switching tabs / returning from details preserves the current page and filter.
   - Chat list: long-press action page (full-screen list: pin / mute / mark read / cancel; follows the original `jn6.a`), mark-all-read, auto-read on entering a chat, unread badges, pin/mute marks.
   - Other screens: notification centre (friend/group notices, mark read, mark all read, accept/decline), add friend (bump demo / search add / create group demo), contacts & groups (list + detail), Qzone (a 「空间动态」 header with three options — Publish / My Posts / Qzone Notices — plus feed, like, detail, user space and Qzone notices), Me (profile, settings, statements & licences, logout), and the pre-login onboarding flow. All of these are local-state demos.

6. **Chat details: matched to original parameters, plus a few extras**
   - Three-pill bottom bar follows the original `pf1.f` dimensions: pill width `(W−8)/3`, 4dp gaps, 36dp horizontal padding, 16dp from the bottom, 24dp icons (measured 456px screen: pill bottom 416px ≈ original 415px).
   - Hold-to-record follows the original `pf1.h / pf1.i / pf1.j` motion: row height 48↔72dp, button height 40↔64dp, mic expands to the whole row, side buttons fade in 160ms and are disabled, `spring(0.5, 400)`, 26 waveform bars 3dp wide (height `6 + level×26`dp, zero-padded with 0.08f).
   - Collapse-on-scroll follows the original `ka1 / ia1`: dragging down into history (≥16dp) collapses the bar — slide down by its own height, scale to 0.8, fade to 0; scrolling toward the newest (≥16dp) or reaching the newest message brings it back; short chats stay expanded.
   - Extras: holding for less than **800ms** shows the Toast 「录音时间太短」 and sends nothing (matching the original `o8d / c8d` duration rule); a 4×4 emoji panel (tap to send); an input page (auto-focus, `ImeAction.Send` + send button, `doSend` reads the latest text so IME composing state cannot send stale text); a new message auto-scrolls to the bottom only when you sent it or are already at the newest message (reading history is not interrupted).

7. **Engineering & open-source improvements**
   - `:ui` pure UI library + a single `WqBackend` seam (`StateFlow<WqMainData>` + action methods): zero engine dependency, pluggable into any backend; `NoopBackend` / `DemoBackend` interchangeable.
   - `:demo` standalone demo app (`rebuild.shell.demo`) carrying fonts, statement texts and the app launcher icon (matching the original); the repository contains **no original APK or other original images / proprietary resources**.
   - Clean, readable Kotlin/Compose sources (unobfuscated); MIT licence; bilingual README, screenshots and third-party notices.
   - Small UI-only footprint: dev build process PSS ≈ 34MB (the engine-integrated build ≈ 483MB, for reference only).
   - Round-screen regression tooling: `round_audit.py` (text-node corners from a uiautomator dump vs R=228) + real-gesture walkthroughs (Pixel Watch 3 45mm / Wear OS 7.1 / 456×456).

8. **New animated stickers (GIF, original artwork)**
   - Below the 4×4 emoji grid the emoji panel now has an 「动态表情」 section with three original looping GIFs (heartbeat / bouncing ball / spinning star; 96×96 transparent, 90ms per frame; `demo/src/main/assets/stickers/`).
   - Tap to send as a chat message (`WqChatMessage.sticker`, rendered centred at 96dp in the bubble); the `WearQQ 开发者群` demo chat is seeded with one received sticker message; the chat-list preview shows 「[动态表情]」.
   - Rendered with **Coil 3** (`coil-compose` + `coil-gif` 3.7.0): `AsyncImage` / `AsyncImagePainter` + `AnimatedImageDecoder` (API 28+ → `ImageDecoder` / `AnimatedImageDrawable`; API 26–27 falls back to `GifDecoder`). This matches the `AsyncImage` lifecycle wiring that made animated images play in 1.8.2 (`onRemembered` → `DrawablePainter` sets callback / visible / start); from 1.8.5 the chat image path was rewritten to a hand-built painter + `Modifier.painter` that skips that wiring (see upstream `unpack/report/anim-182-vs-185.md`).

9. **Interaction, readability and state-retention fixes (improvement stages 2–4)**
   - **Navigation**: system Back steps back one level at a time (detail routes are saveable tokens that carry nested return chains; the settings page stack, contact filter and chat drafts are saved and survive UI recreation); all always-visible Back buttons were removed — a small 「返回」 escape chip appears only while 「屏蔽返回键」 (block back) is on.
   - **Content consistency**: single chats no longer show the other side's name or avatar (group avatar / merge-repeated-headers settings apply to groups only); 「我的」's post count counts only your own posts; the Astra entry is hidden while the AI service is off; storage confirm dialogs now match their actions; the 「左滑回复」 subtitle is completed.
   - **Drafts**: input-page drafts are kept per chat (`chatDrafts`, `rememberSaveable`) and the Qzone composer has its own draft; they survive leaving/re-entering and are cleared on send/publish.
   - **Contrast**: in light mode custom/preset accents are darkened until primary reaches ≥4.5:1 against all light surfaces (background + the three surfaceContainer levels, WCAG AA), and `onPrimary` picks black or white automatically; dark mode keeps the seed colour. New `ThemeContrastTest` (12 presets + a very light custom colour + dark unchanged).
   - **Round screen & input**: chat-list horizontal padding 10 → 16dp (bottom-edge times/avatars are no longer clipped); `imePadding()` added to the input page, Qzone composer and add-friend search (Gboard on Wear OS 7.1 is a full-screen composing UI — a platform limitation); the chat bottom-bar lift is also added to the list's bottom padding.
   - **IME compatibility**: fixed a TextFieldState two-way-sync echo race (a stale echo wrote back and dropped the last typed character); `WqControlledTextField` now keeps a ring buffer of recent echoed values to tell echoes from external writes.

10. **Real storage / settings-effect notes / local image assets (improvement stage 5)**
    - **Storage is no longer a shell**: the 「WearQQ 当前占用」 card shows the real bytes of the app's `cacheDir` + `filesDir` (with a cache / local-files split); the category rows (image / video / voice / other) are multi-selectable and show the real size of that type inside `cacheDir` (extension first; undecorated cache files such as Coil's disk cache are classified by sniffing file headers); 「清理所选内容」 really deletes cache files of the selected types (chat text kept) and reports the freed bytes via the global RoundToast; each chat row shows the approximate local size of that chat's sample data (UTF-8 text bytes + sticker/image references + fixed overhead), and 「全部清除，包含聊天文字」 calls `WqBackend.clearChatMessages(ids)` to really clear the selected chats' sample history and blank their previews.
    - **Settings effect notes**: every settings page now starts with a note saying which rows really take effect and which are demo-only (value saved). Really effective: haptic feedback, keep screen on, block back, return to chats on back, dark-mode three-way choice, accent (preset/custom), swap input/voice buttons, hide chat voice button, UI scale, chat bottom-bar lift, chat text size, group avatars, merge repeated headers; the rest (all AI pages, Miao assistant, keep-alive, notifications, group two-line title, remaining chat/display rows, developer) are explicitly marked as demo.
    - **Local image assets**: new original artwork drawn by this project (`scripts/gen-demo-assets.py`): 10 geometric abstract avatars (128×128, `assets/avatars/*.png`) and 4 sample images (480×360, `assets/photos/*.jpg`). `WqAvatar` gains an optional `image` field (Coil 3 `AsyncImage` from assets when present, initial-letter fallback otherwise); `WqChatMessage.image` renders a static image message bubble (the cover in the 陈屿 sample chat); `WqQzonePost.images` makes Qzone posts show real thumbnails instead of colour blocks; some contacts/notices keep initial avatars to show the fallback.

## 3. Kept faithful to the original (intentional fidelity)

- Onboarding flow structure and wording: welcome → signal (screen-fit / refresh rate) → privacy / non-commercial statement / disclaimer → QR (UI demo).
- Empty-chat copy 「暂无消息」 and 「发条消息，和大家打个招呼吧」.
- Chat bottom bar key meanings and layout (emoji / hold-to-record / open input), recording expansion and scroll-collapse motion parameters, waveform parameters.
- Four-tab information architecture: Chats / Contacts & Groups / Qzone / Me, plus notifications, contacts, Qzone, settings, statements & licences.
- Qzone header options (original 1.8.7 `zb5.r` / `ue2` / `fa9` / `h49` / `ag9`): centred primary 「空间动态」 + full-width pill rows — 「发布动态」 (`primary`/`onPrimary` highlight, pencil icon), 「我的动态」 (`surfaceContainer`/`onSurface`, person), 「动态消息」 (same container, bell; trailing `error`/`onError` pill badge when unread > 0, capped at 99+). The publish page copy 「发动态」「说点什么」「发表动态」, counter 「N 字」, success toast 「发表成功」, user-space title = nickname (fallback 「QQ空间」) and empty copy 「该用户还没有发布动态」, Qzone-notice empty copy 「暂无动态消息 / 空间互动会显示在这里」 and the 「该消息暂不支持回复」 toast all come from the original strings.
- 456px round-screen dimension and safe-area conventions: 16dp bottom margin, 24dp icons, etc.
- The **app launcher icon** matches the original: the QQ penguin adaptive icon copied byte-for-byte from the original APK (`mipmap-anydpi/ic_launcher.xml` + `mipmap-{xhdpi,xxhdpi,xxxhdpi}` `ic_launcher` / background / foreground / monochrome PNGs), active in both the dev build `rebuild.shell` and the open-source demo `rebuild.shell.demo` (`:shell` stable-ids map `mipmap/ic_launcher*` to the original 0x7f0e0000–0003).

- Option-row metrics follow the original 1.8.7 `p11.b`: settings option rows, the three Qzone options, storage category/session rows and AI scope rows all use a 52dp minimum height, 26dp full pill, 14dp horizontal / 6dp vertical padding, a 24dp icon with 6dp gap and a 16sp title (`titleMedium`); the chat long-press action page follows the original `jn6.a` as a full-screen list.
- The Appearance page replicates the original 1.8.7 `o50.a`: section headers 「强调色」/「聊天背景」 (`j66.b`: TitleSmall, OnSurface, 48dp minimum height, 14/16/14/8 padding); the 「跟随系统强调色」 radio row (26dp pill, 52dp minimum height, 14/8dp padding, 24dp Filled Palette icon, 15sp/500 title + 12sp/500 subtitle, 20dp radio at the end (2dp ring + 10dp dot); checked `primaryContainer/onPrimaryContainer`, unchecked `surfaceContainer/onSurface`; tapping clears the custom accent); 12 preset accent swatches (`qbc.f8237a`: 3 columns × 4 rows, 52dp high, 4dp gaps; 50% pill when unselected; 18dp corner + 2dp OnSurface border + 24dp black/white contrast check when selected; semantics `contentDescription = "主题色 #RRGGBB"`); the always-visible 「输入自定义颜色」 field (no icon/placeholder, max 7 characters, no live apply); the 「应用自定义颜色」 row (Filled Palette icon, highlighted while the input is valid, subtitle switching between 「例如 #4FC3F7」 and 「请输入 6 位十六进制颜色」, applies only on tap and normalises to `#RRGGBB`); the chat background section (pick background Filled Image, clear background Filled Delete shown **only when a background is set**, background darken slider with 22dp Filled Image / 18dp rounded card / 12dp padding / TitleSmall title / LabelSmall primary value); a 20dp spacer at the end; the shared `SettingsSectionHeader` and `SettingSliderRow` were aligned to the original as well. The Appearance page uses Material Symbols Filled icons to match the original Filled Palette/Image/Delete.

## 4. Not yet implemented / demo boundaries (gaps vs. the original)

The demo package presents the interface as it appears in real use, including storage usage, feature support and interaction. It is a UI-only demo. Network features remain disabled and no network requests are made. The items below record the current gaps versus the original.

- **No engine**: no login, no real messaging, no QQ protocol; all data comes from synthetic `DemoBackend` samples (青柠, 林可, 陈屿, 周小满, 苏木, …).
- **Voice is a demo**: no microphone permission and no real recording; synthetic volume drives the waveform, and releasing sends the text message 「[语音消息]（演示）」.
- **Login is a demo**: the QR code is currently a placeholder and cannot be scanned; there is no wlogin / multi-mode login. The login screen follows real usage. Network login remains disabled.
- **Screen coverage**: most of the original's 72 routes are not implemented yet — favourite-emoji management, group management, image/video messages and player, file/voice favourites, red packets, comment editing, etc. Qzone **post publishing is a text-only simplification** (the original's image/video/emoji/@/location/camera/voice inputs are not implemented), **replying to Qzone notices is a shell** (only the 「该消息暂不支持回复」 toast), and **My Posts / other users' spaces** are simplified user-space pages (title = nickname; profile card with avatar, nickname, QQ and signature only).
- **Settings**: rebuilt 17 pages following the original 1.8.7's 18 settings routes (home's 10 rows in the original order/copy; General, Appearance, Keep-alive, Notifications, Chat, Display & scale, AI features (menu + Astra / AI services / service editor / AI summary / AI reply), Group chat, Storage, Developer, Miao assistant and its scope). Settings the current UI can carry are wired for real: long-press haptics, keep screen on, block back (with confirm dialog), return to Chats first, custom theme colour, swap input/voice buttons, hide chat-page voice button, UI scale, chat bar lift, chat text size, group avatar and merge repeated sender headers. The rest are operable, persisted shells (`wq_ui_settings`); AI features are framework-only with no network; each settings page is topped with a note marking which rows really take effect and which are demo-only. Storage now scans the app's cacheDir / filesDir and shows real usage and categories, with real clearing of selected cache types and selected chats' sample history. The chat-background items only store selections.
- **Real-world experience**: avatars, chat image messages and Qzone images are now original local sample artwork drawn by this project (loaded from assets by Coil), not original / real QQ images; a few avatars still use the initial-letter fallback to show it. **Animated stickers (GIF) are now demonstrated as a new feature** (see above); favourite-emoji management, message recall, resend and read receipts are not reproduced. These screens follow real usage. Content that would require the network remains disabled.
- **Deliberate visual differences**: most icons are Outlined (original: Filled; the Appearance page now uses Material Symbols Filled Palette/Image/Delete to match the original, while other pages keep Outlined), Roboto Flex (original: own typeface), colours follow Material You dynamic colour (may vary with the watch face).
- **Assets**: statement/licence texts follow the original's on-screen copy (rights belong to the original author); the QQ logo is a hand-drawn approximation — see `THIRD_PARTY_NOTICES.en.md`.
