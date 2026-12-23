package com.mrcrayfish.furniture.refurbished.blockentity;

import com.mrcrayfish.furniture.refurbished.block.LightswitchBlock;
import com.mrcrayfish.furniture.refurbished.core.ModBlockEntities;
import com.mrcrayfish.furniture.refurbished.util.BlockEntityHelper;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentMap.Builder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Nameable;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntity.DataComponentInput;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class LightswitchBlockEntity extends ElectricityModuleBlockEntity implements IHomeControlDevice, Nameable {
   @Nullable
   private Component name;

   public LightswitchBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)ModBlockEntities.LIGHTSWITCH.get(), pos, state);
   }

   @Override
   public boolean canPowerTraverseNode() {
      BlockState state = this.getBlockState();
      return state.hasProperty(LightswitchBlock.ENABLED) && (Boolean)state.getValue(LightswitchBlock.ENABLED);
   }

   @Override
   public boolean isNodePowered() {
      BlockState state = this.getBlockState();
      return state.hasProperty(LightswitchBlock.POWERED) && (Boolean)state.getValue(LightswitchBlock.POWERED);
   }

   @Override
   public void setNodePowered(boolean powered) {
      BlockState state = this.getBlockState();
      if (state.hasProperty(LightswitchBlock.POWERED)) {
         this.level.setBlock(this.worldPosition, (BlockState)state.setValue(LightswitchBlock.POWERED, powered), 3);
      }
   }

   @Override
   public BlockPos getDevicePos() {
      return this.worldPosition;
   }

   @Override
   public boolean isDeviceEnabled() {
      BlockState state = this.getBlockState();
      return state.hasProperty(LightswitchBlock.ENABLED) && (Boolean)state.getValue(LightswitchBlock.ENABLED);
   }

   @Override
   public void toggleDeviceState() {
      BlockState state = this.getBlockState();
      if (state.hasProperty(LightswitchBlock.ENABLED)) {
         boolean enabled = !(Boolean)state.getValue(LightswitchBlock.ENABLED);
         this.level.setBlock(this.worldPosition, (BlockState)state.setValue(LightswitchBlock.ENABLED, enabled), 3);
      }
   }

   @Override
   public void setDeviceState(boolean enabled) {
      BlockState state = this.getBlockState();
      if (state.hasProperty(LightswitchBlock.ENABLED)) {
         this.level.setBlock(this.worldPosition, (BlockState)state.setValue(LightswitchBlock.ENABLED, enabled), 3);
      }
   }

   private Component getDefaultName() {
      return Utils.translation("container", "lightswitch");
   }

   @Override
   public Component getDeviceName() {
      return this.hasCustomName() ? this.getCustomName() : this.getDefaultName();
   }

   public Component getName() {
      return this.getBlockState().getBlock().getName();
   }

   public Component getDisplayName() {
      return this.name != null ? this.name : this.getName();
   }

   @Nullable
   public Component getCustomName() {
      return this.name;
   }

   @Override
   protected void loadAdditional(CompoundTag tag, Provider provider) {
      super.loadAdditional(tag, provider);
      if (tag.contains("CustomName", 8)) {
         this.name = parseCustomNameSafe(tag.getString("CustomName"), provider);
      }
   }

   @Override
   protected void saveAdditional(CompoundTag tag, Provider provider) {
      super.saveAdditional(tag, provider);
      BlockEntityHelper.saveCustomName(tag, this.name, provider);
   }

   @Override
   public CompoundTag getUpdateTag(Provider provider) {
      return super.getUpdateTag(provider);
   }

   protected void applyImplicitComponents(DataComponentInput getter) {
      super.applyImplicitComponents(getter);
      this.name = (Component)getter.get(DataComponents.CUSTOM_NAME);
   }

   protected void collectImplicitComponents(Builder builder) {
      super.collectImplicitComponents(builder);
      if (this.name != null) {
         builder.set(DataComponents.CUSTOM_NAME, this.name);
      }
   }
}
