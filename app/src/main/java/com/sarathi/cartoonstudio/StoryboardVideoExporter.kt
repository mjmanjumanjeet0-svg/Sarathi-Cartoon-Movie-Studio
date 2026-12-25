package com.sarathi.cartoonstudio

import android.content.ContentValues
import android.content.Context
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.view.Surface
import org.json.JSONArray
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Creates a basic MP4 storyboard preview. It is not AI animation:
 * each scene is rendered as a readable title/description card.
 */
object StoryboardVideoExporter {
    data class Result(val uri: Uri?, val file: File?)

    fun export(context: Context, scenes: JSONArray, callback: (Result?, String?) -> Unit) {
        Thread {
            var codec: MediaCodec? = null
            var muxer: MediaMuxer? = null
            var surface: Surface? = null
            var outputFile: File? = null
            var outputUri: Uri? = null
            var muxerStarted = false
            var muxerTrack = -1
            var outputPfd: ParcelFileDescriptor? = null
            try {
                val width = 1280
                val height = 720
                val fps = 24
                val sceneData = ArrayList<Pair<String, String>>()
                for (i in 0 until scenes.length()) {
                    val scene = scenes.optJSONObject(i) ?: continue
                    sceneData.add(Pair(scene.optString("title", "सीन ${i + 1}"), scene.optString("description")))
                }
                if (sceneData.isEmpty()) throw IllegalArgumentException("वीडियो बनाने के लिए पहले कम-से-कम एक सीन जोड़ें।")

                val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                if (Build.VERSION.SDK_INT >= 29) {
                    val values = ContentValues().apply {
                        put(MediaStore.Video.Media.DISPLAY_NAME, "Sarathi_Storyboard_$stamp.mp4")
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
                    outputFile = File(dir, "Sarathi_Storyboard_$stamp.mp4")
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

                val info = MediaCodec.BufferInfo()
                var frameCount = 0
                val framesPerScene = fps * 3
                for (sceneIndex in sceneData.indices) {
                    val (title, description) = sceneData[sceneIndex]
                    for (frame in 0 until framesPerScene) {
                        val canvas = surface!!.lockCanvas(null)
                        try {
                            drawSceneCard(canvas, width, height, title, description, sceneIndex + 1, sceneData.size)
                        } finally {
                            surface!!.unlockCanvasAndPost(canvas)
                        }
                        frameCount++
                        drain(codec!!, muxer!!, info, false, { track, started ->
                            muxerTrack = track
                            muxerStarted = started
                        }, muxerTrack, muxerStarted)
                        Thread.sleep(1000L / fps)
                    }
                }
                codec!!.signalEndOfInputStream()
                var ended = false
                val deadline = System.currentTimeMillis() + 15000L
                while (!ended && System.currentTimeMillis() < deadline) {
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
                if (!ended) throw IllegalStateException("वीडियो रेंडर पूरा होने में समय अधिक लगा।")
                if (!muxerStarted || frameCount == 0) throw IllegalStateException("वीडियो फाइल तैयार नहीं हो सकी।")
                codec!!.stop()
                codec!!.release()
                codec = null
                surface!!.release()
                surface = null
                muxer!!.stop()
                muxer!!.release()
                muxer = null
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
                outputPfd = null
                if (outputUri != null) try { context.contentResolver.delete(outputUri!!, null, null) } catch (_: Exception) { }
                outputFile?.delete()
                callback(null, e.message ?: "वीडियो बनाते समय समस्या आई।")
            }
        }.start()
    }

    private fun drain(
        codec: MediaCodec,
        muxer: MediaMuxer,
        info: MediaCodec.BufferInfo,
        end: Boolean,
        update: (Int, Boolean) -> Unit,
        existingTrack: Int,
        existingStarted: Boolean
    ) {
        var track = existingTrack
        var started = existingStarted
        while (true) {
            val status = codec.dequeueOutputBuffer(info, 0)
            when {
                status == MediaCodec.INFO_TRY_AGAIN_LATER -> return
                status == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    if (!started) {
                        track = muxer.addTrack(codec.outputFormat)
                        muxer.start()
                        started = true
                        update(track, started)
                    }
                }
                status >= 0 -> {
                    val buffer = codec.getOutputBuffer(status)
                    if (buffer != null && info.size > 0 && started) {
                        buffer.position(info.offset)
                        buffer.limit(info.offset + info.size)
                        muxer.writeSampleData(track, buffer, info)
                    }
                    codec.releaseOutputBuffer(status, false)
                }
            }
        }
    }

    private fun drawSceneCard(canvas: Canvas, width: Int, height: Int, title: String, description: String, number: Int, total: Int) {
        canvas.drawColor(Color.rgb(18, 39, 32))
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(94, 190, 145); style = Paint.Style.FILL }
        canvas.drawRoundRect(70f, 65f, width - 70f, height - 65f, 34f, 34f, paint)
        paint.color = Color.WHITE
        paint.textSize = 28f
        paint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        canvas.drawText("SARATHI CARTOON MOVIE STUDIO", 115f, 145f, paint)
        paint.color = Color.rgb(220, 245, 231)
        paint.textSize = 25f
        canvas.drawText("सीन $number / $total", 115f, 205f, paint)
        paint.color = Color.WHITE
        paint.textSize = 54f
        paint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
        drawWrapped(canvas, title.ifBlank { "सीन $number" }, 115f, 300f, width - 230f, paint, 68f, 2)
        paint.textSize = 31f
        paint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        paint.color = Color.rgb(235, 245, 239)
        drawWrapped(canvas, description.ifBlank { "इस सीन का विवरण नहीं दिया गया।" }, 115f, 440f, width - 230f, paint, 45f, 4)
    }

    private fun drawWrapped(canvas: Canvas, text: String, x: Float, startY: Float, maxWidth: Float, paint: Paint, lineHeight: Float, maxLines: Int) {
        var y = startY
        var line = StringBuilder()
        var count = 0
        for (word in text.replace("\n", " ").split(Regex("\\s+"))) {
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(candidate) > maxWidth && line.isNotEmpty()) {
                canvas.drawText(line.toString(), x, y, paint)
                y += lineHeight
                count++
                line = StringBuilder(word)
                if (count >= maxLines) break
            } else {
                if (line.isNotEmpty()) line.append(' ')
                line.append(word)
            }
        }
        if (count < maxLines && line.isNotEmpty()) canvas.drawText(line.toString(), x, y, paint)
    }
}
