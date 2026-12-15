package dev.deftu.streamhider.redact

object LegacyText {
    const val SECTION = '§'

    fun hiddenMask(text: String): BooleanArray? {
        if (text.indexOf(SECTION) < 0) return null
        val hidden = BooleanArray(text.length)
        var index = 0
        while (index < text.length) {
            if (text[index] == SECTION && index + 1 < text.length) {
                hidden[index] = true
                hidden[index + 1] = true
                index += 2
            } else {
                index++
            }
        }
        return hidden
    }

    fun visible(text: String, hidden: BooleanArray?): String {
        if (hidden == null) return text
        val out = StringBuilder(text.length)
        for (index in text.indices) if (!hidden[index]) out.append(text[index])
        return out.toString()
    }

    fun rewrite(text: String, rules: RuleSet): Rewritten? {
        val hidden = hiddenMask(text)
        val redactions = rules.find(visible(text, hidden))
        return if (redactions.isEmpty()) null else Rewriter.rewrite(text, hidden, redactions)
    }

    fun redact(text: String, rules: RuleSet): String = rewrite(text, rules)?.text ?: text
}
