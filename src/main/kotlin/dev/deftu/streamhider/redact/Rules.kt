package dev.deftu.streamhider.redact

import java.util.UUID

enum class OwnName {
    REAL_NAME,
    CUSTOM,
    OFF,
}

enum class SkinMode {
    REAL,
    DEFAULT,
    OFF,
}

/** Equal settings always build equal rules, so rules are only rebuilt when this changes. */
data class HideSettings(
    val hiddenText: String = "[hidden]",
    val ownId: UUID? = null,
    val ownName: String? = null,
    val ownMode: OwnName = OwnName.REAL_NAME,
    val nicknames: List<String> = emptyList(),
    val customName: String = "You",
    val ownSkin: SkinMode = SkinMode.REAL,
    val alts: List<String> = emptyList(),
    val altName: String = "Alt",
    val hideOthers: Boolean = false,
    val otherPrefix: String = "Player",
    val others: Collection<String> = emptyList(),
    val hideOtherSkins: Boolean = false,
    val hideAddresses: Boolean = true,
    val maskAddressFields: Boolean = true,
    val hidePasswords: Boolean = true,
    val addresses: Collection<String> = emptyList(),
    val hideIps: Boolean = true,
    val hideLobbyIds: Boolean = true,
    val currentHost: String? = null,
    val hideCoordinates: Boolean = true,
    val hideDebugLocation: Boolean = true,
    val hidePaths: Boolean = true,
    val homePath: String? = null,
    val customRules: String = "",
)

object Rules {
    fun build(settings: HideSettings, pseudonyms: Pseudonyms): RuleSet {
        val custom = CustomRules.parse(settings.customRules, settings.hiddenText)
        return RuleSet(names(settings, pseudonyms), literals(settings, custom), patterns(settings, custom))
    }

    /**
     * Replacement words are reserved, so a name that is itself a replacement (like a player
     * called "Player") is never hidden again after being swapped in.
     */
    private fun names(settings: HideSettings, pseudonyms: Pseudonyms): Map<String, String> {
        val names = LinkedHashMap<String, String>()
        val own = settings.ownName
        val reserved = buildSet {
            add(settings.customName.lowercase())
            add(settings.altName.lowercase())
            add(settings.otherPrefix.lowercase())
            if (settings.ownMode == OwnName.REAL_NAME && own != null) add(own.lowercase())
        }
        fun claim(name: String, replacement: String) {
            val key = name.lowercase()
            if (key.isNotEmpty() && key !in reserved) names.putIfAbsent(key, replacement)
        }

        when (settings.ownMode) {
            OwnName.REAL_NAME -> if (own != null) settings.nicknames.forEach { claim(it, own) }
            OwnName.CUSTOM -> {
                own?.let { claim(it, settings.customName) }
                settings.nicknames.forEach { claim(it, settings.customName) }
            }
            OwnName.OFF -> Unit
        }
        settings.alts.forEachIndexed { index, alt -> claim(alt, if (index == 0) settings.altName else "${settings.altName} ${index + 1}") }
        if (settings.hideOthers) {
            for (other in settings.others) {
                if (own != null && other.equals(own, ignoreCase = true)) continue
                if (settings.nicknames.any { it.equals(other, ignoreCase = true) }) continue
                claim(other, pseudonyms.of(other, settings.otherPrefix))
            }
        }
        return names
    }

    private fun literals(settings: HideSettings, custom: CustomRules.Parsed): List<Literal> {
        val literals = ArrayList(custom.literals)
        if (settings.hidePaths) {
            settings.homePath?.takeIf { it.length > 3 }?.let { home ->
                literals.add(Literal(home.replace('/', '\\'), "~"))
                literals.add(Literal(home.replace('\\', '/'), "~"))
            }
        }
        if (settings.hideAddresses) {
            for (address in settings.addresses) {
                for (variant in addressVariants(address)) literals.add(Literal(variant, settings.hiddenText))
            }
        }
        return literals.distinctBy { it.text.lowercase() }
    }

    private fun patterns(settings: HideSettings, custom: CustomRules.Parsed): List<PatternRule> {
        val patterns = ArrayList(custom.patterns)
        fun builtin(regex: Regex) {
            patterns.add(PatternRule(regex, settings.hiddenText, BuiltinRules.needsDigit(regex)))
        }
        if (settings.hideIps) builtin(BuiltinRules.ipv4)
        if (settings.hideLobbyIds) BuiltinRules.lobbyIdsFor(settings.currentHost).forEach(::builtin)
        if (settings.hideCoordinates) BuiltinRules.coordinates.forEach(::builtin)
        return patterns
    }

    fun addressVariants(address: String): List<String> {
        val trimmed = address.trim().trimEnd('.')
        if (trimmed.length < 4) return emptyList()
        return listOf(trimmed, hostOf(trimmed)).filter { it.length >= 4 }.distinct()
    }

    fun hostOf(address: String): String {
        val trimmed = address.trim()
        if (trimmed.startsWith('[')) return trimmed.substringAfter('[').substringBefore(']')
        return if (trimmed.count { it == ':' } == 1) trimmed.substringBefore(':') else trimmed
    }
}
