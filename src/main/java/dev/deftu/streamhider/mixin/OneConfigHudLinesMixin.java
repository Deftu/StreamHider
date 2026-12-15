package dev.deftu.streamhider.mixin;

import dev.deftu.streamhider.game.HudText;
import kotlin.jvm.functions.Function0;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// OneConfig HUDs can draw with their own text renderer, skipping Minecraft's font entirely.
@Pseudo
@Mixin(targets = "org.polyfrost.oneconfig.api.hud.v1.RunTextNode", remap = false)
public class OneConfigHudLinesMixin {
    @SuppressWarnings({"rawtypes", "unchecked"})
    @ModifyVariable(method = "setLines", at = @At("HEAD"), argsOnly = true)
    private Function0 streamhider$redactLines(Function0 lines) {
        return HudText.lines(lines);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @ModifyVariable(method = "setCells", at = @At("HEAD"), argsOnly = true)
    private Function0 streamhider$redactCells(Function0 cells) {
        return HudText.cells(cells);
    }
}
