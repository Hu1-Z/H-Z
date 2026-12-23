package com.concorddeco.block.entity;

import net.minecraft.world.phys.Vec3;

public interface Sight {
   Vec3 sightPosition();

   default Vec3 standPosition() {
      return this.sightPosition();
   }

   default void aimAt(float azimuth, float pitch) {
   }

   float openingAzimuth();

   default float openingPitch() {
      return 0.0F;
   }

   boolean binocular();

   default void lookedAlong(float azimuth, float pitch, boolean last) {
   }

   default float magnification() {
      return 1.0F;
   }
}
