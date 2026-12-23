package net.mehvahdjukaar.supplementaries.common.block.cannon;

import net.mehvahdjukaar.moonlight.api.util.math.EntityAngles;
import net.minecraft.core.Direction;
import org.joml.Quaternionf;

public record YawPitchRestraint(float minYawDeg, float maxYawDeg, float minPitchDeg, float maxPitchDeg) {
   public static final YawPitchRestraint UNBOUND = new YawPitchRestraint(-360.0F, 360.0F, -360.0F, 360.0F);

   public Quaternionf clamp(Quaternionf input) {
      Quaternionf rotation = new Quaternionf(input).normalize();
      EntityAngles angles = EntityAngles.fromQuaternion(rotation);
      angles = angles.clamped(this.minPitchDeg, this.maxPitchDeg, this.minYawDeg, this.maxYawDeg);
      return angles.toQuaternion();
   }

   public YawPitchRestraint rotated(Direction direction) {
      return switch (direction) {
         case NORTH -> this;
         case SOUTH -> new YawPitchRestraint(this.minYawDeg + 180.0F, this.maxYawDeg + 180.0F, this.minPitchDeg, this.maxPitchDeg);
         case EAST -> new YawPitchRestraint(this.minYawDeg + 90.0F, this.maxYawDeg + 90.0F, this.minPitchDeg, this.maxPitchDeg);
         case WEST -> new YawPitchRestraint(this.minYawDeg - 90.0F, this.maxYawDeg - 90.0F, this.minPitchDeg, this.maxPitchDeg);
         case UP -> new YawPitchRestraint(this.minPitchDeg, this.maxPitchDeg, -this.maxYawDeg, -this.minYawDeg);
         case DOWN -> new YawPitchRestraint(this.minPitchDeg, this.maxPitchDeg, this.minYawDeg, this.maxYawDeg);
         default -> throw new MatchException(null, null);
      };
   }
}
