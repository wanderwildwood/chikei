package com.kylecorry.trail_sense.shared.views

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class WordFitTest {
    @Test
    fun wordsThatFitAreLeftAlone() {
        assertEquals(1f, WordFit.scale(80f, 88f))
        assertEquals(1f, WordFit.scale(88f, 88f))
        assertEquals(1f, WordFit.scale(0f, 88f))
        assertEquals(1f, WordFit.scale(80f, 0f))
    }

    @Test
    fun aWideWordIsNarrowedToItsRoom() {
        assertEquals(0.8f, WordFit.scale(110f, 88f), 0.001f)
    }

    @Test
    fun neverNarrowerThanReadable() {
        assertEquals(WordFit.NARROWEST, WordFit.scale(400f, 88f))
    }
}
