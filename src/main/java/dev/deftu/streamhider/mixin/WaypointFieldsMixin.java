package dev.deftu.streamhider.mixin;

import org.spongepowered.asm.mixin.Mixin;

//? if >=1.21 {
import dev.deftu.streamhider.game.MaskedField;
import dev.deftu.streamhider.game.WaypointFields;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//?} else {
/*import net.minecraft.client.gui.screen.Screen;
*///?}

// Hooked in vanilla so Xaero's Minimap and JourneyMap aren't needed at compile time.
@Mixin(Screen.class)
public class WaypointFieldsMixin {
    //? if >=1.21 {
    @Inject(method = "addWidget", at = @At("HEAD"))
    private void streamhider$maskWaypointField(GuiEventListener widget, CallbackInfoReturnable<?> cir) {
        if (!(widget instanceof EditBox box) || !WaypointFields.isWaypointScreen(this)) {
            return;
        }

        ((MaskedField) box).streamhider$setMask(text -> WaypointFields.masks(text) ? 0 : -1);
    }
    //?}
}
