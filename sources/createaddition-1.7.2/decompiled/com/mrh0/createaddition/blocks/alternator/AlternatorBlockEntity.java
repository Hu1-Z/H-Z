package com.mrh0.createaddition.blocks.alternator;

import com.mrh0.createaddition.config.CommonConfig;
import com.mrh0.createaddition.energy.IEnergyProvider;
import com.mrh0.createaddition.energy.InternalEnergyStorage;
import com.mrh0.createaddition.index.CABlockEntities;
import com.mrh0.createaddition.index.CABlocks;
import com.mrh0.createaddition.index.CALang;
import com.mrh0.createaddition.sound.CASoundScapes;
import com.mrh0.createaddition.util.Util;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class AlternatorBlockEntity extends KineticBlockEntity implements IEnergyProvider {
   protected final InternalEnergyStorage energy;
   private final IEnergyStorage capability;
   private final EnumSet<Direction> invalidSides = EnumSet.allOf(Direction.class);
   private final EnumMap<Direction, BlockCapabilityCache<IEnergyStorage, Direction>> cache = new EnumMap<>(Direction.class);
   private boolean firstTickState = true;

   public AlternatorBlockEntity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
      super(typeIn, pos, state);
      this.energy = new InternalEnergyStorage((Integer)CommonConfig.ALTERNATOR_CAPACITY.get(), 0, (Integer)CommonConfig.ALTERNATOR_MAX_OUTPUT.get());
      this.capability = this.energy;
   }

   public static void registerCapabilities(RegisterCapabilitiesEvent event) {
      event.registerBlockEntity(EnergyStorage.BLOCK, (BlockEntityType)CABlockEntities.ALTERNATOR.get(), (be, context) -> be.capability);
   }

   public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
      super.addToGoggleTooltip(tooltip, isPlayerSneaking);
      CALang.builder().add(Component.translatable("createaddition.tooltip.energy.production").withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
      CALang.builder()
         .add(
            Component.literal(" " + Util.format(getEnergyProductionRate((int)(this.isSpeedRequirementFulfilled() ? this.getSpeed() : 0.0F))) + "⚡/t ")
               .withStyle(ChatFormatting.AQUA)
               .append(CreateLang.translateDirect("gui.goggles.at_current_speed", new Object[0]).withStyle(ChatFormatting.DARK_GRAY))
         )
         .forGoggles(tooltip);
      return true;
   }

   public float calculateStressApplied() {
      float impact = ((Integer)CommonConfig.MAX_STRESS.get()).intValue() / 256.0F;
      this.lastStressApplied = impact;
      return impact;
   }

   public boolean isEnergyInput(Direction side) {
      return false;
   }

   public boolean isEnergyOutput(Direction side) {
      return true;
   }

   protected void read(CompoundTag tag, Provider registries, boolean clientPacket) {
      super.read(tag, registries, clientPacket);
      this.energy.read(tag);
   }

   public void writeSafe(CompoundTag tag, Provider registries) {
      super.writeSafe(tag, registries);
      this.energy.write(tag);
   }

   public void tick() {
      super.tick();
      if (this.level != null) {
         if (!this.level.isClientSide()) {
            if (this.firstTickState) {
               this.firstTick();
            }

            this.firstTickState = false;
            if (Math.abs(this.getSpeed()) > 0.0F && this.isSpeedRequirementFulfilled()) {
               this.energy.internalProduceEnergy(getEnergyProductionRate((int)this.getSpeed()));
            }

            for (Direction d : Direction.values()) {
               if (this.isEnergyOutput(d)) {
                  IEnergyStorage ies = (IEnergyStorage)this.cache.get(d).getCapability();
                  if (ies != null) {
                     int ext = this.energy.extractEnergy(ies.receiveEnergy((Integer)CommonConfig.ALTERNATOR_MAX_OUTPUT.get(), true), false);
                     ies.receiveEnergy(ext, false);
                  }
               }
            }
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public void tickAudio() {
      super.tickAudio();
      float componentSpeed = Math.abs(this.getSpeed());
      if (componentSpeed != 0.0F && this.isSpeedRequirementFulfilled()) {
         float pitch = Mth.clamp(componentSpeed / 256.0F + 0.5F, 0.5F, 1.5F);
         if ((Boolean)CommonConfig.AUDIO_ENABLED.get()) {
            CASoundScapes.play(CASoundScapes.AmbienceGroup.DYNAMO, this.worldPosition, pitch);
         }
      }
   }

   public static int getEnergyProductionRate(int rpm) {
      rpm = Math.abs(rpm);
      return (int)(((Integer)CommonConfig.FE_RPM.get()).intValue() * (Math.abs(rpm) / 256.0) * (Double)CommonConfig.ALTERNATOR_EFFICIENCY.get());
   }

   protected Block getStressConfigKey() {
      return (Block)CABlocks.ALTERNATOR.get();
   }

   public void firstTick() {
      this.updateCache();
   }

   public void updateCache() {
      if (this.level != null) {
         if (!this.level.isClientSide()) {
            for (Direction side : Direction.values()) {
               this.cache
                  .put(
                     side,
                     BlockCapabilityCache.create(
                        EnergyStorage.BLOCK,
                        (ServerLevel)this.level,
                        this.getBlockPos().relative(side),
                        side.getOpposite(),
                        () -> !this.isRemoved(),
                        () -> this.invalidSides.add(side)
                     )
                  );
            }
         }
      }
   }

   @Override
   public IEnergyStorage getEnergyStorage(@Nullable Direction direction) {
      return this.energy;
   }
}
