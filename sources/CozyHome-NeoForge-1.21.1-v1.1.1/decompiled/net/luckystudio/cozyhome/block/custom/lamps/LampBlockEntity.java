package net.luckystudio.cozyhome.block.custom.lamps;

import net.luckystudio.cozyhome.block.util.ModBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentMap.Builder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity.DataComponentInput;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class LampBlockEntity extends BlockEntity {
   public float currentOffset = 0.0F;

   public LampBlockEntity(BlockPos pos, BlockState state) {
      super(ModBlockEntityTypes.LAMP_BLOCK_ENTITY, pos, state);
   }

   protected void saveAdditional(CompoundTag nbt, Provider registryLookup) {
      super.saveAdditional(nbt, registryLookup);
   }

   protected void loadAdditional(CompoundTag nbt, Provider registryLookup) {
      super.loadAdditional(nbt, registryLookup);
   }

   protected void applyImplicitComponents(DataComponentInput components) {
      super.applyImplicitComponents(components);
   }

   protected void collectImplicitComponents(Builder componentMapBuilder) {
      super.collectImplicitComponents(componentMapBuilder);
   }

   @Nullable
   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider registryLookup) {
      return this.saveWithoutMetadata(registryLookup);
   }

   public void removeComponentsFromTag(CompoundTag nbt) {
      super.removeComponentsFromTag(nbt);
   }

   @Nullable
   public Object getRenderData() {
      return this.components().has(DataComponents.DYED_COLOR) ? ((DyedItemColor)this.components().get(DataComponents.DYED_COLOR)).rgb() : -17170434;
   }
}
