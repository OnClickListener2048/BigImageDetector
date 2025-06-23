// buildSrc/src/main/kotlin/com/yourcompany/plugin/BigImageDetectorClassAdapter.kt
package com.watson.plugin

import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes

class BigImageDetectorClassAdapter(classVisitor: ClassVisitor) : ClassVisitor(Opcodes.ASM9, classVisitor) {
    override fun visitMethod(
        access: Int,
        name: String?,
        descriptor: String?,
        signature: String?,
        exceptions: Array<out String>?
    ): MethodVisitor {
        val mv = super.visitMethod(access, name, descriptor, signature, exceptions)
        return BigImageDetectorMethodAdapter(mv)
    }
}