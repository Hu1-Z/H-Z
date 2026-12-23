package top.cnpcplus.script.tools;

public record Position(double x, double y, double z) {
   public Position add(Position other) {
      return new Position(this.x + other.x, this.y + other.y, this.z + other.z);
   }

   public Position subtract(Position other) {
      return new Position(this.x - other.x, this.y - other.y, this.z - other.z);
   }

   public Position multiply(Position other) {
      return new Position(this.x * other.x, this.y * other.y, this.z * other.z);
   }

   public Position divide(double divisor) {
      return this.scale(1.0 / divisor);
   }

   public Position scale(double amount) {
      return new Position(this.x * amount, this.y * amount, this.z * amount);
   }

   public Position negate() {
      return this.scale(-1.0);
   }

   public double dot(Position other) {
      return this.x * other.x + this.y * other.y + this.z * other.z;
   }

   public Position cross(Position other) {
      return new Position(this.y * other.z - this.z * other.y, this.z * other.x - this.x * other.z, this.x * other.y - this.y * other.x);
   }

   public double lengthSquared() {
      return this.dot(this);
   }

   public double length() {
      return Math.hypot(Math.hypot(this.x, this.y), this.z);
   }

   public double distanceSquared(Position other) {
      return this.subtract(other).lengthSquared();
   }

   public double distance(Position other) {
      return this.subtract(other).length();
   }

   public boolean isFinite() {
      return Double.isFinite(this.x) && Double.isFinite(this.y) && Double.isFinite(this.z);
   }

   public boolean isZero() {
      return this.x == 0.0 && this.y == 0.0 && this.z == 0.0;
   }

   public Position normalize() {
      double max = Math.max(Math.max(Math.abs(this.x), Math.abs(this.y)), Math.abs(this.z));
      if (this.isFinite() && max != 0.0) {
         Position scaled = new Position(this.x / max, this.y / max, this.z / max);
         return scaled.divide(scaled.length());
      } else {
         return new Position(0.0, 0.0, 0.0);
      }
   }

   public OperationResult<Position> tryNormalize() {
      return this.isFinite() && !this.isZero() ? OperationResult.success(this.normalize()) : OperationResult.failure("MATH", "INVALID_VECTOR");
   }

   public Position project(Position onto) {
      Position axis = onto.normalize();
      return axis.scale(this.dot(axis));
   }

   public Position reject(Position onto) {
      return this.subtract(this.project(onto));
   }

   public double angleTo(Position other) {
      if (this.isFinite() && other.isFinite() && !this.isZero() && !other.isZero()) {
         return Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, this.normalize().dot(other.normalize())))));
      } else {
         throw new IllegalArgumentException("Expected finite, nonzero vectors");
      }
   }

   public Position rotate(Position axis, double degrees) {
      Position unit = axis.normalize();
      if (unit.isZero()) {
         return this;
      }

      double radians = Math.toRadians(degrees);
      double cosine = Math.cos(radians);
      return this.scale(cosine).add(unit.cross(this).scale(Math.sin(radians))).add(this.project(unit).scale(1.0 - cosine));
   }

   public Position lerp(Position other, double amount) {
      return this.add(other.subtract(this).scale(amount));
   }
}
