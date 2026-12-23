package fr.madu59.fwa.api.animations;

public class HangingSwing {
   public float tiltX = 0.0F;
   public float tiltZ = 0.0F;
   public float spin = 0.0F;

   public void set(float tiltX, float tiltZ, float spin) {
      this.tiltX = tiltX;
      this.tiltZ = tiltZ;
      this.spin = spin;
   }
}
