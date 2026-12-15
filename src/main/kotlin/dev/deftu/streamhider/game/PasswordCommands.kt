package dev.deftu.streamhider.game

import dev.deftu.streamhider.Hider

object PasswordCommands {
    private val COMMANDS = arrayOf("login", "l", "log", "register", "reg", "changepassword", "cp", "unregister", "unreg")

    // Runs several times a frame while chat is open, so no regex or substrings.
    @JvmStatic
    fun hiddenFrom(text: String): Int {
        if (text.isEmpty() || text[0] != '/' || !Hider.hidesPasswords()) return -1
        val space = text.indexOf(' ')
        if (space < 0) return -1
        for (command in COMMANDS) {
            if (command.length == space - 1 && text.regionMatches(1, command, 0, command.length, ignoreCase = true)) {
                return space + 1
            }
        }
        return -1
    }
}
