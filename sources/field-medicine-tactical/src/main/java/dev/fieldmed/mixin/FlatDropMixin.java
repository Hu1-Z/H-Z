package dev.fieldmed.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.fieldmed.Kit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
abstract class FlatDropMixin {
   @Inject(
      method = "render(Lnet/minecraft/world/entity/item/ItemEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void fieldmed$flat(ItemEntity var1, float var2, float var3, PoseStack var4, MultiBufferSource var5, int var6, CallbackInfo var7) {
      if (Kit.localMode.getAsBoolean()) {
         var4.pushPose();
         boolean gun=dev.fieldmed.Pockets.gun(var1.getItem());
         double lift=0.048;
         if(gun){
            lift=0.10;
            var pos=var1.blockPosition();
            for(var p:new net.minecraft.core.BlockPos[]{pos,pos.below()}){
               var state=var1.level().getBlockState(p);
               if(state.is(net.minecraft.world.level.block.Blocks.SNOW)){
                  double top=p.getY()+state.getValue(net.minecraft.world.level.block.SnowLayerBlock.LAYERS)/8.0;
                  lift=Math.max(lift,Math.min(1.0,top-var1.getY()+0.10));
               }
            }
         }
         var4.translate(0.0,lift,0.0);
         var4.mulPose(Axis.YP.rotationDegrees(var1.getUUID().hashCode() % 180));
         var4.mulPose(Axis.XP.rotationDegrees(-90.0F));
         var4.scale(0.56F, 0.56F, gun?0.25F:0.085F);
         Minecraft.getInstance()
            .getItemRenderer()
            .renderStatic(var1.getItem(), ItemDisplayContext.FIXED, var6, OverlayTexture.NO_OVERLAY, var4, var5, var1.level(), var1.getId());
         var4.popPose();
         var7.cancel();
      }
   }
}
