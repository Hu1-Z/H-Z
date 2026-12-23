package com.copycatsplus.copycats.mixin.foundation.copycat.multistate;

import com.copycatsplus.copycats.foundation.copycat.CopycatExternalContext;
import com.copycatsplus.copycats.foundation.copycat.multistate.MultiStateTextureAtlasSprite;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBlockRenderer.class)
public class ModelBlockRendererMixin {
   @Inject(
      method = "putQuadData(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lnet/minecraft/client/renderer/block/model/BakedQuad;FFFFIIIII)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/color/block/BlockColors;getColor(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;I)I"
      ),
      require = 0
   )
   private void beforeColor(
      BlockAndTintGetter level,
      BlockState state,
      BlockPos pos,
      VertexConsumer consumer,
      Pose pose,
      BakedQuad quad,
      float brightness0,
      float brightness1,
      float brightness2,
      float brightness3,
      int lightmap0,
      int lightmap1,
      int lightmap2,
      int lightmap3,
      int packedOverlay,
      CallbackInfo ci
   ) {
      if (quad.getSprite() instanceof MultiStateTextureAtlasSprite sprite) {
         CopycatExternalContext.setPropertyForBlockColor(sprite.getProperty());
      }
   }

   @Inject(
      method = "putQuadData(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lnet/minecraft/client/renderer/block/model/BakedQuad;FFFFIIIII)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/color/block/BlockColors;getColor(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;I)I",
         shift = Shift.AFTER
      ),
      require = 0
   )
   private void afterColor(
      BlockAndTintGetter level,
      BlockState state,
      BlockPos pos,
      VertexConsumer consumer,
      Pose pose,
      BakedQuad quad,
      float brightness0,
      float brightness1,
      float brightness2,
      float brightness3,
      int lightmap0,
      int lightmap1,
      int lightmap2,
      int lightmap3,
      int packedOverlay,
      CallbackInfo ci
   ) {
      CopycatExternalContext.setPropertyForBlockColor(null);
   }
}
