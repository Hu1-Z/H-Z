package com.copycatsplus.copycats.foundation.copycat;

import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import java.util.List;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CCCopycatBlockEntity extends SmartBlockEntity implements ICopycatBlockEntity {
   protected BlockState material;
   protected ItemStack consumedItem;
   protected boolean enableCT;

   public CCCopycatBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
      ICopycatBlockEntity.super.init();
   }

   @Override
   public Level getLevel() {
      return super.getLevel();
   }

   @Override
   public BlockPos getBlockPos() {
      return super.getBlockPos();
   }

   @Override
   public BlockState getBlockState() {
      return super.getBlockState();
   }

   @Override
   public HolderGetter<Block> blockHolderGetter() {
      return super.blockHolderGetter();
   }

   @Override
   public void setBlockState(BlockState blockState) {
      super.setBlockState(blockState);
   }

   @Override
   public void setLevel(Level level) {
      super.setLevel(level);
   }

   @Override
   public BlockState getMaterial() {
      return this.material;
   }

   @Override
   public ItemStack getConsumedItem() {
      return this.consumedItem;
   }

   @Override
   public boolean isCTEnabled() {
      return this.enableCT;
   }

   @Override
   public void setMaterialInternal(BlockState material) {
      this.material = material;
   }

   @Override
   public void setConsumedItemInternal(ItemStack consumedItem) {
      this.consumedItem = consumedItem;
   }

   @Override
   public void setCTEnabledInternal(boolean value) {
      this.enableCT = value;
   }

   @Override
   public void onLoad() {
      super.onLoad();
      ICopycatBlockEntity.super.onLoad();
   }

   public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
   }

   @Override
   public ItemRequirement getRequiredItems(BlockState state) {
      return ICopycatBlockEntity.super.getRequiredItems(state);
   }

   public void read(CompoundTag tag, Provider registries, boolean clientPacket) {
      super.read(tag, registries, clientPacket);
      ICopycatBlockEntity.read(this, tag, registries, clientPacket);
   }

   public void writeSafe(CompoundTag tag, Provider registries) {
      super.writeSafe(tag, registries);
      ICopycatBlockEntity.writeSafe(this, tag, registries);
   }

   public void write(CompoundTag tag, Provider registries, boolean clientPacket) {
      super.write(tag, registries, clientPacket);
      ICopycatBlockEntity.write(this, tag, registries, clientPacket);
   }
}
