package com.watson.bigimagedetector

import android.graphics.Bitmap
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.watson.bigimagedetector.ui.theme.BigImageDetectorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BigImageDetectorTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DemoContent(
                        modifier = Modifier
                            .padding(innerPadding)
                            .padding(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun DemoContent(modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("BigImageDetector demo")
        Text(
            "A 2048×2048 bitmap is set on a 200dp ImageView. " +
                "Check Logcat with the BigImageDetector tag."
        )
        AndroidView(
            modifier = Modifier.size(200.dp),
            factory = { context ->
                ImageView(context).apply {
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    setImageBitmap(createLargeBitmap())
                }
            },
        )
    }
}

private fun createLargeBitmap(): Bitmap =
    Bitmap.createBitmap(2048, 2048, Bitmap.Config.ARGB_8888).apply {
        eraseColor(0xFF3F51B5.toInt())
    }

@Preview(showBackground = true)
@Composable
fun DemoContentPreview() {
    BigImageDetectorTheme {
        DemoContent(modifier = Modifier.padding(16.dp))
    }
}
