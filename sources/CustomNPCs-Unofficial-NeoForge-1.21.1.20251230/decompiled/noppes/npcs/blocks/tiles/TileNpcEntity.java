package noppes.npcs.blocks.tiles;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import noppes.npcs.entity.data.IEntityPersistentData;

public class TileNpcEntity extends BlockEntity {
   public Map<String, Object> tempData = new HashMap<>();

   public TileNpcEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   protected void loadAdditional(CompoundTag compound, Provider registries) {
      super.loadAdditional(compound, registries);
      CompoundTag extraData = compound.getCompound("ExtraData");
      if (!extraData.isEmpty()) {
         ((IEntityPersistentData)this).getPersistentData().put("CustomNPCsData", extraData);
      }
   }
}
