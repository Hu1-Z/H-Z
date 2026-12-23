package fr.madu59.fwa.anims;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fr.madu59.fwa.compat.ModCompat;
import fr.madu59.fwa.config.SettingsManager;
import fr.madu59.fwa.rendering.AnimationRenderer;
import fr.madu59.fwa.rendering.AnimationRenderingContext;
import fr.madu59.fwa.utils.Curves;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TrapDoorAnimation extends Animation {
   private BakedModel model;
   private RandomSource random;
   private final float pivotX;
   private final float pivotY;
   private final float pivotZ;
   private final Direction hingeSide;
   private final Half half;
   private final float dY;

   public TrapDoorAnimation(BlockPos position, double startTick, boolean oldIsOpen, boolean newIsOpen, BlockState oldState, BlockState newState) {
      super(position, startTick, oldIsOpen, newIsOpen, oldState, newState);
      ModCompat.disableCulling(this.defaultState);
      BlockState closedState = (BlockState)this.defaultState.setValue(BlockStateProperties.OPEN, false);
      Direction facing = (Direction)this.defaultState.getValue(BlockStateProperties.HORIZONTAL_FACING);
      this.half = (Half)this.defaultState.getValue(BlockStateProperties.HALF);
      this.hingeSide = facing.getOpposite();
      VoxelShape collShape = closedState.getCollisionShape(Minecraft.getInstance().level, BlockPos.ZERO);
      AABB boundingBox = collShape.isEmpty() ? closedState.getShape(Minecraft.getInstance().level, BlockPos.ZERO).bounds() : collShape.bounds();
      float pivotX = (float)((boundingBox.minX + boundingBox.maxX) * 0.5);
      float pivotZ = (float)((boundingBox.minZ + boundingBox.maxZ) * 0.5);
      switch (this.hingeSide) {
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
      this.pivotY = this.half == Half.TOP ? (float)boundingBox.maxY : (float)boundingBox.minY;
      float thickness = (float)(boundingBox.maxY - boundingBox.minY);
      float halfThickness = thickness > 0.0F ? thickness * 0.5F : 0.09375F;
      this.dY = this.half == Half.TOP ? -halfThickness : halfThickness;
   }

   @Override
   public void updateModel() {
      this.random = RandomSource.create(this.defaultState.getSeed(this.position));
      this.model = Minecraft.getInstance().getBlockRenderer().getBlockModel(this.defaultState);
   }

   @Override
   public double getAnimDuration() {
      return 10.0 / SettingsManager.TRAPDOOR_SPEED.getValue();
   }

   @Override
   public <T extends Enum<T>> T getCurve() {
      return (T)SettingsManager.TRAPDOOR_EASING.getValue();
   }

   @Override
   public boolean isEnabled(BlockState state) {
      return SettingsManager.TRAPDOOR_STATE.getValue();
   }

   private double getStartAngle(boolean isOpen, Direction hingeSide) {
      if (!isOpen) {
         return 0.0;
      } else {
         return hingeSide != Direction.NORTH && hingeSide != Direction.EAST ? -90.0 : 90.0;
      }
   }

   private double getAngle(double nowTick, Direction hingeSide) {
      double angle1 = this.getStartAngle(this.oldIsOpen, hingeSide);
      double angle2 = this.getStartAngle(this.newIsOpen, hingeSide);
      double progress = Curves.ease(this.getProgress(nowTick), this.getCurve());
      if (this.newIsOpen) {
         progress += -1.0;
      }

      return angle1 + (angle2 - angle1) * progress;
   }

   @Override
   public void render(AnimationRenderingContext context) {
      PoseStack poseStack = context.getPoseStack();
      double angle = this.getAngle(context.getNowTick(), this.hingeSide);
      if (this.half == Half.BOTTOM) {
         angle = -angle;
      }

      double rad = Math.toRadians(angle);
      float cos = (float)Math.cos(rad);
      float sin = (float)Math.sin(rad);
      float shiftX = 0.0F;
      float shiftY = 0.0F;
      float shiftZ = 0.0F;
      if (this.hingeSide != Direction.NORTH && this.hingeSide != Direction.SOUTH) {
         float rotX = -this.dY * sin;
         float rotY = this.dY * cos;
         shiftX = -rotX;
         shiftY = this.dY - rotY;
      } else {
         float rotY = this.dY * cos;
         float rotZ = this.dY * sin;
         shiftY = this.dY - rotY;
         shiftZ = -rotZ;
      }

      if (this.newIsOpen) {
         shiftX = -shiftX;
         shiftZ = -shiftZ;
      }

      poseStack.translate(shiftX, shiftY, shiftZ);
      poseStack.translate(this.pivotX, this.pivotY, this.pivotZ);
      if (this.hingeSide != Direction.NORTH && this.hingeSide != Direction.SOUTH) {
         poseStack.mulPose(Axis.ZP.rotationDegrees((float)angle));
      } else {
         poseStack.mulPose(Axis.XP.rotationDegrees((float)angle));
      }

      poseStack.translate(-this.pivotX, -this.pivotY, -this.pivotZ);
      poseStack.translate(-shiftX, -shiftY, -shiftZ);
      int light = this.getLight();
      AnimationRenderer.renderModel(
         poseStack.last().copy(), this.model, 1.0F, 1.0F, 1.0F, 1.0F, light, this.getAnimationBlockData(), this.random, this.defaultState
      );
   }
}
