// buildSrc/build.gradle.kts
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

repositories {
    google()
    mavenCentral()
}

// 确保 buildSrc 也能使用 Kotlin
plugins {
    `kotlin-dsl` // 使用这个插件，它会自动引入一些 Gradle API 的依赖
}

dependencies {
    // gradleApi() 和 kotlin-dsl 插件已经处理了大部分依赖
    implementation("com.android.tools.build:gradle:8.10.0") // 与 gradle/libs.versions.toml 保持一致
    implementation("org.ow2.asm:asm:9.7.1")
    implementation("org.ow2.asm:asm-commons:9.7.1")
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}
