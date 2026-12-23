package signplates.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import signplates.PlateAppearance;
import signplates.init.SignPlatesModData;

public final class PlateBlockEntity extends BlockEntity {
   public static final ModelProperty<PlateAppearance> APPEARANCE = new ModelProperty();
   private volatile PlateAppearance appearance = PlateAppearance.DEFAULT;
   private long revision;

   public PlateBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)SignPlatesModData.PLATE.get(), pos, state);
   }

   public PlateAppearance appearance() {
      return this.appearance;
   }

   public long revision() {
      return this.revision;
   }

   public boolean update(PlateAppearance next) {
      if (this.appearance.equals(next)) {
         return true;
      }

      if (this.level != null && !this.level.isClientSide()) {
         BlockState state = this.getBlockState();
         if (((Boolean)state.getValue(PlateBlock.GLOW) != next.glow() || (Integer)state.getValue(PlateBlock.LIGHT) != next.light())
            && !this.level
               .setBlock(this.worldPosition, (BlockState)((BlockState)state.setValue(PlateBlock.GLOW, next.glow())).setValue(PlateBlock.LIGHT, next.light()), 3)
            )
          {
            return false;
         }
      }

      this.appearance = next;
      this.revision++;
      this.setChanged();
      this.requestModelDataUpdate();
      if (this.level != null) {
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
      }

      return true;
   }

   public ModelData getModelData() {
      return ModelData.builder().with(APPEARANCE, this.appearance).build();
   }

   protected void saveAdditional(CompoundTag nbt, Provider registries) {
      super.saveAdditional(nbt, registries);
      nbt.put("appearance", this.appearance.save());
   }

   protected void loadAdditional(CompoundTag nbt, Provider registries) {
      super.loadAdditional(nbt, registries);
      this.appearance = nbt.contains("appearance") ? PlateAppearance.load(nbt.getCompound("appearance")) : PlateAppearance.DEFAULT;
      this.revision++;
      if (this.level != null && this.level.isClientSide()) {
         this.requestModelDataUpdate();
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
      }
   }

   public CompoundTag getUpdateTag(Provider registries) {
      return this.saveWithoutMetadata(registries);
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public void onLoad() {
      super.onLoad();
      this.requestModelDataUpdate();
   }
}
