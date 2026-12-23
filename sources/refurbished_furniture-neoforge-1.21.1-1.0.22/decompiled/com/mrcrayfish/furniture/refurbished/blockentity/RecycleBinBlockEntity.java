package com.mrcrayfish.furniture.refurbished.blockentity;

import com.mrcrayfish.furniture.refurbished.Config;
import com.mrcrayfish.furniture.refurbished.client.audio.AudioManager;
import com.mrcrayfish.furniture.refurbished.core.ModBlockEntities;
import com.mrcrayfish.furniture.refurbished.core.ModSounds;
import com.mrcrayfish.furniture.refurbished.inventory.BuildableContainerData;
import com.mrcrayfish.furniture.refurbished.inventory.RecycleBinMenu;
import com.mrcrayfish.furniture.refurbished.util.BlockEntityHelper;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class RecycleBinBlockEntity extends ElectricityModuleLootBlockEntity implements IProcessingBlock, IPowerSwitch, ILevelAudio, IHomeControlDevice, Nameable {
   public static final int[] INPUT_SLOTS = new int[]{0, 1, 2};
   public static final int DATA_POWERED = 0;
   public static final int DATA_ENABLED = 1;
   public static final int DATA_PROCESSING_TIME = 2;
   public static final int DATA_RECYCLED = 3;
   protected final Vec3 audioPosition;
   protected boolean powered;
   protected boolean processing;
   protected int processingTime;
   protected boolean enabled;
   protected int recycled;
   protected final ContainerData data = new BuildableContainerData(builder -> {
      builder.add(1, () -> this.enabled ? 1 : 0, value -> {});
      builder.add(0, () -> this.powered ? 1 : 0, value -> {});
      builder.add(2, () -> this.processingTime, value -> {});
      builder.add(3, () -> this.recycled, value -> {});
   });

   public RecycleBinBlockEntity(BlockPos pos, BlockState state) {
      this((BlockEntityType<?>)ModBlockEntities.RECYCLE_BIN.get(), pos, state);
   }

   public RecycleBinBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state, 3);
      this.audioPosition = pos.getCenter();
   }

   @Override
   public int[] getSlotsForFace(Direction direction) {
      return INPUT_SLOTS;
   }

   @Override
   public boolean isMatchingContainerMenu(AbstractContainerMenu menu) {
      return menu instanceof RecycleBinMenu recycleBin && recycleBin.getContainer() == this;
   }

   protected Component getDefaultName() {
      return Utils.translation("container", "recycle_bin");
   }

   protected AbstractContainerMenu createMenu(int windowId, Inventory playerInventory) {
      return new RecycleBinMenu(windowId, playerInventory, this, this.data);
   }

   @Override
   public SoundEvent getSound() {
      return (SoundEvent)ModSounds.BLOCK_RECYCLE_BIN_ENGINE.get();
   }

   @Override
   public SoundSource getSource() {
      return SoundSource.BLOCKS;
   }

   @Override
   public Vec3 getAudioPosition() {
      return this.audioPosition;
   }

   @Override
   public boolean canPlayAudio() {
      return this.isNodePowered() && this.processing && this.enabled && !this.isRemoved();
   }

   @Override
   public int getAudioHash() {
      return this.worldPosition.hashCode();
   }

   @Override
   public boolean isAudioEqual(ILevelAudio other) {
      return other == this;
   }

   @Override
   public boolean isNodePowered() {
      return this.powered;
   }

   @Override
   public void setNodePowered(boolean powered) {
      this.powered = powered;
      this.setChanged();
      this.sync();
   }

   @Override
   public int getEnergy() {
      return 0;
   }

   @Override
   public void addEnergy(int energy) {
   }

   @Override
   public boolean requiresEnergy() {
      return false;
   }

   @Override
   public int retrieveEnergy(boolean simulate) {
      return 0;
   }

   @Override
   public int updateAndGetTotalProcessingTime() {
      return this.getTotalProcessingTime();
   }

   @Override
   public int getTotalProcessingTime() {
      return (Integer)Config.SERVER.recycleBin.processingTime.get();
   }

   @Override
   public int getProcessingTime() {
      return this.processingTime;
   }

   @Override
   public void setProcessingTime(int time) {
      this.processingTime = time;
   }

   @Override
   public void onCompleteProcess() {
      this.recycleItem();
   }

   @Override
   public boolean canProcess() {
      if (this.enabled && this.isNodePowered()) {
         for (int index : INPUT_SLOTS) {
            if (!this.getItem(index).isEmpty()) {
               return !this.isMaxExperience();
            }
         }
      }

      return false;
   }

   private int getCurrentExperiencePoints() {
      return (int)Mth.clamp(this.recycled * (Double)Config.SERVER.recycleBin.experiencePerItem.get(), 0.0, this.getMaxExperience());
   }

   private boolean isMaxExperience() {
      return this.getCurrentExperiencePoints() >= this.getMaxExperience();
   }

   public void withdrawExperience(ServerPlayer player) {
      int points = this.getCurrentExperiencePoints();
      if (points > 0) {
         player.level().addFreshEntity(new ExperienceOrb(player.level(), player.getX(), player.getY(), player.getZ(), points));
         this.recycled = 0;
         this.setChanged();
      }
   }

   private int getMaxExperience() {
      int maxLevel = (Integer)Config.SERVER.recycleBin.maximumExperienceLevels.get();
      if (maxLevel <= 16) {
         return Mth.square(maxLevel) + 6 * maxLevel;
      } else {
         return maxLevel <= 31 ? (int)(2.5 * Mth.square(maxLevel) - 40.5 * maxLevel + 360.0) : (int)(4.5 * Mth.square(maxLevel) - 162.5 * maxLevel + 2220.0);
      }
   }

   @Override
   public void togglePower() {
      this.enabled = !this.enabled;
      this.setChanged();
      this.sync();
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, RecycleBinBlockEntity recycleBin) {
      boolean processing = recycleBin.processTick();
      if (recycleBin.processing != processing) {
         recycleBin.processing = processing;
         recycleBin.sync();
      }
   }

   public static void clientTick(Level level, BlockPos pos, BlockState state, RecycleBinBlockEntity recycleBin) {
      AudioManager.get().playLevelAudio(recycleBin);
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider provider) {
      super.loadAdditional(tag, provider);
      if (tag.contains("Powered", 1)) {
         this.powered = tag.getBoolean("Powered");
      }

      if (tag.contains("Enabled", 1)) {
         this.enabled = tag.getBoolean("Enabled");
      }

      if (tag.contains("ProcessTime", 3)) {
         this.processingTime = tag.getInt("ProcessTime");
      }

      if (tag.contains("Processing", 1)) {
         this.processing = tag.getBoolean("Processing");
      }

      if (tag.contains("Recycled", 3)) {
         this.recycled = Math.max(tag.getInt("Recycled"), 0);
      }
   }

   @Override
   protected void saveAdditional(CompoundTag tag, Provider provider) {
      super.saveAdditional(tag, provider);
      tag.putBoolean("Powered", this.powered);
      tag.putBoolean("Enabled", this.enabled);
      tag.putInt("ProcessTime", this.processingTime);
      tag.putInt("Recycled", this.recycled);
   }

   @Override
   public CompoundTag getUpdateTag(Provider provider) {
      CompoundTag tag = new CompoundTag();
      this.writeNodeNbt(tag);
      tag.putBoolean("Powered", this.powered);
      tag.putBoolean("Enabled", this.enabled);
      tag.putBoolean("Processing", this.processing);
      BlockEntityHelper.saveCustomName(tag, this.getCustomName(), provider);
      return tag;
   }

   private void sync() {
      if (!this.level.isClientSide()) {
         BlockEntityHelper.sendCustomUpdate(this, BlockEntity::getUpdateTag);
      }
   }

   private void recycleItem() {
      for (int index : INPUT_SLOTS) {
         ItemStack stack = this.getItem(index);
         if (!stack.isEmpty()) {
            stack.shrink(1);
            this.recycled++;
            this.setChanged();
            break;
         }
      }
   }

   @Override
   public BlockPos getDevicePos() {
      return this.worldPosition;
   }

   @Override
   public boolean isDeviceEnabled() {
      return this.enabled;
   }

   @Override
   public void toggleDeviceState() {
      this.enabled = !this.enabled;
      this.setChanged();
      BlockEntityHelper.sendCustomUpdate(this, BlockEntity::getUpdateTag);
   }

   @Override
   public void setDeviceState(boolean enabled) {
      this.enabled = enabled;
      this.setChanged();
      BlockEntityHelper.sendCustomUpdate(this, BlockEntity::getUpdateTag);
   }

   @Override
   public Component getDeviceName() {
      return this.hasCustomName() ? this.getCustomName() : this.getDefaultName();
   }
}
