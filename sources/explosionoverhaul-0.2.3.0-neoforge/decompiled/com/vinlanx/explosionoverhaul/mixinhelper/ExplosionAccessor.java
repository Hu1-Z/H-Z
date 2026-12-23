package com.vinlanx.explosionoverhaul.mixinhelper;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public interface ExplosionAccessor {
   Vec3 explosionoverhaul$getCenter();

   Entity explosionoverhaul$getSource();
}
