package dev.deftu.streamhider.mixin;

//? if >=1.21 {
import dev.deftu.streamhider.Hider;
import dev.deftu.streamhider.game.StyledText;
import net.minecraft.client.StringSplitter;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(StringSplitter.class)
public class StringSplitterMixin {
    @ModifyVariable(method = "stringWidth(Ljava/lang/String;)F", at = @At("HEAD"), argsOnly = true)
    private String streamhider$hideString(String text) {
        return Hider.string(text);
    }

    @ModifyVariable(method = "stringWidth(Lnet/minecraft/network/chat/FormattedText;)F", at = @At("HEAD"), argsOnly = true)
    private FormattedText streamhider$hideText(FormattedText text) {
        return StyledText.text(text);
    }

    @ModifyVariable(method = "stringWidth(Lnet/minecraft/util/FormattedCharSequence;)F", at = @At("HEAD"), argsOnly = true)
    private FormattedCharSequence streamhider$hideSequence(FormattedCharSequence text) {
        return StyledText.sequence(text);
    }

    @ModifyVariable(method = "splitLines(Lnet/minecraft/network/chat/FormattedText;ILnet/minecraft/network/chat/Style;Ljava/util/function/BiConsumer;)V", at = @At("HEAD"), argsOnly = true)
    private FormattedText streamhider$hideWrapped(FormattedText text) {
        return StyledText.text(text);
    }
}
//?} else {
/*import net.minecraft.client.render.TextRenderer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(TextRenderer.class)
public class StringSplitterMixin {
}
*///?}
