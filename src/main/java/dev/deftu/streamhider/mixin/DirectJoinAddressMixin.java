package dev.deftu.streamhider.mixin;

import dev.deftu.streamhider.Hider;
import dev.deftu.streamhider.game.MaskedField;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21 {
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.DirectJoinServerScreen;
//?} else {
/*import net.minecraft.client.gui.screen.menu.multiplayer.DirectConnectScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
*///?}

//? if >=1.21 {
@Mixin(DirectJoinServerScreen.class)
//?} else {
/*@Mixin(DirectConnectScreen.class)
*///?}
public class DirectJoinAddressMixin {
    //? if >=1.21 {
    @Shadow
    private EditBox ipEdit;
    //?} else {
    /*@Shadow
    private TextFieldWidget serverField;
    *///?}

    @Inject(method = "init", at = @At("TAIL"))
    private void streamhider$maskAddress(CallbackInfo ci) {
        //? if >=1.21 {
        ((MaskedField) this.ipEdit).streamhider$setMask(text -> Hider.masksAddressFields() ? 0 : -1);
        //?} else {
        /*((MaskedField) this.serverField).streamhider$setMask(text -> Hider.masksAddressFields() ? 0 : -1);
        *///?}
    }
}
