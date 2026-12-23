package net.luckystudio.cozyhome.block.custom.restored;

import net.luckystudio.cozyhome.block.util.ModBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity.DataComponentInput;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class TentBlockEntity extends BlockEntity {
   public TentBlockEntity(BlockPos pos, BlockState state) {
      super(ModBlockEntityTypes.TENT_BLOCK_ENTITY, pos, state);
   }

   protected void loadAdditional(CompoundTag nbt, Provider registryLookup) {
      super.loadAdditional(nbt, registryLookup);
   }

   protected void applyImplicitComponents(DataComponentInput components) {
      super.applyImplicitComponents(components);
      this.refreshClientRender();
   }

   @Nullable
   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider registryLookup) {
      return this.saveWithoutMetadata(registryLookup);
   }

   public void syncColorUpdate() {
      this.setChanged();
      if (this.getLevel() instanceof ServerLevel serverWorld) {
         serverWorld.getChunkSource().blockChanged(this.getBlockPos());
         serverWorld.scheduleTick(this.getBlockPos(), this.getBlockState().getBlock(), 2);
      }
   }

   private void refreshClientRender() {
      Level world = this.getLevel();
      if (world != null && world.isClientSide) {
         this.requestModelDataUpdate();
         BlockState state = this.getBlockState();
         world.sendBlockUpdated(this.getBlockPos(), state, state, 11);
      }
   }

   @Nullable
   public Object getRenderData() {
      return this.components().has(DataComponents.DYED_COLOR) ? ((DyedItemColor)this.components().get(DataComponents.DYED_COLOR)).rgb() : -393218;
   }
}
