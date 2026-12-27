package dev.fieldmed.mixin;

import dev.fieldmed.client.TacticalHudPass;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NeoForge 21.1 Gui.render returns after its entire layer manager and Post event.
 * Run even when a cancellable Pre prevents the normal Post event. */
@Mixin(Gui.class)
abstract class TacticalHudMixin {
    @Inject(method="render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V",at=@At("RETURN"))
    private void fieldmed$afterGui(GuiGraphics graphics,DeltaTracker delta,CallbackInfo ci){
        TacticalHudPass.render(graphics);
    }
}
