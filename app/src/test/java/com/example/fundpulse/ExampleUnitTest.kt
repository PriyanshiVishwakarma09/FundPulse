package com.example.fundpulse

import org.junit.Test
import org.junit.Assert.*

/**
 * Unit tests for FundPulse logic layer.
 */
class ExampleUnitTest {

    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun navStringParsing_returnsFloat() {
        val nav = "195.43"
        val parsed = nav.toFloatOrNull()
        assertNotNull(parsed)
        assertEquals(195.43f, parsed!!, 0.001f)
    }

    @Test
    fun nullNavString_returnsNull() {
        val nav: String? = null
        val parsed = nav?.toFloatOrNull()
        assertNull(parsed)
    }
}