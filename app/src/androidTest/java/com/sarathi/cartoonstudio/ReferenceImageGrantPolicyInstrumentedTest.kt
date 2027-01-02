package com.sarathi.cartoonstudio

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Runs on Android runtime to verify the picker grant flags used by the app.
 * This does not launch a real document provider or validate OEM picker behaviour.
 */
@RunWith(AndroidJUnit4::class)
class ReferenceImageGrantPolicyInstrumentedTest {

    @Test
    fun acceptsReadAndPersistableFlagsTogether() {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
            Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION

        assertTrue(ReferenceImageGrantPolicy.canPersistRead(flags))
    }

    @Test
    fun rejectsReadOnlyGrant() {
        assertFalse(
            ReferenceImageGrantPolicy.canPersistRead(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        )
    }

    @Test
    fun rejectsPersistableOnlyGrant() {
        assertFalse(
            ReferenceImageGrantPolicy.canPersistRead(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        )
    }

    @Test
    fun rejectsNoGrantFlags() {
        assertFalse(ReferenceImageGrantPolicy.canPersistRead(0))
    }
}
