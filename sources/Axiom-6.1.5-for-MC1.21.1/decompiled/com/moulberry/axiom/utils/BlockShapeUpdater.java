package com.moulberry.axiom.utils;

import net.minecraft.class_2248;
import net.minecraft.class_247;
import net.minecraft.class_2544;
import net.minecraft.class_259;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_3481;
import net.minecraft.class_4778;

public class BlockShapeUpdater {
   private static final class_265 TEST_SHAPE_POST = class_2248.method_9541(7.0, 0.0, 7.0, 9.0, 16.0, 9.0);
   private static final class_265 TEST_SHAPE_NORTH = class_2248.method_9541(7.0, 0.0, 0.0, 9.0, 16.0, 9.0);
   private static final class_265 TEST_SHAPE_SOUTH = class_2248.method_9541(7.0, 0.0, 7.0, 9.0, 16.0, 16.0);
   private static final class_265 TEST_SHAPE_WEST = class_2248.method_9541(0.0, 0.0, 7.0, 9.0, 16.0, 9.0);
   private static final class_265 TEST_SHAPE_EAST = class_2248.method_9541(7.0, 0.0, 7.0, 16.0, 16.0, 9.0);

   public static class_2680 updateWallSides(class_2680 current, class_265 aboveVoxelShape, boolean north, boolean east, boolean south, boolean west) {
      current = (class_2680)current.method_11657(class_2741.field_22175, getWallSide(north, aboveVoxelShape, TEST_SHAPE_NORTH));
      current = (class_2680)current.method_11657(class_2741.field_22174, getWallSide(east, aboveVoxelShape, TEST_SHAPE_EAST));
      current = (class_2680)current.method_11657(class_2741.field_22176, getWallSide(south, aboveVoxelShape, TEST_SHAPE_SOUTH));
      return (class_2680)current.method_11657(class_2741.field_22177, getWallSide(west, aboveVoxelShape, TEST_SHAPE_WEST));
   }

   private static class_4778 getWallSide(boolean isSide, class_265 aboveVoxelShape, class_265 testShape) {
      if (isSide) {
         return isCovered(aboveVoxelShape, testShape) ? class_4778.field_22180 : class_4778.field_22179;
      } else {
         return class_4778.field_22178;
      }
   }

   public static class_2680 updateWallUp(class_2680 current, class_2680 above, class_265 aboveVoxelShape) {
      if (above.method_26204() instanceof class_2544 && (Boolean)above.method_11654(class_2741.field_12519)) {
         return (class_2680)current.method_11657(class_2741.field_12519, true);
      }

      class_4778 northWall = (class_4778)current.method_11654(class_2741.field_22175);
      class_4778 southWall = (class_4778)current.method_11654(class_2741.field_22176);
      class_4778 eastWall = (class_4778)current.method_11654(class_2741.field_22174);
      class_4778 westWall = (class_4778)current.method_11654(class_2741.field_22177);
      boolean noSouth = southWall == class_4778.field_22178;
      boolean noWest = westWall == class_4778.field_22178;
      boolean noEast = eastWall == class_4778.field_22178;
      boolean noNorth = northWall == class_4778.field_22178;
      if ((!noNorth || !noSouth || !noWest || !noEast) && noNorth == noSouth && noWest == noEast) {
         boolean centerWall = northWall == class_4778.field_22180 && southWall == class_4778.field_22180
            || eastWall == class_4778.field_22180 && westWall == class_4778.field_22180;
         if (centerWall) {
            return (class_2680)current.method_11657(class_2741.field_12519, false);
         }

         boolean raised = above.method_26164(class_3481.field_22276) || isCovered(aboveVoxelShape, TEST_SHAPE_POST);
         return (class_2680)current.method_11657(class_2741.field_12519, raised);
      } else {
         return (class_2680)current.method_11657(class_2741.field_12519, true);
      }
   }

   private static boolean isCovered(class_265 voxelShape, class_265 testShape) {
      return !class_259.method_1074(testShape, voxelShape, class_247.field_16886);
   }
}
