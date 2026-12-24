package dev.deftu.streamhider.config

import dev.deftu.streamhider.StreamHider
import dev.deftu.streamhider.config.editor.NameListEditor
import dev.deftu.streamhider.config.editor.RuleListEditor
import dev.deftu.streamhider.redact.OwnName
import dev.deftu.streamhider.redact.SkinMode
import org.polyfrost.oneconfig.api.config.v1.KtConfig
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.config.v1.Visualizer
import org.polyfrost.oneconfig.api.platform.v1.DesktopHelper
import org.polyfrost.oneconfig.api.ui.v1.keybind.KeybindHelper
import java.net.URI
//? if <1.9 {
/*import org.polyfrost.oneconfig.internal.legacy.InputConstants
*///?} else {
import com.mojang.blaze3d.platform.InputConstants
//?}

object StreamHiderConfig : KtConfig("streamhider.json", StreamHider.NAME, Category.QOL, StreamHider.ICON) {
    private const val GENERAL = "General"
    private const val NAMES = "Names"
    private const val SERVERS = "Servers"
    private const val LOCATION = "Location"
    private const val CHAT = "Chat"
    private const val CUSTOM = "Custom"
    private const val SUPPORT = "Support"

    // Matches Minecraft's username limit, so the swapped name takes about as much room as a real one.
    const val MAX_NAME_LENGTH = 16

    var enabled by masterToggle()

    var activation by dropdown(
        name = "Hide",
        defaultOption = Activation.ALWAYS,
        options = Activation.entries.toTypedArray(),
        description = "Hide all the time, or only while OBS, Streamlabs, XSplit, Twitch Studio, PRISM or Meld is open.",
        category = GENERAL,
        subcategory = GENERAL,
        stringTransformer = Activation::label,
    )

    var toggleKey by keybind(
        name = "Toggle key",
        def = KeybindHelper.builder().key(InputConstants.KEY_F10).action { pressed: Boolean ->
            if (pressed) StreamHider.toggle()
            true
        }.build(),
        description = "Turns hiding on or off straight away.",
        category = GENERAL,
        subcategory = GENERAL,
    )

    var notifyToggles by switch(
        name = "Toggle notifications",
        def = true,
        description = "Shows a notification when hiding turns on or off.",
        category = GENERAL,
        subcategory = GENERAL,
    )

    var hiddenText by text(
        name = "Hidden text",
        def = "[hidden]",
        description = "What addresses, IPs, lobby IDs, coordinates and your custom words are replaced with.",
        category = GENERAL,
        subcategory = GENERAL,
    )

    var nameMode by dropdown(
        name = "Your name",
        defaultOption = OwnName.REAL_NAME,
        options = OwnName.entries.toTypedArray(),
        description = "Swaps your server nickname, like one from /nick on Hypixel, back to your real username so viewers can't find you by it. Pick a custom name to hide both.",
        category = NAMES,
        subcategory = "You",
        stringTransformer = ::nameModeLabel,
    )
    var customName by text(name = "Custom name", def = "You", description = "Shown instead of your username and your nicknames. Up to 16 characters.", category = NAMES, subcategory = "You", regex = ".{1,$MAX_NAME_LENGTH}")
    var nicknames by Provider(
        "",
        "Your nicknames",
        "Nicknames you use on servers. New ones are added for you when a server says you're nicked.",
        NAMES,
        "You",
        String::class.java,
        Visualizer { prop -> NameListEditor(prop, "Add a nickname", "No nicknames yet.") },
    ).fullWidth()
    var detectNicknames by switch(name = "Add nicknames from chat", def = true, description = "Adds a nickname to your list when a server says \"You are now nicked as\" or \"Your nickname is now\".", category = NAMES, subcategory = "You")
    var ownSkin by dropdown(
        name = "Your skin",
        defaultOption = SkinMode.REAL,
        options = SkinMode.entries.toTypedArray(),
        description = "Puts your own skin back on while you're nicked, so you don't wear the one the server picked. If you show a custom name, pick a default skin too, or viewers can still recognise you.",
        category = NAMES,
        subcategory = "You",
        stringTransformer = ::skinModeLabel,
    )

    var alts by Provider(
        "",
        "Other accounts",
        "Usernames of your other accounts. They're hidden even when other players aren't.",
        NAMES,
        "Other accounts",
        String::class.java,
        Visualizer { prop -> NameListEditor(prop, "Add a username", "No other accounts yet.") },
    ).fullWidth()
    var altName by text(name = "Shown as", def = "Alt", description = "The name your other accounts get. A second one becomes Alt 2, and so on.", category = NAMES, subcategory = "Other accounts")

    var hideOthers by switch(name = "Hide other players' names", def = false, description = "Gives everyone else a numbered name that stays the same until you close the game.", category = NAMES, subcategory = "Other players")
    var otherPrefix by text(name = "Name prefix", def = "Player", description = "Other players show up as this followed by a number.", category = NAMES, subcategory = "Other players")
    var hideOtherSkins by switch(name = "Hide other players' skins", def = false, description = "Shows default skins and no capes on everyone else.", category = NAMES, subcategory = "Other players")

