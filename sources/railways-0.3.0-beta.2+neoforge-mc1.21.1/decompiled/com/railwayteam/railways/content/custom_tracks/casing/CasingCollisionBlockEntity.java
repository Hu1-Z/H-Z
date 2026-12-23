package com.railwayteam.railways.content.custom_tracks.casing;

import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class CasingCollisionBlockEntity extends SyncedBlockEntity {
   int keepAlive;

   public CasingCollisionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   public void randomTick() {
      this.keepAlive--;
      if (this.keepAlive <= 0 && this.level != null) {
         this.level.removeBlock(this.worldPosition, false);
      }
   }

   public void keepAlive() {
      this.keepAlive = 3;
   }
}
