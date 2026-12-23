package com.cookiecraftmods.mdm.mixin;

import com.cookiecraftmods.mdm.block.FurnitureFootprint;
import com.cookiecraftmods.mdm.block.FurniturePartBlock;
import com.cookiecraftmods.mdm.placement.PlacementOffsetAccess;
import com.cookiecraftmods.mdm.placement.PrecisePlacement;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntity.class)
public abstract class PlacementEntityMixin implements PlacementOffsetAccess {
   @Unique
   private Vec3 mdm$placementOffset;

   @Override
   public Vec3 mdm$getPlacementOffset() {
      return this.mdm$placementOffset;
   }

   @Override
   public void mdm$setPlacementOffset(Vec3 offset) {
      this.mdm$placementOffset = offset;
      PrecisePlacement.clientDataChanged.accept((BlockEntity)this, offset);
   }

   @Inject(method = "setLevel", at = @At("RETURN"))
   private void mdm$clientDataReady(CallbackInfo callback) {
      PrecisePlacement.clientDataChanged.accept((BlockEntity)this, this.mdm$placementOffset);
   }

   @Inject(method = "setRemoved", at = @At("HEAD"))
   private void mdm$removeFootprint(CallbackInfo callback) {
      BlockEntity entity = (BlockEntity)this;
      PrecisePlacement.clientDataRemoved.accept(entity);
      Level level = entity.getLevel();
      BlockPos pos = entity.getBlockPos();
      if (this.mdm$placementOffset != null && level instanceof ServerLevel serverLevel) {
         LevelChunk chunk = serverLevel.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
         if (chunk != null && !chunk.getBlockState(pos).is(entity.getBlockState().getBlock())) {
            Vec3 offset = this.mdm$placementOffset;
            VoxelShape full = PrecisePlacement.rawShape(entity.getBlockState(), level, pos, false).move(offset.x, offset.y, offset.z);

            for (BlockPos delta : FurnitureFootprint.offsets(full)) {
               BlockPos cell = pos.offset(delta);
               LevelChunk cellChunk = serverLevel.getChunkSource().getChunkNow(cell.getX() >> 4, cell.getZ() >> 4);
               if (cellChunk != null) {
                  BlockState state = cellChunk.getBlockState(cell);
                  if (state.getBlock() instanceof FurniturePartBlock && FurniturePartBlock.parentPos(state, cell).equals(pos)) {
                     level.setBlock(cell, state.getFluidState().createLegacyBlock(), 3);
                  }
               }
            }
         }
      }
   }
}
