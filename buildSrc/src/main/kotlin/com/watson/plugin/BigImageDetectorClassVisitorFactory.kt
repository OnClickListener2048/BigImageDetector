// buildSrc/src/main/kotlin/com/yourcompany/plugin/BigImageDetectorClassVisitorFactory.kt
package com.watson.plugin

import com.android.build.api.instrumentation.AsmClassVisitorFactory
import com.android.build.api.instrumentation.ClassContext
import com.android.build.api.instrumentation.ClassData
import com.android.build.api.instrumentation.InstrumentationParameters
import org.objectweb.asm.ClassVisitor

// 注意：这是一个抽象类
abstract class BigImageDetectorClassVisitorFactory : AsmClassVisitorFactory<InstrumentationParameters.None> {

    override fun createClassVisitor(classContext: ClassContext, nextClassVisitor: ClassVisitor): ClassVisitor {
        return BigImageDetectorClassAdapter(nextClassVisitor)
    }

    override fun isInstrumentable(classData: ClassData): Boolean {
        // 简单起见，处理所有类，然后在 ClassAdapter 中再判断
        return true
    }
}