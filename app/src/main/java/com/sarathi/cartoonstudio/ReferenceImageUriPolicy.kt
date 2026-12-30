package com.sarathi.cartoonstudio

/** Accepts only non-empty content-provider URIs returned by the document picker. */
internal object ReferenceImageUriPolicy {
    fun isSupported(uriText: String): Boolean {
        val value = uriText.trim()
        val prefix = "content://"
        if (!value.startsWith(prefix, ignoreCase = true)) return false
        val remainder = value.substring(prefix.length)
        val authority = remainder.substringBefore('/').substringBefore('?').substringBefore('#')
        return authority.isNotBlank() && authority.none { it.isWhitespace() }
    }
}
