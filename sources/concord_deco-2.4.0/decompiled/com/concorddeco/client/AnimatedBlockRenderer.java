package com.concorddeco.client;

import com.concorddeco.block.DecoStructureBlock;
import com.concorddeco.block.entity.AnimatedBlockEntity;
import com.concorddeco.init.DecoBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class AnimatedBlockRenderer extends GeoBlockRenderer<AnimatedBlockEntity> {
   public AnimatedBlockRenderer(DecoBlock definition) {
      super(new AnimatedBlockModel(definition));
   }

   public AABB getRenderBoundingBox(AnimatedBlockEntity entity) {
      return entity.renderBounds();
   }

   public void actuallyRender(
      PoseStack poseStack,
      AnimatedBlockEntity animatable,
      BakedGeoModel model,
      RenderType renderType,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      boolean isReRender,
      float partialTick,
      int packedLight,
      int packedOverlay,
      int colour
   ) {
      super.actuallyRender(
         poseStack, animatable, model, renderType, bufferSource, buffer, isReRender, partialTick, lightOver(animatable, packedLight), packedOverlay, colour
      );
   }

   private static int lightOver(AnimatedBlockEntity animatable, int anchorLight) {
      Level level = animatable.getLevel();
      BlockState state = animatable.getBlockState();
      if (level != null && state.getBlock() instanceof DecoStructureBlock block) {
         Direction var11 = (Direction)state.getValue(DecoStructureBlock.FACING);
         BlockPos anchor = animatable.getBlockPos();
         int blockLight = LightTexture.block(anchorLight);
         int skyLight = LightTexture.sky(anchorLight);

         for (int cell = 1; cell < block.decoShape().cellCount(); cell++) {
            int light = LevelRenderer.getLightColor(level, block.cellPos(anchor, var11, cell));
            blockLight = Math.max(blockLight, LightTexture.block(light));
            skyLight = Math.max(skyLight, LightTexture.sky(light));
         }

         return LightTexture.pack(blockLight, skyLight);
      } else {
         return anchorLight;
      }
   }
}
