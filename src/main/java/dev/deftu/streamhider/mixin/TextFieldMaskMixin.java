package dev.deftu.streamhider.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.deftu.streamhider.game.FieldMask;
import dev.deftu.streamhider.game.MaskedField;
import dev.deftu.streamhider.game.Stars;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

//? if >=1.21 {
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
//?} else {
/*import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.TextRenderer;
*///?}

//? if >=1.21 {
@Mixin(EditBox.class)
//?} else {
/*@Mixin(TextFieldWidget.class)
*///?}
public abstract class TextFieldMaskMixin implements MaskedField {
    //? if >=1.21 {
    @Shadow
    private String value;

    @Shadow
    private int displayPos;
    //?} else {
    /*@Shadow
    private String text;

    @Shadow
    private int firstCharacterIndex;

    @Shadow
    private int selectionStart;
    *///?}

    @Unique
    private FieldMask streamhider$mask;

    @Override
    public void streamhider$setMask(FieldMask mask) {
        this.streamhider$mask = mask;
    }

    @Unique
    private String streamhider$value() {
        //? if >=1.21 {
        return this.value;
        //?} else {
        /*return this.text;
        *///?}
    }

    @Unique
    private int streamhider$displayStart() {
        //? if >=1.21 {
        return this.displayPos;
        //?} else {
        /*return this.firstCharacterIndex;
        *///?}
    }

    @Unique
    private String streamhider$masked(String text, int offset) {
        FieldMask mask = this.streamhider$mask;
        int hidden = mask == null ? -1 : mask.hiddenFrom(this.streamhider$value());
        if (hidden < 0) return text;
        int from = hidden - offset;
        if (from >= text.length()) return text;
        if (from <= 0) return Stars.of(text.length());
        return text.substring(0, from) + Stars.of(text.length() - from);
    }

    // Measured text doesn't say where in the field it starts. The field only measures from the
    // first visible character or from the start, so check which one it matches.
    @Unique
    private String streamhider$maskedMeasure(String text) {
        if (this.streamhider$mask == null) return text;
        int start = this.streamhider$displayStart();
        return this.streamhider$masked(text, this.streamhider$value().startsWith(text, start) ? start : 0);
    }

    @Unique
    private String streamhider$fit(String text, String fitted, boolean tail) {
        int length = Math.min(fitted.length(), text.length());
        return tail ? text.substring(text.length() - length) : text.substring(0, length);
    }

    //? if >=1.21 {
    // Stars are measured too, so the cursor and selection line up with what's drawn.
    @ModifyArg(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;width(Ljava/lang/String;)I"))
    private String streamhider$measureMasked(String text) {
        return this.streamhider$maskedMeasure(text);
    }

    // Wrapped rather than split into @ModifyArg calls: the fitted stars have to be mapped back
    // onto the real text, which needs both the argument and the result.
    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;plainSubstrByWidth(Ljava/lang/String;I)Ljava/lang/String;"))
    private String streamhider$fitMasked(Font font, String text, int width, Operation<String> original) {
        String masked = this.streamhider$maskedMeasure(text);
        if (masked == text) return original.call(font, text, width);
        return this.streamhider$fit(text, original.call(font, masked, width), false);
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;plainSubstrByWidth(Ljava/lang/String;IZ)Ljava/lang/String;"))
    private String streamhider$fitMaskedTail(Font font, String text, int width, boolean tail, Operation<String> original) {
        String masked = this.streamhider$maskedMeasure(text);
        if (masked == text) return original.call(font, text, width, tail);
        return this.streamhider$fit(text, original.call(font, masked, width, tail), tail);
    }

    //?} else {
    /*// Stars are measured too, so the cursor and selection line up with what's drawn.
    @ModifyArg(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/TextRenderer;getWidth(Ljava/lang/String;)I"))
    private String streamhider$measureMasked(String text) {
        return this.streamhider$maskedMeasure(text);
    }

    // Wrapped rather than split into @ModifyArg calls: the fitted stars have to be mapped back
    // onto the real text, which needs both the argument and the result.
    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/TextRenderer;trim(Ljava/lang/String;I)Ljava/lang/String;"))
    private String streamhider$fitMasked(TextRenderer renderer, String text, int width, Operation<String> original) {
        String masked = this.streamhider$maskedMeasure(text);
        if (masked == text) return original.call(renderer, text, width);
        return this.streamhider$fit(text, original.call(renderer, masked, width), false);
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/TextRenderer;trim(Ljava/lang/String;IZ)Ljava/lang/String;"))
    private String streamhider$fitMaskedTail(TextRenderer renderer, String text, int width, boolean tail, Operation<String> original) {
        String masked = this.streamhider$maskedMeasure(text);
        if (masked == text) return original.call(renderer, text, width, tail);
        return this.streamhider$fit(text, original.call(renderer, masked, width, tail), tail);
    }

    // The first call draws from the first visible character, the second from the cursor. The
    // third is the "_" cursor, which stays as it is.
    @ModifyArg(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/TextRenderer;drawWithShadow(Ljava/lang/String;FFI)I", ordinal = 0), index = 0)
    private String streamhider$drawMaskedBefore(String text) {
        return this.streamhider$masked(text, this.firstCharacterIndex);
    }

    @ModifyArg(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/TextRenderer;drawWithShadow(Ljava/lang/String;FFI)I", ordinal = 1), index = 0)
    private String streamhider$drawMaskedAfter(String text) {
        return this.streamhider$masked(text, this.selectionStart);
    }
    *///?}

    // Masked before the formatters run, so chat's command colours still apply to the stars.
    //? if >=1.21.9 {
    @ModifyArg(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/EditBox;applyFormat(Ljava/lang/String;I)Lnet/minecraft/util/FormattedCharSequence;"), index = 0)
    private String streamhider$drawMasked(String text, int offset) {
        return this.streamhider$masked(text, offset);
    }
    //?} else if >=1.21 {
    /*@ModifyArg(method = "*", at = @At(value = "INVOKE", target = "Ljava/util/function/BiFunction;apply(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"), index = 0)
    private Object streamhider$drawMasked(Object text, Object offset) {
        return this.streamhider$masked((String) text, (Integer) offset);
    }
    *///?}
}
