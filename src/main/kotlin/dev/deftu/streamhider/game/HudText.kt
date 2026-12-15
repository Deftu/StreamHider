@file:OptIn(ExperimentalOneConfigUiApi::class)

package dev.deftu.streamhider.game

import dev.deftu.streamhider.Hider
import org.polyfrost.oneconfig.api.hud.v1.TextRun
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi

object HudText {
    private const val CELL_GAP = ' '
    private const val GAP = -1

    @JvmStatic
    fun lines(source: Function0<List<List<TextRun>>>?): Function0<List<List<TextRun>>>? =
        source?.let { Cached(it) { lines -> lines.map { line -> redactCells(listOf(line)).first() } } }

    @JvmStatic
    fun cells(source: Function0<List<List<List<TextRun>>>>?): Function0<List<List<List<TextRun>>>>? =
        source?.let { Cached(it) { lines -> lines.map(::redactCells) } }

    /**
     * Cells of one line are joined with a space before matching, so a coordinate split over
     * several cells is still found. Replacement text goes in the cell where the match starts.
     */
    fun redactCells(cells: List<List<TextRun>>): List<List<TextRun>> {
        val length = cells.sumOf { cell -> cell.sumOf { it.text.length } } + maxOf(cells.size - 1, 0)
        val plain = StringBuilder(length)
        val origins = IntArray(length)
        cells.forEachIndexed { cellIndex, cell ->
            if (cellIndex > 0) {
                origins[plain.length] = GAP
                plain.append(CELL_GAP)
            }
            cell.forEachIndexed { runIndex, run ->
                for (char in run.text) {
                    origins[plain.length] = (cellIndex shl 16) or runIndex
                    plain.append(char)
                }
            }
        }

        val rewritten = Hider.rewrite(plain) ?: return cells
        val output = rewritten.text
        val result = List(cells.size) { ArrayList<TextRun>() }
        var start = 0
        while (start < output.length) {
            val origin = origins[rewritten.sources[start]]
            var end = start + 1
            while (end < output.length && origins[rewritten.sources[end]] == origin) end++
            if (origin != GAP) {
                val cell = origin ushr 16
                result[cell].add(cells[cell][origin and 0xFFFF].copy(text = output.substring(start, end)))
            }
            start = end
        }
        return result
    }

    /** HUDs call their provider every frame, but usually hand back the same list until it changes. */
    private class Cached<T : Any>(private val source: () -> T, private val redact: (T) -> T) : () -> T {
        private var lastInput: T? = null
        private var lastRevision = -1
        private var lastOutput: T? = null

        override fun invoke(): T {
            val input = source()
            if (!Hider.textActive) return input
            val revision = Hider.revision
            if (input === lastInput && revision == lastRevision) return lastOutput ?: input
            val output = redact(input)
            lastInput = input
            lastRevision = revision
            lastOutput = output
            return output
        }
    }
}
