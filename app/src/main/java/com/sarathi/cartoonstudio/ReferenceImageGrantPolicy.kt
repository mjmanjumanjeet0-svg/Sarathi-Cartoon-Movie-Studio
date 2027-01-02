package com.sarathi.cartoonstudio

import android.content.Intent

/** Validates the flags returned by a document picker before persisting a read grant. */
internal object ReferenceImageGrantPolicy {
    fun canPersistRead(resultFlags: Int): Boolean {
        val hasReadGrant = resultFlags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0
        val isPersistable = resultFlags and Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION != 0
        return hasReadGrant && isPersistable
    }
}
