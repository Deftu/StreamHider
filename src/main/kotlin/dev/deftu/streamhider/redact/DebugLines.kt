package dev.deftu.streamhider.redact

object DebugLines {
    private val hiddenEntries = setOf(
        "player_position",
        "player_section_position",
        "looking_at_block",
        "looking_at_block_state",
        "looking_at_fluid",
        "looking_at_fluid_state",
        "biome",
        "heightmap",
    )

    private val hiddenPrefixes = arrayOf(
        "XYZ:", "Block:", "Chunk:", "Chunk-relative:", "Facing:", "Biome:",
        "CH ", "SH ", "Client Light:", "Server Light:", "Local Difficulty:",
        "Light:", "Targeted Block:", "Targeted Fluid:", "Looking at:",
    )

    fun hidesEntry(path: String): Boolean = path in hiddenEntries

    fun hidesLine(line: String): Boolean {
        for (prefix in hiddenPrefixes) {
            if (startsWithVisible(line, prefix)) return true
        }
        return false
    }

    fun filter(lines: List<String>): List<String> {
        var kept: ArrayList<String>? = null
        for (index in lines.indices) {
            val line = lines[index]
            if (hidesLine(line)) {
                if (kept == null) kept = ArrayList<String>(lines.size).apply { addAll(lines.subList(0, index)) }
            } else {
                kept?.add(line)
            }
        }
        return kept ?: lines
    }

    private fun startsWithVisible(line: String, prefix: String): Boolean {
        var index = 0
        for (char in prefix) {
            while (index + 1 < line.length && line[index] == LegacyText.SECTION) index += 2
            if (index >= line.length || line[index] != char) return false
            index++
        }
        return true
    }
}
