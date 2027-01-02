package com.sarathi.cartoonstudio

/** Chooses a power-of-two decode sample so previews stay within a safe dimension. */
internal object ReferenceImageSizing {
    fun sampleSize(width: Int, height: Int, maxDimension: Int = 1200): Int {
        require(width > 0) { "width must be positive" }
        require(height > 0) { "height must be positive" }
        require(maxDimension > 0) { "maxDimension must be positive" }
        var sample = 1
        while (width / sample > maxDimension || height / sample > maxDimension) {
            sample *= 2
        }
        return sample
    }
}
