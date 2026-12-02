package com.krzyzowski.knowledgeboost.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate

class ScheduledQuoteParserTest {
    private val parser = ScheduledQuoteParser()
    private val bundled = parser.parse(File("src/main/assets/scheduled-quotes.json").readText())

    @Test
    fun `December starts with Marcus Aurelius on the 2nd and ends on the 31st and the dates repeat every year`() {
        val first = requireNotNull(bundled.on(LocalDate.parse("2026-12-02")))
        assertEquals("Marcus Aurelius", first.author)
        assertEquals("Meditations, Book VII, 2", first.source)
        assertTrue(first.text.startsWith("What lies outside your mind"))
        assertTrue(first.polish.orEmpty().startsWith("To, co znajduje się"))
        assertTrue(first.context.orEmpty().isNotBlank())
        assertEquals("Meditations, Book XII, 1", bundled.on(LocalDate.parse("2026-12-31"))?.source)
        assertEquals(first, bundled.on(LocalDate.parse("2027-12-02")))
        assertNull(bundled.on(LocalDate.parse("2026-12-01")))
    }

    @Test
    fun `January is Seneca and February is Erich Fromm paraphrases with every quote credited and translated`() {
        assertEquals("Seneca", bundled.on(LocalDate.parse("2027-01-01"))?.author)
        assertEquals("Erich Fromm", bundled.on(LocalDate.parse("2027-02-28"))?.author)
        assertNull(bundled.on(LocalDate.parse("2028-02-29")))
        assertNull(bundled.on(LocalDate.parse("2027-03-01")))
        val december = (2..31).map { requireNotNull(bundled.on(LocalDate.of(2026, 12, it))) }
        val all = december +
            (1..31).map { requireNotNull(bundled.on(LocalDate.of(2027, 1, it))) } +
            (1..28).map { requireNotNull(bundled.on(LocalDate.of(2027, 2, it))) }
        assertTrue(all.all { it.author.isNotBlank() && it.source.isNotBlank() && it.text.isNotBlank() && !it.polish.isNullOrBlank() })
    }

    @Test
    fun `invalid days and duplicate days are rejected with the filename`() {
        listOf(
            """{"quotes":[{"day":"13-01","text":"t","author":"a","source":"s"}]}""",
            """{"quotes":[{"day":"nope","text":"t","author":"a","source":"s"}]}""",
            """{"quotes":[{"text":"t","author":"a","source":"s"}]}""",
            """{"quotes":[{"day":"01-01","text":"t","author":"a","source":"s"},{"day":"01-01","text":"u","author":"a","source":"s"}]}""",
        ).forEach { text ->
            val error = assertThrows(IllegalArgumentException::class.java) { parser.parse(text) }
            assertTrue(error.message.orEmpty().contains(ScheduledQuoteParser.FILE_NAME))
        }
    }
}
