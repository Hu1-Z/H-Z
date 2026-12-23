package dev.lopyluna.dndesires.content.blocks.kinetics.omni_speed_controller;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.RotationPropagator;
import com.simibubi.create.content.kinetics.motor.KineticScrollValueBehaviour;
import com.simibubi.create.content.kinetics.transmission.SplitShaftBlockEntity;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.advancement.CreateAdvancement;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform.Sided;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.AllConfigs;
import dev.engine_room.flywheel.lib.transform.PoseTransformStack;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import java.util.List;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class OmniSpeedControllerBE extends SplitShaftBlockEntity {
   public static final int DEFAULT_SPEED = 16;
   public ScrollValueBehaviour targetSpeed;

   public OmniSpeedControllerBE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
      super.addBehaviours(behaviours);
      Integer max = (Integer)AllConfigs.server().kinetics.maxRotationSpeed.get();
      this.targetSpeed = new KineticScrollValueBehaviour(
         CreateLang.translateDirect("kinetics.speed_controller.rotation_speed", new Object[0]), this, new OmniSpeedControllerBE.ControllerValueBoxTransform()
      );
      this.targetSpeed.between(-max, max);
      this.targetSpeed.value = 16;
      this.targetSpeed.withCallback(i -> this.updateTargetRotation());
      behaviours.add(this.targetSpeed);
      this.registerAwardables(behaviours, new CreateAdvancement[]{AllAdvancements.SPEED_CONTROLLER});
   }

   private void updateTargetRotation() {
      assert this.level != null;
      if (this.hasNetwork()) {
         this.getOrCreateNetwork().remove(this);
      }

      RotationPropagator.handleRemoved(this.level, this.worldPosition, this);
      this.removeSource();
      this.attachKinetics();
      if (this.hasSource() && this.getSpeed() != 0.0F) {
         this.award(AllAdvancements.SPEED_CONTROLLER);
      }
   }

   public float getRotationSpeedModifier(Direction face) {
      return this.hasSource() ? (face != this.getSourceFacing() ? this.targetSpeed.value / this.getSpeed() : 1.0F) : 1.0F;
   }

   private static class ControllerValueBoxTransform extends Sided {
      protected Vec3 getSouthLocation() {
         return VecHelper.voxelSpace(8.0, 8.0, 15.5);
      }

      protected boolean isSideActive(BlockState state, Direction direction) {
         return state.getValue(OmniSpeedControllerBlock.AXIS) != direction.getAxis();
      }

      public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack ms) {
         Player player = level.getNearestPlayer(pos.getX(), pos.getY(), pos.getZ(), 5.0, false);
         Direction side = this.getSide();
         boolean vertical = side.getAxis().isVertical();
         Direction angle = vertical ? (player != null ? player.getDirection() : side) : side;
         float yRot = AngleHelper.horizontalAngle(angle) + (vertical && player != null ? 0 : 180);
         float xRot = this.getSide() == Direction.UP ? 90.0F : (this.getSide() == Direction.DOWN ? 270.0F : 0.0F);
         ((PoseTransformStack)TransformStack.of(ms).rotateYDegrees(yRot)).rotateXDegrees(xRot);
      }
   }
}
