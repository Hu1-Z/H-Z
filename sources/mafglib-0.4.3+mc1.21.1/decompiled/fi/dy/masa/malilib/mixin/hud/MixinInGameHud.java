package fi.dy.masa.malilib.mixin.hud;

import fi.dy.masa.malilib.event.RenderEventHandler;
import fi.dy.masa.malilib.util.game.IGameHud;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class MixinInGameHud implements IGameHud {
   @Shadow
   @Final
   private Minecraft minecraft;
   @Shadow
   @Final
   private LayeredDraw layers;
   @Shadow
   private int overlayMessageTime;

   @Inject(method = "<init>(Lnet/minecraft/client/Minecraft;)V", at = @At("TAIL"))
   private void malilib_onInit(CallbackInfo info) {
      this.layers.add(this::malilib_renderGameOverlayLastDrawer);
   }

   @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V", at = @At("RETURN"))
   private void malilib_onGameOverlayPost(GuiGraphics context, DeltaTracker tickCounter, CallbackInfo ci) {
      ((RenderEventHandler)RenderEventHandler.getInstance()).onRenderGameOverlayPost(context, this.minecraft, tickCounter.getGameTimeDeltaPartialTick(false));
   }

   @Unique
   private void malilib_renderGameOverlayLastDrawer(GuiGraphics context, DeltaTracker tickCounter) {
      ((RenderEventHandler)RenderEventHandler.getInstance())
         .onRenderGameOverlayLastDrawer(context, this.minecraft, tickCounter.getGameTimeDeltaPartialTick(false));
   }

   @Override
   public void malilib$setOverlayRemaining(int ticks) {
      this.overlayMessageTime = ticks;
   }
}
