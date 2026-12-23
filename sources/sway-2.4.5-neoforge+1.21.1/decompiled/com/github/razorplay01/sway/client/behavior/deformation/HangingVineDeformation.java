package com.github.razorplay01.sway.client.behavior.deformation;

import com.github.razorplay01.sway.api.behavior.contributors.DeformationContributor;
import com.github.razorplay01.sway.client.behavior.multiblock.HangingVineMultiblockBehavior;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class HangingVineDeformation implements DeformationContributor {
   public static final HangingVineDeformation INSTANCE = new HangingVineDeformation();

   @Override
   public boolean appliesTo(BlockState state) {
      return HangingVineMultiblockBehavior.isHangingVine(state);
   }

   @Override
   public float getVertexWeight(float vertexY, BlockState state, BlockPos pos) {
      if (pos != null && HangingVineMultiblockBehavior.isHangingVine(state)) {
         ClientLevel level = Minecraft.getInstance().level;
         if (level == null) {
            return 0.0F;
         }

         BlockPos anchor = pos;

         while (HangingVineMultiblockBehavior.isHangingVine(level.getBlockState(anchor.above()))) {
            anchor = anchor.above();
         }

         int totalLength = 0;

         for (BlockPos current = anchor; HangingVineMultiblockBehavior.isHangingVine(level.getBlockState(current)); current = current.below()) {
            totalLength++;
         }

         int segmentIndex = Math.abs(pos.getY() - anchor.getY());
         float absoluteDistance = segmentIndex + (1.0F - vertexY);
         float progress = totalLength > 0 ? absoluteDistance / totalLength : 0.0F;
         float weight = progress > 0.05F ? progress * progress * progress : 0.0F;
         if (totalLength <= 1) {
            weight *= 0.4F;
         } else if (totalLength == 2) {
            weight *= 0.6F;
         } else if (totalLength == 3) {
            weight *= 0.8F;
         }

         return weight;
      } else {
         return vertexY > 0.05F ? vertexY * vertexY : 0.0F;
      }
   }

   @Override
   public float getDeformationScale(BlockState state, BlockPos pos) {
      return 0.5F;
   }
}
