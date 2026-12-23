package fi.dy.masa.malilib.mixin.screen;

import fi.dy.masa.malilib.event.RenderEventHandler;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class MixinHandledScreen {
   @Shadow
   @Nullable
   protected Slot hoveredSlot;

   @Inject(
      method = "renderTooltip(Lnet/minecraft/client/gui/GuiGraphics;II)V",
      at = @At(
         value = "INVOKE",
         shift = Shift.AFTER,
         target = "Lnet/minecraft/client/gui/GuiGraphics;renderTooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;Lnet/minecraft/world/item/ItemStack;II)V"
      )
   )
   private void onRenderTooltip(GuiGraphics drawContext, int x, int y, CallbackInfo ci) {
      if (this.hoveredSlot != null && this.hoveredSlot.hasItem()) {
         ((RenderEventHandler)RenderEventHandler.getInstance()).onRenderTooltipLast(drawContext, this.hoveredSlot.getItem(), x, y);
      }
   }
}
