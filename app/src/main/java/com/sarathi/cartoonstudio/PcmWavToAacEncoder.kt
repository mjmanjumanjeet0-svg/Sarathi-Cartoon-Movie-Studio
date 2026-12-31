package com.sarathi.cartoonstudio

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import java.io.File
import java.io.RandomAccessFile

/**
 * Converts a PCM16 WAV file created by Android TTS into an AAC-LC M4A file.
 *
 * Supports standard little-endian RIFF/WAVE PCM with one or two channels.
 * This helper is not yet connected to the storyboard export/remux pipeline.
 */
object PcmWavToAacEncoder {
    private const val MIME = "audio/mp4a-latm"
    private const val TIMEOUT_US = 10_000L

    private data class WavInfo(
        val dataOffset: Long,
        val dataSize: Long,
        val sampleRate: Int,
        val channels: Int,
        val bitsPerSample: Int
    )

    fun encode(inputWav: File, outputM4a: File): Boolean {
        if (!inputWav.isFile || inputWav.length() < 44L) return false
        var codec: MediaCodec? = null
        var muxer: MediaMuxer? = null
        var muxerStarted = false
        var trackIndex = -1
        var success = false

        try {
            val wav = parseWav(inputWav) ?: return false
            if (wav.bitsPerSample != 16 || wav.channels !in 1..2 ||
                wav.sampleRate !in 8_000..48_000 || wav.dataSize <= 0L) return false

            val bytesPerFrame = wav.channels * 2
            val alignedDataSize = wav.dataSize - (wav.dataSize % bytesPerFrame)
            if (alignedDataSize <= 0L) return false

            outputM4a.parentFile?.let {
                if (!it.exists() && !it.mkdirs()) return false
            }
            if (outputM4a.exists() && !outputM4a.delete()) return false

            val format = MediaFormat.createAudioFormat(MIME, wav.sampleRate, wav.channels).apply {
                setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                setInteger(MediaFormat.KEY_BIT_RATE, 96_000)
                setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16_384)
            }
            codec = MediaCodec.createEncoderByType(MIME)
            codec!!.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            codec!!.start()
            muxer = MediaMuxer(outputM4a.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

            RandomAccessFile(inputWav, "r").use { wavFile ->
                wavFile.seek(wav.dataOffset)
                val info = MediaCodec.BufferInfo()
                var bytesQueued = 0L
                var inputEosQueued = false
                var outputEosSeen = false

                while (!outputEosSeen) {
                    if (!inputEosQueued && bytesQueued < alignedDataSize) {
                        val inputIndex = codec!!.dequeueInputBuffer(TIMEOUT_US)
                        if (inputIndex >= 0) {
                            val inputBuffer = codec!!.getInputBuffer(inputIndex)
                                ?: throw IllegalStateException("AAC input buffer unavailable")
                            inputBuffer.clear()
                            val remaining = (alignedDataSize - bytesQueued).coerceAtMost(inputBuffer.remaining().toLong()).toInt()
                            val alignedCount = remaining - (remaining % bytesPerFrame)
                            if (alignedCount > 0) {
                                val pcm = ByteArray(alignedCount)
                                wavFile.readFully(pcm)
                                inputBuffer.put(pcm)
                                val framesQueued = alignedCount / bytesPerFrame
                                val ptsUs = (bytesQueued / bytesPerFrame) * 1_000_000L / wav.sampleRate
                                codec!!.queueInputBuffer(inputIndex, 0, alignedCount, ptsUs, 0)
                                bytesQueued += alignedCount.toLong()
                            } else {
                                codec!!.queueInputBuffer(inputIndex, 0, 0, 0L, 0)
                            }
                        }
                    }

                    if (!inputEosQueued && bytesQueued >= alignedDataSize) {
                        val inputIndex = codec!!.dequeueInputBuffer(TIMEOUT_US)
                        if (inputIndex >= 0) {
                            val ptsUs = (bytesQueued / bytesPerFrame) * 1_000_000L / wav.sampleRate
                            codec!!.queueInputBuffer(inputIndex, 0, 0, ptsUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputEosQueued = true
                        }
                    }

                    val outputIndex = codec!!.dequeueOutputBuffer(info, TIMEOUT_US)
                    when {
                        outputIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            if (muxerStarted) throw IllegalStateException("AAC output format changed twice")
                            trackIndex = muxer!!.addTrack(codec!!.outputFormat)
                            muxer!!.start()
                            muxerStarted = true
                        }
                        outputIndex >= 0 -> {
                            val outputBuffer = codec!!.getOutputBuffer(outputIndex)
                            if (outputBuffer != null && info.size > 0 && muxerStarted &&
                                (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                                outputBuffer.position(info.offset)
                                outputBuffer.limit(info.offset + info.size)
                                muxer!!.writeSampleData(trackIndex, outputBuffer, info)
                            }
                            if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                                outputEosSeen = true
                            }
                            codec!!.releaseOutputBuffer(outputIndex, false)
                        }
                    }
                }
            }
            success = muxerStarted && outputM4a.isFile && outputM4a.length() > 0L
        } catch (_: Exception) {
            success = false
        } finally {
            try { codec?.stop() } catch (_: Exception) { }
            try { codec?.release() } catch (_: Exception) { }
            try { if (muxerStarted) muxer?.stop() } catch (_: Exception) { }
            try { muxer?.release() } catch (_: Exception) { }
            if (!success) try { outputM4a.delete() } catch (_: Exception) { }
        }
        return success
    }

    private fun parseWav(file: File): WavInfo? {
        try {
            RandomAccessFile(file, "r").use { raf ->
                if (readAscii(raf, 4) != "RIFF") return null
                raf.readInt() // RIFF size
                if (readAscii(raf, 4) != "WAVE") return null

                var formatCode = -1
                var channels = 0
                var sampleRate = 0
                var bitsPerSample = 0
                var dataOffset = -1L
                var dataSize = 0L

                while (raf.filePointer + 8L <= raf.length()) {
                    val chunkId = readAscii(raf, 4)
                    val chunkSize = (Integer.reverseBytes(raf.readInt()).toLong() and 0xffffffffL)
                    val chunkStart = raf.filePointer
                    if (chunkSize > raf.length() - chunkStart) return null

                    when (chunkId) {
                        "fmt " -> {
                            if (chunkSize < 16L) return null
                            formatCode = readU16LE(raf)
                            channels = readU16LE(raf)
                            sampleRate = readIntLE(raf)
                            raf.skipBytes(6) // byte rate + block align
                            bitsPerSample = readU16LE(raf)
                        }
                        "data" -> {
                            dataOffset = chunkStart
                            dataSize = chunkSize
                        }
                    }
                    raf.seek(chunkStart + chunkSize + (chunkSize and 1L))
                    if (formatCode == 1 && dataOffset >= 0L) break
                }

                if (formatCode != 1 || dataOffset < 0L) return null
                return WavInfo(dataOffset, dataSize, sampleRate, channels, bitsPerSample)
            }
        } catch (_: Exception) {
            return null
        }
    }

    private fun readAscii(raf: RandomAccessFile, count: Int): String {
        val bytes = ByteArray(count)
        raf.readFully(bytes)
        return String(bytes, Charsets.US_ASCII)
    }

    private fun readU16LE(raf: RandomAccessFile): Int {
        val a = raf.read()
        val b = raf.read()
        if (a < 0 || b < 0) throw IllegalStateException("Unexpected WAV end")
        return a or (b shl 8)
    }

    private fun readIntLE(raf: RandomAccessFile): Int {
        val a = readU16LE(raf)
        val b = readU16LE(raf)
        return a or (b shl 16)
    }
}
