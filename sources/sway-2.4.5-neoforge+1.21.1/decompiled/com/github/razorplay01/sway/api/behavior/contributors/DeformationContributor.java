package com.github.razorplay01.sway.api.behavior.contributors;

import com.github.razorplay01.sway.api.behavior.SwayBehavior;
import com.github.razorplay01.sway.client.SwayData;
import com.github.razorplay01.sway.client.render.VertexMutator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public interface DeformationContributor extends SwayBehavior {
   default float getVertexWeight(float vertexY, BlockState state, BlockPos pos) {
      return vertexY > 0.05F ? vertexY * vertexY : 0.0F;
   }

   default float getDeformationScale(BlockState state, BlockPos pos) {
      return 0.45F;
   }

   default void transformQuad(VertexMutator v, SwayData data, BlockState state, BlockPos pos) {
      float scale = this.getDeformationScale(state, pos);
      float dx = data.nx * data.intensity * scale;
      float dz = data.nz * data.intensity * scale;
      if (dx != 0.0F || dz != 0.0F) {
         for (int i = 0; i < v.vertexCount(); i++) {
            float y = v.y(i);
            float weight = this.getVertexWeight(y, state, pos);
            if (weight > 0.0F) {
               v.addOffset(i, dx * weight, 0.0F, dz * weight);
            }
         }
      }
   }
}
