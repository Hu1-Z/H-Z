package fi.dy.masa.malilib.mixin.render;

import fi.dy.masa.malilib.event.RenderEventHandler;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphics.class)
public abstract class MixinDrawContext {
   @Inject(method = "renderTooltip(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V", at = @At("RETURN"))
   private void onRenderTooltip(Font textRenderer, ItemStack stack, int x, int y, CallbackInfo ci) {
      ((RenderEventHandler)RenderEventHandler.getInstance()).onRenderTooltipLast((GuiGraphics)this, stack, x, y);
   }
}
