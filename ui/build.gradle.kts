import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :ui —— 纯自研 UI 库（Compose）：主题 / 图标 / 登录前流程 / 主界面 / 设置 / 声明正文。
// 约束：不引用任何 QQ 内核（rebuild.shell.engine、cfd/fl6…）；与内核的唯一缝是
// rebuild.shell.ui.backend.WqBackend。可独立运行（由 :demo application 组装），
// 也可被整合包（inject 流水线，连同原版内核 dex）使用。
plugins {
  id("com.android.library")
  id("org.jetbrains.kotlin.plugin.compose")
}

android {
  namespace = "rebuild.shell.ui"
  compileSdk {
    version = release(37) {
      minorApiLevel = 2
    }
  }
  defaultConfig { minSdk = 26 }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  buildFeatures { compose = true }
  // 注意：库模块不配 --stable-ids（不用壳自身资源 ID）。整合时资源由原版 arsc 提供；
  // UI 代码不得新增资源 ID 引用（字体/声明文本走 assets）。
}

kotlin {
  compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
  api("androidx.compose.runtime:runtime:1.14.0-alpha03")
  api("androidx.compose.ui:ui:1.14.0-alpha03")
  api("androidx.compose.foundation:foundation:1.14.0-alpha03")
  api("androidx.compose.animation:animation:1.14.0-alpha03")
  api("androidx.compose.material3:material3:1.6.0-alpha03")
  api("androidx.wear.compose:compose-material3:1.8.0-beta01")
  api("androidx.wear.compose:compose-foundation:1.8.0-beta01")
  // 官方 Material Icons（Compose）：WqIcons 中除 QQ/GitHub 品牌图标外全部改为官方图标别名。
  // material-icons 1.7.8 已被 Google 标记 deprecated，但仍是官方完整图标集（Apache-2.0）。
  implementation("androidx.compose.material:material-icons-core:1.7.8")
  implementation("androidx.compose.material:material-icons-extended:1.7.8")
  api("androidx.activity:activity-compose:1.14.0-alpha03")
  api("androidx.core:core:1.20.0")
  api("androidx.lifecycle:lifecycle-runtime:2.12.0-rc01")
  // Coil 3（用户指定引入；动态表情/本地图片加载）：AsyncImage/AsyncImagePainter + GIF 解码。
  api("io.coil-kt.coil3:coil-compose:3.7.0")
  api("io.coil-kt.coil3:coil-gif:3.7.0")
  // 离线增强库（按筛选建议先拉取备用；不引入联网/GMS 库）：
  // Wear Compose Navigation（右滑返回/页面切换）、Horologist Compose Layout（TimeText/滚动指示器协调）、
  // Media3 ExoPlayer（本地音频播放备用；当前语音播放仍用 MediaPlayer）、ZXing Core（本地生成演示二维码）。
  implementation("androidx.wear.compose:compose-navigation:1.8.0-beta01")
  implementation("com.google.android.horologist:horologist-compose-layout:0.7.15")
  implementation("androidx.media3:media3-exoplayer:1.11.2")
  implementation("com.google.zxing:core:3.6.0")
  // 单元测试（:ui:testDebugUnitTest）：DemoBackend 行为与纯逻辑（对比度等）检查。
  testImplementation("junit:junit:4.13.2")
}
