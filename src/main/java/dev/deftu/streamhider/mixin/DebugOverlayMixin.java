package dev.deftu.streamhider.mixin;

import dev.deftu.streamhider.Hider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >=1.21.9 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.deftu.streamhider.redact.DebugLines;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
//?} else {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.deftu.streamhider.redact.DebugLines;
import java.util.List;
*///?}
//? if >=26.4 {
/*import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
*///?} else if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else if >=1.21.9 {
/*import net.minecraft.resources.ResourceLocation;
*///?}
//? if >=1.21.9 {
//?} else if >=1.21 {
/*import net.minecraft.client.gui.components.DebugScreenOverlay;
*///?} else {
/*import net.minecraft.client.gui.overlay.DebugOverlay;
*///?}

//? if >=1.21 {
@Mixin(DebugScreenOverlay.class)
//?} else {
/*@Mixin(DebugOverlay.class)
*///?}
public class DebugOverlayMixin {
    //? if >=26.4 {
    /*// Needs the entry id and has to skip the lookup, which no allocation-free injector allows.
    // Only runs while the debug screen is open.
    @WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Registry;getValue(Lnet/minecraft/resources/ResourceKey;)Ljava/lang/Object;"))
    private Object streamhider$hideLocationEntries(Registry<?> registry, ResourceKey<?> key, Operation<Object> original) {
        if (Hider.hidesDebugLocation() && DebugLines.INSTANCE.hidesEntry(key.identifier().getPath())) return null;
        return original.call(registry, key);
    }
    *///?} else if >=26.1 {
    // Needs the entry id and has to skip the lookup, which no allocation-free injector allows.
    // Only runs while the debug screen is open.
    @WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/debug/DebugScreenEntries;getEntry(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/gui/components/debug/DebugScreenEntry;"))
    private DebugScreenEntry streamhider$hideLocationEntries(Identifier id, Operation<DebugScreenEntry> original) {
        if (Hider.hidesDebugLocation() && DebugLines.INSTANCE.hidesEntry(id.getPath())) return null;
        return original.call(id);
    }
    //?} else if >=1.21.11 {
    /*// Needs the entry id and has to skip the lookup, which no allocation-free injector allows.
    // Only runs while the debug screen is open.
    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/debug/DebugScreenEntries;getEntry(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/gui/components/debug/DebugScreenEntry;"))
    private DebugScreenEntry streamhider$hideLocationEntries(Identifier id, Operation<DebugScreenEntry> original) {
        if (Hider.hidesDebugLocation() && DebugLines.INSTANCE.hidesEntry(id.getPath())) return null;
        return original.call(id);
    }
    *///?} else if >=1.21.9 {
    /*// Needs the entry id and has to skip the lookup, which no allocation-free injector allows.
    // Only runs while the debug screen is open.
    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/debug/DebugScreenEntries;getEntry(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/gui/components/debug/DebugScreenEntry;"))
    private DebugScreenEntry streamhider$hideLocationEntries(ResourceLocation id, Operation<DebugScreenEntry> original) {
        if (Hider.hidesDebugLocation() && DebugLines.INSTANCE.hidesEntry(id.getPath())) return null;
        return original.call(id);
    }
    *///?} else if >=1.21 {
    /*@ModifyReturnValue(method = {"getGameInformation", "getSystemInformation"}, at = @At("RETURN"))
    private List<String> streamhider$hideLocationLines(List<String> lines) {
        return Hider.hidesDebugLocation() ? DebugLines.INSTANCE.filter(lines) : lines;
    }
    *///?} else {
    /*@ModifyReturnValue(method = {"getGameInfo", "getSystemInfo"}, at = @At("RETURN"))
    private List<String> streamhider$hideLocationLines(List<String> lines) {
        return Hider.hidesDebugLocation() ? DebugLines.INSTANCE.filter(lines) : lines;
    }
    *///?}
}
