package ai.amirbixby.core

/**
 * Accepts requests only when the wake phrase is the first spoken phrase.
 * This parser is deliberately independent of speech recognition so it can be unit-tested.
 */
object WakePhraseParser {
    private val prefix = Regex(
        """^\s*(?:hey\s+)?(?:bixby|بیکس[\s\u200c-]*بی)(?=$|[\s,،.!؟:؛?-])\s*[,،:؛.!؟?-]*\s*""",
        RegexOption.IGNORE_CASE
    )

    data class ParsedRequest(val activated: Boolean, val command: String)

    fun parse(transcript: String): ParsedRequest {
        val normalized = transcript
            .replace('ي', 'ی')
            .replace('ك', 'ک')
            .trim()
        val match = prefix.find(normalized)
            ?: return ParsedRequest(false, "")
        return ParsedRequest(true, normalized.substring(match.range.last + 1).trim())
    }
}
