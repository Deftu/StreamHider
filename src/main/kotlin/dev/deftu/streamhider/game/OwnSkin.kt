package dev.deftu.streamhider.game

import com.mojang.authlib.GameProfile
import dev.deftu.streamhider.Hider
import dev.deftu.streamhider.redact.SkinMode
import java.util.UUID
//? if >=1.21.9 {
import java.util.function.Supplier
import net.minecraft.client.Minecraft
import net.minecraft.client.resources.DefaultPlayerSkin
import net.minecraft.world.entity.player.PlayerSkin
//?} else if >=1.21 {
/*import java.util.function.Supplier
import net.minecraft.client.Minecraft
import net.minecraft.client.resources.DefaultPlayerSkin
import net.minecraft.client.resources.PlayerSkin
*///?} else {
/*import com.mojang.authlib.minecraft.MinecraftProfileTexture
import net.minecraft.client.Minecraft
import net.minecraft.client.Session
import net.minecraft.client.resource.skin.SkinManager
import net.minecraft.resources.ResourceLocation
*///?}

object OwnSkin {
    //? if >=1.21 {
    private var lookupProfile: GameProfile? = null
    private var lookup: Supplier<PlayerSkin>? = null

    /**
     * Your real skin only replaces the server's player list entry. Mods like Essential build
     * their own entries for skin previews, and those keep the skin they were given.
     */
    @JvmStatic
    fun swap(entry: Any, id: UUID, name: String?, skin: PlayerSkin): PlayerSkin = when (Hider.skinFor(id, name)) {
        SkinMode.REAL -> (if (GameState.isListed(entry, id)) skin() else null) ?: skin
        SkinMode.DEFAULT -> DefaultPlayerSkin.get(id)
        SkinMode.OFF -> skin
    }

    @JvmStatic
    fun skin(): PlayerSkin? {
        val minecraft = Minecraft.getInstance()
        val profile = minecraft.gameProfile
        // Keep the skin the server sent if the profile failed to download
        if (!profile.properties.containsKey("textures")) return null
        if (profile !== lookupProfile) {
            lookup = runCatching {
                //? if >=1.21.9 {
                minecraft.skinManager.createLookup(profile, false)
                //?} else {
                /*minecraft.skinManager.lookupInsecure(profile)
                *///?}
            }.getOrNull()
            lookupProfile = profile
        }
        return lookup?.get()
    }
    //?} else {
    /*@Volatile
    private var session: Session? = null

    @JvmStatic
    @Volatile
    var skin: ResourceLocation? = null
        private set

    @JvmStatic
    @Volatile
    var model: String? = null
        private set

    @JvmStatic
    @Volatile
    var cape: ResourceLocation? = null
        private set

    @JvmStatic
    fun request() {
        val minecraft = Minecraft.getInstance()
        val current = minecraft.getSession()
        if (current === session) return
        val account = current.getProfile()
        // Offline sessions have no UUID, and the skin manager needs one.
        val id = account.getId() ?: minecraft.player?.getUuid() ?: return
        session = current
        skin = null
        model = null
        cape = null
        minecraft.getSkinManager().register(GameProfile(id, account.getName()), SkinManager.SkinTextureCallback { type, location, texture ->
            if (session !== current) return@SkinTextureCallback
            when (type) {
                MinecraftProfileTexture.Type.SKIN -> {
                    model = texture.getMetadata("model") ?: "default"
                    skin = location
                }
                MinecraftProfileTexture.Type.CAPE -> cape = location
                else -> {}
            }
        }, false)
    }
    *///?}
}
