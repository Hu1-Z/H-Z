package dev.rilith.swinginglanterns.api;

public final class SwingBody {
   private final double pivotX;
   private final double pivotY;
   private final double pivotZ;
   private final double suspension;
   private final double capsuleRadius;
   private final double capsuleHalfLength;
   private final double hingeX;
   private final double hingeZ;
   private final double maxAngleDegrees;
   private final SwingBody.Solidity solidity;
   private final double windResponse;
   private final double serverSwingImpulse;
   private final boolean hangsFromChains;
   private final double mass;
   private final double swingSpeed;
   private final double twist;
   private final boolean swingsBlockModel;
   private final double pushScale;

   private SwingBody(SwingBody.Builder builder) {
      this.pivotX = builder.pivotX;
      this.pivotY = builder.pivotY;
      this.pivotZ = builder.pivotZ;
      this.suspension = builder.suspension;
      this.capsuleRadius = builder.capsuleRadius;
      this.capsuleHalfLength = builder.capsuleHalfLength;
      this.hingeX = builder.hingeX;
      this.hingeZ = builder.hingeZ;
      this.maxAngleDegrees = builder.maxAngleDegrees;
      this.solidity = builder.solidity;
      this.windResponse = builder.windResponse;
      this.serverSwingImpulse = builder.serverSwingImpulse;
      this.hangsFromChains = builder.hangsFromChains;
      this.mass = builder.mass;
      this.swingSpeed = builder.swingSpeed;
      this.twist = builder.twist;
      this.swingsBlockModel = builder.swingsBlockModel;
      this.pushScale = builder.pushScale;
   }

   public static SwingBody.Builder builder() {
      return new SwingBody.Builder();
   }

   public double pivotX() {
      return this.pivotX;
   }

   public double pivotY() {
      return this.pivotY;
   }

   public double pivotZ() {
      return this.pivotZ;
   }

   public double suspension() {
      return this.suspension;
   }

   public double capsuleRadius() {
      return this.capsuleRadius;
   }

   public double capsuleHalfLength() {
      return this.capsuleHalfLength;
   }

   public boolean hinged() {
      return this.hingeX != 0.0 || this.hingeZ != 0.0;
   }

   public double hingeX() {
      return this.hingeX;
   }

   public double hingeZ() {
      return this.hingeZ;
   }

   public double maxAngleDegrees() {
      return this.maxAngleDegrees;
   }

   public SwingBody.Solidity solidity() {
      return this.solidity;
   }

   public double windResponse() {
      return this.windResponse;
   }

   public double serverSwingImpulse() {
      return this.serverSwingImpulse;
   }

   public boolean hangsFromChains() {
      return this.hangsFromChains;
   }

   public double mass() {
      return this.mass;
   }

   public double swingSpeed() {
      return this.swingSpeed;
   }

   public double twist() {
      return this.twist;
   }

   public boolean swingsBlockModel() {
      return this.swingsBlockModel;
   }

   public double pushScale() {
      return this.pushScale;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else {
         return !(other instanceof SwingBody that)
            ? false
            : Double.compare(this.pivotX, that.pivotX) == 0
               && Double.compare(this.pivotY, that.pivotY) == 0
               && Double.compare(this.pivotZ, that.pivotZ) == 0
               && Double.compare(this.suspension, that.suspension) == 0
               && Double.compare(this.capsuleRadius, that.capsuleRadius) == 0
               && Double.compare(this.capsuleHalfLength, that.capsuleHalfLength) == 0
               && Double.compare(this.hingeX, that.hingeX) == 0
               && Double.compare(this.hingeZ, that.hingeZ) == 0
               && Double.compare(this.maxAngleDegrees, that.maxAngleDegrees) == 0
               && this.solidity == that.solidity
               && Double.compare(this.windResponse, that.windResponse) == 0
               && Double.compare(this.serverSwingImpulse, that.serverSwingImpulse) == 0
               && this.hangsFromChains == that.hangsFromChains
               && Double.compare(this.mass, that.mass) == 0
               && Double.compare(this.swingSpeed, that.swingSpeed) == 0
               && Double.compare(this.twist, that.twist) == 0
               && this.swingsBlockModel == that.swingsBlockModel
               && Double.compare(this.pushScale, that.pushScale) == 0;
      }
   }

   @Override
   public int hashCode() {
      int hash = Double.hashCode(this.pivotX);
      hash = 31 * hash + Double.hashCode(this.pivotY);
      hash = 31 * hash + Double.hashCode(this.pivotZ);
      hash = 31 * hash + Double.hashCode(this.suspension);
      hash = 31 * hash + Double.hashCode(this.capsuleRadius);
      hash = 31 * hash + Double.hashCode(this.capsuleHalfLength);
      hash = 31 * hash + Double.hashCode(this.hingeX);
      hash = 31 * hash + Double.hashCode(this.hingeZ);
      hash = 31 * hash + Double.hashCode(this.maxAngleDegrees);
      hash = 31 * hash + this.solidity.hashCode();
      hash = 31 * hash + Double.hashCode(this.windResponse);
      hash = 31 * hash + Double.hashCode(this.serverSwingImpulse);
      hash = 31 * hash + Boolean.hashCode(this.hangsFromChains);
      hash = 31 * hash + Double.hashCode(this.mass);
      hash = 31 * hash + Double.hashCode(this.swingSpeed);
      hash = 31 * hash + Double.hashCode(this.twist);
      hash = 31 * hash + Boolean.hashCode(this.swingsBlockModel);
      return 31 * hash + Double.hashCode(this.pushScale);
   }

