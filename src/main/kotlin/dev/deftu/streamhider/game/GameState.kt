package dev.deftu.streamhider.game

import dev.deftu.streamhider.Background
import java.io.File
import java.util.UUID
//? if >=1.21 {
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ServerList
//?} else {
/*import net.minecraft.client.Minecraft
import net.minecraft.client.options.ServerList
*///?}

object GameState {
    @Volatile
    private var saved: List<String> = emptyList()
    private var savedStamp = Long.MIN_VALUE

    private val minecraft: Minecraft
        get() = Minecraft.getInstance()

    // servers.dat is only read on the background thread, so the render thread never touches the disk.
    fun watchSavedServers() {
        Background.every(5, initialDelay = 5, ::pollSavedServers)
    }

    fun ownName(): String? =
        //? if >=1.21 {
        minecraft.user.name
        //?} else {
        /*minecraft.getSession().getUsername()
        *///?}

    fun ownId(): UUID? =
        //? if >=1.21 {
        minecraft.user.profileId
        //?} else {
        /*minecraft.getSession().getProfile().getId()
        *///?}
            ?: ownName()?.let { UUID.nameUUIDFromBytes("OfflinePlayer:$it".toByteArray(Charsets.UTF_8)) }

    fun onlinePlayers(): List<String> =
        //? if >=1.21 {
        minecraft.connection?.onlinePlayers?.mapNotNull { it.profile.name }.orEmpty()
        //?} else {
        /*minecraft.getNetworkHandler()?.getOnlinePlayers()?.mapNotNull { it.getProfile().getName() }.orEmpty()
        *///?}

    fun isListed(info: Any, id: UUID): Boolean =
        //? if >=1.21 {
        minecraft.connection?.getPlayerInfo(id) === info
        //?} else {
        /*true
        *///?}

    fun currentAddress(): String? =
        //? if >=1.21 {
        minecraft.currentServer?.ip
        //?} else {
        /*minecraft.getCurrentServerEntry()?.ip
        *///?}

    fun lastTypedAddress(): String? =
        //? if >=1.21 {
        minecraft.options.lastMpIp
        //?} else {
        /*minecraft.options.lastServer
        *///?}

    fun savedAddresses(): List<String> = saved

    private fun pollSavedServers() {
        val file = File(gameDirectory(), "servers.dat")
        val stamp = if (file.exists()) file.lastModified() else 0L
        if (stamp == savedStamp) return
        savedStamp = stamp
        val list = ServerList(minecraft)
        list.load()
        saved = (0 until list.size()).map { list.get(it).ip }
    }

    fun rewrapChat() {
        //? if >=26.2 {
        minecraft.gui.hud.chat.rescaleChat()
        //?} else if >=1.21 {
        /*minecraft.gui.chat.rescaleChat()
        *///?} else {
        /*minecraft.gui.getChat().reset()
        *///?}
    }

    private fun gameDirectory(): File =
        //? if >=1.21 {
        minecraft.gameDirectory
        //?} else {
        /*minecraft.gameDir
        *///?}
}
