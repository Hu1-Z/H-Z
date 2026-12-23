package dev.rilith.swinginglanterns.mixin.client.sable;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.rilith.swinginglanterns.client.util.ClientLanternRenderHelper;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Coerce;

@Pseudo
@Mixin(
   targets = {"dev.ryanhcode.sable.fabric.platform.SableSubLevelRenderPlatformImpl", "dev.ryanhcode.sable.neoforge.platform.SableSubLevelRenderPlatformImpl"},
   remap = false
)
public class SableSubLevelRenderPlatformImplMixin {
   @WrapMethod(method = "tesselateBlock", remap = false, require = 1)
   private void swinginglanterns$renderStaticLanternMicroscopically(
      @Coerce Object blockAndTintGetter,
      @Coerce Object bakedModel,
      @Coerce Object blockState,
      @Coerce Object pos,
      @Coerce Object poseStack,
      @Coerce Object vertexConsumer,
      @Coerce Object randomSource,
      long seed,
      int packedOverlay,
      @Coerce Object renderType,
      Operation<Void> original
   ) {
      if (blockState instanceof BlockState state
         && poseStack instanceof PoseStack matrices
         && ClientLanternRenderHelper.shouldRenderStaticLanternMicroscopically(state)) {
         ClientLanternRenderHelper.pushStaticLanternMicroScale(matrices);

         try {
            original.call(
               new Object[]{blockAndTintGetter, bakedModel, blockState, pos, poseStack, vertexConsumer, randomSource, seed, packedOverlay, renderType}
            );
         } finally {
            matrices.popPose();
         }
      } else {
         original.call(new Object[]{blockAndTintGetter, bakedModel, blockState, pos, poseStack, vertexConsumer, randomSource, seed, packedOverlay, renderType});
      }
   }
}
