package fr.madu59.fwa.anims;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.madu59.fwa.compat.ModCompat;
import fr.madu59.fwa.config.SettingsManager;
import fr.madu59.fwa.rendering.AnimationRenderer;
import fr.madu59.fwa.rendering.AnimationRenderingContext;
import fr.madu59.fwa.utils.Curves;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.phys.AABB;

public class DoorAnimation extends Animation {
   private BakedModel model;
   private RandomSource random;
   private final float dX;
   private final float dZ;
   private final float pivotX;
   private final float pivotZ;
   private final DoorHingeSide hinge;

   public DoorAnimation(BlockPos position, double startTick, boolean oldIsOpen, boolean newIsOpen, BlockState oldState, BlockState newState) {
      super(position, startTick, oldIsOpen, newIsOpen, oldState, newState);
      ModCompat.disableCulling(this.defaultState);
      BlockState closedState = (BlockState)this.defaultState.setValue(BlockStateProperties.OPEN, false);
      Direction facing = (Direction)this.defaultState.getValue(BlockStateProperties.HORIZONTAL_FACING);
      this.hinge = (DoorHingeSide)this.defaultState.getValue(BlockStateProperties.DOOR_HINGE);
      Direction hingeSide = this.hinge == DoorHingeSide.RIGHT ? facing.getClockWise(Axis.Y) : facing.getCounterClockWise(Axis.Y);
      AABB boundingBox = closedState.getShape(Minecraft.getInstance().level, BlockPos.ZERO).bounds();
      float pivotX = (float)((boundingBox.minX + boundingBox.maxX) * 0.5);
      float pivotZ = (float)((boundingBox.minZ + boundingBox.maxZ) * 0.5);
      switch (hingeSide) {
         case EAST:
            pivotX = (float)boundingBox.maxX;
            break;
         case WEST:
            pivotX = (float)boundingBox.minX;
            break;
         case SOUTH:
            pivotZ = (float)boundingBox.maxZ;
            break;
         case NORTH:
            pivotZ = (float)boundingBox.minZ;
      }

      this.pivotX = pivotX;
      this.pivotZ = pivotZ;
      float thickness = facing != Direction.NORTH && facing != Direction.SOUTH
         ? (float)(boundingBox.maxX - boundingBox.minX)
         : (float)(boundingBox.maxZ - boundingBox.minZ);
      float dX = 0.0F;
      float dZ = 0.0F;
      switch (facing) {
         case EAST:
            dX = -thickness * 0.5F;
            break;
         case WEST:
            dX = thickness * 0.5F;
            break;
         case SOUTH:
            dZ = -thickness * 0.5F;
            break;
         case NORTH:
            dZ = thickness * 0.5F;
      }

      this.dX = dX;
      this.dZ = dZ;
   }

   @Override
   public void updateModel() {
      this.model = Minecraft.getInstance().getBlockRenderer().getBlockModel(this.defaultState);
      this.random = RandomSource.create(this.defaultState.getSeed(this.position));
   }

   @Override
   public double getAnimDuration() {
      return 10.0 / SettingsManager.DOOR_SPEED.getValue();
   }

   @Override
   public <T extends Enum<T>> T getCurve() {
      return (T)SettingsManager.DOOR_EASING.getValue();
   }

   @Override
   public boolean isEnabled(BlockState state) {
      return SettingsManager.DOOR_STATE.getValue();
   }

   private double getStartAngle(boolean isOpen, DoorHingeSide hinge) {
      if (!isOpen) {
         return 0.0;
      } else {
         return hinge == DoorHingeSide.RIGHT ? -90.0 : 90.0;
      }
   }

   private double getAngle(double nowTick, DoorHingeSide hinge) {
      double angle1 = this.getStartAngle(this.oldIsOpen, hinge);
      double angle2 = this.getStartAngle(this.newIsOpen, hinge);
      double progress = Curves.ease(this.getProgress(nowTick), this.getCurve());
      if (this.newIsOpen) {
         progress += -1.0;
      }

      return angle1 + (angle2 - angle1) * progress;
   }

   @Override
   public void render(AnimationRenderingContext context) {
      PoseStack poseStack = context.getPoseStack();
      double angle = this.getAngle(context.getNowTick(), this.hinge);
      double rad = Math.toRadians(angle);
      float cos = (float)Math.cos(rad);
      float sin = (float)Math.sin(rad);
      float rotDX = this.dX * cos - this.dZ * sin;
      float rotDZ = this.dX * sin + this.dZ * cos;
      float shiftX = this.dX - rotDX;
      float shiftZ = this.dZ - rotDZ;
      if (this.newIsOpen) {
         shiftX = -shiftX;
         shiftZ = -shiftZ;
      }

      poseStack.translate(shiftX, 0.0F, shiftZ);
      poseStack.translate(this.pivotX, 0.0F, this.pivotZ);
      poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees((float)angle));
      poseStack.translate(-this.pivotX, 0.0F, -this.pivotZ);
      int light = this.getLight();
      AnimationRenderer.renderModel(
         poseStack.last().copy(), this.model, 1.0F, 1.0F, 1.0F, 1.0F, light, this.getAnimationBlockData(), this.random, this.defaultState
      );
   }
}
