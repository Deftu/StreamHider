package dev.deftu.streamhider.game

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
/*import com.mojang.authlib.GameProfile
import com.mojang.authlib.minecraft.MinecraftProfileTexture
import net.minecraft.client.Minecraft
import net.minecraft.client.resource.skin.SkinManager
import net.minecraft.resources.ResourceLocation
*///?}

object OwnSkin {
    //? if >=1.21 {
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
        lookup?.let { return it.get() }
        val minecraft = Minecraft.getInstance()
        val created = runCatching {
            //? if >=1.21.9 {
            minecraft.skinManager.createLookup(minecraft.gameProfile, false)
            //?} else {
            /*minecraft.skinManager.lookupInsecure(minecraft.gameProfile)
            *///?}
        }.getOrNull() ?: return null
        lookup = created
        return created.get()
    }
    //?} else {
    /*@Volatile
    private var requested = false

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
        if (requested) return
        requested = true
        val minecraft = Minecraft.getInstance()
        val session = minecraft.getSession().getProfile()
        // Offline sessions have no UUID, and the skin manager needs one.
        val id = session.getId() ?: minecraft.player?.getUuid() ?: run { requested = false; return }
        val profile = GameProfile(id, session.getName())
        profile.getProperties().putAll(minecraft.getProfileProperties())
        minecraft.getSkinManager().register(profile, SkinManager.SkinTextureCallback { type, location, texture ->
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
