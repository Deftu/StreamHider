package dev.deftu.streamhider.mixin;

import dev.deftu.streamhider.Hider;
import org.spongepowered.asm.mixin.Mixin;

//? if >=1.21 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.deftu.streamhider.game.StyledText;
import net.minecraft.client.gui.Font;
import net.minecraft.util.FormattedCharSequence;
//?} else {
/*import net.minecraft.client.gui.Font;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
*///?}
//? if >=26 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else if >=1.21 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

// HUD mods can take text over here and draw it without Font, so the font hooks never see it.
//? if >=26 {
// Only a wrapper outside theirs runs first, so this @WrapMethod's per-call allocation is accepted.
@Mixin(value = GuiGraphicsExtractor.class, priority = 2000)
//?} else if >=1.21 {
/*// Only a wrapper outside theirs runs first, so this @WrapMethod's per-call allocation is accepted.
@Mixin(value = GuiGraphics.class, priority = 2000)
*///?} else {
/*// The lower priority swaps the text in before a cancelling inject at the head of draw.
@Mixin(value = Font.class, priority = 900)
*///?}
public class GuiTextMixin {
    //? if >=26 {
    @WrapMethod(method = "text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V")
    private void streamhider$hideString(Font font, String text, int x, int y, int color, boolean shadow, Operation<Void> original) {
        original.call(font, Hider.string(text), x, y, color, shadow);
    }

    @WrapMethod(method = "text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V")
    private void streamhider$hideSequence(Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow, Operation<Void> original) {
        original.call(font, StyledText.sequence(text), x, y, color, shadow);
    }
    //?} else if >=1.21.6 {
    /*@WrapMethod(method = "drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V")
    private void streamhider$hideString(Font font, String text, int x, int y, int color, boolean shadow, Operation<Void> original) {
        original.call(font, Hider.string(text), x, y, color, shadow);
    }

    @WrapMethod(method = "drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V")
    private void streamhider$hideSequence(Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow, Operation<Void> original) {
        original.call(font, StyledText.sequence(text), x, y, color, shadow);
    }
    *///?} else if >=1.21 {
    /*@WrapMethod(method = "drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)I")
    private int streamhider$hideString(Font font, String text, int x, int y, int color, boolean shadow, Operation<Integer> original) {
        return original.call(font, Hider.string(text), x, y, color, shadow);
    }

    @WrapMethod(method = "drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)I")
    private int streamhider$hideSequence(Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow, Operation<Integer> original) {
        return original.call(font, StyledText.sequence(text), x, y, color, shadow);
    }
    *///?} else {
    /*@ModifyVariable(method = "draw(Ljava/lang/String;FFIZ)I", at = @At("HEAD"), argsOnly = true)
    private @Nullable String streamhider$hideString(@Nullable String text) {
        return Hider.string(text);
    }
    *///?}
}
