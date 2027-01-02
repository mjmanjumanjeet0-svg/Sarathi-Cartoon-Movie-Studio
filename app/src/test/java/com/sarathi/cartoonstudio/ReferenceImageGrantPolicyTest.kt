package com.sarathi.cartoonstudio

import android.content.Intent
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReferenceImageGrantPolicyTest {
    @Test fun acceptsReadAndPersistableFlags() {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
        assertTrue(ReferenceImageGrantPolicy.canPersistRead(flags))
    }

    @Test fun rejectsMissingReadFlag() {
        assertFalse(ReferenceImageGrantPolicy.canPersistRead(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION))
    }

    @Test fun rejectsMissingPersistableFlag() {
        assertFalse(ReferenceImageGrantPolicy.canPersistRead(Intent.FLAG_GRANT_READ_URI_PERMISSION))
    }

    @Test fun rejectsNoFlags() {
        assertFalse(ReferenceImageGrantPolicy.canPersistRead(0))
    }
}
