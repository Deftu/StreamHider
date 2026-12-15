package dev.deftu.streamhider.mixin;

import dev.deftu.streamhider.game.MaskedField;
import dev.deftu.streamhider.game.PasswordCommands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21 {
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
//?} else {
/*import net.minecraft.client.gui.screen.game.ChatScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
*///?}

@Mixin(ChatScreen.class)
public class ChatPasswordMixin {
    //? if >=1.21 {
    @Shadow
    protected EditBox input;
    //?} else {
    /*@Shadow
    protected TextFieldWidget chatField;
    *///?}

    @Inject(method = "init", at = @At("TAIL"))
    private void streamhider$maskPasswords(CallbackInfo ci) {
        //? if >=1.21 {
        ((MaskedField) this.input).streamhider$setMask(PasswordCommands::hiddenFrom);
        //?} else {
        /*((MaskedField) this.chatField).streamhider$setMask(PasswordCommands::hiddenFrom);
        *///?}
    }
}
