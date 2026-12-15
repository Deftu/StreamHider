package dev.deftu.streamhider.redact

class Redaction(val start: Int, val end: Int, val replacement: String)

/**
 * [sources] holds, for each output char, the index of the input char whose style it should take.
 */
class Rewritten(val text: String, val sources: IntArray)

object Rewriter {
    /**
     * Redaction ranges count visible chars only. Hidden chars (formatting codes) inside a redacted
     * range are kept and written straight after the replacement, so later text keeps its style.
     */
    fun rewrite(text: String, hidden: BooleanArray?, redactions: List<Redaction>): Rewritten {
        val out = Output(text.length + 16)
        var visible = 0
        var next = 0
        var index = 0
        while (index < text.length) {
            if (hidden != null && hidden[index]) {
                out.emit(text[index], index)
                index++
                continue
            }

            val redaction = if (next < redactions.size) redactions[next] else null
            if (redaction == null || visible != redaction.start) {
                out.emit(text[index], index)
                visible++
                index++
                continue
            }

            for (char in redaction.replacement) out.emit(char, index)
            val rangeStart = index
            while (index < text.length && visible < redaction.end) {
                if (hidden == null || !hidden[index]) visible++
                index++
            }
            if (hidden != null) {
                for (kept in rangeStart until index) if (hidden[kept]) out.emit(text[kept], kept)
            }
            next++
        }
        return out.finish()
    }

    private class Output(capacity: Int) {
        private val text = StringBuilder(capacity)
        private var sources = IntArray(capacity)
        private var size = 0

        fun emit(char: Char, source: Int) {
            if (size == sources.size) sources = sources.copyOf(size * 2)
            text.append(char)
            sources[size++] = source
        }

        fun finish(): Rewritten = Rewritten(text.toString(), sources.copyOf(size))
    }
}
