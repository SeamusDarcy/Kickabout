package com.group24_msd_project.data

import org.junit.Assert.assertEquals
import org.junit.Test

// test for typeConverter list -> text, text -> list
class ConvertersTest {

    private val converters = Converters()

    @Test
    fun listToText_joinsWithCommas() {
        val text = converters.listToText(listOf("Football", "GAA"))
        assertEquals("Football,GAA", text)
    }

    @Test
    fun textToList_splitsOnCommas() {
        val list = converters.textToList("Football,GAA")
        assertEquals(listOf("Football", "GAA"), list)
    }

    // the string split check for returning empty instead of one blank string
    @Test
    fun emptyList_staysEmptyAfterRoundTrip() {
        val text = converters.listToText(emptyList())
        val list = converters.textToList(text)
        assertEquals(emptyList<String>(), list)
    }
}