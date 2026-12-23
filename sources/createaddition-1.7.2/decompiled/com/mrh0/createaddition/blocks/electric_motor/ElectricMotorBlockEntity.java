package com.mrh0.createaddition.blocks.electric_motor;

import com.mrh0.createaddition.blocks.tesla_coil.TeslaCoilBlock;
import com.mrh0.createaddition.config.CommonConfig;
import com.mrh0.createaddition.energy.InternalEnergyStorage;
import com.mrh0.createaddition.index.CABlockEntities;
import com.mrh0.createaddition.index.CABlocks;
import com.mrh0.createaddition.index.CALang;
import com.mrh0.createaddition.sound.CASoundScapes;
import com.mrh0.createaddition.util.Util;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.motor.KineticScrollValueBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour.StepContext;
import com.simibubi.create.foundation.utility.CreateLang;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class ElectricMotorBlockEntity extends GeneratingKineticBlockEntity {
   protected float motorSpeed;
   protected ScrollValueBehaviour generatedSpeed;
   protected final InternalEnergyStorage energy;
   private final IEnergyStorage capability;
   private boolean cc_update_rpm = false;
   private float cc_new_rpm = 32.0F;
   private boolean active = false;
   boolean first = true;

   public ElectricMotorBlockEntity(BlockEntityType<? extends ElectricMotorBlockEntity> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
      this.energy = new InternalEnergyStorage((Integer)CommonConfig.ELECTRIC_MOTOR_CAPACITY.get(), (Integer)CommonConfig.ELECTRIC_MOTOR_MAX_INPUT.get(), 0);
      this.capability = this.energy;
      this.setLazyTickRate(20);
   }

   public static void registerCapabilities(RegisterCapabilitiesEvent event) {
      event.registerBlockEntity(EnergyStorage.BLOCK, (BlockEntityType)CABlockEntities.ELECTRIC_MOTOR.get(), (be, context) -> be.capability);
   }

   public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
      super.addBehaviours(behaviours);
      CenteredSideValueBoxTransform slot = new CenteredSideValueBoxTransform((motor, side) -> motor.getValue(ElectricMotorBlock.FACING) == side.getOpposite());
      this.generatedSpeed = new KineticScrollValueBehaviour(CreateLang.translateDirect("generic.speed", new Object[0]), this, slot);
      this.generatedSpeed.between(-(Integer)CommonConfig.ELECTRIC_MOTOR_RPM_RANGE.get(), (Integer)CommonConfig.ELECTRIC_MOTOR_RPM_RANGE.get());
      this.generatedSpeed.value = 32;
      this.generatedSpeed.withCallback(this::updateGeneratedRotation);
      behaviours.add(this.generatedSpeed);
   }

   public static int step(StepContext context) {
      int current = context.currentValue;
      int step = 1;
      if (!context.shift) {
         int magnitude = Math.abs(current) - (context.forward == current > 0 ? 0 : 1);
         if (magnitude >= 4) {
            step *= 4;
         }

         if (magnitude >= 32) {
            step *= 4;
         }

         if (magnitude >= 128) {
            step *= 4;
         }
      }

      return step;
   }

   public float calculateAddedStressCapacity() {
      float capacity = ((Integer)CommonConfig.MAX_STRESS.get()).intValue() / 256.0F;
      this.lastCapacityProvided = capacity;
      return capacity;
   }

   public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
      super.addToGoggleTooltip(tooltip, isPlayerSneaking);
      CALang.builder().add(Component.translatable("createaddition.tooltip.energy.consumption").withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
      CALang.builder()
         .add(
            Component.literal(" " + Util.format(getEnergyConsumptionRate(this.generatedSpeed.getValue())) + "⚡/t ")
               .withStyle(ChatFormatting.AQUA)
               .append(CreateLang.translateDirect("gui.goggles.at_current_speed", new Object[0]).withStyle(ChatFormatting.DARK_GRAY))
         )
         .forGoggles(tooltip);
      return true;
   }

   public void updateGeneratedRotation(int rpm) {
      this.motorSpeed = rpm;
      super.updateGeneratedRotation();
   }

   public void initialize() {
      super.initialize();
      if (!this.hasSource() || this.getGeneratedSpeed() > this.getTheoreticalSpeed()) {
         this.updateGeneratedRotation();
      }
   }

   public float getGeneratedSpeed() {
      return !CABlocks.ELECTRIC_MOTOR.has(this.getBlockState())
         ? 0.0F
         : convertToDirection(this.active ? this.motorSpeed : 0.0F, (Direction)this.getBlockState().getValue(ElectricMotorBlock.FACING));
   }

   protected Block getStressConfigKey() {
      return (Block)CABlocks.ELECTRIC_MOTOR.get();
   }

   protected void read(CompoundTag tag, Provider registries, boolean clientPacket) {
      super.read(tag, registries, clientPacket);
      this.energy.read(tag);
      this.active = tag.getBoolean("active");
   }

   public void writeSafe(CompoundTag tag, Provider registries) {
      super.writeSafe(tag, registries);
      this.energy.write(tag);
      tag.putBoolean("active", this.active);
   }

   public void lazyTick() {
      super.lazyTick();
   }

   public static int getEnergyConsumptionRate(float rpm) {
      return Math.abs(rpm) > 0.0F
         ? (int)Math.max(
            ((Integer)CommonConfig.FE_RPM.get()).intValue() * (Math.abs(rpm) / 256.0),
            ((Integer)CommonConfig.ELECTRIC_MOTOR_MINIMUM_CONSUMPTION.get()).intValue()
         )
         : 0;
   }

   public void tick() {
      super.tick();
      if (this.first) {
         this.motorSpeed = this.generatedSpeed.getValue();
         this.updateGeneratedRotation();
         this.first = false;
      }

      if (this.cc_update_rpm) {
         this.generatedSpeed.setValue(Math.round(this.cc_new_rpm));
         this.motorSpeed = this.cc_new_rpm;
         this.cc_update_rpm = false;
         this.updateGeneratedRotation();
      }

      if (!this.level.isClientSide()) {
         int con = getEnergyConsumptionRate(this.motorSpeed);
         if (!this.active) {
            if (this.energy.getEnergyStored() > con * 2 && !(Boolean)this.getBlockState().getValue(ElectricMotorBlock.POWERED)) {
               this.active = true;
               this.updateGeneratedRotation();
            }
         } else {
            int ext = this.energy.internalConsumeEnergy(con);
            if (ext < con || (Boolean)this.getBlockState().getValue(ElectricMotorBlock.POWERED)) {
               this.active = false;
               this.updateGeneratedRotation();
            }
         }
      }
   }

   public void tickAudio() {
      super.tickAudio();
      if (this.active) {
         if ((Boolean)CommonConfig.AUDIO_ENABLED.get()) {
            CASoundScapes.play(CASoundScapes.AmbienceGroup.DYNAMO, this.worldPosition, 1.0F);
         }
      }
   }

   public static float getDurationAngle(float deg, float initialProgress, float speed) {
      speed = Math.abs(speed);
      deg = Math.abs(deg);
      if (speed < 0.1F) {
         return 0.0F;
      }

      double degreesPerTick = speed * 360.0F / 60.0F / 20.0F;
      return (float)((1.0F - initialProgress) * deg / degreesPerTick + 1.0);
   }

   public static float getDurationDistance(float dis, float initialProgress, float speed) {
      speed = Math.abs(speed);
      dis = Math.abs(dis);
      if (speed < 0.1F) {
         return 0.0F;
      }

      double metersPerTick = speed / 512.0F;
      return (float)((1.0F - initialProgress) * dis / metersPerTick);
   }

   public boolean setRPM(float rpm) {
      if (!Float.isFinite(rpm)) {
         return false;
      }

      rpm = Math.max(Math.min(rpm, ((Integer)CommonConfig.ELECTRIC_MOTOR_RPM_RANGE.get()).intValue()), -(Integer)CommonConfig.ELECTRIC_MOTOR_RPM_RANGE.get());
      this.cc_new_rpm = rpm;
      this.cc_update_rpm = true;
      return true;
   }

   public float getRPM() {
      return this.motorSpeed;
   }

   public int getGeneratedStress() {
      return (int)this.calculateAddedStressCapacity();
   }

   public int getEnergyConsumption() {
      return getEnergyConsumptionRate(this.motorSpeed);
   }

   public boolean isPoweredState() {
      return (Boolean)this.getBlockState().getValue(TeslaCoilBlock.POWERED);
   }
}
