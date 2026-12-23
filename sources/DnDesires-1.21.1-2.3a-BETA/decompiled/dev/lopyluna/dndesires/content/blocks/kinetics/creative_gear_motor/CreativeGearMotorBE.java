package dev.lopyluna.dndesires.content.blocks.kinetics.creative_gear_motor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.motor.KineticScrollValueBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform.Sided;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import dev.lopyluna.dndesires.register.DesiresBlocks;
import java.util.List;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class CreativeGearMotorBE extends GeneratingKineticBlockEntity {
   public static final int DEFAULT_SPEED = 16;
   public static final int MAX_SPEED = 256;
   protected ScrollValueBehaviour generatedSpeed;

   public CreativeGearMotorBE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
      super.addBehaviours(behaviours);
      int max = 256;
      this.generatedSpeed = new KineticScrollValueBehaviour(
         CreateLang.translateDirect("kinetics.creative_motor.rotation_speed", new Object[0]), this, new CreativeGearMotorBE.GearMotorValueBox()
      );
      this.generatedSpeed.between(-max, max);
      this.generatedSpeed.value = 16;
      this.generatedSpeed.withCallback(i -> this.updateGeneratedRotation());
      behaviours.add(this.generatedSpeed);
   }

   public void initialize() {
      super.initialize();
      if (!this.hasSource() || this.getGeneratedSpeed() > this.getTheoreticalSpeed()) {
         this.updateGeneratedRotation();
      }
   }

   public float getGeneratedSpeed() {
      return !DesiresBlocks.CREATIVE_GEAR_MOTOR.has(this.getBlockState())
         ? 0.0F
         : convertToDirection(this.generatedSpeed.getValue(), (Direction)this.getBlockState().getValue(CreativeGearMotorBlock.FACING));
   }

   static class GearMotorValueBox extends Sided {
      protected Vec3 getSouthLocation() {
         return VecHelper.voxelSpace(8.0, 8.0, 15.5);
      }

      public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
         Direction facing = (Direction)state.getValue(CreativeGearMotorBlock.FACING);
         return super.getLocalOffset(level, pos, state).add(Vec3.atLowerCornerOf(facing.getNormal()).scale(0.0));
      }

      public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack ms) {
         super.rotate(level, pos, state, ms);
         Direction facing = (Direction)state.getValue(CreativeGearMotorBlock.FACING);
         if (facing.getAxis() == Axis.Y) {
            if (this.getSide() != Direction.UP) {
               TransformStack.of(ms).rotateZDegrees(-AngleHelper.horizontalAngle(facing) + 180.0F);
            }
         }
      }

      protected boolean isSideActive(BlockState state, Direction direction) {
         Direction facing = (Direction)state.getValue(CreativeGearMotorBlock.FACING);
         return facing.getAxis() == Axis.Y && direction.getAxis() != Axis.Y ? false : direction.getAxis() == facing.getAxis();
      }
   }
}
