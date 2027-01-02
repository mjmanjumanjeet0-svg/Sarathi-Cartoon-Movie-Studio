package com.sarathi.cartoonstudio

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReferenceImageUriPolicyTest {
    @Test fun acceptsContentProviderUri() {
        assertTrue(ReferenceImageUriPolicy.isSupported("content://media/images/123"))
    }

    @Test fun acceptsMixedCaseContentScheme() {
        assertTrue(ReferenceImageUriPolicy.isSupported("CONTENT://provider/item/1"))
    }

    @Test fun rejectsFileUri() {
        assertFalse(ReferenceImageUriPolicy.isSupported("file:///sdcard/photo.jpg"))
    }

    @Test fun rejectsHttpUri() {
        assertFalse(ReferenceImageUriPolicy.isSupported("https://example.com/photo.jpg"))
    }

    @Test fun rejectsEmptyOrMalformedUri() {
        assertFalse(ReferenceImageUriPolicy.isSupported(""))
        assertFalse(ReferenceImageUriPolicy.isSupported("content://"))
        assertFalse(ReferenceImageUriPolicy.isSupported("content:///path/photo.jpg"))
        assertFalse(ReferenceImageUriPolicy.isSupported("content://   /path"))
        assertFalse(ReferenceImageUriPolicy.isSupported("   "))
    }
}
