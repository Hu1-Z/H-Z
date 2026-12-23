package net.luckystudio.cozyhome.block.custom.seatable.couches;

import net.luckystudio.cozyhome.block.custom.seatable.SeatWithCushionBlockEntity;
import net.luckystudio.cozyhome.block.util.ModBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class CouchBlockEntity extends SeatWithCushionBlockEntity {
   public CouchBlockEntity(BlockPos pos, BlockState state) {
      super(ModBlockEntityTypes.COUCH_BLOCK_ENTITY, pos, state);
   }

   @Nullable
   public Object getRenderData() {
      return this.components().has(DataComponents.DYED_COLOR) ? ((DyedItemColor)this.components().get(DataComponents.DYED_COLOR)).rgb() : -17170434;
   }
}
