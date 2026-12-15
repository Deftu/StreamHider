package dev.deftu.streamhider.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.deftu.streamhider.Hider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "org.polyfrost.oneconfig.api.hud.v1.TextHud$DisplayTextProvider", remap = false)
public class OneConfigHudTextMixin {
    @ModifyReturnValue(method = "invoke()Ljava/lang/String;", at = @At("RETURN"))
    private String streamhider$redactText(String text) {
        return Hider.string(text);
    }
}
