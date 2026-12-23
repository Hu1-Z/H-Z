package net.conczin.immersive_furniture.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import net.conczin.immersive_furniture.block.BaseFurnitureBlock;
import net.conczin.immersive_furniture.block.FurnitureProxyBlock;
import net.conczin.immersive_furniture.data.FurnitureData;
import net.conczin.immersive_furniture.item.FurnitureItem;
import net.conczin.immersive_furniture.utils.SubBlockGrid;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;

public final class FurnitureOutlineRenderer {
   public static boolean renderPlacementPreview(
      PoseStack poseStack, VertexConsumer consumer, Entity entity, BlockHitResult blockHitResult, double camX, double camY, double camZ
   ) {
      if (entity instanceof Player player) {
         ItemStack stack = player.getMainHandItem();
         if (!stack.isEmpty() && stack.getItem() instanceof FurnitureItem) {
            FurnitureData data = FurnitureItem.getData(stack);
            if (data == null) {
               return false;
            }

            Direction direction = player.getDirection().getOpposite();
            VoxelShape shape = data.getShapeLazy(direction);
            if (shape == null) {
               return false;
            }

            BlockPos clickedPos = new BlockPlaceContext(new UseOnContext(player, InteractionHand.MAIN_HAND, blockHitResult)).getClickedPos();
            double renderX = clickedPos.getX() - camX;
            double renderY = clickedPos.getY() - camY;
            double renderZ = clickedPos.getZ() - camZ;
            if (player.isShiftKeyDown()) {
               Vec3 hitLocation = blockHitResult.getLocation();
               Axis fixedAxis = blockHitResult.getDirection().getAxis();
               double offsetX = fixedAxis == Axis.X ? 0.0 : getRenderOffset(hitLocation.x - clickedPos.getX());
               double offsetY = fixedAxis == Axis.Y ? 0.0 : getRenderOffset(hitLocation.y - clickedPos.getY());
               double offsetZ = fixedAxis == Axis.Z ? 0.0 : getRenderOffset(hitLocation.z - clickedPos.getZ());
               renderX = clickedPos.getX() + offsetX - camX;
               renderY = clickedPos.getY() + offsetY - camY;
               renderZ = clickedPos.getZ() + offsetZ - camZ;
               CachedShapeRenderer.renderShape(poseStack, consumer, shape, renderX, renderY, renderZ, 0.0F, 1.0F, 0.0F, 0.4F);
               renderSubBlockGrid(poseStack, consumer, clickedPos, blockHitResult.getDirection().getOpposite(), camX, camY, camZ);
            } else {
               CachedShapeRenderer.renderShape(poseStack, consumer, shape, renderX, renderY, renderZ, 0.0F, 0.0F, 0.0F, 0.4F);
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static double getRenderOffset(double coordinate) {
      return Math.max(-0.5, Math.min(0.5, SubBlockGrid.snapCoordinateToGrid(coordinate) - 0.5));
   }

   public static boolean renderPlacedOutline(
      PoseStack poseStack, VertexConsumer consumer, ClientLevel level, Entity entity, BlockPos pos, BlockState state, double camX, double camY, double camZ
   ) {
      if (!(state.getBlock() instanceof BaseFurnitureBlock) && !(state.getBlock() instanceof FurnitureProxyBlock)) {
         return false;
      }

      VoxelShape shape = state.getShape(level, pos, CollisionContext.of(entity));
      CachedShapeRenderer.renderShape(poseStack, consumer, shape, pos.getX() - camX, pos.getY() - camY, pos.getZ() - camZ, 0.0F, 0.0F, 0.0F, 0.4F);
      return true;
   }

   private static void renderSubBlockGrid(
      PoseStack poseStack, VertexConsumer consumer, BlockPos blockPos, Direction face, double camX, double camY, double camZ
   ) {
      Pose pose = poseStack.last();
      Matrix4f poseMatrix = pose.pose();
      float red = 0.0F;
      float green = 1.0F;
      float blue = 0.0F;
      float alpha = 0.4F;
      float normalX = face.getStepX();
      float normalY = face.getStepY();
      float normalZ = face.getStepZ();
      FurnitureOutlineRenderer.GridPlane plane = FurnitureOutlineRenderer.GridPlane.from(blockPos, face);

      for (int i = 0; i <= 16; i++) {
         double offset = i * 0.0625;
         double[] lineA = plane.lineAlongFirstAxis(offset);
         emitGridLine(
            consumer,
            pose,
            poseMatrix,
            camX,
            camY,
            camZ,
            lineA[0],
            lineA[1],
            lineA[2],
            lineA[3],
            lineA[4],
            lineA[5],
            red,
            green,
            blue,
            alpha,
            normalX,
            normalY,
            normalZ
         );
         double[] lineB = plane.lineAlongSecondAxis(offset);
         emitGridLine(
            consumer,
            pose,
            poseMatrix,
            camX,
            camY,
            camZ,
            lineB[0],
            lineB[1],
            lineB[2],
            lineB[3],
            lineB[4],
            lineB[5],
            red,
            green,
            blue,
            alpha,
            normalX,
            normalY,
            normalZ
         );
      }
   }

   private static void emitGridLine(
      VertexConsumer consumer,
      Pose pose,
      Matrix4f poseMatrix,
      double camX,
      double camY,
      double camZ,
      double startX,
      double startY,
      double startZ,
      double endX,
      double endY,
      double endZ,
      float red,
      float green,
      float blue,
      float alpha,
      float normalX,
      float normalY,
      float normalZ
   ) {
      consumer.addVertex(poseMatrix, (float)(startX - camX), (float)(startY - camY), (float)(startZ - camZ))
         .setColor(red, green, blue, alpha)
         .setNormal(pose, normalX, normalY, normalZ);
      consumer.addVertex(poseMatrix, (float)(endX - camX), (float)(endY - camY), (float)(endZ - camZ))
         .setColor(red, green, blue, alpha)
         .setNormal(pose, normalX, normalY, normalZ);
   }

   private record GridPlane(double fixed, Axis fixedAxis, Axis firstAxis, Axis secondAxis, double firstMin, double firstMax, double secondMin, double secondMax) {
      private static final double EPSILON = 0.002;

      static FurnitureOutlineRenderer.GridPlane from(BlockPos blockPos, Direction face) {
         Axis fixedAxis = face.getAxis();
         Axis firstAxis = getFirstGridAxis(fixedAxis);
         Axis secondAxis = getSecondGridAxis(fixedAxis);
         double fixed = fixedCoordinate(blockPos, face);
         return new FurnitureOutlineRenderer.GridPlane(
            fixed,
            fixedAxis,
            firstAxis,
            secondAxis,
            coordinate(blockPos, firstAxis),
            coordinate(blockPos, firstAxis) + 1.0,
            coordinate(blockPos, secondAxis),
            coordinate(blockPos, secondAxis) + 1.0
         );
      }

      double[] lineAlongFirstAxis(double secondOffset) {
         double second = this.secondMin + secondOffset;
         return this.newLine(this.firstMin, second, this.firstMax, second);
      }

      double[] lineAlongSecondAxis(double firstOffset) {
         double first = this.firstMin + firstOffset;
         return this.newLine(first, this.secondMin, first, this.secondMax);
      }

      private double[] newLine(double startFirst, double startSecond, double endFirst, double endSecond) {
         double[] start = this.newPoint(startFirst, startSecond);
         double[] end = this.newPoint(endFirst, endSecond);
         return new double[]{start[0], start[1], start[2], end[0], end[1], end[2]};
      }

      private double[] newPoint(double first, double second) {
         double[] point = new double[3];
         point[index(this.fixedAxis)] = this.fixed;
         point[index(this.firstAxis)] = first;
         point[index(this.secondAxis)] = second;
         return point;
      }

      private static double fixedCoordinate(BlockPos blockPos, Direction face) {
         double coordinate = coordinate(blockPos, face.getAxis());
         return face.getAxisDirection() == AxisDirection.POSITIVE ? coordinate + 1.0 + 0.002 : coordinate - 0.002;
      }

      private static Axis getFirstGridAxis(Axis fixedAxis) {
         return fixedAxis == Axis.X ? Axis.Z : Axis.X;
      }

      private static Axis getSecondGridAxis(Axis fixedAxis) {
         return fixedAxis == Axis.Y ? Axis.Z : Axis.Y;
      }

      private static double coordinate(BlockPos blockPos, Axis axis) {
         return switch (axis) {
            case X -> blockPos.getX();
            case Y -> blockPos.getY();
            case Z -> blockPos.getZ();
            default -> throw new MatchException(null, null);
         };
      }

      private static int index(Axis axis) {
         return switch (axis) {
            case X -> 0;
            case Y -> 1;
            case Z -> 2;
            default -> throw new MatchException(null, null);
         };
      }
   }
}
