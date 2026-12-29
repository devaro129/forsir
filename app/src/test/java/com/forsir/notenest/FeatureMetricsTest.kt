package com.forsir.notenest

import com.forsir.notenest.data.FeatureRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class FeatureMetricsTest {
    @Test fun wordCountHandlesWhitespace() {
        assertEquals(0, FeatureRepository.wordCount("   "))
        assertEquals(4, FeatureRepository.wordCount("One   two\nthree four"))
    }

    @Test fun readingTimeRoundsUpAtTwoHundredWords() {
        assertEquals(0, FeatureRepository.readingMinutes(""))
        assertEquals(1, FeatureRepository.readingMinutes("A short note"))
        assertEquals(1, FeatureRepository.readingMinutes((1..200).joinToString(" ") { "word" }))
        assertEquals(2, FeatureRepository.readingMinutes((1..201).joinToString(" ") { "word" }))
    }

    @Test fun smartColorsAreCategoryBased() {
        assertEquals(0xFFE3ECF8.toInt(), FeatureRepository.colorFor("Study"))
        assertEquals(0xFFFFF0C9.toInt(), FeatureRepository.colorFor("Personal"))
        assertEquals(0xFFE2EFE4.toInt(), FeatureRepository.colorFor("Tasks"))
    }
}
