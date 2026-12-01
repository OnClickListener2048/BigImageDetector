// buildSrc/src/main/kotlin/com/yourcompany/plugin/BigImageDetectorPlugin.kt
package com.watson.plugin

import com.android.build.api.instrumentation.FramesComputationMode
import com.android.build.api.instrumentation.InstrumentationParameters
import com.android.build.api.instrumentation.InstrumentationScope
import com.android.build.api.variant.AndroidComponentsExtension
import org.gradle.api.Plugin
import org.gradle.api.Project

class BigImageDetectorPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val androidComponents = project.extensions.findByType(AndroidComponentsExtension::class.java)
        androidComponents?.onVariants { variant ->
            // ✨ 核心：只在 debug 构建类型下应用插件 ✨
            if (variant.buildType == "debug") {
                project.logger.lifecycle("BigImageDetectorPlugin is enabled for variant: ${variant.name}")
                // 注册 ClassVisitorFactory
                variant.instrumentation.transformClassesWith(
                    BigImageDetectorClassVisitorFactory::class.java,
                    InstrumentationScope.ALL
                ) { _: InstrumentationParameters.None -> }
                // 确保 ASM 能够正确计算方法栈帧
                variant.instrumentation.setAsmFramesComputationMode(
                    FramesComputationMode.COMPUTE_FRAMES_FOR_INSTRUMENTED_METHODS
                )
            } else {
                project.logger.lifecycle("BigImageDetectorPlugin is disabled for variant: ${variant.name}")
            }
        }
    }
}