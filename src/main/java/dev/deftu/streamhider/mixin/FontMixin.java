package dev.deftu.streamhider.mixin;

import dev.deftu.streamhider.Hider;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.client.gui.Font;
//? if >=1.21 {
import dev.deftu.streamhider.game.StyledText;
import net.minecraft.util.FormattedCharSequence;
//?}

//? if >=1.21 {
@Mixin(Font.class)
//?} else {
/*// Argentum answers width from a cancelling HEAD inject. A lower priority puts the hidden
// text in place before it measures.
@Mixin(value = Font.class, priority = 900)
*///?}
public class FontMixin {
    //? if >=1.21.6 {
    @ModifyVariable(method = "prepareText(Ljava/lang/String;FFIZI)Lnet/minecraft/client/gui/Font$PreparedText;", at = @At("HEAD"), argsOnly = true)
    private @Nullable String streamhider$hideString(@Nullable String text) {
        return Hider.string(text);
    }
    //?} else if >=1.21 {
    /*@ModifyVariable(method = "drawInternal(Ljava/lang/String;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;IIZ)I", at = @At("HEAD"), argsOnly = true)
    private @Nullable String streamhider$hideString(@Nullable String text) {
        return Hider.string(text);
    }
    *///?} else {
    /*// PolyNametag draws nametag shadows through drawLayer directly, skipping draw.
    @ModifyVariable(method = "drawLayer(Ljava/lang/String;FFIZ)I", at = @At("HEAD"), argsOnly = true)
    private @Nullable String streamhider$hideDrawn(@Nullable String text) {
        return Hider.string(text);
    }

    @ModifyVariable(method = "width(Ljava/lang/String;)I", at = @At("HEAD"), argsOnly = true)
    private @Nullable String streamhider$hideMeasured(@Nullable String text) {
        return Hider.string(text);
    }

    @ModifyVariable(method = "split(Ljava/lang/String;I)Ljava/util/List;", at = @At("HEAD"), argsOnly = true)
    private @Nullable String streamhider$hideWrapped(@Nullable String text) {
        return Hider.string(text);
    }

    @ModifyVariable(method = "trim(Ljava/lang/String;IZ)Ljava/lang/String;", at = @At("HEAD"), argsOnly = true)
    private @Nullable String streamhider$hideTrimmed(@Nullable String text) {
        return Hider.string(text);
    }
    *///?}

    //? if >=1.21.11 {
    @ModifyVariable(method = "prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;", at = @At("HEAD"), argsOnly = true)
    private @Nullable FormattedCharSequence streamhider$hideSequence(@Nullable FormattedCharSequence text) {
        return StyledText.sequence(text);
    }
    //?} else if >=1.21.6 {
    /*@ModifyVariable(method = "prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZI)Lnet/minecraft/client/gui/Font$PreparedText;", at = @At("HEAD"), argsOnly = true)
    private @Nullable FormattedCharSequence streamhider$hideSequence(@Nullable FormattedCharSequence text) {
        return StyledText.sequence(text);
    }
    *///?} else if >=1.21.4 {
    /*@ModifyVariable(method = "drawInternal(Lnet/minecraft/util/FormattedCharSequence;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;IIZ)I", at = @At("HEAD"), argsOnly = true)
    private @Nullable FormattedCharSequence streamhider$hideSequence(@Nullable FormattedCharSequence text) {
        return StyledText.sequence(text);
    }
    *///?} else if >=1.21 {
    /*@ModifyVariable(method = "drawInternal(Lnet/minecraft/util/FormattedCharSequence;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)I", at = @At("HEAD"), argsOnly = true)
    private @Nullable FormattedCharSequence streamhider$hideSequence(@Nullable FormattedCharSequence text) {
        return StyledText.sequence(text);
    }
    *///?}

    //? if >=26.2 {
    @ModifyVariable(method = "prepare8xTextOutline", at = @At("HEAD"), argsOnly = true)
    private @Nullable FormattedCharSequence streamhider$hideOutlined(@Nullable FormattedCharSequence text) {
        return StyledText.sequence(text);
    }
    //?} else if >=1.21 {
    /*@ModifyVariable(method = "drawInBatch8xOutline", at = @At("HEAD"), argsOnly = true)
    private @Nullable FormattedCharSequence streamhider$hideOutlined(@Nullable FormattedCharSequence text) {
        return StyledText.sequence(text);
    }
    *///?}
}
