package net.conczin.immersive_furniture.utils;

public class SubBlockGrid {
   public static final int GRID_RESOLUTION = 16;
   public static final double GRID_CELL_SIZE = 0.0625;

   public static double snapCoordinateToGrid(double coord) {
      coord = Math.max(0.0, Math.min(1.0, coord));
      double gridCell = Math.round(coord * 16.0);
      gridCell = Math.max(0.0, Math.min(16.0, gridCell));
      return gridCell * 0.0625;
   }

   public static int getGridIndex(double coord) {
      return (int)Math.round(coord * 16.0);
   }
}
