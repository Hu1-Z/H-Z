package com.macatmovie.livingwind.compat;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.mixinterface.clip_overwrite.ClipContextExtension;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;

final class SableShelterDetector {
   private static final double ROOF_RISE = 10.0;
   private static final double SIDE_REACH = 5.0;

   private SableShelterDetector() {
   }

   static float playerExposure(ClientLevel level, Vec3 eye, float baseExposure, float effectiveness) {
      SubLevelContainer container = SubLevelContainer.getContainer(level);
      if (container != null && container.getLoadedCount() != 0) {
         Iterable<SubLevel> nearby = Sable.HELPER
            .getAllIntersecting(level, new BoundingBox3d(eye.x - 5.0, eye.y - 2.0, eye.z - 5.0, eye.x + 5.0, eye.y + 10.0, eye.z + 5.0));
         if (!nearby.iterator().hasNext()) {
            return baseExposure;
         }

         boolean roofed = blocksWind(level, eye, eye.add(0.0, 10.0, 0.0));
         if (!roofed) {
            return baseExposure;
         }

         int walls = 0;
         if (blocksWind(level, eye, eye.add(5.0, 0.0, 0.0))) {
            walls++;
         }

         if (blocksWind(level, eye, eye.add(-5.0, 0.0, 0.0))) {
            walls++;
         }

         if (blocksWind(level, eye, eye.add(0.0, 0.0, 5.0))) {
            walls++;
         }

         if (blocksWind(level, eye, eye.add(0.0, 0.0, -5.0))) {
            walls++;
         }

         float sublevelExposure = 0.38F * (1.0F - 0.86F * (walls / 4.0F));
         float adjusted = 1.0F - (1.0F - sublevelExposure) * Mth.clamp(effectiveness, 0.0F, 1.0F);
         return Math.min(baseExposure, adjusted);
      } else {
         return baseExposure;
      }
   }

   private static boolean blocksWind(ClientLevel level, Vec3 from, Vec3 to) {
      ClipContext clip = new ClipContext(from, to, Block.COLLIDER, Fluid.NONE, CollisionContext.empty());
      ((ClipContextExtension)clip).sable$setIgnoreMainLevel(true);
      return level.clip(clip).getType() == Type.BLOCK;
   }
}
