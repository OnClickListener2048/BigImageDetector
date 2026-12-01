// buildSrc/src/main/kotlin/com/yourcompany/plugin/BigImageDetectorMethodAdapter.kt
package com.watson.plugin

import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes

class BigImageDetectorMethodAdapter(methodVisitor: MethodVisitor) :
    MethodVisitor(Opcodes.ASM9, methodVisitor), Opcodes {

    companion object {
        private const val IMAGE_VIEW_CLASS_NAME = "android/widget/ImageView"
        // 改成你的 BigImageDetector 运行时类所在包（demo 为 com.watson.bigimagedetector）
        private const val DETECTOR_CLASS_NAME = "com/watson/bigimagedetector/BigImageDetector"
    }

    override fun visitMethodInsn(
        opcode: Int,
        owner: String?,
        name: String?,
        descriptor: String?,
        isInterface: Boolean
    ) {
        // 核心：拦截对 ImageView.setImage* 方法的调用
        if (opcode == Opcodes.INVOKEVIRTUAL && owner == IMAGE_VIEW_CLASS_NAME) {

            if (name == "setImageBitmap" && descriptor == "(Landroid/graphics/Bitmap;)V") {
                // 在调用 setImageBitmap 前，栈顶是 [..., imageView, bitmap]
                // 复制栈顶两个元素，以便我们的 check 方法和原始方法都能使用
                super.visitInsn(Opcodes.DUP2) // 栈变为 [..., imageView, bitmap, imageView, bitmap]
                super.visitMethodInsn(
                    Opcodes.INVOKESTATIC,
                    DETECTOR_CLASS_NAME,
                    "check",
                    "(Landroid/view/View;Landroid/graphics/Bitmap;)V",
                    false
                )
                // 此时栈变为 [..., imageView, bitmap]，可以正常调用原始方法
            } else if (name == "setImageDrawable" && descriptor == "(Landroid/graphics/drawable/Drawable;)V") {
                // 在调用 setImageDrawable 前，栈顶是 [..., imageView, drawable]
                super.visitInsn(Opcodes.DUP2) // 栈变为 [..., imageView, drawable, imageView, drawable]
                super.visitMethodInsn(
                    Opcodes.INVOKESTATIC,
                    DETECTOR_CLASS_NAME,
                    "check",
                    "(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V",
                    false
                )
                // 此时栈变为 [..., imageView, drawable]，可以正常调用原始方法
            }
        }

        // 最后，必须调用父类的方法，让原始的方法调用继续执行
        super.visitMethodInsn(opcode, owner, name, descriptor, isInterface)
    }
}