package noppes.npcs.blocks.tiles;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import noppes.npcs.CustomBlocks;

public class TileCopy extends BlockEntity {
   public short length = 10;
   public short width = 10;
   public short height = 10;
   public String name = "";

   public TileCopy(BlockPos pos, BlockState state) {
      super(CustomBlocks.tile_copy, pos, state);
   }

   protected void loadAdditional(CompoundTag compound, Provider registries) {
      super.loadAdditional(compound, registries);
      this.length = compound.getShort("Length");
      this.width = compound.getShort("Width");
      this.height = compound.getShort("Height");
      this.name = compound.getString("Name");
   }

   protected void saveAdditional(CompoundTag compound, Provider registries) {
      compound.putShort("Length", this.length);
      compound.putShort("Width", this.width);
      compound.putShort("Height", this.height);
      compound.putString("Name", this.name);
      super.saveAdditional(compound, registries);
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      CompoundTag compound = new CompoundTag();
      compound.putInt("x", this.worldPosition.getX());
      compound.putInt("y", this.worldPosition.getY());
      compound.putInt("z", this.worldPosition.getZ());
      compound.putShort("Length", this.length);
      compound.putShort("Width", this.width);
      compound.putShort("Height", this.height);
      return compound;
   }
}
