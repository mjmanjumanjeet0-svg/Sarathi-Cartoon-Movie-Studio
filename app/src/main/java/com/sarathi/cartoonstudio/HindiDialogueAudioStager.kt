package com.sarathi.cartoonstudio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.io.File
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Creates one Hindi dialogue audio file with the device's installed TTS engine.
 *
 * This is an isolated staging helper. It does not encode AAC and is not yet
 * connected to StoryboardVideoExporter or the final MP4 muxing pipeline.
 */
object HindiDialogueAudioStager {
    fun synthesize(
        context: Context,
        text: String,
        outputFile: File,
        callback: (File?, String?) -> Unit
    ) {
        val dialogue = text.trim()
        if (dialogue.isEmpty()) {
            callback(null, "संवाद खाली है।")
            return
        }
        if (dialogue.length > 1200) {
            callback(null, "एक संवाद बहुत लंबा है। इसे छोटे संवादों में बाँटें।")
            return
        }

        val completed = AtomicBoolean(false)
        var engine: TextToSpeech? = null
        fun finish(file: File?, error: String?) {
            if (!completed.compareAndSet(false, true)) return
            try { engine?.stop() } catch (_: Exception) { }
            try { engine?.shutdown() } catch (_: Exception) { }
            if (file == null) {
                try { outputFile.delete() } catch (_: Exception) { }
            }
            callback(file, error)
        }

        try {
            outputFile.parentFile?.let { if (!it.exists() && !it.mkdirs()) {
                finish(null, "अस्थायी ऑडियो फोल्डर नहीं बन सका।")
                return
            } }
            if (outputFile.exists()) outputFile.delete()

            engine = TextToSpeech(context.applicationContext) { status ->
                val tts = engine
                if (completed.get()) return@TextToSpeech
                if (status != TextToSpeech.SUCCESS || tts == null) {
                    finish(null, "फोन का हिंदी आवाज़ इंजन शुरू नहीं हो सका।")
                    return@TextToSpeech
                }

                val languageStatus = try { tts.setLanguage(Locale("hi", "IN")) }
                    catch (_: Exception) { TextToSpeech.LANG_NOT_SUPPORTED }
                if (languageStatus == TextToSpeech.LANG_MISSING_DATA ||
                    languageStatus == TextToSpeech.LANG_NOT_SUPPORTED) {
                    finish(null, "फोन में हिंदी voice data उपलब्ध नहीं है।")
                    return@TextToSpeech
                }

                tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) { }

                    override fun onDone(utteranceId: String?) {
                        val ready = outputFile.exists() && outputFile.length() > 44L
                        if (ready) finish(outputFile, null)
                        else finish(null, "हिंदी आवाज़ की ऑडियो फाइल पूरी नहीं बनी।")
                    }

                    @Deprecated("Deprecated in Android API")
                    override fun onError(utteranceId: String?) {
                        finish(null, "हिंदी संवाद की आवाज़ तैयार नहीं हो सकी।")
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        finish(null, "हिंदी संवाद की आवाज़ तैयार नहीं हो सकी (कोड $errorCode)।")
                    }

                    override fun onStop(utteranceId: String?, interrupted: Boolean) {
                        finish(null, "हिंदी आवाज़ तैयार करना रोक दिया गया।")
                    }
                })

                val result = try {
                    tts.synthesizeToFile(dialogue, Bundle(), outputFile, "sarathi_dialogue_audio")
                } catch (_: Exception) {
                    TextToSpeech.ERROR
                }
                if (result == TextToSpeech.ERROR) {
                    finish(null, "फोन का TTS इंजन ऑडियो फाइल नहीं बना सका।")
                }
            }
        } catch (_: Exception) {
            finish(null, "हिंदी ऑडियो तैयार करते समय समस्या आई।")
        }
    }
}
