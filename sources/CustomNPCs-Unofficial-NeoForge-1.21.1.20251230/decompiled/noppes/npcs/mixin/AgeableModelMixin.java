package noppes.npcs.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.util.FastColor.ARGB32;
import noppes.npcs.client.renderer.RenderNPCInterface;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AgeableListModel.class)
public class AgeableModelMixin<T extends EntityNPCInterface> {
   private boolean isCanceled = false;

   @Inject(at = @At("HEAD"), method = "renderToBuffer", cancellable = true)
   private void renderToBuffer(PoseStack stack, VertexConsumer builder, int light, int overlay, int colorr, CallbackInfo callbackInfo) {
      float a = ARGB32.alpha(colorr);
      if (!this.isCanceled && RenderNPCInterface.currentNpc != null && RenderNPCInterface.currentNpc.display.getTint() < 16777215) {
         this.isCanceled = true;
         int color = RenderNPCInterface.currentNpc.display.getTint();
         float r = color >> 16 & 0xFF;
         float g = color >> 8 & 0xFF;
         float b = color & 0xFF;
         AgeableListModel model = (AgeableListModel)this;
         model.renderToBuffer(stack, builder, light, overlay, ARGB32.color((int)a, (int)r, (int)g, (int)b));
         callbackInfo.cancel();
      } else {
         this.isCanceled = false;
      }
   }
}
