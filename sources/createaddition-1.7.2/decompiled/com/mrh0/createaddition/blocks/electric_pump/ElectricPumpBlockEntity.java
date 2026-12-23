package com.mrh0.createaddition.blocks.electric_pump;

import com.mrh0.createaddition.config.CommonConfig;
import com.mrh0.createaddition.energy.InternalEnergyStorage;
import com.mrh0.createaddition.index.CABlockEntities;
import com.mrh0.createaddition.index.CALang;
import com.mrh0.createaddition.sound.CASoundScapes;
import com.mrh0.createaddition.util.Util;
import com.simibubi.create.content.fluids.pump.PumpBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.joml.Quaternionf;

public class ElectricPumpBlockEntity extends PumpBlockEntity {
   public static final float[][] PARTIAL_OFFSETS = new float[][]{{0.5F, 0.25F, 0.5F}, {0.5F, 0.75F, 0.5F}};
   public static final float[] PARTIAL_PHASE_OFFSETS = new float[]{6.0F, 0.0F};
   protected float pumpSpeed;
   protected ScrollValueBehaviour speedBehaviour;
   protected final InternalEnergyStorage energy;
   private final IEnergyStorage capability;
   private boolean active = false;

   public ElectricPumpBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
      this.energy = new InternalEnergyStorage((Integer)CommonConfig.ELECTRIC_PUMP_CAPACITY.get(), (Integer)CommonConfig.ELECTRIC_PUMP_MAX_INPUT.get(), 0);
      this.capability = this.energy;
      this.setLazyTickRate(20);
   }

   public static void registerCapabilities(RegisterCapabilitiesEvent event) {
      event.registerBlockEntity(EnergyStorage.BLOCK, (BlockEntityType)CABlockEntities.ELECTRIC_PUMP.get(), (be, context) -> be.capability);
   }

   public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
      super.addBehaviours(behaviours);
      CenteredSideValueBoxTransform slot = new CenteredSideValueBoxTransform(
         (pump, side) -> side.getAxis() != ((Direction)pump.getValue(ElectricPumpBlock.FACING)).getAxis()
      );
      this.speedBehaviour = new ScrollValueBehaviour(CreateLang.translateDirect("generic.speed", new Object[0]), this, slot);
      this.speedBehaviour.between(0, (Integer)CommonConfig.ELECTRIC_PUMP_RPM_RANGE.get());
      this.speedBehaviour.value = 32;
      behaviours.add(this.speedBehaviour);
   }

   protected void applySpeed() {
      float target = this.active ? this.pumpSpeed : 0.0F;
      if (target != this.speed) {
         float prevSpeed = this.speed;
         this.speed = target;
         this.onSpeedChanged(prevSpeed);
         this.sendData();
      }
   }

   public float getGeneratedSpeed() {
      return this.active ? this.pumpSpeed : 0.0F;
   }

   public void attachKinetics() {
      this.updateSpeed = false;
   }

   public void setSource(BlockPos source) {
   }

   public float calculateStressApplied() {
      return 0.0F;
   }

   public float calculateAddedStressCapacity() {
      return 0.0F;
   }

   public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
      super.addToGoggleTooltip(tooltip, isPlayerSneaking);
      CALang.builder().add(Component.translatable("createaddition.tooltip.energy.consumption").withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
      CALang.builder()
         .add(
            Component.literal(" " + Util.format(getEnergyConsumptionRate(this.pumpSpeed)) + "⚡/t ")
               .withStyle(ChatFormatting.AQUA)
               .append(CreateLang.translateDirect("gui.goggles.at_current_speed", new Object[0]).withStyle(ChatFormatting.DARK_GRAY))
         )
         .forGoggles(tooltip);
      return true;
   }

   public static int getEnergyConsumptionRate(float speed) {
      float magnitude = Math.abs(speed);
      if (magnitude <= 0.0F) {
         return 0;
      }

      float effectiveSpeed = Math.max(magnitude, 32.0F);
      return (int)Math.max(1L, Math.round(((Integer)CommonConfig.ELECTRIC_PUMP_FE_RPM.get()).intValue() * effectiveSpeed / 256.0));
   }

   protected void read(CompoundTag tag, Provider registries, boolean clientPacket) {
      super.read(tag, registries, clientPacket);
      this.energy.read(tag);
      this.active = tag.getBoolean("Active");
   }

   protected void write(CompoundTag tag, Provider registries, boolean clientPacket) {
      super.write(tag, registries, clientPacket);
      this.energy.write(tag);
      tag.putBoolean("Active", this.active);
   }

   public void writeSafe(CompoundTag tag, Provider registries) {
      super.writeSafe(tag, registries);
      this.energy.write(tag);
      tag.putBoolean("Active", this.active);
   }

   public void tick() {
      super.tick();
      float behaviourSpeed = this.speedBehaviour.getValue();
      if (behaviourSpeed != this.pumpSpeed) {
         this.pumpSpeed = behaviourSpeed;
         this.applySpeed();
      }

      if (!this.level.isClientSide()) {
         int con = getEnergyConsumptionRate(this.pumpSpeed);
         boolean powered = (Boolean)this.getBlockState().getValue(ElectricPumpBlock.POWERED);
         boolean shouldRun = !powered && con > 0 && this.energy.getEnergyStored() >= con;
         if (shouldRun) {
            this.energy.internalConsumeEnergy(con);
         }

         if (shouldRun != this.active) {
            this.active = shouldRun;
            this.applySpeed();
         }
      }
   }

   public float getPumpSpeed() {
      return this.pumpSpeed;
   }

   public int getEnergyConsumption() {
      return getEnergyConsumptionRate(this.pumpSpeed);
   }

   public boolean isActive() {
      return this.active;
   }

   public void setActive(boolean active) {
      this.active = active;
      this.applySpeed();
   }

   public void tickAudio() {
      if (this.active) {
         if ((Boolean)CommonConfig.AUDIO_ENABLED.get()) {
            CASoundScapes.play(CASoundScapes.AmbienceGroup.DYNAMO, this.worldPosition, 1.0F);
         }
      }
   }

   public static float getPulseScale(boolean active, float pumpSpeed, float renderTime, float phaseOffsetTicks) {
      if (!active) {
         return 1.0F;
      }

      float rate = Math.max(32.0F, Math.abs(pumpSpeed)) / 32.0F;
      return 1.0F + Mth.sin((renderTime + phaseOffsetTicks) * 0.1F * rate) * 0.1F;
   }

   public static Quaternionf getFacingRotation(Direction facing) {
      return new Quaternionf().rotateTo(0.0F, 1.0F, 0.0F, facing.getStepX(), facing.getStepY(), facing.getStepZ());
   }
}
