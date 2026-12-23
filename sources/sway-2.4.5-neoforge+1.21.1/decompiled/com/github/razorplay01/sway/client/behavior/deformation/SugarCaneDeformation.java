package com.github.razorplay01.sway.client.behavior.deformation;

import com.github.razorplay01.sway.api.behavior.contributors.DeformationContributor;
import com.github.razorplay01.sway.client.behavior.multiblock.SugarCaneMultiblockBehavior;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class SugarCaneDeformation implements DeformationContributor {
   public static final SugarCaneDeformation INSTANCE = new SugarCaneDeformation();

   @Override
   public boolean appliesTo(BlockState state) {
      return SugarCaneMultiblockBehavior.isStackable(state);
   }

   @Override
   public float getVertexWeight(float vertexY, BlockState state, BlockPos pos) {
      if (pos != null && SugarCaneMultiblockBehavior.isStackable(state)) {
         ClientLevel level = Minecraft.getInstance().level;
         if (level == null) {
            return 0.0F;
         }

         BlockPos bottom = pos;

         while (SugarCaneMultiblockBehavior.isStackable(level.getBlockState(bottom.below()))) {
            bottom = bottom.below();
         }

         int totalHeight = 0;

         for (BlockPos current = bottom; SugarCaneMultiblockBehavior.isStackable(level.getBlockState(current)); current = current.above()) {
            totalHeight++;
         }

         int segmentIndex = pos.getY() - bottom.getY();
         float absoluteHeight = segmentIndex + vertexY;
         float progress = absoluteHeight / totalHeight;
         return progress > 0.05F ? progress * progress : 0.0F;
      } else {
         return vertexY > 0.05F ? vertexY * vertexY : 0.0F;
      }
   }

   @Override
   public float getDeformationScale(BlockState state, BlockPos pos) {
      return 0.5F;
   }
}
