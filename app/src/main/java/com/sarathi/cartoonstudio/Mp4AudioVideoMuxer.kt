package com.sarathi.cartoonstudio

import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import java.io.File
import java.nio.ByteBuffer

/**
 * Combines an already-rendered video-only MP4 with an AAC audio-only M4A.
 *
 * Both sources must start at timestamp zero and use compatible timelines.
 * This isolated helper is not yet connected to StoryboardVideoExporter.
 */
object Mp4AudioVideoMuxer {
    private data class SampleSource(
        val extractor: MediaExtractor,
        val outputTrack: Int,
        val buffer: ByteBuffer,
        val info: MediaCodec.BufferInfo,
        var hasSample: Boolean
    )

    fun mux(videoMp4: File, audioM4a: File, outputMp4: File): Boolean {
        if (!videoMp4.isFile || videoMp4.length() <= 0L ||
            !audioM4a.isFile || audioM4a.length() <= 0L) return false

        val videoExtractor = MediaExtractor()
        val audioExtractor = MediaExtractor()
        var muxer: MediaMuxer? = null
        var muxerStarted = false
        var success = false

        try {
            videoExtractor.setDataSource(videoMp4.absolutePath)
            audioExtractor.setDataSource(audioM4a.absolutePath)

            val videoInputTrack = findTrack(videoExtractor, "video/")
            val audioInputTrack = findTrack(audioExtractor, "audio/")
            if (videoInputTrack < 0 || audioInputTrack < 0) return false

            videoExtractor.selectTrack(videoInputTrack)
            audioExtractor.selectTrack(audioInputTrack)

            outputMp4.parentFile?.let {
                if (!it.exists() && !it.mkdirs()) return false
            }
            if (outputMp4.exists() && !outputMp4.delete()) return false

            muxer = MediaMuxer(outputMp4.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            val videoOutputTrack = muxer!!.addTrack(videoExtractor.getTrackFormat(videoInputTrack))
            val audioOutputTrack = muxer!!.addTrack(audioExtractor.getTrackFormat(audioInputTrack))
            muxer!!.start()
            muxerStarted = true

            val videoSource = SampleSource(
                videoExtractor, videoOutputTrack, ByteBuffer.allocate(4 * 1024 * 1024),
                MediaCodec.BufferInfo(), videoExtractor.sampleTime >= 0L
            )
            val audioSource = SampleSource(
                audioExtractor, audioOutputTrack, ByteBuffer.allocate(256 * 1024),
                MediaCodec.BufferInfo(), audioExtractor.sampleTime >= 0L
            )

            while (videoSource.hasSample || audioSource.hasSample) {
                val source = when {
                    !audioSource.hasSample -> videoSource
                    !videoSource.hasSample -> audioSource
                    videoExtractor.sampleTime <= audioExtractor.sampleTime -> videoSource
                    else -> audioSource
                }
                source.buffer.clear()
                val size = source.extractor.readSampleData(source.buffer, 0)
                if (size < 0) {
                    source.hasSample = false
                    continue
                }
                source.info.set(
                    0,
                    size,
                    source.extractor.sampleTime.coerceAtLeast(0L),
                    source.extractor.sampleFlags
                )
                source.buffer.position(0)
                source.buffer.limit(size)
                muxer!!.writeSampleData(source.outputTrack, source.buffer, source.info)
                source.hasSample = source.extractor.advance()
            }
            success = outputMp4.isFile && outputMp4.length() > 0L
        } catch (_: Exception) {
            success = false
        } finally {
            try { if (muxerStarted) muxer?.stop() } catch (_: Exception) { }
            try { muxer?.release() } catch (_: Exception) { }
            try { videoExtractor.release() } catch (_: Exception) { }
            try { audioExtractor.release() } catch (_: Exception) { }
            if (!success) try { outputMp4.delete() } catch (_: Exception) { }
        }
        return success
    }

    private fun findTrack(extractor: MediaExtractor, mimePrefix: String): Int {
        for (index in 0 until extractor.trackCount) {
            val mime = extractor.getTrackFormat(index).getString(MediaFormat.KEY_MIME).orEmpty()
            if (mime.startsWith(mimePrefix)) return index
        }
        return -1
    }
}
