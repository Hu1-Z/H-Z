package dev.rilith.swinginglanterns.client.util;

public final class AddonSwingPose {
   private static final float[] NO_FLOATS = new float[0];
   private static final Object[] NO_STATES = new Object[0];
   private static final int[] NO_LIGHTS = new int[0];
   public float pivotX;
   public float pivotY;
   public float pivotZ;
   public float directionX;
   public float directionY = -1.0F;
   public float directionZ;
   public float attachX;
   public float attachY;
   public float attachZ;
   public int linkCount;
   public float[] linkStart = NO_FLOATS;
   public float[] linkDirection = NO_FLOATS;
   public Object[] linkState = NO_STATES;
   public int[] linkLight = NO_LIGHTS;
   public Object bodyState;
   public float twistRadians;
   public boolean bodyModel;
   public Object modelParts;
   public long modelPartsGameTime;

   public void set(float pivotX, float pivotY, float pivotZ, float directionX, float directionY, float directionZ) {
      this.pivotX = pivotX;
      this.pivotY = pivotY;
      this.pivotZ = pivotZ;
      this.directionX = directionX;
      this.directionY = directionY;
      this.directionZ = directionZ;
      this.attachX = pivotX;
      this.attachY = pivotY;
      this.attachZ = pivotZ;
      this.linkCount = 0;
      this.twistRadians = 0.0F;
   }

   public void attachAt(float x, float y, float z) {
      this.attachX = x;
      this.attachY = y;
      this.attachZ = z;
   }

   public void links(int count) {
      int n = Math.max(0, count);
      if (this.linkStart.length < n * 3) {
         this.linkStart = new float[n * 3];
         this.linkDirection = new float[n * 3];
         this.linkState = new Object[n];
         this.linkLight = new int[n];
      }

      this.linkCount = n;
   }

   public void link(int index, float startX, float startY, float startZ, float directionX, float directionY, float directionZ) {
      int at = index * 3;
      this.linkStart[at] = startX;
      this.linkStart[at + 1] = startY;
      this.linkStart[at + 2] = startZ;
      this.linkDirection[at] = directionX;
      this.linkDirection[at + 1] = directionY;
      this.linkDirection[at + 2] = directionZ;
   }

   public void copyFrom(AddonSwingPose other) {
      this.set(other.pivotX, other.pivotY, other.pivotZ, other.directionX, other.directionY, other.directionZ);
      this.attachAt(other.attachX, other.attachY, other.attachZ);
      this.links(other.linkCount);
      System.arraycopy(other.linkStart, 0, this.linkStart, 0, other.linkCount * 3);
      System.arraycopy(other.linkDirection, 0, this.linkDirection, 0, other.linkCount * 3);
      System.arraycopy(other.linkState, 0, this.linkState, 0, other.linkCount);
      System.arraycopy(other.linkLight, 0, this.linkLight, 0, other.linkCount);
      this.bodyState = other.bodyState;
      this.twistRadians = other.twistRadians;
      this.bodyModel = other.bodyModel;
      this.modelParts = other.modelParts;
      this.modelPartsGameTime = other.modelPartsGameTime;
   }

   public boolean hangsFromLinks() {
      return this.linkCount > 0;
   }

   public boolean hangsStraight() {
      return this.linkCount == 0
         && this.directionX == 0.0F
         && this.directionZ == 0.0F
         && this.directionY < 0.0F
         && this.attachX == this.pivotX
         && this.attachY == this.pivotY
         && this.attachZ == this.pivotZ
         && this.twistRadians == 0.0F;
   }
}
