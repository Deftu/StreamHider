package dev.deftu.streamhider.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.deftu.streamhider.Hider;
import dev.deftu.streamhider.game.OwnSkin;
import dev.deftu.streamhider.redact.SkinMode;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

//? if >=1.21.9 {
import net.minecraft.world.entity.player.PlayerSkin;
//?} else if >=1.21 {
/*import net.minecraft.client.resources.PlayerSkin;
*///?}
//? if >=1.21 {
import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.PlayerInfo;
//?} else {
/*import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resource.skin.DefaultSkinUtils;
import net.minecraft.resources.ResourceLocation;
*///?}

@Mixin(PlayerInfo.class)
public class PlayerInfoMixin {
    @Shadow
    @Final
    private GameProfile profile;

    //? if >=1.21.9 {
    @ModifyReturnValue(method = "getSkin", at = @At("RETURN"))
    private PlayerSkin streamhider$swapSkin(PlayerSkin skin) {
        return OwnSkin.swap(this, this.profile.id(), this.profile.name(), skin);
    }
    //?} else if >=1.21 {
    /*@ModifyReturnValue(method = "getSkin", at = @At("RETURN"))
    private PlayerSkin streamhider$swapSkin(PlayerSkin skin) {
        return OwnSkin.swap(this, this.profile.getId(), this.profile.getName(), skin);
    }
    *///?}
       //? if <1.21 {
       /*@ModifyReturnValue(method = "getSkinTexture", at = @At("RETURN"))
       private ResourceLocation streamhider$swapSkin(ResourceLocation skin) {
           SkinMode mode = Hider.skinFor(this.profile.getId(), this.profile.getName());
           if (mode == SkinMode.REAL) {
               OwnSkin.request();
               ResourceLocation own = OwnSkin.getSkin();
               return own != null ? own : skin;
           }
           if (mode == SkinMode.DEFAULT) {
               return DefaultSkinUtils.getDefaultSkin(this.profile.getId());
           }
           return skin;
       }

       @ModifyReturnValue(method = "getModelType", at = @At("RETURN"))
       private String streamhider$swapModel(String model) {
           SkinMode mode = Hider.skinFor(this.profile.getId(), this.profile.getName());
           if (mode == SkinMode.REAL) {
               return OwnSkin.getSkin() != null ? OwnSkin.getModel() : model;
           }
           if (mode == SkinMode.DEFAULT) {
               return DefaultSkinUtils.getDefaultModelType(this.profile.getId());
           }
           return model;
       }

       @ModifyReturnValue(method = "getCapeTexture", at = @At("RETURN"))
       private ResourceLocation streamhider$swapCape(ResourceLocation cape) {
           SkinMode mode = Hider.skinFor(this.profile.getId(), this.profile.getName());
           if (mode == SkinMode.REAL) {
               return OwnSkin.getSkin() != null ? OwnSkin.getCape() : cape;
           }
           if (mode == SkinMode.DEFAULT) {
               return null;
           }
           return cape;
       }
       *///?}
}
