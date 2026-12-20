package com.carlyonapps.lendrecord.data.csv

/**
 * CSV (RFC 4180) escaping, plus formula-injection hardening: a field whose
 * first character is one of `= + - @` (or a tab) is read as a formula by
 * Excel/Sheets/LibreOffice when the CSV is opened, so a leading apostrophe is
 * added to force it to be read as plain text — the same mitigation OWASP
 * recommends for CSV export. None of this app's own data is
 * attacker-controlled, but a borrower's/item's name is still free text the
 * user typed, so it's treated the same as any untrusted field would be.
 *
 * Pulled out of LoanRepositoryImpl into its own pure, dependency-free object
 * (Part 25 test pass) specifically so this — the one piece of export logic
 * with a real security implication — can be unit tested directly, without
 * needing fakes for every DAO exportLoanRecordsCsv() depends on.
 */
object CsvFieldEscaper {
    private val FORMULA_TRIGGER_CHARS = setOf('=', '+', '-', '@', '\t')

    fun escape(value: String): String {
        val neutralized = if (value.firstOrNull() in FORMULA_TRIGGER_CHARS) "'$value" else value
        return if (neutralized.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"${neutralized.replace("\"", "\"\"")}\""
        } else {
            neutralized
        }
    }
}
