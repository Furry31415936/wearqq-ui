import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :demo —— 独立演示 App：仅依赖 :ui 与 DemoBackend（合成示例数据），不含任何服务端/内核。
plugins {
  id("com.android.application")
  id("org.jetbrains.kotlin.plugin.compose")
}

android {
  namespace = "rebuild.shell.demo"
  compileSdk {
    version = release(37) {
      minorApiLevel = 2
    }
  }

  defaultConfig {
    applicationId = "rebuild.shell.demo"
    minSdk = 26
    targetSdk = 37
    versionCode = 3
    versionName = "0.3.0"
  }

  buildTypes {
    release {
      isMinifyEnabled = false
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }

  buildFeatures { compose = true }
}

kotlin {
  compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
  implementation(project(":ui"))
  // 关于页仓库栏：把链接发到已配对手机（官方 RemoteActivityHelper）。
  implementation("androidx.wear:wear-remote-interactions:1.2.0")
}
