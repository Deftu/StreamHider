package dev.deftu.streamhider.game

import dev.deftu.streamhider.Hider
import java.util.concurrent.ConcurrentHashMap

object WaypointFields {
    private val PACKAGES = arrayOf("xaero.", "journeymap.")
    private val screens = ConcurrentHashMap<Class<*>, Boolean>()

    @JvmStatic
    fun isWaypointScreen(screen: Any): Boolean = screens.computeIfAbsent(screen.javaClass) { type ->
        val name = type.name
        PACKAGES.any(name::startsWith) && name.contains("waypoint", ignoreCase = true)
    }

    // Waypoint editors put each coordinate in its own number field, which no text rule can tell
    // apart from any other number.
    @JvmStatic
    fun masks(text: String): Boolean = Hider.hidesCoordinates() && isNumberList(text)

    /** A number or a short list of them, like "-5, 4.5 ~": runs every frame, so no regex. */
    fun isNumberList(text: String): Boolean {
        var index = skipSpaces(text, 0)
        if (index == text.length) return false
        while (true) {
            index = numberEnd(text, index)
            if (index < 0) return false
            val numberEnd = index
            index = skipSpaces(text, index)
            if (index == text.length) return true
            var separated = index > numberEnd
            if (text[index] == ',') {
                index = skipSpaces(text, index + 1)
                separated = true
            }
            if (!separated || index == text.length) return false
        }
    }

    private fun numberEnd(text: String, start: Int): Int {
        if (text[start] == '~') return start + 1
        var index = if (text[start] == '-') start + 1 else start
        val digits = index
        while (index < text.length && text[index] in '0'..'9') index++
        if (index == digits) return -1
        if (index + 1 < text.length && text[index] == '.' && text[index + 1] in '0'..'9') {
            index++
            while (index < text.length && text[index] in '0'..'9') index++
        }
        return index
    }

    private fun skipSpaces(text: String, start: Int): Int {
        var index = start
        while (index < text.length && (text[index] == ' ' || text[index] in '\t'..'\r')) index++
        return index
    }
}
