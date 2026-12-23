package com.copycatsplus.copycats.content.copycat.slab;

import com.copycatsplus.copycats.CCBlocks;
import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadAutoCull;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlock;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

public class CopycatMultiSlabModelCore extends CopycatModelCore {
   @Override
   public void registerModels(List<CopycatModelCore.ModelEntry> entries) {
      this.registerForMultiState(entries, (IMultiStateCopycatBlock)CCBlocks.COPYCAT_SLAB.get(), false);
   }

   @Override
   public void emitCopycatQuads(String key, BlockState state, CopycatRenderContext context, BlockState material) {
      if (!Objects.equals(key, SlabType.TOP.getSerializedName()) || state.getValue(CopycatSlabBlock.SLAB_TYPE) != SlabType.BOTTOM) {
         if (!Objects.equals(key, SlabType.BOTTOM.getSerializedName()) || state.getValue(CopycatSlabBlock.SLAB_TYPE) != SlabType.TOP) {
            Axis axis = (Axis)state.getValue(CopycatSlabBlock.AXIS);
            Direction facing = Direction.fromAxisAndDirection(
               axis, Objects.equals(key, SlabType.BOTTOM.getSerializedName()) ? AxisDirection.POSITIVE : AxisDirection.NEGATIVE
            );
            if (facing.getAxis().isHorizontal()) {
               QuadAutoCull autoCull = CopycatRenderContext.autoCull(CopycatRenderContext.aabb(16.0, 16.0, 8.0));
               AssemblyTransform transform = t -> t.rotateY((int)facing.toYRot());
               context.assemblePiece(
                  transform,
                  CopycatRenderContext.vec3(0.0, 0.0, 0.0),
                  CopycatRenderContext.aabb(16.0, 16.0, 4.0),
                  CopycatRenderContext.cull(MutableCullFace.SOUTH),
                  autoCull
               );
               context.assemblePiece(
                  transform,
                  CopycatRenderContext.vec3(0.0, 0.0, 4.0),
                  CopycatRenderContext.aabb(16.0, 16.0, 4.0).move(0.0, 0.0, 12.0),
                  CopycatRenderContext.cull(MutableCullFace.NORTH),
                  autoCull
               );
            } else {
               QuadAutoCull autoCull = CopycatRenderContext.autoCull(CopycatRenderContext.aabb(16.0, 8.0, 16.0));
               AssemblyTransform transform = t -> t.flipY(facing.getAxisDirection() == AxisDirection.NEGATIVE);
               context.assemblePiece(
                  transform,
                  CopycatRenderContext.vec3(0.0, 0.0, 0.0),
                  CopycatRenderContext.aabb(16.0, 4.0, 16.0),
                  CopycatRenderContext.cull(MutableCullFace.UP),
                  autoCull
               );
               context.assemblePiece(
                  transform,
                  CopycatRenderContext.vec3(0.0, 4.0, 0.0),
                  CopycatRenderContext.aabb(16.0, 4.0, 16.0).move(0.0, 12.0, 0.0),
                  CopycatRenderContext.cull(MutableCullFace.DOWN),
                  autoCull
               );
            }
         }
      }
   }
}
