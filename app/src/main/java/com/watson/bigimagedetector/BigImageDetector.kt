package com.watson.bigimagedetector

import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.Log
import android.view.View
import android.widget.ImageView

// 使用 object 关键字创建单例
object BigImageDetector {
    private const val TAG = "BigImageDetector"
    private const val SIZE_THRESHOLD = 2.0

    @JvmStatic
    fun check(view: View?, drawable: Drawable?) {
        if (view !is ImageView || drawable == null) return
        if (drawable !is BitmapDrawable) return
        val bitmap = drawable.bitmap ?: return
        checkBitmap(view, bitmap)
    }

    @JvmStatic
    fun check(view: View?, bitmap: Bitmap?) {
        if (view == null || bitmap == null) return
        checkBitmap(view as ImageView, bitmap)
    }

    private fun checkBitmap(imageView: ImageView, bitmap: Bitmap) {
        imageView.post {
            val viewWidth = imageView.width
            val viewHeight = imageView.height

            if (viewWidth <= 0 || viewHeight <= 0) return@post

            val bitmapWidth = bitmap.width
            val bitmapHeight = bitmap.height

            if (bitmapWidth > viewWidth * SIZE_THRESHOLD &&
                bitmapHeight > viewHeight * SIZE_THRESHOLD
            ) {
                val warningMessage = "大图警告: " +
                        "图片尺寸 ($bitmapWidth x $bitmapHeight) " +
                        "远大于显示尺寸 ($viewWidth x $viewHeight)"
                Log.w(TAG, warningMessage)
            }
        }
    }
}