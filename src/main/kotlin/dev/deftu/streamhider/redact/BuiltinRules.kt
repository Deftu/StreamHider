package dev.deftu.streamhider.redact

object BuiltinRules {
    private const val NUM = """-?\d{1,8}(?:\.\d+)?"""
    // A comma needs a space after it, so counters like F3's "E: 14,46,12" aren't read as coordinates.
    private const val SEP = """(?:\s*,\s+|\s+/\s+|\s+)"""

    // A colon after the third number means a clock time, as in "Dec 15, 2026 10:22".
    val coordinates: List<Regex> = listOf(
        Regex("""(?<![\w.\-])$NUM$SEP$NUM$SEP$NUM(?![\w.:])"""),
        Regex("""(?i)(?<!\w)[xyz]\s*[:=]\s*(?<h>$NUM)(?![\w.])"""),
        // Xaero's Minimap shares waypoints in chat as xaero-waypoint:name:initials:x:y:z:...
        Regex("""xaero[-_]waypoint:[^:\s]*:[^:\s]*:(?<h>-?\d+:(?:-?\d+|~):-?\d+)"""),
    )

    private const val OCTET = """(?:25[0-5]|2[0-4]\d|1\d\d|[1-9]?\d)"""
    private const val FIRST_OCTET = """(?:25[0-5]|2[0-4]\d|1\d\d|[1-9]\d?)"""

    // No address starts with 0 or carries a -beta or +build suffix, but four-part versions do.
    val ipv4: Regex = Regex("""(?<![\d.])(?<!Java: )(?<!version )(?<![vV])$FIRST_OCTET(?:\.$OCTET){3}(?::\d{1,5})?(?![\d.\-+])""")

    val genericLobby: Regex = Regex("""(?i)\b(?:lobby|hub|server|instance)[\s#:\-]*(?<h>\d{1,4}[a-z]{0,2})\b""")

    /** The `"server"` field of Hypixel's /locraw reply, the one lobby rule that works without digits. */
    private val hypixelServerField = Regex("""(?i)"server"\s*:\s*"(?<h>[^"]+)"""")

    class Network(val name: String, val domains: List<String>, val lobbyIds: List<Regex>) {
        fun matches(host: String): Boolean {
            val lower = host.lowercase().trimEnd('.')
            return domains.any { lower == it || lower.endsWith(".$it") }
        }
    }

    val networks: List<Network> = listOf(
        Network(
            "Hypixel",
            listOf("hypixel.net", "hypixel.io"),
            listOf(
                Regex("""(?i)\b(?<h>(?:mini|mega|lobby|dynamiclobby|legacylobby|limbo|prototype|tournament)\d{1,4}[a-z]{0,3})\b"""),
                Regex("""\b(?<h>[mML]\d{1,4}[A-Z]{0,3})\b"""),
                hypixelServerField,
            ),
        ),
        Network("Wynncraft", listOf("wynncraft.com", "wynncraft.net", "wynncraft.org"), listOf(Regex("""\b(?<h>WC\d{1,3})\b"""))),
    )

    /** Every built-in pattern only matches text with a digit in it, except these. */
    fun needsDigit(regex: Regex): Boolean = regex !== hypixelServerField

    fun lobbyIdsFor(host: String?): List<Regex> {
        val specific = if (host == null) emptyList() else networks.filter { it.matches(host) }.flatMap { it.lobbyIds }
        return specific + genericLobby
    }

    private val privateMessages = arrayOf(
        Regex("""^(?:From|To) [^:]{1,48}: """),
        Regex("""^\[[^\]]{1,48} -> (?:me|You)] """, RegexOption.IGNORE_CASE),
        Regex("""^\[(?:me|You) -> [^\]]{1,48}] """, RegexOption.IGNORE_CASE),
        Regex("""^\S{1,32} whispers to you: """),
        Regex("""^You whisper to \S{1,32}: """),
    )

    private val groupChats = arrayOf(
        Regex("""^(?:Party|Guild|Officer|Co-op|P|G|O) > """),
        Regex("""^\[(?:Party|Guild|Team)] """, RegexOption.IGNORE_CASE),
    )

    // Every pattern above either starts with "[" or contains the marker checked here.
    fun isPrivateMessage(plain: String): Boolean =
        (plain.startsWith('[') || plain.contains(": ")) && matchesAny(privateMessages, plain)

    fun isGroupChat(plain: String): Boolean =
        (plain.startsWith('[') || plain.contains(" > ")) && matchesAny(groupChats, plain)

    private fun matchesAny(patterns: Array<Regex>, plain: String): Boolean {
        for (pattern in patterns) if (pattern.containsMatchIn(plain)) return true
        return false
    }
}
