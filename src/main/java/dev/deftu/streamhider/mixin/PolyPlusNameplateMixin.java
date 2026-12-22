package dev.deftu.streamhider.mixin;

import dev.deftu.streamhider.Hider;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

//? if >=1.21 {
import dev.deftu.streamhider.game.StyledText;
import net.minecraft.util.FormattedCharSequence;
//?}

// PolyPlus lays nametags out and draws them one letter at a time, and no text rule can match a
// single letter. The layout is built from the hidden text instead, and the profile name is
// hidden the same way so PolyPlus still finds the name in it.
//? if >=1.21 {
@Pseudo
@Mixin(targets = "org.polyfrost.polyplus.client.nameplate.render.NameTagLayout", remap = false)
public class PolyPlusNameplateMixin {
    @ModifyVariable(method = "scan", at = @At("HEAD"), argsOnly = true)
    private @Nullable FormattedCharSequence streamhider$hideText(@Nullable FormattedCharSequence text) {
        return StyledText.sequence(text);
    }

    @ModifyVariable(method = "scan", at = @At("HEAD"), argsOnly = true)
    private @Nullable String streamhider$hideProfileName(@Nullable String profileName) {
        return Hider.string(profileName);
    }
}
//?} else {
/*@Pseudo
@Mixin(targets = "org.polyfrost.polyplus.client.nameplate.render.NameTagText", remap = false)
public class PolyPlusNameplateMixin {
    @ModifyVariable(method = "layout", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private @Nullable String streamhider$hideText(@Nullable String text) {
        return Hider.string(text);
    }

    @ModifyVariable(method = "layout", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private @Nullable String streamhider$hideProfileName(@Nullable String profileName) {
        return Hider.string(profileName);
    }
}
*///?}
