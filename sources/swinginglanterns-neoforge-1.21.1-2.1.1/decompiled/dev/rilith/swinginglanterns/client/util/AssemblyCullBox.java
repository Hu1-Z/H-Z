package dev.rilith.swinginglanterns.client.util;

public final class AssemblyCullBox {
   public static final double MARGIN = 0.5;
   public static final double PART_OFFSET_X = -0.5;
   public static final double PART_OFFSET_Y = -1.0;
   public static final double PART_OFFSET_Z = -0.5;
   public static final int MIN_X = 0;
   public static final int MIN_Y = 1;
   public static final int MIN_Z = 2;
   public static final int MAX_X = 3;
   public static final int MAX_Y = 4;
   public static final int MAX_Z = 5;
   public static final int EXTENT_SIZE = 6;
   public static final double BOB_TURN = 0.014;
   public static final double BOB_SHIFT = 0.12;

   private AssemblyCullBox() {
   }

   public static float[] newExtent() {
      float[] extent = new float[6];
      clear(extent);
      return extent;
   }

   public static void clear(float[] extent) {
      extent[0] = Float.POSITIVE_INFINITY;
      extent[1] = Float.POSITIVE_INFINITY;
      extent[2] = Float.POSITIVE_INFINITY;
      extent[3] = Float.NEGATIVE_INFINITY;
      extent[4] = Float.NEGATIVE_INFINITY;
      extent[5] = Float.NEGATIVE_INFINITY;
   }

   public static void include(float[] extent, float x, float y, float z) {
      extent[0] = Math.min(extent[0], x);
      extent[1] = Math.min(extent[1], y);
      extent[2] = Math.min(extent[2], z);
      extent[3] = Math.max(extent[3], x);
      extent[4] = Math.max(extent[4], y);
      extent[5] = Math.max(extent[5], z);
   }

   public static boolean isUsable(float[] extent) {
      for (int index = 0; index < 6; index++) {
         if (!Float.isFinite(extent[index])) {
            return false;
         }
      }

      return extent[0] <= extent[3] && extent[1] <= extent[4] && extent[2] <= extent[5];
   }

   public static float corner(float[] extent, int corner, int axis) {
      return (corner >> axis & 1) == 0 ? extent[axis] : extent[axis + 3];
   }

   public static double farthestCorner(float[] extent, double offsetX, double offsetY, double offsetZ) {
      double farthestSquared = 0.0;

      for (int corner = 0; corner < 8; corner++) {
         double x = corner(extent, corner, 0) + offsetX;
         double y = corner(extent, corner, 1) + offsetY;
         double z = corner(extent, corner, 2) + offsetZ;
         farthestSquared = Math.max(farthestSquared, x * x + y * y + z * z);
      }

      return Math.sqrt(farthestSquared);
   }

   public static double linkRadius(float[] extent) {
      return farthestCorner(extent, -0.5, -1.0, -0.5);
   }

   public static double hungBodyRadius(float[] extent, double bodyLift) {
      return farthestCorner(extent, -0.5, -1.0 + bodyLift, -0.5);
   }

   public static double pivotBodyRadius(float[] extent, double pivotX, double pivotY, double pivotZ, double bodyLift) {
      return farthestCorner(extent, -pivotX, -pivotY + bodyLift, -pivotZ);
   }

   public static double radius(double reach, double partRadius, double margin) {
      return Math.max(0.0, reach) + partRadius + margin;
   }

   public static boolean assemblyBox(
      int links, double reach, double linkRadius, float[] bodyExtent, double bodyLift, double pivotX, double pivotY, double pivotZ, double margin, double[] out
   ) {
      double radius;
      double centreX;
      double centreY;
      double centreZ;
      if (links > 0) {
         radius = radius(Math.max(links, reach), Math.max(linkRadius, hungBodyRadius(bodyExtent, bodyLift)), margin);
         centreX = 0.5;
         centreY = 1.0 + links;
         centreZ = 0.5;
      } else {
         radius = radius(0.0, pivotBodyRadius(bodyExtent, pivotX, pivotY, pivotZ, bodyLift), margin);
         centreX = pivotX;
         centreY = pivotY;
         centreZ = pivotZ;
      }

      if (Double.isFinite(radius) && Double.isFinite(centreX) && Double.isFinite(centreY) && Double.isFinite(centreZ)) {
         bounds(centreX, centreY, centreZ, radius, out);
         return true;
      } else {
         return false;
      }
   }

   public static void bounds(double centreX, double centreY, double centreZ, double radius, double[] out) {
      out[0] = Math.min(0.0, centreX - radius);
      out[1] = Math.min(0.0, centreY - radius);
      out[2] = Math.min(0.0, centreZ - radius);
      out[3] = Math.max(1.0, centreX + radius);
      out[4] = Math.max(1.0, centreY + radius);
      out[5] = Math.max(1.0, centreZ + radius);
   }

   public static double viewPad(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, double turn, double shift) {
      if (turn <= 0.0 && shift <= 0.0) {
         return 0.0;
      }

      double farX = Math.max(Math.abs(minX), Math.abs(maxX));
      double farY = Math.max(Math.abs(minY), Math.abs(maxY));
      double farZ = Math.max(Math.abs(minZ), Math.abs(maxZ));
      return Math.max(0.0, shift) + Math.max(0.0, turn) * Math.sqrt(farX * farX + farY * farY + farZ * farZ);
   }

   public static boolean contains(double[] box, double x, double y, double z, double slack) {
      return x >= box[0] - slack && x <= box[3] + slack && y >= box[1] - slack && y <= box[4] + slack && z >= box[2] - slack && z <= box[5] + slack;
   }

   public static boolean isDrawnWhereItStands(double offsetX, double offsetZ, int renderDistanceChunks) {
      double reach = (Math.max(0, renderDistanceChunks) + 1) * 16.0;
      return offsetX * offsetX + offsetZ * offsetZ <= reach * reach;
   }
}
