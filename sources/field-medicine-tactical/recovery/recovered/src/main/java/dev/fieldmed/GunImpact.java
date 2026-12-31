package dev.fieldmed;

import com.tacz.guns.entity.EntityKineticBullet;
import com.tacz.guns.util.HitboxHelper;
import com.tacz.guns.util.TacHitResult;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class GunImpact {
   private static final ThreadLocal<GunImpact.Impact> ACTIVE = new ThreadLocal<>();
   private static final GunImpact.Region[] REGIONS = new GunImpact.Region[]{
      new GunImpact.Region(BodyPart.HEAD, new AABB(-0.31, 0.79, -0.32, 0.31, 1.03, 0.32)),
      new GunImpact.Region(BodyPart.CHEST, new AABB(-0.3, 0.47, -0.24, 0.3, 0.79, 0.24)),
      new GunImpact.Region(BodyPart.LEFT_ARM, new AABB(0.3, 0.4, -0.27, 0.56, 0.77, 0.29)),
      new GunImpact.Region(BodyPart.RIGHT_ARM, new AABB(-0.56, 0.4, -0.27, -0.3, 0.77, 0.29)),
      new GunImpact.Region(BodyPart.LEFT_LEG, new AABB(0.0, -0.01, -0.22, 0.3, 0.47, 0.24)),
      new GunImpact.Region(BodyPart.RIGHT_LEG, new AABB(-0.3, -0.01, -0.22, 0.0, 0.47, 0.24))
   };

   private GunImpact() {
   }

   public static void around(EntityKineticBullet var0, TacHitResult var1, Vec3 var2, Runnable var3) {
      Entity var5;
      if ((var5 = var1.getEntity()) instanceof ServerPlayer) {
         ServerPlayer var4 = (ServerPlayer)var5;
         AABB var6 = HitboxHelper.getFixedBoundingBox(var4, var0.getOwner());
         BodyPart var7 = locate(var4, var6, var1.getLocation(), var2, var1.isHeadshot());
         GunImpact.Impact var8 = ACTIVE.get();
         GunImpact.Impact var9 = new GunImpact.Impact(var0, var4, var7);
         ACTIVE.set(var9);

         try {
            var3.run();
         } finally {
            if (var8 == null) {
               ACTIVE.remove();
            } else {
               ACTIVE.set(var8);
            }
         }

         if (var9.damage > 0.0F) {
            FieldMedicine.impact(var4, var7, var9.damage, true);
         }
      } else {
         var3.run();
      }
   }

   static float helmetMultiplier(ServerPlayer player, Entity source) {
      if (!Pockets.FP || !(source instanceof EntityKineticBullet bullet)) return 1f;
      Impact active = ACTIVE.get();
      BodyPart part = active != null && active.player == player && active.bullet == bullet
          ? active.part : locate(player, bullet.position(), bullet.position().add(bullet.getDeltaMovement()), false);
      return part == BodyPart.HEAD ? FractureGear.headDamageMultiplier(player) : 1f;
   }

   static boolean collect(ServerPlayer var0, Entity var1, float var2) {
      GunImpact.Impact var3 = ACTIVE.get();
      if (var3 != null && var3.player == var0 && var3.bullet == var1) {
         var3.damage += var2;
         return true;
      } else {
         return false;
      }
   }

   static BodyPart locate(ServerPlayer var0, Vec3 var1, Vec3 var2, boolean var3) {
      return locate(var0, var0.getBoundingBox(), var1, var2, var3);
   }

   private static BodyPart locate(ServerPlayer var0, AABB var1, Vec3 var2, Vec3 var3, boolean var4) {
      if (var4) {
         return BodyPart.HEAD;
      } else {
         Vec3 var5 = new Vec3(var1.getCenter().x, var1.minY, var1.getCenter().z);
         double var6 = Math.toRadians((double)var0.yBodyRot);
         double var8 = (double)var0.getBbWidth();
         double var10 = (double)var0.getBbHeight();
         boolean var12 = var0.isSwimming() || var0.getPose() == Pose.SWIMMING || var0.getPose() == Pose.FALL_FLYING;
         Vec3 var13 = local(var2, var5, var8, var10, var6, var12);
         Vec3 var14 = local(var3, var5, var8, var10, var6, var12);
         if (FieldMedicine.state(var0).expanded && !var12) {
            if (var13.z > 0.0 && touches(new AABB(-0.15, 0.42, 0.1, 0.15, 0.54, 0.52), var13, var14)) {
               return BodyPart.GROIN;
            }

            if (touches(new AABB(0.2, -0.02, -0.05, 0.54, 0.11, 0.55), var13, var14)) {
               return BodyPart.LEFT_TOE;
            }

            if (touches(new AABB(-0.54, -0.02, -0.05, -0.2, 0.11, 0.55), var13, var14)) {
               return BodyPart.RIGHT_TOE;
            }
         }

         BodyPart var15 = null;
         double var16 = Double.POSITIVE_INFINITY;

         for (GunImpact.Region var18 : REGIONS) {
            if (var18.bounds.contains(var13)) {
               return var18.part;
            }

            Optional var22 = var18.bounds.clip(var13, var14);
            if (var22.isPresent()) {
               double var23 = ((Vec3)var22.get()).distanceToSqr(var13);
               if (var23 < var16) {
                  var15 = var18.part;
                  var16 = var23;
               }
            }
         }

         if (var15 != null) {
            return var15;
         } else if (var13.y >= 0.79 && Math.abs(var13.x) <= 0.4) {
            return BodyPart.HEAD;
         } else if (!(var13.y < 0.47) || !(var13.y < 0.4) && !(Math.abs(var13.x) < 0.3)) {
            if (Math.abs(var13.x) >= 0.3) {
               return var13.x >= 0.0 ? BodyPart.LEFT_ARM : BodyPart.RIGHT_ARM;
            } else {
               return BodyPart.CHEST;
            }
         } else {
            return var13.x >= 0.0 ? BodyPart.LEFT_LEG : BodyPart.RIGHT_LEG;
         }
      }
   }

   private static boolean touches(AABB var0, Vec3 var1, Vec3 var2) {
      return var0.contains(var1) || var0.clip(var1, var2).isPresent() && var0.inflate(0.065).contains(var1);
   }

   private static Vec3 local(Vec3 var0, Vec3 var1, double var2, double var4, double var6, boolean var8) {
      Vec3 var9 = var0.subtract(var1);
      double var10 = Math.sin(var6);
      double var12 = Math.cos(var6);
      double var14 = (var9.x * var12 + var9.z * var10) / var2;
      double var16 = (-var9.x * var10 + var9.z * var12) / var2;
      double var18 = var9.y / var4;
      return var8 ? new Vec3(var14, var16 + 0.5, var18 - 0.5) : new Vec3(var14, var18, var16);
   }

   private static final class Impact {
      final Entity bullet;
      final ServerPlayer player;
      final BodyPart part;
      float damage;

      Impact(Entity var1, ServerPlayer var2, BodyPart var3) {
         this.bullet = var1;
         this.player = var2;
         this.part = var3;
      }
   }

   private static record Region(BodyPart part, AABB bounds) {
   }
}
