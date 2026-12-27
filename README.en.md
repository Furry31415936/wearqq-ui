[简体中文](README.md) | **English**

# WearQQ UI

> A standalone Wear OS chat / social client UI kit built with Kotlin, Jetpack Compose for Wear OS and Wear Material 3 Expressive.

<p align="center">
  <img src="docs/screenshots/chats.png" width="150" alt="chats" />
  <img src="docs/screenshots/contacts.png" width="150" alt="contacts" />
  <img src="docs/screenshots/qzone.png" width="150" alt="qzone" />
  <img src="docs/screenshots/me.png" width="150" alt="me" />
  <br/>
  <img src="docs/screenshots/chat-detail.png" width="150" alt="chat detail" />
  <img src="docs/screenshots/chat-empty.png" width="150" alt="empty chat" />
  <img src="docs/screenshots/emoji.png" width="150" alt="emoji panel" />
</p>

## What is this

This is the **standalone UI part** rebuilt by re-creating WearQQ Next (a third-party QQ client for Wear OS), with some changes made while recreating the UI: a self-contained, reusable UI kit for circular smartwatches — chat & social screens built with Kotlin and Jetpack Compose for Wear OS.

- **Pure UI**: no QQ engine, protocol, account or network logic; no original APK code or assets. Every screen is our own Compose code, and every piece of demo data is synthetic (`DemoBackend`).
- **One interface to the world**: the UI only talks to `WqBackend` (`StateFlow<WqMainData>` plus action methods). The bundled `demo` module runs offline with `DemoBackend`; implement your own backend to feed real data.
- **Made for small round screens**: 456×456, Wear Material You dynamic color, Wear M3 Expressive motion.
- **Differences & improvements vs. the original**: see [docs/vs-original.en.md](docs/vs-original.en.md) (Material You dynamic colour, Roboto Flex, Material Symbols Outlined, the empty-state trophy, our own components, and what is not yet implemented / demo boundaries).

## Features

- **Four main tabs**: Chats / Contacts & Groups / Qzone / Me — `HorizontalPager` with a header that scrolls & scales, pill buttons, unread badges, page dots.
- **Chat list**: pin, mute, mark-all-read, long-press menu, notification capsule, unread badges.
- **Chat screen**:
  - Left/right message bubbles, auto-scroll to the newest message, long histories scroll.
  - Empty state: `暂无消息` / `发条消息，和大家打个招呼吧` + a little trophy (the Pixel Watch "You're all caught up!" trophy gag; Material Symbols `trophy`).
  - **Bottom bar**: three pills — emoji / hold-to-record / open-input (49.3×40dp, 24dp icons, 4dp gaps, 36dp horizontal padding, 16dp from the bottom).
  - **Hold to record**: the whole row expands into a capsule with a 26-bar waveform (`spring(0.5, 400)`, side buttons fade out in 160ms). Releasing before **800ms** shows a Toast "录音时间太短" and sends nothing; ≥800ms sends a demo voice message.
  - **Collapse on scroll**: dragging down into history by 16dp slides the bar down by its own height, scales it to 0.8 and fades it out; scrolling toward the newest (or reaching the latest message) brings it back; it stays visible while the newest message is visible.
  - Emoji panel (4×4, tap to send) and input page (`ImeAction.Send` + send button, auto-focused).
- **Notifications / Add friend**: friend & group notices, mark read, accept/decline; bump demo, search-add, create-group demo (all UI-only).
- **Contacts & groups**, **Qzone** feed / likes / post detail, **Me** profile / settings / statements & licenses, and a **pre-login onboarding** flow (welcome, signal demo, screen-fit, privacy / non-commercial statement / disclaimer, QR placeholder).
- **Theme**: single `Wear MaterialTheme`; Wear `dynamicColorScheme()` when available (API 35+ with watch dynamic color enabled), otherwise built-in light/dark schemes (MCU seed `#4285F4`); Roboto Flex (`assets/fonts`); `MotionScheme.expressive()`.
- **Icons**: Material Symbols outlined as inline `ImageVector`s (no resource IDs) + a hand-drawn QQ logo, 30 icons total.

## Repository layout

```
.
├─ ui/      :ui   Android library — all UI sources (rebuild.shell.ui.*)
├─ demo/    :demo Demo app (applicationId rebuild.shell.demo, assets: Roboto Flex, statement texts)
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

```bash
./gradlew :demo:assembleDebug
# -> demo/build/outputs/apk/debug/demo-debug.apk
adb install -r demo/build/outputs/apk/debug/demo-debug.apk
```

Or open the repository root in Android Studio and run the `demo` configuration.

> Note: the Compose dependencies are recent alpha/beta versions (`compose 1.14.0-alpha03`, `wear-compose 1.8.0-beta01`, `material3 1.6.0-alpha03`) and require the matching compileSdk — see `ui/build.gradle.kts`.

## Plug in your own backend

1. Implement `rebuild.shell.ui.backend.WqBackend`:
   - `val main: StateFlow<WqMainData>` — chats, messages, contacts, qzone posts, notifications, profile;
   - actions (no-op defaults): `refreshMain`, `toggleChatPinned`, `toggleChatMuted`, `markChatRead`, `markAllChatsRead`, `sendChatMessage`, `toggleQzoneLike`, `markNoticeRead`, `markAllNoticesRead`, `handleNotice`, `sendFriendRequest`, `classExists`.
2. See `ui/.../main/demo/DemoBackend.kt` for a local `MutableStateFlow` reference implementation and `ui/.../main/model/MainModels.kt` for the models.
3. Call `WearQQApp(backend = YourBackend, startInMain = true)` (or `startInMain = false` to begin with onboarding).

Networking, accounts, recording and Bluetooth are out of scope for this repository.

## Scope & notes

- Demo data is synthetic; the QR code is a placeholder; voice is a synthetic-waveform demo (no recording permission, no real recording); emoji are sent as text; bump / create-group are UI-only demos.
- `demo/src/main/assets/wq/*.txt` are the on-screen texts for the non-commercial statement / disclaimer / CN Wear Overlay license (kept from the upstream app; rights belong to their author); `RobotoFlex.ttf` is from Google Fonts (OFL-1.1, `OFL.txt` included). See [THIRD_PARTY_NOTICES.en.md](THIRD_PARTY_NOTICES.en.md).
- A personal, non-commercial UI recreation. Not affiliated with Tencent QQ or the original WearQQ author; no QQ protocol/account capability is provided.
- **Not included**: QQ engine/protocol, original APK, original image assets, real user data.

## License

[MIT](LICENSE). Third-party components/assets: see [THIRD_PARTY_NOTICES.en.md](THIRD_PARTY_NOTICES.en.md).
