package com.sarathi.cartoonstudio

/** Accepts only content-provider URIs returned by the document picker. */
internal object ReferenceImageUriPolicy {
    fun isSupported(uriText: String): Boolean {
        val value = uriText.trim()
        if (value.isEmpty()) return false
        return value.startsWith("content://", ignoreCase = true) &&
            value.length > "content://".length
    }
}
