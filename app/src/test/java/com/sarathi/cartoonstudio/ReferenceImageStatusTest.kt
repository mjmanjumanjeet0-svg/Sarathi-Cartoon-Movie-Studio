package com.sarathi.cartoonstudio

import org.junit.Assert.assertEquals
import org.junit.Test

class ReferenceImageStatusTest {
    @Test fun missingReferenceIsReported() {
        assertEquals(
            "रेफरेंस तस्वीर की स्थिति: अभी तस्वीर नहीं जोड़ी गई।",
            ReferenceImageStatus.describe(hasReferenceUri = false, isReadable = false)
        )
    }

    @Test fun readableReferenceIsReported() {
        assertEquals(
            "रेफरेंस तस्वीर की स्थिति: उपलब्ध और खुलने योग्य।",
            ReferenceImageStatus.describe(hasReferenceUri = true, isReadable = true)
        )
    }

    @Test fun unreadableReferenceIsReported() {
        assertEquals(
            "रेफरेंस तस्वीर की स्थिति: सेव है, लेकिन अभी खुल नहीं रही।",
            ReferenceImageStatus.describe(hasReferenceUri = true, isReadable = false)
        )
    }
}
