package bincnpc.gun.compat.superb;

import bincnpc.gun.mixin.compat.SuperbProjectileFactoryAccess;
import bincnpc.gun.throwing.ThrowAdapter;
import com.atsuishio.superbwarfare.entity.projectile.BounceProjectile;
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import com.atsuishio.superbwarfare.entity.projectile.M18SmokeGrenadeEntity;
import com.atsuishio.superbwarfare.item.DispenserLaunchable;
import com.atsuishio.superbwarfare.item.HandGrenade;
import com.atsuishio.superbwarfare.item.RgoGrenade;
import com.atsuishio.superbwarfare.item.projectile.AbstractProjectileDispenseBehavior;
import com.atsuishio.superbwarfare.item.projectile.M18SmokeGrenadeItem;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.entity.EntityNPCInterface;

public final class SuperbThrowAdapter implements ThrowAdapter {
   @Override
   public boolean matches(ItemStack item) {
      return item != null && (item.getItem() instanceof HandGrenade || item.getItem() instanceof RgoGrenade || item.getItem() instanceof M18SmokeGrenadeItem);
   }

   @Override
   public Projectile create(ServerLevel level, EntityNPCInterface owner, ItemStack item) {
      if (level != null && owner != null && this.matches(item) && item.getItem() instanceof DispenserLaunchable launchable) {
         DispenseItemBehavior behavior = launchable.getLaunchBehavior();
         if (!(behavior instanceof AbstractProjectileDispenseBehavior)) {
            return null;
         }

         Projectile projectile = ((SuperbProjectileFactoryAccess)behavior)
            .cnpcgun$projectile(level, new Vec3(owner.getX(), owner.getEyeY() - 0.18, owner.getZ()), item.copyWithCount(1));
         if (!(projectile instanceof FastThrowableProjectile)) {
            if (projectile != null) {
               projectile.discard();
            }

            return null;
         } else {
            projectile.setOwner(owner);
            if (projectile instanceof ThrowableItemProjectile thrown) {
               thrown.setItem(item.copyWithCount(1));
            }

            return projectile;
         }
      } else {
         return null;
      }
   }

   @Override
   public ThrowAdapter.Profile profile(Projectile projectile) {
      FastThrowableProjectile nativeData = (FastThrowableProjectile)projectile;
      boolean bounce = projectile instanceof BounceProjectile;
      return new ThrowAdapter.Profile(
         1.5,
         Math.max(0.0, Math.min(2.0, nativeData.getCustomGravity() * (bounce ? 0.98 : 1.0))),
         bounce ? 0.98 : 1.0,
         Math.min(2.0, projectile.getBbWidth() * 0.5),
         Math.max(0.0F, nativeData.getExplosionRadius()),
         Math.max(1, Math.min(1200, nativeData.getLife())),
         false
      );
   }

   @Override
   public void straight(Projectile projectile) {
      projectile.setNoGravity(true);
      ((FastThrowableProjectile)projectile).setCustomGravity(0.0F);
   }

   @Override
   public void launch(Projectile projectile, Vec3 velocity) {
      ThrowAdapter.super.launch(projectile, velocity);
      if (projectile instanceof BounceProjectile) {
         projectile.setDeltaMovement(velocity.scale(1.0204081632653061).add(0.0, ((FastThrowableProjectile)projectile).getCustomGravity(), 0.0));
      }
   }

   @Override
   public void guide(Projectile projectile, Vec3 velocity) {
      projectile.setDeltaMovement(projectile instanceof BounceProjectile ? velocity.scale(1.0204081632653061) : velocity);
   }

   @Override
   public void sync(Projectile projectile) {
      ThrowAdapter.super.sync(projectile);
      ((FastThrowableProjectile)projectile).syncMotion();
   }

   @Override
   public void restore(Projectile projectile, ThrowAdapter.Profile profile) {
      projectile.setNoGravity(false);
      ((FastThrowableProjectile)projectile).setCustomGravity((float)(profile.gravity() / (projectile instanceof BounceProjectile ? 0.98 : 1.0)));
   }

   @Override
   public boolean settleAtLanding(Projectile projectile) {
      return projectile instanceof M18SmokeGrenadeEntity;
   }

   @Override
   public void detonate(Projectile projectile) {
      if (projectile instanceof M18SmokeGrenadeEntity smoke) {
         smoke.releaseSmoke();
      } else {
         ((FastThrowableProjectile)projectile).causeExplode(projectile.position());
      }

      projectile.discard();
   }
}
