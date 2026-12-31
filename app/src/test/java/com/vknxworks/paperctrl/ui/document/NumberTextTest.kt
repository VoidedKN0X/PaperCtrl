package com.vknxworks.paperctrl.ui.document

import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NumberTextTest {
    @Test fun aNumberWithDecimalsIsWorthWhatIsTyped() {
        assertEquals(JsonPrimitive(1.0), fieldValue("float", "1"))
        assertEquals(JsonPrimitive(1.0), fieldValue("float", "1."))
        assertEquals(JsonPrimitive(1.5), fieldValue("float", "1.5"))
        assertEquals(JsonPrimitive(12.75), fieldValue("float", "12,75"))
        assertEquals(JsonPrimitive(0.05), fieldValue("float", "0.05"))
        assertEquals(JsonPrimitive(-0.5), fieldValue("float", "-.5"))
    }

    @Test fun aBeginningIsNoNumberYet() {
        for (t in listOf("", "-", ".", "-,")) assertEquals(t, JsonNull, fieldValue("float", t))
        for (t in listOf("", "-")) assertEquals(t, JsonNull, fieldValue("integer", t))
    }

    @Test fun whatCanNotBeInANumberIsNotTaken() {
        for (t in listOf("1x", "1.2.3", "1e5", "NaN", "1d", "1-")) assertNull(t, fieldValue("float", t))
        for (t in listOf("1.5", "x", "99999999999")) assertNull(t, fieldValue("integer", t))
        assertEquals(JsonPrimitive(-12), fieldValue("integer", "-12"))
    }

    @Test fun aPastedNumberMayHaveSpaceAroundIt() {
        assertEquals("12,75", typedText("float", " 12,75\n"))
        assertEquals(JsonPrimitive(12.75), fieldValue("float", typedText("float", " 12,75\n")))
        assertEquals(JsonPrimitive(7), fieldValue("integer", typedText("integer", "7 ")))
        assertEquals("two words ", typedText("string", "two words "))
    }

    @Test fun otherFieldsKeepTheirText() {
        assertEquals(JsonPrimitive("EUR12.50"), fieldValue("monetary", "EUR12.50"))
        assertEquals(JsonNull, fieldValue("string", ""))
    }

    @Test fun aLargeOrSmallNumberIsWrittenOut() {
        assertEquals("10000000", fieldText("float", "1.0E7"))
        assertEquals("0.00001", fieldText("float", "1e-05"))
        assertEquals("1.5", fieldText("float", "1.5"))
        assertEquals("EUR1", fieldText("monetary", "EUR1"))
        assertEquals("1e5", fieldText("string", "1e5"))
    }
}