    var hideAddresses by switch(name = "Hide server addresses", def = true, description = "Hides the address of the server you're on and every server in your list.", category = SERVERS, subcategory = SERVERS)
    var maskAddressFields by switch(name = "Hide the address field", def = true, description = "Shows stars instead of the address when adding, editing or joining a server.", category = SERVERS, subcategory = SERVERS)
    var hideIps by switch(name = "Hide IP addresses", def = true, description = "Hides anything that looks like an IP address, like in connection errors.", category = SERVERS, subcategory = SERVERS)
    var hideLobbyIds by switch(name = "Hide lobby IDs", def = true, description = "Hides lobby and game server IDs, like Hypixel's mini45B or \"Lobby #3\", so viewers can't follow you in.", category = SERVERS, subcategory = SERVERS)

    var hideDebugLocation by switch(name = "Hide location in F3", def = true, description = "Removes your coordinates, chunk, biome and the block you're looking at from the debug screen.", category = LOCATION, subcategory = LOCATION)
    var hideCoordinates by switch(name = "Hide coordinates in text", def = true, description = "Hides coordinates in chat, HUD mods and minimaps.", category = LOCATION, subcategory = LOCATION)
    var hidePaths by switch(name = "Hide your computer's username", def = true, description = "Replaces your user folder with ~ in file paths, like when you take a screenshot.", category = LOCATION, subcategory = "Your computer")

    var hidePrivateMessages by switch(name = "Hide private messages", def = false, description = "Replaces direct messages in chat with a note that one arrived.", category = CHAT, subcategory = CHAT)
    var hidePasswords by switch(name = "Hide passwords", def = true, description = "Shows stars for whatever you type after /login, /register and similar commands.", category = CHAT, subcategory = CHAT)
    var hideGroupChat by switch(name = "Hide party and guild chat", def = false, description = "Replaces party, guild and officer chat with a note that a message arrived.", category = CHAT, subcategory = CHAT)

    var customRules by Provider(
        "",
        "Words to hide",
        "Anything else you want hidden, like your real name or socials. Turn on Regex for patterns, like phone numbers. Your rules are only saved on this computer.",
        CUSTOM,
        CUSTOM,
        String::class.java,
        Visualizer { prop -> RuleListEditor(prop) },
    ).fullWidth()

    val openDiscord by button(
        name = "Discord",
        text = "Join",
        description = "Get help or suggest features.",
        category = SUPPORT,
        subcategory = SUPPORT,
    ) { DesktopHelper.browse(URI("https://discord.gg/ubpYRpUknB")) }

    val reportBug by button(
        name = "Report a bug",
        text = "Open",
        description = "Open an issue on GitHub.",
        category = SUPPORT,
        subcategory = SUPPORT,
    ) { DesktopHelper.browse(URI("https://github.com/Deftu/StreamHider/issues")) }

    val copyDebugInfo by button(
        name = "Debug info",
        text = "Copy",
        description = "Copies your versions and mod list, so you can paste them into a bug report.",
        category = SUPPORT,
        subcategory = SUPPORT,
    ) { DebugInfo.copy() }

    val openKofi by button(
        name = "Ko-fi",
        text = "Open",
        description = "Leave a tip if you enjoy the mod.",
        category = SUPPORT,
        subcategory = SUPPORT,
    ) { DesktopHelper.browse(URI("https://go.deftu.dev/kofi")) }

    val moreMods by button(
        name = "More of my mods",
        text = "Open",
        description = "See my other mods on Modrinth.",
        category = SUPPORT,
        subcategory = SUPPORT,
    ) { DesktopHelper.browse(URI("https://go.deftu.dev/modrinth")) }

    init {
        hideIf(::customName) { nameMode != OwnName.CUSTOM }
        hideIf(::otherPrefix) { !hideOthers }
        addCallback(::nameMode) {
            refreshHidden()
            false
        }
        addCallback(::hideOthers) {
            refreshHidden()
            false
        }
    }

    private fun refreshHidden() {
        tree?.map?.values?.forEach { (it as? Property<*>)?.revaluateDisplay() }
    }

    private fun nameModeLabel(mode: OwnName): String = when (mode) {
        OwnName.REAL_NAME -> "Show your real name"
        OwnName.CUSTOM -> "Show a custom name"
        OwnName.OFF -> "Don't change it"
    }

    private fun skinModeLabel(mode: SkinMode): String = when (mode) {
        SkinMode.REAL -> "Show your real skin"
        SkinMode.DEFAULT -> "Show a default skin"
        SkinMode.OFF -> "Don't change it"
    }

    enum class Activation(val label: String) {
        ALWAYS("Always"),
        WHILE_STREAMING("While streaming"),
    }
}
