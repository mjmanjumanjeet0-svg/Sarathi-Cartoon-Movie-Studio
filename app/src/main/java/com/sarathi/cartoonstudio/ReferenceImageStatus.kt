package com.sarathi.cartoonstudio

/** User-facing status for a character reference image in the storyboard. */
internal object ReferenceImageStatus {
    fun describe(hasReferenceUri: Boolean, isReadable: Boolean): String = when {
        !hasReferenceUri -> "रेफरेंस तस्वीर की स्थिति: अभी तस्वीर नहीं जोड़ी गई।"
        isReadable -> "रेफरेंस तस्वीर की स्थिति: उपलब्ध और खुलने योग्य।"
        else -> "रेफरेंस तस्वीर की स्थिति: सेव है, लेकिन अभी खुल नहीं रही।"
    }
}
