package noppes.npcs.blocks.tiles;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileColorable extends TileNpcEntity {
   public int color = 14;
   public int rotation;

   public TileColorable(BlockEntityType<?> p_i48289_1_, BlockPos pos, BlockState state) {
      super(p_i48289_1_, pos, state);
   }

   @Override
   protected void loadAdditional(CompoundTag compound, Provider registries) {
      super.loadAdditional(compound, registries);
      this.color = compound.getInt("BannerColor");
      this.rotation = compound.getInt("BannerRotation");
   }

   protected void saveAdditional(CompoundTag compound, Provider registries) {
      compound.putInt("BannerColor", this.color);
      compound.putInt("BannerRotation", this.rotation);
      super.saveAdditional(compound, registries);
   }

   public boolean canUpdate() {
      return false;
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      CompoundTag compound = new CompoundTag();
      this.saveAdditional(compound, registries);
      compound.remove("Items");
      compound.remove("ExtraData");
      return compound;
   }

   public int powerProvided() {
      return 0;
   }
}
