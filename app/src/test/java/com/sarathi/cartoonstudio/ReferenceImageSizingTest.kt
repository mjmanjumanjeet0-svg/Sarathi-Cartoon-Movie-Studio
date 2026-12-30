package com.sarathi.cartoonstudio

import org.junit.Assert.assertEquals
import org.junit.Test

class ReferenceImageSizingTest {
    @Test fun smallImageUsesOriginalResolution() {
        assertEquals(1, ReferenceImageSizing.sampleSize(800, 600))
    }

    @Test fun largeLandscapeImageIsDownsampled() {
        assertEquals(2, ReferenceImageSizing.sampleSize(2400, 1600))
    }

    @Test fun largePortraitImageIsDownsampled() {
        assertEquals(4, ReferenceImageSizing.sampleSize(1800, 4800))
    }

    @Test fun invalidDimensionsAreRejected() {
        try {
            ReferenceImageSizing.sampleSize(0, 100)
            throw AssertionError("Expected invalid width to be rejected")
        } catch (_: IllegalArgumentException) { }
    }
}
