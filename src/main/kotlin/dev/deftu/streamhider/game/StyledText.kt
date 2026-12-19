package dev.deftu.streamhider.game

//? if >=1.21 {
import dev.deftu.streamhider.Hider
import dev.deftu.streamhider.redact.Rewritten
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.Style
import net.minecraft.util.FormattedCharSequence
import net.minecraft.util.FormattedCharSink
import java.util.Optional

object StyledText {
    private val buffers = ThreadLocal.withInitial(::PlainBuffer)
    private val sequences = Composed<FormattedCharSequence>()
    private val texts = Composed<FormattedText>()

    @JvmStatic
    fun sequence(sequence: FormattedCharSequence?): FormattedCharSequence? {
        if (sequence == null || !Hider.textActive) return sequence
        val plain = buffers.get().read(sequence)
        val length = plain.length
        val rewritten = Hider.rewrite(plain) ?: return sequence
        sequences.get(sequence, rewritten)?.let { return it }
        val styles = SequenceStyles(length).also(sequence::accept).styles
        return sequences.put(sequence, rewritten, RewrittenSequence(rewritten, styles))
    }

    @JvmStatic
    fun text(text: FormattedText?): FormattedText? {
        if (text == null || !Hider.textActive) return text
        val raw = buffers.get().read(text)
        val length = raw.length
        val rewritten = Hider.rewriteLegacy(raw) ?: return text
        texts.get(text, rewritten)?.let { return it }
        val styles = TextStyles(length).also { visit(text, it) }.styles
        return texts.put(text, rewritten, compose(rewritten, styles))
    }

    private fun compose(rewritten: Rewritten, styles: Array<Style?>): FormattedText {
        val output = rewritten.text
        val sources = rewritten.sources
        val parts = ArrayList<FormattedText>()
        var start = 0
        while (start < output.length) {
            val style = styles[sources[start]]
            var end = start + 1
            while (end < output.length && styles[sources[end]] === style) end++
            parts.add(FormattedText.of(output.substring(start, end), style ?: Style.EMPTY))
            start = end
        }
        return FormattedText.composite(parts)
    }

    private fun visit(text: FormattedText, consumer: FormattedText.StyledContentConsumer<Unit>) {
        //? if >=26.4 {
        /*text.visit(consumer, Unit, Style.EMPTY)
        *///?} else {
        text.visit(consumer, Style.EMPTY)
        //?}
    }

    /**
     * The styled output for text that keeps being drawn, so it isn't rebuilt every frame. A hit
     * needs the same source object and the same [Rewritten], which the content-keyed cache only
     * hands back for the same text, so a source whose text changes never gets old output.
     */
    private class Composed<T : Any> {
        private class Entry(val source: Any, val rewritten: Rewritten, val result: Any)

        private val slots = arrayOfNulls<Entry>(256)

        // An entry's result is only ever stored with a source of the same type.
        @Suppress("UNCHECKED_CAST")
        fun get(source: T, rewritten: Rewritten): T? {
            val entry = slots[slot(source)] ?: return null
            return if (entry.source === source && entry.rewritten === rewritten) entry.result as T else null
        }

        fun put(source: T, rewritten: Rewritten, result: T): T {
            slots[slot(source)] = Entry(source, rewritten, result)
            return result
        }

        private fun slot(source: Any): Int = System.identityHashCode(source) and (slots.size - 1)
    }

    private class PlainBuffer : FormattedCharSink, FormattedText.StyledContentConsumer<Unit> {
        private var text = StringBuilder(128)

        fun read(sequence: FormattedCharSequence): CharSequence {
            reset()
            sequence.accept(this)
            return text
        }

        fun read(formatted: FormattedText): CharSequence {
            reset()
            visit(formatted, this)
            return text
        }

        override fun accept(index: Int, style: Style, codepoint: Int): Boolean {
            text.appendCodePoint(codepoint)
            return true
        }

        override fun accept(style: Style, contents: String): Optional<Unit> {
            text.append(contents)
            return Optional.empty()
        }

        /** Drops the buffer after something huge, like a long book page, so it isn't kept forever. */
        private fun reset() {
            if (text.capacity() > 8192) text = StringBuilder(128) else text.setLength(0)
        }
    }

    private class SequenceStyles(length: Int) : FormattedCharSink {
        val styles = arrayOfNulls<Style>(length)
        private var count = 0

        override fun accept(index: Int, style: Style, codepoint: Int): Boolean {
            styles[count++] = style
            if (Character.isSupplementaryCodePoint(codepoint)) styles[count++] = style
            return true
        }
    }

    private class TextStyles(length: Int) : FormattedText.StyledContentConsumer<Unit> {
        val styles = arrayOfNulls<Style>(length)
        private var count = 0

        override fun accept(style: Style, contents: String): Optional<Unit> {
            styles.fill(style, count, count + contents.length)
            count += contents.length
            return Optional.empty()
        }
    }

    private class RewrittenSequence(rewritten: Rewritten, private val styles: Array<Style?>) : FormattedCharSequence {
        private val text = rewritten.text
        private val sources = rewritten.sources

        override fun accept(sink: FormattedCharSink): Boolean {
            var index = 0
            while (index < text.length) {
                val codepoint = text.codePointAt(index)
                if (!sink.accept(index, styles[sources[index]] ?: Style.EMPTY, codepoint)) return false
                index += Character.charCount(codepoint)
            }
            return true
        }
    }
}
//?} else {
/*object StyledText
*///?}
