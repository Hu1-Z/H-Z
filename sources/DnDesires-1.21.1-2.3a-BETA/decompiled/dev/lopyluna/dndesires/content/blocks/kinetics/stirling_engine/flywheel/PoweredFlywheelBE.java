package dev.lopyluna.dndesires.content.blocks.kinetics.stirling_engine.flywheel;

import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import java.util.List;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.createmod.catnip.nbt.NBTHelper;
import net.createmod.catnip.registry.RegisteredObjectsHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class PoweredFlywheelBE extends GeneratingKineticBlockEntity {
   public Direction engineDirection;
   public BlockPos enginePos;
   public float engineEfficiency;
   public int movementDirection;
   public int initialTicks;
   public Block capacityKey;
   LerpedFloat visualSpeed = LerpedFloat.linear();
   float angle;

   public PoweredFlywheelBE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
      this.movementDirection = 1;
      this.initialTicks = 3;
   }

   protected AABB createRenderBoundingBox() {
      return super.createRenderBoundingBox().inflate(2.0);
   }

   public void tick() {
      super.tick();
      if (this.initialTicks > 0) {
         this.initialTicks--;
      }

      BlockState state = this.getBlockState();
      if (this.level != null && this.level instanceof ServerLevel serverLevel && state.getBlock() instanceof PoweredFlywheelBlock block) {
         block.simpleTick(
            state, serverLevel, this.getBlockPos(), (Direction)state.getValue(PoweredFlywheelBlock.FACING), (Axis)state.getValue(PoweredFlywheelBlock.AXIS)
         );
      }

      if (this.level != null && this.level.isClientSide) {
         float targetSpeed = this.getSpeed();
         this.visualSpeed.updateChaseTarget(targetSpeed);
         this.visualSpeed.tickChaser();
         this.angle = this.angle + this.visualSpeed.getValue() * 3.0F / 10.0F;
         this.angle %= 360.0F;
      }
   }

   public void update(Direction sourceDirection, BlockPos sourcePos, int direction, float efficiency) {
      this.enginePos = this.worldPosition.subtract(sourcePos);
      this.engineDirection = sourceDirection;
      float prev = this.engineEfficiency;
      this.engineEfficiency = efficiency;
      int prevDirection = this.movementDirection;
      if (!Mth.equal(efficiency, prev) || prevDirection != direction) {
         if (this.level != null) {
            this.capacityKey = this.level.getBlockState(sourcePos).getBlock();
            this.movementDirection = direction;
            this.updateGeneratedRotation();
         }
      }
   }

   public void remove(BlockPos sourcePos) {
      if (this.isPoweredBy(sourcePos)) {
         this.enginePos = null;
         this.engineDirection = null;
         this.engineEfficiency = 0.0F;
         this.movementDirection = 0;
         this.capacityKey = null;
         this.updateGeneratedRotation();
      }
   }

   public boolean canBePoweredBy(BlockPos globalPos) {
      return this.initialTicks == 0 && (this.enginePos == null || this.isPoweredBy(globalPos));
   }

   public boolean isPoweredBy(BlockPos globalPos) {
      BlockPos key = this.worldPosition.subtract(globalPos);
      return key.equals(this.enginePos);
   }

   protected void write(CompoundTag compound, Provider registries, boolean clientPacket) {
      compound.putInt("Direction", this.movementDirection);
      if (this.initialTicks > 0) {
         compound.putInt("Warmup", this.initialTicks);
      }

      if (this.enginePos != null && this.capacityKey != null) {
         compound.put("EnginePos", NbtUtils.writeBlockPos(this.enginePos));
         compound.putFloat("EnginePower", this.engineEfficiency);
         compound.putString("EngineType", RegisteredObjectsHelper.getKeyOrThrow(this.capacityKey).toString());
      }

      if (this.engineDirection != null) {
         NBTHelper.writeEnum(compound, "EngineDirection", this.engineDirection);
      }

      super.write(compound, registries, clientPacket);
   }

   protected void read(CompoundTag compound, Provider registries, boolean clientPacket) {
      super.read(compound, registries, clientPacket);
      if (clientPacket) {
         this.visualSpeed.chase(this.getGeneratedSpeed(), 0.015625, Chaser.EXP);
      }

      this.movementDirection = compound.getInt("Direction");
      this.initialTicks = compound.getInt("Warmup");
      this.enginePos = null;
      this.engineDirection = null;
      this.engineEfficiency = 0.0F;
      if (compound.contains("EnginePos")) {
         this.enginePos = NBTHelper.readBlockPos(compound, "EnginePos");
         this.engineEfficiency = compound.getFloat("EnginePower");
         this.capacityKey = (Block)BuiltInRegistries.BLOCK.get(ResourceLocation.parse(compound.getString("EngineType")));
      }

      if (compound.contains("EngineDirection")) {
         this.engineDirection = (Direction)NBTHelper.readEnum(compound, "EngineDirection", Direction.class);
      }
   }

   public float getGeneratedSpeed() {
      return this.getCombinedCapacity() > 0.0F ? this.movementDirection * 8 * this.getSpeedModifier() : 0.0F;
   }

   private float getCombinedCapacity() {
      return this.capacityKey == null ? 0.0F : this.engineEfficiency * (float)BlockStressValues.getCapacity(this.capacityKey);
   }

   private int getSpeedModifier() {
      return (int)(1.0F + this.engineEfficiency * 4.0F);
   }

   public float calculateAddedStressCapacity() {
      float capacity = this.getCombinedCapacity();
      this.lastCapacityProvided = capacity;
      return capacity;
   }

   public int getRotationAngleOffset(Axis axis) {
      int combinedCords = axis.choose(this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ());
      return super.getRotationAngleOffset(axis) + (combinedCords % 2 == 0 ? 180 : 0);
   }

   public boolean addToEngineTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
      return super.addToGoggleTooltip(tooltip, isPlayerSneaking);
   }
}
