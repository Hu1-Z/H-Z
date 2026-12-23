package com.mrcrayfish.furniture.refurbished.blockentity;

import com.mrcrayfish.furniture.refurbished.Config;
import com.mrcrayfish.furniture.refurbished.electricity.Connection;
import com.mrcrayfish.furniture.refurbished.electricity.IModuleNode;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

public abstract class ElectricityModuleContainerBlockEntity extends RandomizableContainerBlockEntity implements IModuleNode {
   protected final Set<Connection> connections = new HashSet<>();
   protected final Set<BlockPos> powerSources = new HashSet<>();
   protected boolean receivingPower;

   public ElectricityModuleContainerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   @Override
   public Level getNodeLevel() {
      return this.level;
   }

   @Override
   public BlockPos getNodePosition() {
      return this.worldPosition;
   }

   @Override
   public BlockEntity getNodeOwner() {
      return this;
   }

   @Override
   public Set<Connection> getNodeConnections() {
      return this.connections;
   }

   @Override
   public void setNodeReceivingPower(boolean state) {
      this.receivingPower = state;
   }

   @Override
   public boolean isNodeReceivingPower() {
      return this.receivingPower;
   }

   @Override
   public Set<BlockPos> getPowerSources() {
      return this.powerSources;
   }

   protected void loadAdditional(CompoundTag tag, Provider provider) {
      super.loadAdditional(tag, provider);
      this.readNodeNbt(tag);
   }

   protected void saveAdditional(CompoundTag tag, Provider provider) {
      super.saveAdditional(tag, provider);
      this.writeNodeNbt(tag);
   }

   @Nullable
   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider provider) {
      return this.saveWithoutMetadata(provider);
   }

   public AABB getRenderBoundingBox() {
      return new AABB(this.worldPosition).inflate(((Integer)Config.CLIENT.electricityViewDistance.get()).intValue());
   }

   @Override
   public int hashCode() {
      return this.worldPosition.hashCode();
   }

   public void saveToItem(ItemStack stack, Provider provider) {
      this.saveNodeNbtToItem(stack, provider);
   }
}