   @Override
   public String toString() {
      return "SwingBody[pivot="
         + this.pivotX
         + ","
         + this.pivotY
         + ","
         + this.pivotZ
         + ", suspension="
         + this.suspension
         + ", capsule="
         + this.capsuleRadius
         + "/"
         + this.capsuleHalfLength
         + ", hinge="
         + (this.hinged() ? this.hingeX + "," + this.hingeZ : "none")
         + ", maxAngle="
         + this.maxAngleDegrees
         + ", "
         + this.solidity
         + ", wind="
         + this.windResponse
         + ", serverImpulse="
         + this.serverSwingImpulse
         + ", mass="
         + this.mass
         + ", pace="
         + this.swingSpeed
         + ", twist="
         + this.twist
         + ", pushScale="
         + this.pushScale
         + (this.hangsFromChains ? ", hangsFromChains" : "")
         + (this.swingsBlockModel ? ", swingsBlockModel" : "")
         + "]";
   }

   public static final class Builder {
      private double pivotX = 0.5;
      private double pivotY = 1.0;
      private double pivotZ = 0.5;
      private double suspension = 0.5;
      private double capsuleRadius = 0.215;
      private double capsuleHalfLength = 0.255;
      private double hingeX;
      private double hingeZ;
      private double maxAngleDegrees;
      private SwingBody.Solidity solidity = SwingBody.Solidity.SOLID;
      private double windResponse = 1.0;
      private double serverSwingImpulse;
      private boolean hangsFromChains;
      private double mass = 1.0;
      private double swingSpeed = 1.0;
      private double twist;
      private boolean swingsBlockModel;
      private double pushScale = 1.0;

      private Builder() {
      }

      public SwingBody.Builder pivot(double x, double y, double z) {
         this.pivotX = x;
         this.pivotY = y;
         this.pivotZ = z;
         return this;
      }

      public SwingBody.Builder suspension(double length) {
         this.suspension = length;
         return this;
      }

      public SwingBody.Builder capsule(double radius, double halfLength) {
         this.capsuleRadius = radius;
         this.capsuleHalfLength = halfLength;
         return this;
      }

      public SwingBody.Builder hinge(double axisX, double axisZ) {
         double length = Math.sqrt(axisX * axisX + axisZ * axisZ);
         if (!(length < 1.0E-9) && Double.isFinite(length)) {
            this.hingeX = axisX / length;
            this.hingeZ = axisZ / length;
         } else {
            this.hingeX = 0.0;
            this.hingeZ = 0.0;
         }

         return this;
      }

      public SwingBody.Builder maxAngleDegrees(double degrees) {
         this.maxAngleDegrees = Double.isFinite(degrees) ? Math.max(0.0, Math.min(90.0, degrees)) : 0.0;
         return this;
      }

      public SwingBody.Builder solidity(SwingBody.Solidity solidity) {
         this.solidity = solidity == null ? SwingBody.Solidity.SOLID : solidity;
         return this;
      }

      public SwingBody.Builder windResponse(double factor) {
         this.windResponse = Double.isFinite(factor) ? Math.max(0.0, factor) : 1.0;
         return this;
      }

      public SwingBody.Builder serverSwingImpulse(double strength) {
         this.serverSwingImpulse = Double.isFinite(strength) ? Math.max(0.0, strength) : 0.0;
         return this;
      }

      public SwingBody.Builder hangsFromChains(boolean hangs) {
         this.hangsFromChains = hangs;
         return this;
      }

      public SwingBody.Builder mass(double mass) {
         this.mass = Double.isFinite(mass) ? Math.max(0.18, Math.min(8.0, mass)) : 1.0;
         return this;
      }

      public SwingBody.Builder swingSpeed(double speed) {
         this.swingSpeed = Double.isFinite(speed) ? Math.max(0.25, Math.min(2.0, speed)) : 1.0;
         return this;
      }

      public SwingBody.Builder twist(double factor) {
         this.twist = Double.isFinite(factor) ? Math.max(0.0, Math.min(8.0, factor)) : 0.0;
         return this;
      }

      public SwingBody.Builder swingsBlockModel(boolean swings) {
         this.swingsBlockModel = swings;
         return this;
      }

      public SwingBody.Builder pushScale(double scale) {
         this.pushScale = Double.isFinite(scale) ? Math.max(0.0, Math.min(4.0, scale)) : 1.0;
         return this;
      }

      public SwingBody build() {
         return new SwingBody(this);
      }
   }

   public enum Solidity {
      SOLID,
      PASSABLE;
   }
}
