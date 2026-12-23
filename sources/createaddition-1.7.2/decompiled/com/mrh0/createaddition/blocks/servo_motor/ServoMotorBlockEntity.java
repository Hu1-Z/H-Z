package com.mrh0.createaddition.blocks.servo_motor;

import com.google.common.collect.ImmutableList;
import com.mrh0.createaddition.blocks.electric_motor.ElectricMotorBlockEntity;
import com.mrh0.createaddition.config.CommonConfig;
import com.mrh0.createaddition.energy.InternalEnergyStorage;
import com.mrh0.createaddition.index.CABlockEntities;
import com.mrh0.createaddition.index.CABlocks;
import com.mrh0.createaddition.index.CALang;
import com.mrh0.createaddition.sound.CASoundScapes;
import com.mrh0.createaddition.util.Util;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.contraptions.AssemblyException;
import com.simibubi.create.content.contraptions.ControlledContraptionEntity;
import com.simibubi.create.content.contraptions.DirectionalExtenderScrollOptionSlot;
import com.simibubi.create.content.contraptions.IControlContraption.RotationMode;
import com.simibubi.create.content.contraptions.bearing.BearingContraption;
import com.simibubi.create.content.contraptions.bearing.MechanicalBearingBlockEntity;
import com.simibubi.create.content.kinetics.motor.KineticScrollValueBehaviour;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsFormatter;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class ServoMotorBlockEntity extends MechanicalBearingBlockEntity {
   static final BehaviourType<ServoMotorBlockEntity.ServoMovementMode> MOVEMENT_MODE_TYPE = new BehaviourType();
   static final BehaviourType<ServoMotorBlockEntity.ServoAngleLimit> MIN_ANGLE_TYPE = new BehaviourType();
   static final BehaviourType<ServoMotorBlockEntity.ServoAngleLimit> MAX_ANGLE_TYPE = new BehaviourType();
   protected float motorSpeed;
   protected ScrollValueBehaviour generatedSpeed;
   protected ServoMotorBlockEntity.ServoAngleLimit minAngle;
   protected ServoMotorBlockEntity.ServoAngleLimit maxAngle;
   protected final InternalEnergyStorage energy;
   private final IEnergyStorage energyCapability;
   private boolean active = false;
   private boolean firstTick = true;
   private boolean allowAssemble = false;
   private int lastNetSignal = Integer.MIN_VALUE;
   private float targetAngle = 0.0F;

   public ServoMotorBlockEntity(BlockEntityType<? extends ServoMotorBlockEntity> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
      this.energy = new InternalEnergyStorage((Integer)CommonConfig.ELECTRIC_MOTOR_CAPACITY.get(), (Integer)CommonConfig.ELECTRIC_MOTOR_MAX_INPUT.get(), 0);
      this.energyCapability = this.energy;
      this.setLazyTickRate(20);
   }

   public static void registerCapabilities(RegisterCapabilitiesEvent event) {
      event.registerBlockEntity(EnergyStorage.BLOCK, (BlockEntityType)CABlockEntities.SERVO_MOTOR.get(), (be, context) -> be.energyCapability);
   }

   private static boolean isModeSide(BlockState state, Direction d) {
      Axis dAxis = d.getAxis();
      return dAxis != ((Direction)state.getValue(ServoMotorBlock.FACING)).getAxis() && dAxis != ServoMotorBlock.getTop(state).getAxis();
   }

   private static boolean isMaxAngleSide(BlockState state, Direction d) {
      return d == ServoMotorBlock.getTop(state);
   }

   private static boolean isMinAngleSide(BlockState state, Direction d) {
      return d == ServoMotorBlock.getTop(state).getOpposite();
   }

   public ValueBoxTransform getMovementModeSlot() {
      return new DirectionalExtenderScrollOptionSlot(ServoMotorBlockEntity::isModeSide);
   }

   public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
      super.addBehaviours(behaviours);

      for (int i = 0; i < behaviours.size(); i++) {
         if (behaviours.get(i) == this.movementMode) {
            this.movementMode = new ServoMotorBlockEntity.ServoMovementMode(
               CreateLang.translateDirect("contraptions.movement_mode", new Object[0]), this, this.getMovementModeSlot()
            );
            behaviours.set(i, this.movementMode);
            break;
         }
      }

      CenteredSideValueBoxTransform slot = new CenteredSideValueBoxTransform((motor, side) -> motor.getValue(ServoMotorBlock.FACING) == side.getOpposite());
      this.generatedSpeed = new KineticScrollValueBehaviour(CreateLang.translateDirect("generic.speed", new Object[0]), this, slot);
      this.generatedSpeed.between(-(Integer)CommonConfig.ELECTRIC_MOTOR_RPM_RANGE.get(), (Integer)CommonConfig.ELECTRIC_MOTOR_RPM_RANGE.get());
      this.generatedSpeed.value = 32;
      this.generatedSpeed.withCallback(rpm -> {
         this.motorSpeed = rpm.intValue();
         this.updateGeneratedRotation();
      });
      behaviours.add(this.generatedSpeed);
      this.maxAngle = new ServoMotorBlockEntity.ServoAngleLimit(
         Component.literal("Max Angle"),
         this,
         new DirectionalExtenderScrollOptionSlot(ServoMotorBlockEntity::isMaxAngleSide),
         MAX_ANGLE_TYPE,
         2,
         "MaxAngle",
         90,
         false
      );
      behaviours.add(this.maxAngle);
      this.minAngle = new ServoMotorBlockEntity.ServoAngleLimit(
         Component.literal("Min Angle"),
         this,
         new DirectionalExtenderScrollOptionSlot(ServoMotorBlockEntity::isMinAngleSide),
         MIN_ANGLE_TYPE,
         3,
         "MinAngle",
         90,
         true
      );
      behaviours.add(this.minAngle);
   }

   public float getInterpolatedAngle(float partialTicks) {
      if (!this.running) {
         return this.toContraptionAngle(this.angle);
      } else {
         return this.movedContraption != null ? this.movedContraption.getAngle(partialTicks + 1.0F) : this.toContraptionAngle(this.angle);
      }
   }

   private float toContraptionAngle(float servoAngle) {
      BlockState state = this.getBlockState();
      if (!state.hasProperty(ServoMotorBlock.FACING)) {
         return servoAngle;
      } else {
         return ((Direction)state.getValue(ServoMotorBlock.FACING)).getAxisDirection() == AxisDirection.POSITIVE ? servoAngle : -servoAngle;
      }
   }

   protected void applyRotation() {
      if (this.movedContraption != null) {
         this.movedContraption.setAngle(this.toContraptionAngle(this.angle));
         BlockState state = this.getBlockState();
         if (state.hasProperty(ServoMotorBlock.FACING)) {
            this.movedContraption.setRotationAxis(((Direction)state.getValue(ServoMotorBlock.FACING)).getAxis());
         }
      }
   }

   public float getAngularSpeed() {
      return this.running ? 0.0F : super.getAngularSpeed();
   }

   public float getGeneratedSpeed() {
      return !CABlocks.SERVO_MOTOR.has(this.getBlockState())
         ? 0.0F
         : convertToDirection(this.active ? this.motorSpeed : 0.0F, (Direction)this.getBlockState().getValue(ServoMotorBlock.FACING));
   }

   public float calculateAddedStressCapacity() {
      float capacity = ((Integer)CommonConfig.MAX_STRESS.get()).intValue() / 256.0F;
      this.lastCapacityProvided = capacity;
      return capacity;
   }

   protected Block getStressConfigKey() {
      return (Block)CABlocks.SERVO_MOTOR.get();
   }

   public void assemble() {
      if (this.allowAssemble) {
         this.allowAssemble = false;
         if (this.level.getBlockState(this.worldPosition).getBlock() instanceof ServoMotorBlock) {
            Direction direction = (Direction)this.getBlockState().getValue(ServoMotorBlock.FACING);
            BearingContraption contraption = new BearingContraption(false, direction);

            try {
               if (!contraption.assemble(this.level, this.worldPosition)) {
                  return;
               }

               this.lastException = null;
            } catch (AssemblyException e) {
               this.lastException = e;
               this.sendData();
               return;
            }

            contraption.removeBlocksFromWorld(this.level, BlockPos.ZERO);
            this.movedContraption = ControlledContraptionEntity.create(this.level, this, contraption);
            BlockPos anchor = this.worldPosition.relative(direction);
            this.movedContraption.setPos(anchor.getX(), anchor.getY(), anchor.getZ());
            this.movedContraption.setRotationAxis(direction.getAxis());
            this.level.addFreshEntity(this.movedContraption);
            AllSoundEvents.CONTRAPTION_ASSEMBLE.playOnServer(this.level, this.worldPosition);
            if (contraption.containsBlockBreakers()) {
               this.award(AllAdvancements.CONTRAPTION_ACTORS);
            }

            this.running = true;
            this.angle = 0.0F;
            this.lastNetSignal = Integer.MIN_VALUE;
            this.sendData();
            this.updateGeneratedRotation();
         }
      }
   }

   public void tick() {
      if (this.firstTick) {
         this.motorSpeed = this.generatedSpeed.getValue();
         this.firstTick = false;
      }

      if (!this.level.isClientSide()) {
         int con = ElectricMotorBlockEntity.getEnergyConsumptionRate(this.motorSpeed);
         if (!this.running) {
            boolean hasEnergy = this.energy.getEnergyStored() >= con;
            if (this.active != hasEnergy) {
               this.active = hasEnergy;
               this.updateGeneratedRotation();
            }
         } else {
            boolean moving = Math.abs(this.targetAngle - this.angle) > 0.001F && Math.abs(this.motorSpeed) > 0.0F;
            int consumption = moving ? con : con / 10;
            if (!this.active) {
               if (this.energy.getEnergyStored() >= con) {
                  this.active = true;
                  this.updateGeneratedRotation();
               }
            } else if (this.energy.internalConsumeEnergy(consumption) < consumption) {
               this.active = false;
               this.updateGeneratedRotation();
            }
         }
      }

      super.tick();
      if (!this.level.isClientSide && this.active) {
         Direction maxFace = ServoMotorBlock.getTop(this.getBlockState());
         Direction minFace = maxFace.getOpposite();
         int maxSignal = this.level.getSignal(this.worldPosition.relative(maxFace), maxFace);
         int minSignal = this.level.getSignal(this.worldPosition.relative(minFace), minFace);
         int net = maxSignal - minSignal;
         if (net != this.lastNetSignal) {
            this.lastNetSignal = net;
            this.targetAngle = net >= 0 ? net / 15.0F * this.maxAngle.getAngle() : -net / 15.0F * this.minAngle.getAngle();
            if (net != 0 && !this.running) {
               this.triggerAssemble();
            }

            this.sendData();
         }

         if (this.running) {
            float diff = this.targetAngle - this.angle;
            float degreesPerTick = Math.abs(this.motorSpeed) * 360.0F / 1200.0F;
            if (Math.abs(diff) > 0.001F && degreesPerTick > 0.0F) {
               this.angle = this.angle + Math.signum(diff) * Math.min(Math.abs(diff), degreesPerTick);
               this.applyRotation();
               this.sendData();
            }

            int mode = this.movementMode.getValue();
            if (mode == RotationMode.ROTATE_PLACE.ordinal()) {
               if (Math.abs(this.angle - this.maxAngle.getAngle()) < 0.1F || Math.abs(this.angle - this.minAngle.getAngle()) < 0.1F) {
                  this.angle = Math.round(this.angle / 90.0F) * 90.0F;
                  this.applyRotation();
                  this.disassemble();
               }
            } else if (mode == RotationMode.ROTATE_PLACE_RETURNED.ordinal() && Math.abs(this.angle) < 0.1F) {
               this.disassemble();
            }
         }
      }
   }

   public void tickAudio() {
      super.tickAudio();
      if (this.active && this.running && this.getAngularSpeed() != 0.0F) {
         if ((Boolean)CommonConfig.AUDIO_ENABLED.get()) {
            CASoundScapes.play(CASoundScapes.AmbienceGroup.DYNAMO, this.worldPosition, 1.0F);
         }
      }
   }

   public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
      super.addToGoggleTooltip(tooltip, isPlayerSneaking);
      CALang.builder().add(Component.translatable("createaddition.tooltip.energy.consumption").withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
      CALang.builder()
         .add(
            Component.literal(" " + Util.format(ElectricMotorBlockEntity.getEnergyConsumptionRate(this.generatedSpeed.getValue())) + "⚡/t ")
               .withStyle(ChatFormatting.AQUA)
               .append(CreateLang.translateDirect("gui.goggles.at_current_speed", new Object[0]).withStyle(ChatFormatting.DARK_GRAY))
         )
         .forGoggles(tooltip);
      return true;
   }

   public void write(CompoundTag compound, Provider registries, boolean clientPacket) {
      super.write(compound, registries, clientPacket);
      if (!clientPacket) {
         this.energy.write(compound);
      }

      compound.putBoolean("servo_active", this.active);
      compound.putFloat("TargetAngle", this.targetAngle);
   }

   protected void read(CompoundTag compound, Provider registries, boolean clientPacket) {
      super.read(compound, registries, clientPacket);
      if (!clientPacket) {
         this.energy.read(compound);
      }

      this.active = compound.getBoolean("servo_active");
      if (compound.contains("TargetAngle")) {
         this.targetAngle = compound.getFloat("TargetAngle");
      }

      if (clientPacket && this.running) {
         this.angle = compound.getFloat("Angle");
      }
   }

   public void triggerAssemble() {
      this.allowAssemble = true;
      this.assembleNextTick = true;
   }

   public float getRPM() {
      return this.motorSpeed;
   }

   public void setRPM(float rpm) {
      if (Float.isFinite(rpm)) {
         int clamped = (int)Math.max(
            -(Integer)CommonConfig.ELECTRIC_MOTOR_RPM_RANGE.get(), Math.min(((Integer)CommonConfig.ELECTRIC_MOTOR_RPM_RANGE.get()).intValue(), rpm)
         );
         this.generatedSpeed.setValue(clamped);
         this.motorSpeed = clamped;
         this.updateGeneratedRotation();
         this.sendData();
      }
   }

   public float getCurrentAngle() {
      return this.angle;
   }

   public float getTargetAngle() {
      return this.targetAngle;
   }

   public float getMinAngleDegrees() {
      return this.minAngle.getAngle();
   }

   public void setMinAngleDegrees(int degrees) {
      this.minAngle.value = Math.max(0, Math.min(180, Math.abs(degrees)));
      this.sendData();
   }

   public float getMaxAngleDegrees() {
      return this.maxAngle.getAngle();
   }

   public void setMaxAngleDegrees(int degrees) {
      this.maxAngle.value = Math.max(0, Math.min(180, Math.abs(degrees)));
      this.sendData();
   }

   public int getEnergyConsumption() {
      return ElectricMotorBlockEntity.getEnergyConsumptionRate(this.motorSpeed);
   }

   static class ServoAngleLimit extends ScrollValueBehaviour {
      private final BehaviourType<ServoMotorBlockEntity.ServoAngleLimit> myType;
      private final int myNetId;
      private final String nbtKey;
      private final int defaultVal;
      private final boolean negated;

      ServoAngleLimit(
         Component label,
         SmartBlockEntity be,
         ValueBoxTransform slot,
         BehaviourType<ServoMotorBlockEntity.ServoAngleLimit> type,
         int netId,
         String nbtKey,
         int defaultVal,
         boolean negated
      ) {
         super(label, be, slot);
         this.myType = type;
         this.myNetId = netId;
         this.nbtKey = nbtKey;
         this.defaultVal = defaultVal;
         this.negated = negated;
         this.between(0, 180);
         this.value = defaultVal;
      }

      public float getAngle() {
         return this.negated ? -this.value : this.value;
      }

      public BehaviourType<?> getType() {
         return this.myType;
      }

      public int netId() {
         return this.myNetId;
      }

      public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
         ValueSettingsFormatter fmt = new ValueSettingsFormatter(vs -> Component.literal((this.negated ? -vs.value() : vs.value()) + "°"));
         return new ValueSettingsBoard(this.label, 180, 5, ImmutableList.of(Component.literal("°")), fmt);
      }

      public void write(CompoundTag nbt, Provider registries, boolean clientPacket) {
         nbt.putInt(this.nbtKey, this.value);
      }

      public void read(CompoundTag nbt, Provider registries, boolean clientPacket) {
         this.value = nbt.contains(this.nbtKey) ? nbt.getInt(this.nbtKey) : this.defaultVal;
      }
   }

   static class ServoMovementMode extends ScrollOptionBehaviour<RotationMode> {
      ServoMovementMode(Component label, SmartBlockEntity be, ValueBoxTransform slot) {
         super(RotationMode.class, label, be, slot);
      }

      public BehaviourType<?> getType() {
         return ServoMotorBlockEntity.MOVEMENT_MODE_TYPE;
      }

      public int netId() {
         return 1;
      }

      public void write(CompoundTag nbt, Provider registries, boolean clientPacket) {
         nbt.putInt("RotationMode", this.value);
      }

      public void read(CompoundTag nbt, Provider registries, boolean clientPacket) {
         this.value = nbt.getInt("RotationMode");
      }
   }
}
