[![Build](https://github.com/OnClickListener2048/BigImageDetector/actions/workflows/build.yml/badge.svg)](https://github.com/OnClickListener2048/BigImageDetector/actions/workflows/build.yml)

# BigImageDetector Plugin

一个基于 Android ASM 字节码插桩的 Gradle 插件，用于在**开发阶段**自动检测应用中加载的大图（图片尺寸远大于显示尺寸），帮助开发者定位和优化图片内存使用问题。

## 🚀 特性

*   **无侵入式集成：** 无需修改任何业务代码或 XML 布局，通过 Gradle 插件自动实现。
*   **编译时插桩：** 利用 ASM 在编译期间对字节码进行操作，对运行时性能影响极小。
*   **覆盖广泛：** 能够监控所有通过 `ImageView.setImageBitmap()` 和 `ImageView.setImageDrawable()` 设置图片的场景，包括 Glide、Picasso 等主流图片加载库的最终调用。
*   **环境隔离：** 默认只在 `debug` 构建模式下生效，对 `release` 包无任何影响。
*   **清晰的告警：** 通过 Logcat 输出详细的警告信息，包括图片原始尺寸、View 显示尺寸，方便快速定位问题。

## 🧐 原理

本插件的核心原理是**编译时字节码插桩（Compile-time Bytecode Instrumentation）**。

1.  **Gradle 插件机制：** 通过自定义 Gradle 插件，我们可以接入 Android Gradle Plugin (AGP) 的构建流程。
2.  **ASM 字节码操作：** 利用强大的 ASM 库，插件在 `.class` 文件转换为 `.dex` 文件的过程中，对字节码进行扫描和修改。
3.  **方法拦截：** 插件会遍历所有方法，并找到所有调用 `android.widget.ImageView` 的 `setImageBitmap()` 和 `setImageDrawable()` 方法的地方。
4.  **代码织入 (Weaving)：** 在这些方法调用点**之前**，插件会动态地插入一段我们自己的代码。这段代码会：
    *   复制栈顶的 `ImageView` 实例和要设置的 `Bitmap` 或 `Drawable` 对象。
    *   调用一个预先写好的运行时辅助类（`BigImageDetector.check()`）并传入这些对象。
5.  **运行时检测：** 当应用在 Debug 模式下运行时，每次有图片被设置到 `ImageView`，我们注入的代码就会被触发。
    *   `BigImageDetector` 会在一个安全的时机（`imageView.post()`）获取 `ImageView` 的实际显示尺寸和 `Bitmap` 的原始尺寸。
    *   如果 `Bitmap` 尺寸显著大于 `ImageView` 的显示尺寸（默认阈值为 2 倍），就在 Logcat 中打印一条警告日志。

## 🛠️ 如何使用

本仓库就是一个可以直接运行的示例工程：

- `buildSrc/src/main/kotlin/com/watson/plugin/` — Gradle 插件与 ASM 插桩实现
- `app/src/main/java/com/watson/bigimagedetector/BigImageDetector.kt` — 运行时检测与告警
- `app/` — 演示 App，启动后会向一个小尺寸 `ImageView` 设置一张大图，触发告警

### 环境要求

- JDK 17
- Android Gradle Plugin 8.10.x（见 `gradle/libs.versions.toml`，`buildSrc` 里的 AGP 依赖需要与项目一致）
- Gradle 8.11+
- Kotlin 2.0.x；demo 使用 `compileSdk 35`、`minSdk 28`

### 集成到你的项目

#### 1. 复制插件代码

把本仓库的 `buildSrc` 目录复制到你的工程根目录。如果你已经有 `buildSrc`，把 `src/main/kotlin/com/watson/plugin/` 下的四个文件和 `src/main/resources/META-INF/gradle-plugins/com.watson.big-image-detector.properties` 合并进去。

打开 `buildSrc/build.gradle.kts`，把 AGP 与 ASM 版本改成你项目的版本：

```kotlin
dependencies {
    implementation("com.android.tools.build:gradle:8.10.0") // 改成你项目的 AGP 版本
    implementation("org.ow2.asm:asm:9.7.1")
    implementation("org.ow2.asm:asm-commons:9.7.1")
}
```

#### 2. 复制运行时辅助类

把 `app/src/main/java/com/watson/bigimagedetector/BigImageDetector.kt` 复制到你的 app 模块，例如 `app/src/main/java/com/yourpackage/performance/BigImageDetector.kt`。

如果你改了包名，需要同步修改 `buildSrc/src/main/kotlin/com/watson/plugin/BigImageDetectorMethodAdapter.kt` 中的 `DETECTOR_CLASS_NAME`：

```kotlin
private const val DETECTOR_CLASS_NAME = "com/yourpackage/performance/BigImageDetector"
```

#### 3. 应用插件

在 app 模块的 `build.gradle(.kts)` 的 `plugins` 块中应用插件：

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.watson.big-image-detector")
}
```

插件内部只对 `debug` variant 注册插桩，`release` 不会生效。

#### 4. 构建并查看告警

```bash
./gradlew :app:installDebug
```

打开 App，用 `BigImageDetector` 作为 TAG 过滤 Logcat。命中时会看到：

```
W/BigImageDetector: 大图警告: 图片尺寸 (2048x2048) 远大于显示尺寸 (≈550x550)
```

### Demo 说明

Demo 在 `MainActivity` 里通过 `AndroidView` 创建一个 200dp 的 `ImageView`，并调用 `setImageBitmap()` 设置一张 2048×2048 的位图，因此启动后应该能在 Logcat 看到告警。

## ⚙️ 注意事项

- **仅限 Debug：** 插件只对 `debug` variant 生效，不会影响 `release` 包。
- **检测范围：** 只拦截 `ImageView.setImageBitmap()` / `setImageDrawable()` 的调用点。如果图片最终通过自定义绘制、Canvas 或 `setImageResource` 显示，不会触发告警。
- **性能：** 字节码插桩会略微增加编译时间，对运行时影响很小。
- **优化建议：** 发现大图后，按实际显示尺寸解码/缩放，例如 Glide 的 `override(width, height)`、Coil 的 `size(width, height)`，或 `BitmapFactory.Options.inSampleSize`。

## 📄 License

MIT — see [LICENSE](LICENSE).
