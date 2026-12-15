package dev.deftu.streamhider.mixin;

import dev.deftu.streamhider.Hider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

//? if >=1.21 {
import dev.deftu.streamhider.game.StyledText;
import net.minecraft.client.gui.Font;
import net.minecraft.util.FormattedCharSequence;
//?} else {
/*import net.minecraft.client.render.TextRenderer;
*///?}

//? if >=1.21 {
@Mixin(Font.class)
//?} else {
/*// Argentum answers getWidth from a cancelling HEAD inject. A lower priority puts the hidden
// text in place before it measures.
@Mixin(value = TextRenderer.class, priority = 900)
*///?}
public class FontMixin {
    //? if >=1.21.6 {
    @ModifyVariable(method = "prepareText(Ljava/lang/String;FFIZI)Lnet/minecraft/client/gui/Font$PreparedText;", at = @At("HEAD"), argsOnly = true)
    private String streamhider$hideString(String text) {
        return Hider.string(text);
    }
    //?} else if >=1.21 {
    /*@ModifyVariable(method = "drawInternal(Ljava/lang/String;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;IIZ)I", at = @At("HEAD"), argsOnly = true)
    private String streamhider$hideString(String text) {
        return Hider.string(text);
    }
    *///?} else {
    /*// PolyNametag draws nametag shadows through drawLayer directly, skipping draw.
    @ModifyVariable(method = "drawLayer(Ljava/lang/String;FFIZ)I", at = @At("HEAD"), argsOnly = true)
    private String streamhider$hideDrawn(String text) {
        return Hider.string(text);
    }

    @ModifyVariable(method = "getWidth(Ljava/lang/String;)I", at = @At("HEAD"), argsOnly = true)
    private String streamhider$hideMeasured(String text) {
        return Hider.string(text);
    }

    @ModifyVariable(method = "split(Ljava/lang/String;I)Ljava/util/List;", at = @At("HEAD"), argsOnly = true)
    private String streamhider$hideWrapped(String text) {
        return Hider.string(text);
    }

    @ModifyVariable(method = "trim(Ljava/lang/String;IZ)Ljava/lang/String;", at = @At("HEAD"), argsOnly = true)
    private String streamhider$hideTrimmed(String text) {
        return Hider.string(text);
    }
    *///?}

    //? if >=1.21.11 {
    @ModifyVariable(method = "prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;", at = @At("HEAD"), argsOnly = true)
    private FormattedCharSequence streamhider$hideSequence(FormattedCharSequence text) {
        return StyledText.sequence(text);
    }
    //?} else if >=1.21.6 {
    /*@ModifyVariable(method = "prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZI)Lnet/minecraft/client/gui/Font$PreparedText;", at = @At("HEAD"), argsOnly = true)
    private FormattedCharSequence streamhider$hideSequence(FormattedCharSequence text) {
        return StyledText.sequence(text);
    }
    *///?} else if >=1.21.4 {
    /*@ModifyVariable(method = "drawInternal(Lnet/minecraft/util/FormattedCharSequence;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;IIZ)I", at = @At("HEAD"), argsOnly = true)
    private FormattedCharSequence streamhider$hideSequence(FormattedCharSequence text) {
        return StyledText.sequence(text);
    }
    *///?} else if >=1.21 {
    /*@ModifyVariable(method = "drawInternal(Lnet/minecraft/util/FormattedCharSequence;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)I", at = @At("HEAD"), argsOnly = true)
    private FormattedCharSequence streamhider$hideSequence(FormattedCharSequence text) {
        return StyledText.sequence(text);
    }
    *///?}

    //? if >=26.2 {
    @ModifyVariable(method = "prepare8xTextOutline", at = @At("HEAD"), argsOnly = true)
    private FormattedCharSequence streamhider$hideOutlined(FormattedCharSequence text) {
        return StyledText.sequence(text);
    }
    //?} else if >=1.21 {
    /*@ModifyVariable(method = "drawInBatch8xOutline", at = @At("HEAD"), argsOnly = true)
    private FormattedCharSequence streamhider$hideOutlined(FormattedCharSequence text) {
        return StyledText.sequence(text);
    }
    *///?}
}
