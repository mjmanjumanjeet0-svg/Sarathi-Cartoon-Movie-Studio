package com.sarathi.cartoonstudio

import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import kotlin.math.abs
import android.os.Build
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.view.Surface
import org.json.JSONArray
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.CancellationException
import kotlin.math.sin

/**
 * Offline procedural cartoon preview renderer.
 * It creates moving vector cartoon scenes on-device; it is NOT a generative AI video model.
 */
object StoryboardVideoExporter {
    data class Result(val uri: Uri?, val file: File?)

    private data class AvatarLook(val name: String, val wardrobe: String, val colorPalette: String)
    private data class Scene(val title: String, val description: String, val dialogues: List<String>, val hasRabbit: Boolean, val location: String, val characters: List<AvatarLook>, val durationSeconds: Int)

    fun export(context: Context, scenes: JSONArray, characters: JSONArray = JSONArray(), onProgress: ((Int, Int) -> Unit)? = null, shouldCancel: (() -> Boolean)? = null, callback: (Result?, String?) -> Unit) {
        Thread {
            var codec: MediaCodec? = null
            var muxer: MediaMuxer? = null
            var surface: Surface? = null
            var outputFile: File? = null
            var outputUri: Uri? = null
            var outputPfd: ParcelFileDescriptor? = null
            var muxerStarted = false
            var muxerTrack = -1
            try {
                val width = 1280
                val height = 720
                val fps = 24
                val sceneData = ArrayList<Scene>()
                for (i in 0 until scenes.length()) {
                    val item = scenes.optJSONObject(i) ?: continue
                    val description = item.optString("description")
                    val dialogueArray = item.optJSONArray("dialogues")
                    val dialogueLines = mutableListOf<String>()
                    if (dialogueArray != null) {
                        for (dialogueIndex in 0 until dialogueArray.length()) {
                            val entry = dialogueArray.optJSONObject(dialogueIndex) ?: continue
                            val speaker = entry.optString("speaker", "पात्र").trim().ifBlank { "पात्र" }
                            val words = entry.optString("text").trim()
                            if (words.isNotBlank()) dialogueLines.add("$speaker: $words")
                        }
                    }
                    val location = when {
                        listOf("जंगल", "वन", "forest", "पेड़").any { description.contains(it, true) } -> "forest"
                        listOf("घर", "कमरा", "house", "room").any { description.contains(it, true) } -> "home"
                        listOf("नदी", "तालाब", "समुद्र", "river", "pond", "sea").any { description.contains(it, true) } -> "water"
                        listOf("शहर", "बाजार", "city", "market").any { description.contains(it, true) } -> "city"
                        else -> "meadow"
                    }
                    val assigned = item.optJSONArray("characterNames") ?: JSONArray()
                    val wantedNames = ArrayList<String>()
                    for (nameIndex in 0 until assigned.length()) {
                        val name = assigned.optString(nameIndex).trim()
                        if (name.isNotBlank() && !wantedNames.contains(name)) wantedNames.add(name)
                    }
                    if (dialogueArray != null) {
                        for (dialogueIndex in 0 until dialogueArray.length()) {
                            val speaker = dialogueArray.optJSONObject(dialogueIndex)?.optString("speaker").orEmpty().trim()
                            if (speaker.isNotBlank() && !wantedNames.contains(speaker)) wantedNames.add(speaker)
                        }
                    }
                    val looks = wantedNames.take(3).map { wantedName ->
                        var savedCharacter: org.json.JSONObject? = null
                        for (characterIndex in 0 until characters.length()) {
                            val candidate = characters.optJSONObject(characterIndex) ?: continue
                            if (candidate.optString("name").trim() == wantedName) { savedCharacter = candidate; break }
                        }
                        AvatarLook(wantedName, savedCharacter?.optString("wardrobe").orEmpty(),
                            savedCharacter?.optString("colorPalette").orEmpty())
                    }
                    sceneData.add(Scene(item.optString("title", "सीन ${i + 1}"), description, dialogueLines,
                        listOf("खरगोश", "rabbit", "hare").any { description.contains(it, true) }, location, looks, item.optInt("plannedDurationSeconds", item.optInt("durationSeconds", 4)).coerceIn(1, 600)))
                }
                if (sceneData.isEmpty()) throw IllegalArgumentException("वीडियो बनाने के लिए पहले कम-से-कम एक सीन जोड़ें।")

                val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                if (Build.VERSION.SDK_INT >= 29) {
                    val values = ContentValues().apply {
                        put(MediaStore.Video.Media.DISPLAY_NAME, "Sarathi_Cartoon_Animation_$stamp.mp4")
                        put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                        put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/Sarathi Cartoon Studio")
                    }
                    outputUri = context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                        ?: throw IllegalStateException("फोन में वीडियो फाइल बनाने की जगह नहीं मिली।")
                    outputPfd = context.contentResolver.openFileDescriptor(outputUri, "w")
                        ?: throw IllegalStateException("वीडियो फाइल खुल नहीं सकी।")
                    muxer = MediaMuxer(outputPfd!!.fileDescriptor, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
                } else {
                    val dir = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES)
                        ?: throw IllegalStateException("फोन में वीडियो सेव करने की जगह नहीं मिली।")
                    if (!dir.exists()) dir.mkdirs()
                    outputFile = File(dir, "Sarathi_Cartoon_Animation_$stamp.mp4")
                    muxer = MediaMuxer(outputFile!!.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
                }

                val format = MediaFormat.createVideoFormat("video/avc", width, height).apply {
                    setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                    setInteger(MediaFormat.KEY_BIT_RATE, 3_000_000)
                    setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                    setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2)
                }
                codec = MediaCodec.createEncoderByType("video/avc")
                codec!!.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                surface = codec!!.createInputSurface()
                codec!!.start()

                val totalFrames = sceneData.sumOf { fps.toLong() * it.durationSeconds.toLong() }.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                val info = MediaCodec.BufferInfo()
                var frameCount = 0
                for (sceneIndex in sceneData.indices) {
                    val scene = sceneData[sceneIndex]
                    val framesPerScene = fps * scene.durationSeconds
                    for (frame in 0 until framesPerScene) {
                        if (shouldCancel?.invoke() == true) throw CancellationException("एक्सपोर्ट रद्द किया गया।")
                        val canvas = surface!!.lockCanvas(null)
                        try {
                            drawAnimatedScene(canvas, width, height, scene, sceneIndex, frame, framesPerScene)
                        } finally {
                            surface!!.unlockCanvasAndPost(canvas)
                        }
                        frameCount++
                        if (frameCount % fps == 0 || frameCount == totalFrames) onProgress?.invoke(frameCount, totalFrames)
                        drain(codec!!, muxer!!, info, { track, started ->
                            muxerTrack = track
                            muxerStarted = started
                        }, muxerTrack, muxerStarted)
                        Thread.sleep(1000L / fps)
                    }
                }
                codec!!.signalEndOfInputStream()
                var ended = false
                val deadline = System.currentTimeMillis() + 20000L
                while (!ended && System.currentTimeMillis() < deadline) {
                    if (shouldCancel?.invoke() == true) throw CancellationException("एक्सपोर्ट रद्द किया गया।")
                    val status = codec!!.dequeueOutputBuffer(info, 10000)
                    when {
                        status == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            if (muxerStarted) throw IllegalStateException("वीडियो ट्रैक दोबारा बदला।")
                            muxerTrack = muxer!!.addTrack(codec!!.outputFormat)
                            muxer!!.start()
                            muxerStarted = true
                        }
                        status >= 0 -> {
                            val buffer = codec!!.getOutputBuffer(status)
                            if (buffer != null && info.size > 0 && muxerStarted) {
                                buffer.position(info.offset)
                                buffer.limit(info.offset + info.size)
                                muxer!!.writeSampleData(muxerTrack, buffer, info)
                            }
                            if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) ended = true
                            codec!!.releaseOutputBuffer(status, false)
                        }
                    }
                }
                if (!ended || !muxerStarted || frameCount == 0) throw IllegalStateException("वीडियो रेंडर पूरा नहीं हो सका।")
                codec!!.stop(); codec!!.release(); codec = null
                surface!!.release(); surface = null
                muxer!!.stop(); muxer!!.release(); muxer = null
                try { outputPfd?.fileDescriptor?.sync() } catch (_: Exception) { }
                try { outputPfd?.close() } catch (_: Exception) { }
                outputPfd = null
                callback(Result(outputUri, outputFile), null)
            } catch (e: Exception) {
                try { codec?.stop() } catch (_: Exception) { }
                try { codec?.release() } catch (_: Exception) { }
                try { surface?.release() } catch (_: Exception) { }
                try { if (muxerStarted) muxer?.stop() } catch (_: Exception) { }
                try { muxer?.release() } catch (_: Exception) { }
                try { outputPfd?.close() } catch (_: Exception) { }
                if (outputUri != null) try { context.contentResolver.delete(outputUri!!, null, null) } catch (_: Exception) { }
                outputFile?.delete()
                callback(null, e.message ?: "वीडियो बनाते समय समस्या आई।")
            }
        }.start()
    }

    private fun drain(codec: MediaCodec, muxer: MediaMuxer, info: MediaCodec.BufferInfo,
        update: (Int, Boolean) -> Unit, existingTrack: Int, existingStarted: Boolean) {
        var track = existingTrack
        var started = existingStarted
        while (true) {
            val status = codec.dequeueOutputBuffer(info, 0)
            when {
                status == MediaCodec.INFO_TRY_AGAIN_LATER -> return
                status == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> if (!started) {
                    track = muxer.addTrack(codec.outputFormat); muxer.start(); started = true
                    update(track, started)
                }
                status >= 0 -> {
                    val buffer = codec.getOutputBuffer(status)
                    if (buffer != null && info.size > 0 && started) {
                        buffer.position(info.offset); buffer.limit(info.offset + info.size)
                        muxer.writeSampleData(track, buffer, info)
                    }
                    codec.releaseOutputBuffer(status, false)
                }
            }
        }
    }

    private fun p(color: Int, width: Float = 0f, style: Paint.Style = Paint.Style.FILL) =
        Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; strokeWidth = width; this.style = style; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }

    private fun drawAnimatedScene(c: Canvas, w: Int, h: Int, s: Scene, sceneIndex: Int, frame: Int, total: Int) {
        val t = frame.toFloat() / total
        val bob = sin(frame * 0.32f) * 7f
        val walk = sin(frame * 0.16f) * 34f
        val sky = when (s.location) {
            "water" -> Color.rgb(135, 205, 235)
            "city" -> Color.rgb(175, 205, 230)
            else -> Color.rgb(139, 205, 240)
        }
        c.drawColor(sky)
        c.drawCircle(1080f - t * 110f, 112f, 54f, p(Color.rgb(255, 218, 103)))
        when (s.location) {
            "forest" -> {
                for (i in 0..7) {
                    val x = 35f + i * 175f
                    c.drawRect(x + 55, 265f, x + 88, 580f, p(Color.rgb(112, 75, 48)))
                    c.drawCircle(x + 70, 240f, 105f, p(if (i % 2 == 0) Color.rgb(48, 143, 85) else Color.rgb(61, 158, 92)))
                    c.drawCircle(x + 28, 275f, 58f, p(Color.rgb(66, 166, 96)))
                }
            }
            "city" -> for (i in 0..6) {
                val x = i * 190f
                c.drawRect(x.toFloat(), 230f - (i % 3) * 35f, x + 145f, 565f, p(Color.rgb(126, 151, 174)))
                for (r in 0..2) for (col in 0..1) c.drawRect(x + 25 + col * 62f, 270f + r * 85f, x + 52 + col * 62f, 310f + r * 85f, p(Color.rgb(255, 225, 145)))
            }
            "water" -> {
                c.drawRect(0f, 390f, w.toFloat(), 620f, p(Color.rgb(54, 157, 205)))
                for (i in 0..5) c.drawOval(80f + i * 205f, 430f + (i % 2) * 65f, 190f + i * 205f, 444f + (i % 2) * 65f, p(Color.rgb(170, 226, 242), 5f, Paint.Style.STROKE))
            }
            "home" -> {
                c.drawRect(0f, 260f, w.toFloat(), 620f, p(Color.rgb(224, 193, 148)))
                val roof = Path().apply { moveTo(390f, 300f); lineTo(640f, 115f); lineTo(890f, 300f); close() }
                c.drawPath(roof, p(Color.rgb(155, 70, 59)))
                c.drawRect(435f, 300f, 845f, 600f, p(Color.rgb(242, 220, 184)))
                c.drawRect(590f, 410f, 690f, 600f, p(Color.rgb(119, 78, 51)))
            }
        }
        c.drawRect(0f, 560f, w.toFloat(), h.toFloat(), p(if (s.location == "water") Color.rgb(80, 151, 83) else Color.rgb(82, 166, 87)))
        for (i in 0..18) {
            val x = (i * 79f + (frame * 2f) % 79f)
            c.drawLine(x, 590f, x - 7f, 575f, p(Color.rgb(45, 126, 67), 3f))
        }

        val avatarLooks = if (s.characters.isEmpty()) listOf(AvatarLook("पात्र", "", "")) else s.characters
        val positions = listOf(430f, 650f, 870f)
        avatarLooks.forEachIndexed { index, look ->
            val x = positions[index]
            val shirtColor = when {
                look.colorPalette.contains("नीला") || look.colorPalette.contains("blue", true) -> Color.rgb(55, 105, 190)
                look.colorPalette.contains("हरा") || look.colorPalette.contains("green", true) -> Color.rgb(55, 145, 85)
                look.colorPalette.contains("पीला") || look.colorPalette.contains("yellow", true) -> Color.rgb(225, 180, 45)
                look.colorPalette.contains("लाल") || look.colorPalette.contains("red", true) -> Color.rgb(190, 55, 55)
                look.colorPalette.contains("काला") || look.colorPalette.contains("black", true) -> Color.rgb(48, 48, 55)
                look.colorPalette.contains("सफेद") || look.colorPalette.contains("white", true) -> Color.rgb(235, 235, 225)
                else -> Color.rgb(221, 69, 61)
            }
            drawStyledAvatar(c, x + walk * (index - 1), 535f + bob, frame, shirtColor, look.wardrobe, look.name)
            val namePaint = p(Color.WHITE).apply { textSize = 19f; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
            c.drawText(look.name.take(18), x, 345f, namePaint)
        }
        if (s.hasRabbit) drawRabbit(c, 1030f - walk * 0.2f, 548f + sin(frame * 0.4f) * 5f, frame)
        else if (avatarLooks.size == 1 && (s.description.contains("मीरा") || s.description.contains("लड़की") || s.description.contains("girl", true))) {
            drawGirl(c, 875f - walk * 0.25f, 535f - bob * 0.6f, frame)
        }

        val panel = p(Color.argb(205, 12, 28, 36))
        c.drawRoundRect(RectF(35f, 28f, 1245f, 155f), 24f, 24f, panel)
        val titlePaint = p(Color.WHITE).apply { textSize = 31f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD) }
        c.drawText("सीन ${sceneIndex + 1}: ${s.title.take(52)}", 65f, 82f, titlePaint)
        val small = p(Color.WHITE).apply { textSize = 22f; typeface = Typeface.create("sans-serif", Typeface.NORMAL) }
        c.drawText(s.description.take(100), 65f, 125f, small)
        if (s.dialogues.isNotEmpty()) {
            // Divide this scene's full timeline across its dialogue entries; keep the final
            // caption visible for the remainder instead of cycling every four seconds.
            val framesPerDialogue = (total / s.dialogues.size).coerceAtLeast(1)
            val dialogueIndex = (frame / framesPerDialogue).coerceAtMost(s.dialogues.lastIndex)
            val visibleDialogue = s.dialogues[dialogueIndex].take(128)
            val firstLine = visibleDialogue.take(62)
            val secondLine = visibleDialogue.drop(62).take(62)
            c.drawRoundRect(RectF(90f, 590f, 1190f, 700f), 22f, 22f, p(Color.argb(230, 255, 255, 255)))
            val d = p(Color.rgb(30, 42, 35)).apply { textSize = 24f; typeface = Typeface.DEFAULT_BOLD }
            c.drawText(firstLine, 125f, 635f, d)
            if (secondLine.isNotBlank()) c.drawText(secondLine, 125f, 674f, d)
            c.drawRoundRect(RectF(610f + sin(frame * 0.5f) * 5f, 250f, 660f + sin(frame * 0.5f) * 5f, 270f), 10f, 10f, p(Color.WHITE))
        }
    }

    private fun drawStyledAvatar(c: Canvas, x: Float, y: Float, frame: Int, shirtColor: Int, wardrobe: String, characterName: String) {
        val skin = Color.rgb(229, 157, 105)
        val longHair = wardrobe.contains("long hair", true) || wardrobe.contains("लंबे बाल") || wardrobe.contains("लंबा बाल")
        val hat = wardrobe.contains("टोपी") || wardrobe.contains("hat", true) || wardrobe.contains("cap", true)
        val kurta = wardrobe.contains("कुर्ता") || wardrobe.contains("kurta", true)
        val dress = wardrobe.contains("फ्रॉक") || wardrobe.contains("dress", true) || wardrobe.contains("frock", true)
        val legSwing = sin(frame * 0.22f) * 14f
        val leftFootX = x - 27f + legSwing
        val rightFootX = x + 27f - legSwing
        c.drawLine(x - 18f, y - 45f, leftFootX, y - 4f, p(Color.rgb(42, 61, 105), 18f))
        c.drawLine(x + 18f, y - 45f, rightFootX, y - 4f, p(Color.rgb(42, 61, 105), 18f))
        // Draw distinct shoes after the legs so the feet remain readable in the final MP4.
        // The soles sit just above the ground band and follow the leg swing.
        val shoePaint = Color.rgb(38, 43, 52)
        c.drawRoundRect(RectF(leftFootX - 15f, y - 9f, leftFootX + 10f, y + 7f), 7f, 7f, p(shoePaint))
        c.drawRoundRect(RectF(rightFootX - 10f, y - 9f, rightFootX + 15f, y + 7f), 7f, 7f, p(shoePaint))
        c.drawLine(leftFootX - 10f, y + 4f, leftFootX + 5f, y + 4f, p(Color.rgb(205, 205, 195), 2f))
        c.drawLine(rightFootX - 5f, y + 4f, rightFootX + 10f, y + 4f, p(Color.rgb(205, 205, 195), 2f))
        if (dress) {
            val skirt = Path().apply { moveTo(x - 48f, y - 155f); lineTo(x + 48f, y - 155f); lineTo(x + 76f, y - 42f); lineTo(x - 76f, y - 42f); close() }
            c.drawPath(skirt, p(shirtColor))
        } else {
            val torso = if (kurta) RectF(x - 52f, y - 165f, x + 52f, y - 38f) else RectF(x - 58f, y - 160f, x + 58f, y - 35f)
            c.drawRoundRect(torso, 18f, 18f, p(shirtColor))
            if (kurta) c.drawLine(x, y - 155f, x, y - 43f, p(Color.rgb(245, 225, 185), 3f))
        }
        c.drawLine(x - 42, y - 130, x - 84 + sin(frame * 0.18f) * 9f, y - 75f, p(skin, 15f))
        c.drawLine(x + 42, y - 130, x + 80 - sin(frame * 0.18f) * 9f, y - 82f, p(skin, 15f))
        val hairColor = if (wardrobe.contains("brown", true) || wardrobe.contains("भूरे बाल")) Color.rgb(105, 65, 42) else Color.rgb(49, 36, 31)
        val faceVariant = (characterName.hashCode().toLong().and(0x7fffffffL) % 3L).toInt()
        if (longHair) c.drawOval(x - 60f, y - 260f, x + 60f, y - 145f, p(hairColor))
        c.drawOval(x - (if (faceVariant == 1) 49f else 54f), y - 254f, x + (if (faceVariant == 1) 49f else 54f), y - 146f, p(skin))
        c.drawOval(x - 54f, y - 255f, x + 54f, y - 190f, p(hairColor))
        if (wardrobe.contains("घुंघराले") || wardrobe.contains("curly", true)) {
            for (curl in -2..2) c.drawCircle(x + curl * 20f, y - 250f + abs(curl) * 3f, 18f, p(hairColor))
        }
        if (wardrobe.contains("चोटी") || wardrobe.contains("ponytail", true)) {
            c.drawOval(x + 35f, y - 225f, x + 76f, y - 145f, p(hairColor))
        }
        if (hat) {
            c.drawRoundRect(RectF(x - 62f, y - 275f, x + 62f, y - 242f), 9f, 9f, p(Color.rgb(80, 60, 45)))
            c.drawRect(x - 48f, y - 295f, x + 48f, y - 270f, p(Color.rgb(80, 60, 45)))
        }
        val eyeGap = if (faceVariant == 2) 15f else 19f
        c.drawCircle(x - eyeGap, y - 202, 5f, p(Color.BLACK))
        c.drawCircle(x + eyeGap, y - 202, 5f, p(Color.BLACK))
        if (wardrobe.contains("चश्मा") || wardrobe.contains("glasses", true)) {
            c.drawCircle(x - eyeGap, y - 202, 13f, p(Color.rgb(35, 45, 52), 3f, Paint.Style.STROKE))
            c.drawCircle(x + eyeGap, y - 202, 13f, p(Color.rgb(35, 45, 52), 3f, Paint.Style.STROKE))
            c.drawLine(x - 2f, y - 202f, x + 2f, y - 202f, p(Color.rgb(35, 45, 52), 3f))
        }
        if (wardrobe.contains("दाढ़ी") || wardrobe.contains("beard", true)) {
            c.drawOval(x - 32f, y - 184f, x + 32f, y - 155f, p(hairColor))
        }
        c.drawArc(x - 20, y - 194, x + 20, y - 168, 5f, 170f, false, p(Color.rgb(115, 48, 43), 4f, Paint.Style.STROKE))
    }

    private fun drawBoy(c: Canvas, x: Float, y: Float, frame: Int, skin: Int, shirtColor: Int) {
        val leg = sin(frame * 0.22f) * 19f
        c.drawLine(x - 18, y - 45, x - 27 + leg, y, p(Color.rgb(42, 61, 105), 19f))
        c.drawLine(x + 18, y - 45, x + 27 - leg, y, p(Color.rgb(42, 61, 105), 19f))
        c.drawOval(x - 58, y - 160, x + 58, y - 35, p(shirtColor))
        c.drawLine(x - 42, y - 130, x - 84 + sin(frame * 0.18f) * 9f, y - 75f, p(skin, 15f))
        c.drawLine(x + 42, y - 130, x + 80 - sin(frame * 0.18f) * 9f, y - 82f, p(skin, 15f))
        c.drawCircle(x, y - 200, 54f, p(skin))
        c.drawOval(x - 54, y - 255, x + 54, y - 190, p(Color.rgb(49, 36, 31)))
        c.drawCircle(x - 19, y - 202, 5f, p(Color.BLACK)); c.drawCircle(x + 19, y - 202, 5f, p(Color.BLACK))
        c.drawArc(x - 20, y - 194, x + 20, y - 168, 5f, 170f, false, p(Color.rgb(115, 48, 43), 4f, Paint.Style.STROKE))
    }

    private fun drawGirl(c: Canvas, x: Float, y: Float, frame: Int) {
        val skin = Color.rgb(218, 150, 105)
        c.drawLine(x - 16, y - 50, x - 22, y, p(Color.rgb(80, 62, 116), 17f))
        c.drawLine(x + 16, y - 50, x + 22, y, p(Color.rgb(80, 62, 116), 17f))
        c.drawOval(x - 48, y - 160, x + 48, y - 38, p(Color.rgb(236, 126, 163)))
        c.drawCircle(x, y - 200, 48f, p(skin))
        c.drawOval(x - 49, y - 250, x + 49, y - 185, p(Color.rgb(48, 35, 30)))
        c.drawCircle(x - 17, y - 202, 4f, p(Color.BLACK)); c.drawCircle(x + 17, y - 202, 4f, p(Color.BLACK))
        c.drawLine(x - 38, y - 130, x - 69, y - 82, p(skin, 13f))
        c.drawLine(x + 38, y - 130, x + 69, y - 82, p(skin, 13f))
    }

    private fun drawRabbit(c: Canvas, x: Float, y: Float, frame: Int) {
        val hop = kotlin.math.abs(sin(frame * 0.26f)) * 20f
        c.drawOval(x - 62, y - 118 - hop, x + 62, y - 15 - hop, p(Color.rgb(235, 235, 226)))
        c.drawOval(x - 40, y - 238 - hop, x + 40, y - 155 - hop, p(Color.rgb(244, 242, 232)))
        c.drawOval(x - 34, y - 320 - hop, x - 5, y - 205 - hop, p(Color.rgb(240, 239, 230)))
        c.drawOval(x + 5, y - 320 - hop, x + 34, y - 205 - hop, p(Color.rgb(240, 239, 230)))
        c.drawCircle(x - 14, y - 200 - hop, 5f, p(Color.rgb(25, 25, 25)))
        c.drawCircle(x + 14, y - 200 - hop, 5f, p(Color.rgb(25, 25, 25)))
        c.drawCircle(x, y - 180 - hop, 5f, p(Color.rgb(232, 120, 139)))
        c.drawCircle(x + 48, y - 40 - hop, 19f, p(Color.WHITE))
    }
}
