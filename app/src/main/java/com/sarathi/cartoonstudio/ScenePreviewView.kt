package com.sarathi.cartoonstudio

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.View
import kotlin.math.abs
import kotlin.math.sin

/**
 * Lightweight, local animated scene thumbnail for storyboard review.
 * It is a procedural 2D preview, not an AI-generated video.
 */
class ScenePreviewView(
    context: Context,
    private val description: String,
    private val dialogue: String = "",
    characterReferenceUris: Map<String, String> = emptyMap(),
    private val expressionOverride: String = "",
    private val characterExpressions: Map<String, String> = emptyMap(),
    assignedCharacterNames: List<String> = emptyList(),
    private val characterPalettes: Map<String, String> = emptyMap(),
    private val characterLooks: Map<String, String> = emptyMap()
) : View(context) {
    private val referenceBitmaps: Map<String, Bitmap> = characterReferenceUris.mapNotNull { (name, uri) ->
        val bitmap = runCatching {
            context.contentResolver.openInputStream(Uri.parse(uri))?.use { BitmapFactory.decodeStream(it) }
        }.getOrNull()
        if (bitmap != null) name to bitmap else null
    }.toMap()
    private val dialogueEntries = dialogue.lines().map { it.trim() }.filter { it.isNotBlank() }
    private fun activeDialogue(): String = if (dialogueEntries.isEmpty()) "" else dialogueEntries[(frame / 96) % dialogueEntries.size]
    // Keep assigned characters visible even when a scene has no dialogue.
    // Dialogue speakers are added as well, with a three-character preview limit.
    // Put actual dialogue speakers first so the three visible slots always include
    // the people who need the active-speaker highlight. Fill remaining slots with
    // assigned characters for silent scenes/continuity previews.
    private val dialogueSpeakerNames = dialogueEntries.map { line ->
        line.substringBefore(":").trim().ifBlank { "कैरेक्टर" }
    }.filter { it.isNotBlank() }.distinct()
    private val speakerNames = (dialogueSpeakerNames + assignedCharacterNames.map { it.trim() })
        .filter { it.isNotBlank() }.distinct().take(3).ifEmpty { listOf("पात्र") }
    private fun activeSpeaker(): String = activeDialogue().substringBefore(":").trim().ifBlank { "कैरेक्टर" }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var playing = true
    private var frame = 0
    private val rabbit = listOf("खरगोश", "rabbit", "hare").any { description.contains(it, true) }
    private val water = listOf("नदी", "तालाब", "समुद्र", "river", "pond", "sea").any { description.contains(it, true) }
    private val city = listOf("शहर", "बाजार", "city", "market").any { description.contains(it, true) }
    private val home = listOf("घर", "कमरा", "house", "room").any { description.contains(it, true) }
    private val forest = listOf("जंगल", "वन", "forest", "पेड़").any { description.contains(it, true) }
    private val action = when {
        listOf("दौड़", "भाग", "running", "run", "chase").any { description.contains(it, true) } -> "run"
        listOf("बैठ", "कुर्सी", "sitting", "sit").any { description.contains(it, true) } -> "sit"
        listOf("कूद", "उछल", "jump", "hop").any { description.contains(it, true) } -> "jump"
        listOf("बोला", "बोली", "कहा", "पूछा", "जवाब", "said", "asked", "replied").any { description.contains(it, true) } -> "talk"
        listOf("हाथ हिलाया", "अभिवादन", "wave", "waved").any { description.contains(it, true) } -> "wave"
        else -> "walk"
    }

    init {
        setBackgroundColor(Color.rgb(232, 242, 235))
        contentDescription = "चलने वाला 2D कार्टून सीन प्रीव्यू"
        isClickable = true
        setOnClickListener { togglePlayback() }
    }

    fun togglePlayback() {
        playing = !playing
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val scale = w / 640f
        canvas.save()
        canvas.scale(scale, scale)
        val hh = h / scale
        // Lightweight camera motion cues from Hindi/English scene directions.
        val cameraText = description.lowercase()
        val cameraZoom = when {
            listOf("ज़ूम इन", "जूम इन", "पास आओ", "नज़दीक", "zoom in", "close-up", "close up").any { cameraText.contains(it) } ->
                1f + if (playing) (0.035f + sin(frame * 0.035f) * 0.012f) else 0.035f
            listOf("ज़ूम आउट", "जूम आउट", "दूर जाओ", "zoom out", "wide shot").any { cameraText.contains(it) } ->
                0.96f + if (playing) sin(frame * 0.025f) * 0.008f else 0f
            else -> 1f
        }
        val cameraPan = when {
            listOf("कैमरा बाएं", "कैमरा बाईं", "pan left", "camera left").any { cameraText.contains(it) } -> if (playing) sin(frame * 0.025f) * 9f - 7f else -7f
            listOf("कैमरा दाएं", "कैमरा दाईं", "pan right", "camera right").any { cameraText.contains(it) } -> if (playing) sin(frame * 0.025f) * 9f + 7f else 7f
            else -> 0f
        }
        val shakeCue = listOf("कैमरा हिले", "कैमरा कंपन", "हल्का कंपन", "camera shake", "shaky camera", "earthquake").any { cameraText.contains(it) }
        val shakeX = if (shakeCue && playing) sin(frame * 0.72f) * 3.5f else 0f
        val shakeY = if (shakeCue && playing) sin(frame * 0.91f) * 2.5f else 0f
        canvas.save()
        canvas.translate(cameraPan + shakeX, shakeY)
        canvas.scale(cameraZoom, cameraZoom, 320f, hh / 2f)
        fun color(c: Int) { paint.color = c; paint.style = Paint.Style.FILL }
        val sceneText = description.lowercase()
        val nightScene = listOf("रात", "रात्रि", "चाँदनी", "चांदनी", "night", "midnight", "moonlight").any { sceneText.contains(it) }
        val morningScene = !nightScene && listOf("सुबह", "प्रातः", "सवेरा", "भोर", "morning", "sunrise", "dawn").any { sceneText.contains(it) }
        val eveningScene = !nightScene && !morningScene && listOf("शाम", "संध्या", "सूर्यास्त", "ढलता सूरज", "evening", "sunset", "dusk").any { sceneText.contains(it) }
        val skyColor = when {
            nightScene -> Color.rgb(31, 43, 82)
            morningScene -> Color.rgb(255, 190, 145)
            eveningScene -> Color.rgb(224, 126, 112)
            else -> if (frame % 160 < 80) Color.rgb(139, 204, 238) else Color.rgb(126, 190, 228)
        }
        color(skyColor)
        canvas.drawRect(0f, 0f, 640f, hh, paint)
        if (morningScene || eveningScene) {
            color(if (morningScene) Color.rgb(255, 221, 151) else Color.rgb(255, 174, 105))
            canvas.drawCircle(540f, if (morningScene) hh - 150f else hh - 125f, 43f, paint)
            color(if (morningScene) Color.rgb(255, 235, 190) else Color.rgb(246, 151, 116))
            canvas.drawCircle(540f, if (morningScene) hh - 150f else hh - 125f, 30f, paint)
        } else if (nightScene) {
            color(Color.rgb(239, 235, 198))
            canvas.drawCircle(540f, 48f, 23f, paint)
            color(Color.rgb(31, 43, 82))
            canvas.drawCircle(551f, 39f, 21f, paint)
            color(Color.rgb(250, 247, 220))
            for (i in 0..17) {
                val x = 24f + ((i * 97) % 590)
                val y = 24f + ((i * 53) % 125)
                canvas.drawCircle(x, y, 1.8f, paint)
            }
        } else {
            color(Color.rgb(255, 218, 110))
            canvas.drawCircle(540f - (frame % 100) * 0.35f, 48f, 25f, paint)
        }
        if (forest) {
            for (i in 0..5) {
                val x = 25f + i * 112f
                color(Color.rgb(105, 75, 48)); canvas.drawRect(x + 32, 85f, x + 48, hh - 34f, paint)
                color(if (i % 2 == 0) Color.rgb(54, 143, 83) else Color.rgb(68, 157, 92))
                canvas.drawCircle(x + 40, 92f, 48f, paint)
            }
        } else if (city) {
            for (i in 0..5) {
                val x = i * 112f
                color(Color.rgb(125, 151, 172)); canvas.drawRect(x, 100f + (i % 2) * 18f, x + 88f, hh - 34f, paint)
                color(Color.rgb(255, 226, 150))
                canvas.drawRect(x + 18, 125f, x + 32, 145f, paint)
                canvas.drawRect(x + 52, 125f, x + 66, 145f, paint)
            }
        } else if (home) {
            color(Color.rgb(225, 195, 154)); canvas.drawRect(150f, 100f, 490f, hh - 34f, paint)
            color(Color.rgb(157, 77, 61))
            val roof = android.graphics.Path().apply { moveTo(125f, 105f); lineTo(320f, 12f); lineTo(515f, 105f); close() }
            canvas.drawPath(roof, paint)
            color(Color.rgb(111, 75, 52)); canvas.drawRect(290f, 185f, 350f, hh - 34f, paint)
        }
        color(if (water) Color.rgb(62, 158, 205) else Color.rgb(83, 164, 87))
        canvas.drawRect(0f, hh - 42f, 640f, hh, paint)
        drawSceneProps(canvas, hh)
        drawEnvironmentCues(canvas, hh)
        drawWeatherCues(canvas, hh)
        val tick = if (playing) frame.toFloat() else 0f
        val phase = sin(tick * 0.22f)
        val bob = when (action) {
            "jump" -> abs(phase) * 34f
            "run" -> abs(phase) * 13f
            "sit" -> 0f
            else -> phase * 4f
        }
        val walk = when (action) {
            "run" -> sin(tick * 0.12f) * 58f
            "walk" -> sin(tick * 0.08f) * 25f
            else -> 0f
        }
        val currentDialogue = activeDialogue()
        val names = if (speakerNames.isEmpty()) listOf("पात्र") else speakerNames
        val positions = when (names.size) {
            1 -> listOf(320f + walk)
            2 -> listOf(205f + walk * 0.5f, 435f - walk * 0.5f)
            else -> listOf(145f, 320f + walk * 0.25f, 495f - walk * 0.25f)
        }
        names.forEachIndexed { index, name ->
            val isActive = name == activeSpeaker() && currentDialogue.isNotBlank()
            val x = positions[index]
            val sceneExpression = if (expressionOverride.isBlank() || expressionOverride == "auto") detectExpression(description) else expressionOverride
            val characterExpression = characterExpressions[name]?.takeIf { it.isNotBlank() && it != "auto" } ?: sceneExpression
            drawPerson(canvas, x, hh - 42f, if (isActive) bob else 0f, if (isActive) phase else 0f,
                if (isActive) action else "sit", isActive && (frame % 24 < 15), characterExpression,
                shirtColorFor(name), hairColorFor(name), characterLooks[name].orEmpty(), accessoryColorFor(name), skinColorFor(name))
            paint.color = if (isActive) Color.rgb(25, 85, 55) else Color.argb(190, 35, 45, 40)
            paint.textSize = 14f
            val labelWidth = paint.measureText(name.take(14))
            canvas.drawRoundRect(RectF(x - labelWidth / 2f - 8f, hh - 190f, x + labelWidth / 2f + 8f, hh - 166f), 6f, 6f, paint)
            paint.color = Color.WHITE
            canvas.drawText(name.take(14), x - labelWidth / 2f, hh - 173f, paint)
        }
        if (rabbit) drawRabbit(canvas, 560f, hh - 42f, bob)
        if (currentDialogue.isNotBlank()) {
            paint.color = Color.argb(205, 20, 35, 30)
            canvas.drawRoundRect(RectF(12f, hh - 82f, 628f, hh - 48f), 8f, 8f, paint)
            paint.color = Color.WHITE
            paint.textSize = 15f
            val activeName = activeSpeaker()
            val reference = referenceBitmaps[activeName]
            val textLimit = if (reference != null) 48 else 65
            canvas.drawText(currentDialogue.take(textLimit), 22f, hh - 59f, paint)
            if (reference != null) {
                val dst = RectF(572f, hh - 79f, 616f, hh - 51f)
                canvas.drawBitmap(reference, null, dst, paint.apply { isFilterBitmap = true })
            }
        }
        color(Color.argb(190, 20, 35, 30))
        canvas.drawRoundRect(RectF(12f, 10f, 628f, 44f), 9f, 9f, paint)
        paint.color = Color.WHITE; paint.textSize = 17f
        canvas.drawText(if (playing) "▶ प्रीव्यू चल रहा है  •  टैप करें रोकने के लिए" else "⏸ प्रीव्यू रुका है  •  टैप करें चलाने के लिए", 25f, 33f, paint)
        // Lightweight scene-transition cues: fade in/out and brief dip-to-black.
        // This is a preview overlay, not a multi-scene video compositor.
        val transitionText = description.lowercase()
        val fadeCue = listOf("फेड", "धीरे प्रकट", "धीरे गायब", "fade", "fade in", "fade out", "dissolve", "विलय").any { transitionText.contains(it) }
        val cutCue = listOf("कट टू ब्लैक", "blackout", "dip to black", "काला पर्दा").any { transitionText.contains(it) }
        if (fadeCue || cutCue) {
            val wave = if (playing) (sin(frame * 0.035f) * 0.5f + 0.5f) else 0.5f
            val alpha = if (cutCue) (wave * 150f).toInt() else (wave * 72f).toInt()
            paint.color = Color.argb(alpha.coerceIn(0, 150), 0, 0, 0)
            paint.style = Paint.Style.FILL
            canvas.drawRect(0f, 0f, 640f, hh, paint)
        }
        canvas.restore()
        canvas.restore()
        if (playing) {
            frame++
            postInvalidateDelayed(42L)
        }
    }

    private fun skinColorFor(name: String): Int {
        val look = characterLooks[name].orEmpty().lowercase()
        return when {
            listOf("हल्की त्वचा", "fair skin", "light skin").any { look.contains(it) } -> Color.rgb(244, 205, 174)
            listOf("गेहुँआ त्वचा", "गेहुआ त्वचा", "wheatish skin", "medium skin").any { look.contains(it) } -> Color.rgb(205, 153, 112)
            listOf("सांवली त्वचा", "साँवली त्वचा", "dark skin", "deep skin").any { look.contains(it) } -> Color.rgb(130, 83, 57)
            else -> Color.rgb(220, 157, 112)
        }
    }

    private fun shirtColorFor(name: String): Int {
        val palette = characterPalettes[name].orEmpty().lowercase()
        return when {
            listOf("नीला", "नीली", "blue").any { palette.contains(it) } -> Color.rgb(55, 112, 190)
            listOf("हरा", "हरी", "green").any { palette.contains(it) } -> Color.rgb(62, 145, 91)
            listOf("पीला", "पीली", "yellow").any { palette.contains(it) } -> Color.rgb(226, 184, 55)
            listOf("काला", "काली", "black").any { palette.contains(it) } -> Color.rgb(55, 58, 64)
            listOf("सफेद", "white").any { palette.contains(it) } -> Color.rgb(235, 235, 225)
            listOf("गुलाबी", "pink").any { palette.contains(it) } -> Color.rgb(215, 120, 158)
            listOf("बैंगनी", "purple").any { palette.contains(it) } -> Color.rgb(126, 91, 166)
            listOf("नारंगी", "orange").any { palette.contains(it) } -> Color.rgb(224, 126, 48)
            else -> Color.rgb(221, 70, 61)
        }
    }

    private fun hairColorFor(name: String): Int {
        val look = characterLooks[name].orEmpty().lowercase()
        return when {
            listOf("काला", "काली", "black", "dark").any { look.contains(it) } -> Color.rgb(35, 30, 28)
            listOf("भूरा", "भूरी", "brown").any { look.contains(it) } -> Color.rgb(105, 68, 43)
            listOf("सुनहरा", "golden", "blonde", "पीला").any { look.contains(it) } -> Color.rgb(205, 160, 75)
            listOf("लाल", "red").any { look.contains(it) } -> Color.rgb(145, 55, 45)
            listOf("सफेद", "white", "grey", "gray", "धूसर").any { look.contains(it) } -> Color.rgb(175, 175, 170)
            else -> Color.rgb(48, 37, 31)
        }
    }

    private fun accessoryColorFor(name: String): Int {
        val look = characterLooks[name].orEmpty().lowercase()
        return when {
            listOf("नीला", "नीली", "blue").any { look.contains(it) } -> Color.rgb(55, 112, 190)
            listOf("हरा", "हरी", "green").any { look.contains(it) } -> Color.rgb(62, 145, 91)
            listOf("पीला", "पीली", "yellow").any { look.contains(it) } -> Color.rgb(226, 184, 55)
            listOf("लाल", "red").any { look.contains(it) } -> Color.rgb(145, 55, 45)
            listOf("सफेद", "white").any { look.contains(it) } -> Color.rgb(235, 235, 225)
            listOf("गुलाबी", "pink").any { look.contains(it) } -> Color.rgb(215, 120, 158)
            listOf("बैंगनी", "purple").any { look.contains(it) } -> Color.rgb(126, 91, 166)
            else -> Color.rgb(55, 65, 78)
        }
    }

    private fun detectExpression(text: String): String = when {
        listOf("खुश", "हँस", "हंसी", "मुस्कुरा", "happy", "smile", "laugh", "joy").any { text.contains(it, true) } -> "happy"
        listOf("उदास", "दुख", "रोया", "रोई", "sad", "cry", "tears").any { text.contains(it, true) } -> "sad"
        listOf("हैरान", "आश्चर्य", "चौंक", "surprise", "surprised", "shock").any { text.contains(it, true) } -> "surprised"
        listOf("गुस्सा", "क्रोध", "नाराज", "angry", "anger", "furious").any { text.contains(it, true) } -> "angry"
        else -> "neutral"
    }

    private fun drawPerson(
        c: Canvas,
        x: Float,
        floor: Float,
        bob: Float,
        phase: Float,
        action: String,
        speaking: Boolean,
        expression: String = "neutral",
        shirtColor: Int = Color.rgb(221, 70, 61),
        hairColor: Int = Color.rgb(48, 37, 31),
        lookDetails: String = "",
        accessoryColor: Int = Color.rgb(55, 65, 78),
        skinColor: Int = Color.rgb(220, 157, 112)
    ) {
        // Enlarge the full character around the ground contact point so the whole body is readable.
        c.save()
        c.translate(x, floor)
        c.scale(1.32f, 1.32f)
        c.translate(-x, -floor)
        val seated = action == "sit"
        val bodyTop = if (seated) floor - 82f else floor - 95f - bob
        val headY = if (seated) floor - 100f else floor - 112f - bob
        paint.color = Color.rgb(48, 63, 103)
        paint.strokeWidth = 10f
        if (seated) {
            c.drawLine(x - 9f, floor - 24f, x + 28f, floor - 24f, paint)
            c.drawLine(x + 9f, floor - 24f, x + 35f, floor - 5f, paint)
        } else {
            val legSwing = if (action == "run" || action == "walk") phase * 17f else 0f
            val leftFoot = x - 15f - legSwing
            val rightFoot = x + 15f + legSwing
            c.drawLine(x - 9f, bodyTop + 66f, leftFoot, floor - 5f, paint)
            c.drawLine(x + 9f, bodyTop + 66f, rightFoot, floor - 5f, paint)
            // Keep the feet visible in the live preview as well as in MP4 export.
            paint.color = Color.rgb(38, 43, 52)
            c.drawRoundRect(leftFoot - 10f, floor - 9f, leftFoot + 8f, floor + 2f, 5f, 5f, paint)
            c.drawRoundRect(rightFoot - 8f, floor - 9f, rightFoot + 10f, floor + 2f, 5f, 5f, paint)
        }
        // Small backpack cue, drawn behind the torso when requested in the saved look.
        val bagText = lookDetails.lowercase()
        val hasBag = listOf("बैग", "स्कूल बैग", "पीठ पर बैग", "backpack", "school bag").any { bagText.contains(it) }
        if (hasBag) {
            paint.color = when {
                listOf("लाल बैग", "red bag").any { bagText.contains(it) } -> Color.rgb(175, 55, 48)
                listOf("नीला बैग", "blue bag").any { bagText.contains(it) } -> Color.rgb(45, 85, 160)
                listOf("हरा बैग", "green bag").any { bagText.contains(it) } -> Color.rgb(50, 125, 75)
                else -> Color.rgb(105, 75, 145)
            }
            c.drawRoundRect(x - 34f, bodyTop + 14f, x - 20f, bodyTop + 54f, 5f, 5f, paint)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2.5f
            paint.color = Color.rgb(55, 45, 40)
            c.drawLine(x - 21f, bodyTop + 17f, x - 16f, bodyTop + 44f, paint)
            paint.style = Paint.Style.FILL
        }
        // Footwear is a lightweight vector cue from saved character look/wardrobe text.
        val footwearText = lookDetails.lowercase()
        if (!listOf("नंगे पैर", "बिना जूते", "barefoot", "no shoes").any { footwearText.contains(it) }) {
            val footwearColor = when {
                listOf("सफेद जूते", "white shoes").any { footwearText.contains(it) } -> Color.WHITE
                listOf("भूरे जूते", "brown shoes").any { footwearText.contains(it) } -> Color.rgb(115, 75, 42)
                listOf("लाल जूते", "red shoes").any { footwearText.contains(it) } -> Color.rgb(175, 45, 42)
                listOf("नीले जूते", "blue shoes").any { footwearText.contains(it) } -> Color.rgb(45, 85, 165)
                else -> Color.rgb(45, 48, 55)
            }
            paint.color = footwearColor
            if (listOf("सैंडल", "चप्पल", "sandals", "slippers").any { footwearText.contains(it) }) {
                c.drawRoundRect(x - 22f, floor - 5f, x - 7f, floor + 2f, 3f, 3f, paint)
                c.drawRoundRect(x + 7f, floor - 5f, x + 22f, floor + 2f, 3f, 3f, paint)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2f
                paint.color = Color.rgb(225, 205, 170)
                c.drawLine(x - 19f, floor - 5f, x - 11f, floor - 1f, paint)
                c.drawLine(x + 19f, floor - 5f, x + 11f, floor - 1f, paint)
                paint.style = Paint.Style.FILL
            } else {
                val boot = listOf("बूट", "boots").any { footwearText.contains(it) }
                c.drawRoundRect(x - 23f, floor - if (boot) 13f else 7f, x - 5f, floor + 2f, 4f, 4f, paint)
                c.drawRoundRect(x + 5f, floor - if (boot) 13f else 7f, x + 23f, floor + 2f, 4f, 4f, paint)
            }
        }
        // Clothing silhouette is selected from the saved wardrobe/look text.
        val clothingText = lookDetails.lowercase()
        paint.color = shirtColor
        when {
            listOf("फ्रॉक", "frock", "dress").any { clothingText.contains(it) } -> {
                val dress = android.graphics.Path().apply {
                    moveTo(x - 22f, bodyTop + 2f); lineTo(x + 22f, bodyTop + 2f)
                    lineTo(x + 34f, bodyTop + 68f); lineTo(x - 34f, bodyTop + 68f); close()
                }
                c.drawPath(dress, paint)
            }
            listOf("कुर्ता", "kurta").any { clothingText.contains(it) } -> {
                c.drawRoundRect(x - 25f, bodyTop, x + 25f, bodyTop + 70f, 7f, 7f, paint)
                paint.color = Color.rgb(245, 235, 210)
                paint.strokeWidth = 2f
                c.drawLine(x, bodyTop + 7f, x, bodyTop + 35f, paint)
                c.drawCircle(x, bodyTop + 12f, 1.8f, paint)
                c.drawCircle(x, bodyTop + 21f, 1.8f, paint)
            }
            listOf("जैकेट", "jacket").any { clothingText.contains(it) } -> {
                c.drawRoundRect(x - 25f, bodyTop, x + 25f, bodyTop + 70f, 8f, 8f, paint)
                paint.color = Color.rgb(35, 45, 55)
                c.drawLine(x, bodyTop + 3f, x, bodyTop + 68f, paint)
                c.drawLine(x - 12f, bodyTop + 4f, x - 4f, bodyTop + 23f, paint)
                c.drawLine(x + 12f, bodyTop + 4f, x + 4f, bodyTop + 23f, paint)
            }
            else -> c.drawRoundRect(x - 25f, bodyTop, x + 25f, bodyTop + 70f, 10f, 10f, paint)
        }
        // Simple wardrobe pattern cues, clipped to the selected garment silhouette.
        val clothingPattern = when {
            listOf("चेक", "चेकदार", "checked", "plaid").any { clothingText.contains(it) } -> "check"
            listOf("बिंदी", "बिंदु", "डॉट", "dotted", "polka").any { clothingText.contains(it) } -> "dots"
            listOf("खड़ी धारी", "खड़ी धारियां", "vertical stripes").any { clothingText.contains(it) } -> "vertical"
            listOf("धारीदार", "धारियां", "पट्टी", "striped", "stripes").any { clothingText.contains(it) } -> "horizontal"
            else -> ""
        }
        if (clothingPattern.isNotBlank()) {
            val garmentClip = android.graphics.Path().apply {
                when {
                    listOf("फ्रॉक", "frock", "dress").any { clothingText.contains(it) } -> {
                        moveTo(x - 22f, bodyTop + 2f); lineTo(x + 22f, bodyTop + 2f)
                        lineTo(x + 34f, bodyTop + 68f); lineTo(x - 34f, bodyTop + 68f); close()
                    }
                    else -> addRoundRect(RectF(x - 25f, bodyTop, x + 25f, bodyTop + 70f), 8f, 8f, android.graphics.Path.Direction.CW)
                }
            }
            c.save()
            c.clipPath(garmentClip)
            paint.color = Color.argb(175, 255, 255, 255)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2.2f
            when (clothingPattern) {
                "horizontal" -> for (yy in 12..60 step 12) c.drawLine(x - 36f, bodyTop + yy, x + 36f, bodyTop + yy, paint)
                "vertical" -> for (xx in -20..20 step 10) c.drawLine(x + xx, bodyTop, x + xx, bodyTop + 70f, paint)
                "check" -> {
                    for (yy in 12..60 step 18) c.drawLine(x - 36f, bodyTop + yy, x + 36f, bodyTop + yy, paint)
                    for (xx in -20..20 step 16) c.drawLine(x + xx, bodyTop, x + xx, bodyTop + 70f, paint)
                }
                "dots" -> {
                    paint.style = Paint.Style.FILL
                    for (yy in 12..60 step 16) for (xx in -18..18 step 12) c.drawCircle(x + xx, bodyTop + yy, 2f, paint)
                }
            }
            c.restore()
            paint.style = Paint.Style.FILL
        }
        paint.color = skinColor
        // Face silhouette follows the saved character look; circle remains the default.
        val faceShape = lookDetails.lowercase()
        when {
            listOf("लंबा चेहरा", "अंडाकार चेहरा", "oval face", "long face").any { faceShape.contains(it) } ->
                c.drawOval(x - 20f, headY - 24f, x + 20f, headY + 24f, paint)
            listOf("चौकोर चेहरा", "वर्गाकार चेहरा", "square face", "boxy face").any { faceShape.contains(it) } ->
                c.drawRoundRect(x - 23f, headY - 22f, x + 23f, headY + 22f, 7f, 7f, paint)
            else -> c.drawCircle(x, headY, 23f, paint)
        }
        paint.color = hairColor
        c.drawOval(x - 23f, headY - 25f, x + 23f, headY, paint)
        // Eye style is read from the saved character look; keep shapes lightweight.
        val eyeStyle = lookDetails.lowercase()
        val eyeColor = when {
            listOf("नीली आंख", "नीली आँख", "blue eyes").any { eyeStyle.contains(it) } -> Color.rgb(55, 115, 190)
            listOf("हरी आंख", "हरी आँख", "green eyes").any { eyeStyle.contains(it) } -> Color.rgb(45, 135, 85)
            listOf("भूरी आंख", "भूरी आँख", "brown eyes").any { eyeStyle.contains(it) } -> Color.rgb(105, 65, 35)
            listOf("ग्रे आंख", "ग्रे आँख", "gray eyes", "grey eyes").any { eyeStyle.contains(it) } -> Color.rgb(105, 115, 125)
            else -> Color.BLACK
        }
        paint.color = eyeColor
        when {
            listOf("बड़ी आंख", "बड़ी आँख", "big eyes", "large eyes").any { eyeStyle.contains(it) } -> {
                c.drawOval(x - 13f, headY - 5f, x - 4f, headY + 5f, paint)
                c.drawOval(x + 4f, headY - 5f, x + 13f, headY + 5f, paint)
            }
            listOf("छोटी आंख", "छोटी आँख", "small eyes").any { eyeStyle.contains(it) } -> {
                c.drawCircle(x - 8f, headY, 1.8f, paint)
                c.drawCircle(x + 8f, headY, 1.8f, paint)
            }
            listOf("बंद आंख", "बंद आँख", "closed eyes").any { eyeStyle.contains(it) } -> {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2.5f
                c.drawArc(x - 14f, headY - 3f, x - 3f, headY + 5f, 190f, 160f, false, paint)
                c.drawArc(x + 3f, headY - 3f, x + 14f, headY + 5f, 190f, 160f, false, paint)
                paint.style = Paint.Style.FILL
            }
            else -> {
                c.drawCircle(x - 8f, headY, 2.5f, paint)
                c.drawCircle(x + 8f, headY, 2.5f, paint)
            }
        }
        // Eyebrow style can be customized through the saved character look.
        val eyebrowStyle = lookDetails.lowercase()
        paint.style = Paint.Style.STROKE
        paint.color = hairColor
        paint.strokeWidth = when {
            listOf("घनी भौंह", "मोटी भौंह", "thick eyebrows", "bushy eyebrows").any { eyebrowStyle.contains(it) } -> 4.5f
            listOf("पतली भौंह", "हल्की भौंह", "thin eyebrows", "fine eyebrows").any { eyebrowStyle.contains(it) } -> 1.4f
            else -> 2.5f
        }
        if (listOf("मुड़ी भौंह", "धनुषाकार भौंह", "arched eyebrows", "curved eyebrows").any { eyebrowStyle.contains(it) }) {
            c.drawArc(x - 17f, headY - 17f, x - 2f, headY - 8f, 195f, 150f, false, paint)
            c.drawArc(x + 2f, headY - 17f, x + 17f, headY - 8f, 195f, 150f, false, paint)
        } else {
            c.drawLine(x - 16f, headY - 12f, x - 3f, headY - 12f, paint)
            c.drawLine(x + 3f, headY - 12f, x + 16f, headY - 12f, paint)
        }
        paint.style = Paint.Style.FILL
        // Facial expression details are deliberately simple, readable vector cues.
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.8f
        paint.color = Color.rgb(55, 35, 30)
        when (expression) {
            "happy" -> {
                c.drawArc(x - 17f, headY - 12f, x - 3f, headY + 1f, 190f, 160f, false, paint)
                c.drawArc(x + 3f, headY - 12f, x + 17f, headY + 1f, 190f, 160f, false, paint)
                c.drawArc(x - 10f, headY + 5f, x + 10f, headY + 22f, 5f, 170f, false, paint)
            }
            "sad" -> {
                c.drawLine(x - 17f, headY - 13f, x - 5f, headY - 8f, paint)
                c.drawLine(x + 5f, headY - 8f, x + 17f, headY - 13f, paint)
                c.drawArc(x - 10f, headY + 12f, x + 10f, headY + 25f, 185f, 170f, false, paint)
            }
            "surprised" -> {
                c.drawArc(x - 17f, headY - 18f, x - 2f, headY - 5f, 195f, 150f, false, paint)
                c.drawArc(x + 2f, headY - 18f, x + 17f, headY - 5f, 195f, 150f, false, paint)
                paint.style = Paint.Style.FILL
                c.drawOval(x - 5f, headY + 7f, x + 5f, headY + 22f, paint)
            }
            "angry" -> {
                c.drawLine(x - 18f, headY - 14f, x - 5f, headY - 7f, paint)
                c.drawLine(x + 5f, headY - 7f, x + 18f, headY - 14f, paint)
                c.drawLine(x - 9f, headY + 17f, x + 9f, headY + 17f, paint)
            }
            else -> {
                c.drawLine(x - 15f, headY - 12f, x - 4f, headY - 12f, paint)
                c.drawLine(x + 4f, headY - 12f, x + 15f, headY - 12f, paint)
                if (speaking) {
                    paint.style = Paint.Style.FILL
                    c.drawOval(x - 5f, headY + 8f, x + 5f, headY + 19f, paint)
                } else c.drawLine(x - 5f, headY + 13f, x + 5f, headY + 13f, paint)
            }
        }
        // Nose style can be described in the saved character look.
        val noseStyle = lookDetails.lowercase()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = Color.rgb(135, 85, 65)
        when {
            listOf("लंबी नाक", "नुकीली नाक", "long nose", "pointed nose").any { noseStyle.contains(it) } -> {
                c.drawLine(x, headY - 1f, x + 1f, headY + 9f, paint)
                c.drawLine(x + 1f, headY + 9f, x + 5f, headY + 8f, paint)
            }
            listOf("छोटी नाक", "small nose").any { noseStyle.contains(it) } ->
                c.drawCircle(x, headY + 5f, 1.8f, paint)
            listOf("गोल नाक", "round nose", "button nose").any { noseStyle.contains(it) } ->
                c.drawCircle(x, headY + 6f, 3.2f, paint)
            else -> c.drawLine(x, headY + 2f, x + 2f, headY + 7f, paint)
        }
        paint.style = Paint.Style.FILL
        // Optional simple accessory cues from the saved character look description.
        paint.style = Paint.Style.FILL
        val accessoryText = lookDetails.lowercase()
        if (listOf("टोपी", "टोप", "hat", "cap").any { accessoryText.contains(it) }) {
            paint.color = accessoryColor
            c.drawRoundRect(x - 25f, headY - 30f, x + 25f, headY - 20f, 5f, 5f, paint)
            c.drawRect(x - 16f, headY - 43f, x + 16f, headY - 25f, paint)
        }
        if (listOf("चश्मा", "glasses", "spectacles").any { accessoryText.contains(it) }) {
            paint.style = Paint.Style.STROKE
            val thickFrames = listOf("मोटा फ्रेम", "thick frame").any { accessoryText.contains(it) }
            paint.strokeWidth = if (thickFrames) 4f else 2.5f
            paint.color = Color.rgb(35, 42, 48)
            val squareFrames = listOf("चौकोर", "square frames", "rectangular frames").any { accessoryText.contains(it) }
            if (squareFrames) {
                c.drawRoundRect(RectF(x - 18f, headY - 7f, x - 2f, headY + 7f), 2f, 2f, paint)
                c.drawRoundRect(RectF(x + 2f, headY - 7f, x + 18f, headY + 7f), 2f, 2f, paint)
            } else {
                c.drawCircle(x - 9f, headY, 7f, paint)
                c.drawCircle(x + 9f, headY, 7f, paint)
            }
            c.drawLine(x - 2f, headY, x + 2f, headY, paint)
            paint.style = Paint.Style.FILL
        }
        // Optional facial-hair style cues from the saved character look text.
        val faceStyle = lookDetails.lowercase()
        if (listOf("मूंछ", "मूँछ", "moustache", "mustache").any { faceStyle.contains(it) }) {
            paint.color = hairColor
            c.drawOval(x - 12f, headY + 5f, x - 1f, headY + 12f, paint)
            c.drawOval(x + 1f, headY + 5f, x + 12f, headY + 12f, paint)
        }
        if (listOf("दाढ़ी", "beard").any { faceStyle.contains(it) }) {
            paint.color = hairColor
            val beard = android.graphics.Path().apply {
                moveTo(x - 17f, headY + 10f)
                quadTo(x - 16f, headY + 28f, x, headY + 30f)
                quadTo(x + 16f, headY + 28f, x + 17f, headY + 10f)
                close()
            }
            c.drawPath(beard, paint)
            paint.color = Color.rgb(220, 157, 112)
            c.drawOval(x - 8f, headY + 8f, x + 8f, headY + 19f, paint)
        }
        paint.color = Color.rgb(220, 157, 112)
        val armLift = when (action) {
            "wave" -> -42f - abs(phase) * 9f
            "talk" -> -26f - abs(phase) * 12f
            "run" -> -12f + phase * 18f
            else -> -12f
        }
        paint.strokeWidth = 8f
        c.drawLine(x - 21f, bodyTop + 18f, x - 43f, bodyTop + 35f, paint)
        c.drawLine(x + 21f, bodyTop + 18f, x + 43f, bodyTop + armLift, paint)
        c.restore()
    }

    /** Draw lightweight scene objects from Hindi/English scene-description keywords. */
    private fun drawSceneProps(c: Canvas, hh: Float) {
        val text = description.lowercase()
        fun has(vararg words: String) = words.any { text.contains(it) }
        if (has("मेज", "टेबल", "table", "desk")) {
            paint.color = Color.rgb(132, 83, 48)
            c.drawRect(65f, hh - 118f, 190f, hh - 108f, paint)
            c.drawRect(78f, hh - 108f, 88f, hh - 43f, paint)
            c.drawRect(167f, hh - 108f, 177f, hh - 43f, paint)
        }
        if (has("कुर्सी", "chair")) {
            paint.color = Color.rgb(145, 91, 53)
            c.drawRoundRect(500f, hh - 120f, 555f, hh - 112f, 4f, 4f, paint)
            c.drawRect(505f, hh - 150f, 513f, hh - 112f, paint)
            c.drawRect(505f, hh - 112f, 513f, hh - 43f, paint)
            c.drawRect(545f, hh - 112f, 553f, hh - 43f, paint)
        }
        if (has("दरवाजा", "दरवाज़ा", "door")) {
            paint.color = Color.rgb(112, 72, 48)
            c.drawRoundRect(RectF(540f, 100f, 610f, hh - 42f), 5f, 5f, paint)
            paint.color = Color.rgb(224, 184, 102)
            c.drawCircle(594f, (hh + 58f) / 2f, 4f, paint)
        }
        if (has("खिड़की", "खिड़की", "window")) {
            paint.color = Color.rgb(244, 225, 170)
            c.drawRect(38f, 115f, 132f, 190f, paint)
            paint.color = Color.rgb(80, 126, 155)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 5f
            c.drawRect(38f, 115f, 132f, 190f, paint)
            c.drawLine(85f, 115f, 85f, 190f, paint)
            c.drawLine(38f, 152f, 132f, 152f, paint)
            paint.style = Paint.Style.FILL
        }
        if (has("कार", "गाड़ी", "गाड़ी", "car", "vehicle")) {
            paint.color = Color.rgb(58, 119, 183)
            c.drawRoundRect(RectF(390f, hh - 112f, 520f, hh - 68f), 14f, 14f, paint)
            paint.color = Color.rgb(177, 218, 232)
            c.drawRect(415f, hh - 105f, 485f, hh - 88f, paint)
            paint.color = Color.rgb(35, 42, 48)
            c.drawCircle(418f, hh - 66f, 11f, paint)
            c.drawCircle(492f, hh - 66f, 11f, paint)
        }
        if (has("फूल", "flower", "फूलों")) {
            for (i in 0..2) {
                val x = 225f + i * 42f
                paint.color = Color.rgb(48, 132, 65)
                c.drawRect(x - 2f, hh - 78f, x + 2f, hh - 43f, paint)
                paint.color = if (i % 2 == 0) Color.rgb(230, 91, 126) else Color.rgb(246, 190, 65)
                c.drawCircle(x, hh - 84f, 8f, paint)
                c.drawCircle(x - 7f, hh - 78f, 6f, paint)
                c.drawCircle(x + 7f, hh - 78f, 6f, paint)
            }
        }
        if (has("बेंच", "bench")) {
            paint.color = Color.rgb(130, 83, 48)
            c.drawRoundRect(RectF(220f, hh - 105f, 350f, hh - 96f), 4f, 4f, paint)
            c.drawRect(232f, hh - 96f, 240f, hh - 43f, paint)
            c.drawRect(330f, hh - 96f, 338f, hh - 43f, paint)
        }
    }

    /** Lightweight nature/environment cues from the scene description. */
    private fun drawEnvironmentCues(c: Canvas, hh: Float) {
        val text = description.lowercase()
        fun has(vararg words: String) = words.any { text.contains(it) }
        if (has("पेड़", "पेड़", "वृक्ष", "tree")) {
            // Gentle wind sway: rotate the complete tree around its trunk base.
            val sway = if (playing) sin(frame * 0.045f) * 3.5f else 0f
            c.save()
            c.rotate(sway, 578f, hh - 42f)
            paint.color = Color.rgb(112, 76, 48)
            c.drawRoundRect(RectF(570f, hh - 190f, 586f, hh - 42f), 5f, 5f, paint)
            paint.color = Color.rgb(56, 135, 76)
            c.drawCircle(578f, hh - 210f, 42f, paint)
            c.drawCircle(550f, hh - 185f, 29f, paint)
            c.drawCircle(607f, hh - 183f, 30f, paint)
            c.restore()
        }
        if (has("हवा", "हवा चल", "तेज हवा", "पवन", "wind", "breeze", "windy")) {
            // Small moving wind strokes make the cue visible without heavy effects.
            paint.color = Color.argb(150, 235, 245, 250)
            paint.strokeWidth = 2.2f
            val drift = if (playing) (frame * 2.2f) % 700f else 0f
            for (i in 0..3) {
                val x = ((i * 175f + drift) % 700f) - 55f
                val y = 150f + i * 42f
                c.drawLine(x, y, x + 38f, y - 5f, paint)
                c.drawLine(x + 38f, y - 5f, x + 52f, y - 2f, paint)
            }
        }
        if (has("पहाड़", "पहाड़", "पर्वत", "mountain")) {
            paint.color = Color.rgb(116, 132, 145)
            val path = Path().apply {
                moveTo(265f, hh - 42f); lineTo(365f, 125f); lineTo(465f, hh - 42f); close()
            }
            c.drawPath(path, paint)
            paint.color = Color.rgb(235, 239, 240)
            val snow = Path().apply {
                moveTo(335f, 165f); lineTo(365f, 125f); lineTo(395f, 165f); lineTo(380f, 157f); lineTo(367f, 170f); lineTo(352f, 157f); close()
            }
            c.drawPath(snow, paint)
        }
        if (has("बादल", "बादल छाए", "cloud")) {
            paint.color = Color.rgb(238, 242, 246)
            c.drawCircle(175f, 105f, 24f, paint)
            c.drawCircle(202f, 91f, 31f, paint)
            c.drawCircle(232f, 108f, 23f, paint)
            c.drawRoundRect(RectF(155f, 105f, 250f, 126f), 12f, 12f, paint)
        }
        if (has("सूरज", "धूप", "sun", "sunny")) {
            paint.color = Color.rgb(247, 192, 63)
            c.drawCircle(535f, 105f, 28f, paint)
            for (i in 0..7) {
                val a = i * (Math.PI / 4.0)
                val x1 = 535f + (36f * kotlin.math.cos(a)).toFloat()
                val y1 = 105f + (36f * kotlin.math.sin(a)).toFloat()
                val x2 = 535f + (49f * kotlin.math.cos(a)).toFloat()
                val y2 = 105f + (49f * kotlin.math.sin(a)).toFloat()
                c.drawLine(x1, y1, x2, y2, paint)
            }
        }
        if (has("नदी", "तालाब", "झील", "river", "pond", "lake")) {
            paint.color = Color.rgb(76, 151, 190)
            c.drawRoundRect(RectF(0f, hh - 76f, 640f, hh - 42f), 10f, 10f, paint)
            paint.color = Color.rgb(194, 226, 239)
            c.drawLine(45f, hh - 64f, 145f, hh - 64f, paint)
            c.drawLine(260f, hh - 54f, 375f, hh - 54f, paint)
            c.drawLine(455f, hh - 67f, 570f, hh - 67f, paint)
        }
    }

    private fun drawWeatherCues(c: Canvas, hh: Float) {
        val text = description.lowercase()
        fun has(vararg words: String) = words.any { text.contains(it) }
        if (has("बारिश", "वर्षा", "बरसात", "rain", "rainy")) {
            paint.color = Color.rgb(91, 157, 205)
            for (i in 0..10) {
                val x = 48f + i * 53f
                val y = 145f + (i % 3) * 38f
                c.drawLine(x, y, x - 13f, y + 31f, paint)
            }
        }
        if (has("बर्फ", "हिमपात", "snow", "snowfall")) {
            paint.color = Color.rgb(248, 250, 255)
            for (i in 0..17) {
                val x = 30f + ((i * 79) % 590)
                val y = 65f + ((i * 47) % 210)
                c.drawCircle(x, y, 3f + (i % 3), paint)
            }
        }
        if (has("कोहरा", "धुंध", "fog", "mist")) {
            paint.color = Color.argb(105, 225, 232, 236)
            c.drawRoundRect(RectF(0f, hh - 175f, 640f, hh - 145f), 15f, 15f, paint)
            c.drawRoundRect(RectF(0f, hh - 112f, 640f, hh - 82f), 15f, 15f, paint)
        }
    }

    private fun drawRabbit(c: Canvas, x: Float, floor: Float, bob: Float) {
        val hop = abs(bob) * 1.8f
        paint.color = Color.rgb(242, 240, 229)
        c.drawOval(x - 29f, floor - 55f - hop, x + 29f, floor - 8f - hop, paint)
        c.drawOval(x - 20f, floor - 95f - hop, x + 20f, floor - 55f - hop, paint)
        c.drawOval(x - 18f, floor - 145f - hop, x - 5f, floor - 83f - hop, paint)
        c.drawOval(x + 5f, floor - 145f - hop, x + 18f, floor - 83f - hop, paint)
        paint.color = Color.rgb(25, 25, 25)
        c.drawCircle(x - 7f, floor - 78f - hop, 2.5f, paint)
        c.drawCircle(x + 7f, floor - 78f - hop, 2.5f, paint)
    }
}
