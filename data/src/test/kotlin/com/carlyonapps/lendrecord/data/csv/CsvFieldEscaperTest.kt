package com.carlyonapps.lendrecord.data.csv

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Covers the one piece of CSV export logic with a real security implication:
 * formula-injection hardening (Part 20.3 / IMPLEMENTATION_STATUS.md). If this
 * regresses, a loan record whose item or person name starts with `=`, `+`,
 * `-`, `@` or a tab would be read as a live formula by Excel/Sheets/
 * LibreOffice the moment the exported CSV is opened.
 */
class CsvFieldEscaperTest {

    @Test
    fun `plain field is left unchanged`() {
        assertEquals("Garden Hose", CsvFieldEscaper.escape("Garden Hose"))
    }

    @Test
    fun `empty field is left unchanged`() {
        assertEquals("", CsvFieldEscaper.escape(""))
    }

    @Test
    fun `field with a comma is quoted`() {
        assertEquals("\"Smith, John\"", CsvFieldEscaper.escape("Smith, John"))
    }

    @Test
    fun `field with a double quote is quoted and the quote is doubled`() {
        assertEquals("\"She said \"\"hello\"\"\"", CsvFieldEscaper.escape("She said \"hello\""))
    }

    @Test
    fun `field with a newline is quoted`() {
        assertEquals("\"line one\nline two\"", CsvFieldEscaper.escape("line one\nline two"))
    }

    @Test
    fun `field with a carriage return is quoted`() {
        assertEquals("\"line one\rline two\"", CsvFieldEscaper.escape("line one\rline two"))
    }

    @Test
    fun `field starting with an equals sign is neutralised with a leading apostrophe`() {
        assertEquals("'=SUM(A1:A9)", CsvFieldEscaper.escape("=SUM(A1:A9)"))
    }

    @Test
    fun `field starting with a plus sign is neutralised`() {
        assertEquals("'+1234", CsvFieldEscaper.escape("+1234"))
    }

    @Test
    fun `field starting with a minus sign is neutralised`() {
        // Trade-off called out in CsvFieldEscaper's own doc comment: this also
        // catches an ordinary negative number like "-5", which is the correct,
        // OWASP-recommended behaviour even though it's a (harmless) false
        // positive for that case.
        assertEquals("'-5", CsvFieldEscaper.escape("-5"))
    }

    @Test
    fun `field starting with an at sign is neutralised`() {
        assertEquals("'@example", CsvFieldEscaper.escape("@example"))
    }

    @Test
    fun `field starting with a tab is neutralised`() {
        assertEquals("'\tpadded", CsvFieldEscaper.escape("\tpadded"))
    }

    @Test
    fun `an equals sign that is not the first character is left untouched`() {
        assertEquals("a=b", CsvFieldEscaper.escape("a=b"))
    }

    @Test
    fun `a formula-triggering field that also needs quoting gets both protections`() {
        // The leading apostrophe is added first, then the whole thing is
        // quoted because it still contains a comma — order matters here:
        // quoting after neutralising, never the other way round, otherwise
        // the apostrophe would end up outside the quotes.
        assertEquals("\"'=A1,A2\"", CsvFieldEscaper.escape("=A1,A2"))
    }
}
