// buildSrc/build.gradle.kts
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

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
    implementation("com.android.tools.build:gradle:7.0.4") // 替换为你项目的 AGP 版本
    implementation("org.ow2.asm:asm:9.2")
    implementation("org.ow2.asm:asm-commons:9.2")
}

// 可选：确保 JVM 目标版本
tasks.withType<KotlinCompile> {
    kotlinOptions.jvmTarget = "1.8"
}