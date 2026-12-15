package dev.deftu.streamhider.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.deftu.streamhider.Hider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "org.polyfrost.evergreenhud.client.hud.PositionHud", remap = false)
public class EvergreenPositionMixin {
    // Each axis can be shown alone with no label, which no text rule can tell from any other number.
    @ModifyExpressionValue(method = "entry", at = @At(value = "INVOKE", target = "Lorg/polyfrost/evergreenhud/client/hud/PositionHud;format(Ljava/lang/Number;)Ljava/lang/String;"))
    private String streamhider$hideCoordinate(String value) {
        return Hider.hidesCoordinates() ? Hider.hiddenText() : value;
    }
}
