package com.sarathi.cartoonstudio

import android.app.Activity
import android.os.Bundle
import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 36, 24, 24)
        }
        fun heading(text: String, size: Float, bold: Boolean = false) = TextView(this).apply {
            this.text = text
            textSize = size
            if (bold) typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(8, 12, 8, 12)
        }
        root.addView(heading("🎬 सारथी Cartoon Movie Studio", 24f, true))
        root.addView(heading("आपकी कहानी, आपका स्टूडियो", 17f))
        root.addView(heading("शुरुआती परीक्षण संस्करण 0.1.0", 14f))
        listOf("प्रोजेक्ट लाइब्रेरी", "स्टोरी और स्टोरीबोर्ड", "कैरेक्टर स्टूडियो", "सीन एडिटर", "डायलॉग और वॉइस", "टाइमलाइन और VFX", "कैमरा स्टूडियो", "बैकअप और सुरक्षा").forEach {
            root.addView(heading("•  $it", 16f))
        }
        root.addView(heading("ध्यान दें: ये शुरुआती स्क्रीन विकल्प हैं। AI जनरेशन, वीडियो रेंडरिंग और एक्सपोर्ट अभी लागू नहीं हैं।", 13f))
        setContentView(root)
    }
}
