package com.mrcrayfish.furniture.refurbished.blockentity;

import com.mrcrayfish.furniture.refurbished.Config;
import com.mrcrayfish.furniture.refurbished.block.ElectricityGeneratorBlock;
import com.mrcrayfish.furniture.refurbished.client.audio.AudioManager;
import com.mrcrayfish.furniture.refurbished.core.ModBlockEntities;
import com.mrcrayfish.furniture.refurbished.core.ModSounds;
import com.mrcrayfish.furniture.refurbished.electricity.NodeSearchResult;
import com.mrcrayfish.furniture.refurbished.inventory.BuildableContainerData;
import com.mrcrayfish.furniture.refurbished.inventory.ElectricityGeneratorMenu;
import com.mrcrayfish.furniture.refurbished.platform.Services;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class ElectricityGeneratorBlockEntity extends ElectricitySourceLootBlockEntity implements IProcessingBlock, IPowerSwitch, ILevelAudio {
   public static final int DATA_ENERGY = 0;
   public static final int DATA_TOTAL_ENERGY = 1;
   public static final int DATA_ENABLED = 2;
   public static final int DATA_OVERLOADED = 3;
   public static final int DATA_POWERED = 4;
   public static final int DATA_NODE_COUNT = 5;
   protected final Vec3 audioPosition;
   protected int totalEnergy;
   protected int energy;
   protected boolean enabled;
   protected int nodeCount;
   protected final ContainerData data = new BuildableContainerData(builder -> {
      builder.add(0, () -> this.energy, value -> {});
      builder.add(1, () -> this.totalEnergy, value -> {});
      builder.add(2, () -> this.enabled ? 1 : 0, value -> {});
      builder.add(3, () -> this.overloaded ? 1 : 0, value -> {});
      builder.add(4, () -> this.isNodePowered() ? 1 : 0, value -> {});
      builder.add(5, () -> this.nodeCount, value -> {});
   });

   public ElectricityGeneratorBlockEntity(BlockPos pos, BlockState state) {
      this((BlockEntityType<?>)ModBlockEntities.ELECTRICITY_GENERATOR.get(), pos, state);
   }

   public ElectricityGeneratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state, 1);
      this.audioPosition = pos.getCenter().add(0.0, -0.375, 0.0);
   }

   @Override
   public int getNodeMaximumConnections() {
      return (Integer)Config.SERVER.electricity.maximumLinksPerElectricityGenerator.get();
   }

   protected Component getDefaultName() {
      return Utils.translation("container", "electricity_generator");
   }

   protected AbstractContainerMenu createMenu(int windowId, Inventory playerInventory) {
      if (!this.enabled) {
         this.searchNodeNetwork(false);
      }

      return new ElectricityGeneratorMenu(windowId, playerInventory, this, this.data);
   }

   @Override
   public boolean isMatchingContainerMenu(AbstractContainerMenu menu) {
      return menu instanceof ElectricityGeneratorMenu generator && generator.getContainer() == this;
   }

   @Override
   public SoundEvent getSound() {
      return (SoundEvent)ModSounds.BLOCK_ELECTRICITY_GENERATOR_ENGINE.get();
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
      return this.isNodePowered() && !this.isRemoved();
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
      BlockState state = this.getBlockState();
      return state.hasProperty(ElectricityGeneratorBlock.POWERED) ? (Boolean)state.getValue(ElectricityGeneratorBlock.POWERED) : false;
   }

   @Override
   public void setNodePowered(boolean powered) {
      BlockState state = this.getBlockState();
      if (state.hasProperty(ElectricityGeneratorBlock.POWERED)) {
         this.level.setBlock(this.worldPosition, (BlockState)state.setValue(ElectricityGeneratorBlock.POWERED, powered), 3);
      }
   }

   @Override
   public void togglePower() {
      this.enabled = !this.enabled;
      if (this.enabled) {
         NodeSearchResult result = this.searchNodeNetwork(false);
         if (!result.overloaded()) {
            if (this.overloaded) {
               this.overloaded = false;
            }
         } else {
            this.enabled = false;
         }
      }

      this.setChanged();
   }

   @Override
   public void onNodeOverloaded() {
      this.enabled = false;
      this.setChanged();
   }

   @Override
   public NodeSearchResult searchNodeNetwork(boolean cancelAtLimit) {
      NodeSearchResult result = super.searchNodeNetwork(cancelAtLimit);
      this.nodeCount = result.nodes().size();
      return result;
   }

   @Override
   public IProcessingBlock.EnergyMode getEnergyMode() {
      return IProcessingBlock.EnergyMode.ONLY_WHEN_PROCESSING;
   }

   @Override
   public int getEnergy() {
      return Config.SERVER.electricity.cheats.freeGeneratorPower.get() ? 1 : this.energy;
   }

   @Override
   public void addEnergy(int energy) {
      this.energy += energy;
      this.setChanged();
   }

   @Override
   public boolean requiresEnergy() {
      return true;
   }

   @Override
   public int retrieveEnergy(boolean simulate) {
      ItemStack stack = this.getItem(0);
      if (!stack.isEmpty()) {
         int energy = Services.ITEM.getBurnTime(stack, null) * (Integer)Config.SERVER.electricity.fuelToPowerRatio.get();
         if (energy > 0) {
            if (!simulate) {
               stack.shrink(1);
               Item remainingItem = stack.getItem().getCraftingRemainingItem();
               if (remainingItem != null) {
                  if (stack.isEmpty()) {
                     this.setItem(0, new ItemStack(remainingItem));
                  } else {
                     Vec3 pos = this.getBlockPos().getCenter().add(0.0, 0.5, 0.0);
                     Containers.dropItemStack(this.level, pos.x, pos.y, pos.z, new ItemStack(remainingItem));
                  }
               }

               if (this.totalEnergy != energy) {
                  this.totalEnergy = energy;
                  this.setChanged();
               }
            }

            return energy;
         }
      }

      return 0;
   }

   @Override
   public int updateAndGetTotalProcessingTime() {
      return this.getTotalProcessingTime();
   }

   @Override
   public int getTotalProcessingTime() {
      return 1;
   }

   @Override
   public int getProcessingTime() {
      return 0;
   }

   @Override
   public void setProcessingTime(int time) {
      if (this.isNodePowered()) {
         if (time == 0) {
            this.setNodePowered(false);
         }
      } else if (time == 1) {
         this.setNodePowered(true);
      }
   }

   @Override
   public void onCompleteProcess() {
   }

   @Override
   public boolean canProcess() {
      return this.enabled && !this.isNodeOverloaded();
   }

   public static void clientTick(Level level, BlockPos pos, BlockState state, ElectricityGeneratorBlockEntity generator) {
      AudioManager.get().playLevelAudio(generator);
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider provider) {
      super.loadAdditional(tag, provider);
      if (tag.contains("Enabled", 1)) {
         this.enabled = tag.getBoolean("Enabled");
      }

      if (tag.contains("Energy", 3)) {
         this.energy = tag.getInt("Energy");
      }

      if (tag.contains("TotalEnergy", 3)) {
         this.totalEnergy = tag.getInt("TotalEnergy");
      }
   }

   @Override
   protected void saveAdditional(CompoundTag tag, Provider provider) {
      super.saveAdditional(tag, provider);
      tag.putBoolean("Enabled", this.enabled);
      tag.putInt("Energy", this.energy);
      tag.putInt("TotalEnergy", this.totalEnergy);
   }

   @Override
   public void earlyNodeTick(Level level) {
      if (!level.isClientSide()) {
         this.processTick();
      }

      super.earlyNodeTick(level);
   }
}
