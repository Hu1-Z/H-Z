package com.railwayteam.railways.neoforge.mixin.client;

import com.railwayteam.railways.content.switches.TrainHUDSwitchExtension;
import com.simibubi.create.content.trains.TrainHUD;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TrainHUD.class, remap = false)
public class TrainHUDMixin {
   @Inject(method = "renderOverlay", at = @At("HEAD"), require = 0)
   private static void renderOverlayHook(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
      float partialTicks = deltaTracker.getGameTimeDeltaPartialTick(false);
      int width = graphics.guiWidth();
      int height = graphics.guiHeight();
      TrainHUDSwitchExtension.renderOverlay(graphics, partialTicks, width, height);
   }
}
