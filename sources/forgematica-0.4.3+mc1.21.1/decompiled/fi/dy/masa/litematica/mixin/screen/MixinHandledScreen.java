package fi.dy.masa.litematica.mixin.screen;

import fi.dy.masa.litematica.materials.MaterialListHudRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class MixinHandledScreen extends Screen {
   private MixinHandledScreen(Component title) {
      super(title);
   }

   @Inject(
      method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/Renderable;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V")
   )
   private void litematica_renderSlotHighlightsPre(GuiGraphics drawContext, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      MaterialListHudRenderer.renderLookedAtBlockInInventory((AbstractContainerScreen<?>)this, this.minecraft);
   }

   @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("TAIL"))
   private void litematica_renderSlotHighlightsPost(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      MaterialListHudRenderer.renderLookedAtBlockInInventory((AbstractContainerScreen<?>)this, this.minecraft);
   }
}
