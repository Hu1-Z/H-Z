package bincnpc.gun.compat.cgm;

import bincnpc.gun.mixin.compat.CgmThrowAccess;
import bincnpc.gun.throwing.ThrowAdapter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.entity.EntityNPCInterface;
import top.ribs.scguns.Config;
import top.ribs.scguns.entity.throwable.ThrowableGrenadeEntity;
import top.ribs.scguns.item.GrenadeItem;

public final class CgmThrowAdapter implements ThrowAdapter {
   @Override
   public boolean matches(ItemStack item) {
      return item.getItem() instanceof GrenadeItem;
   }

   @Override
   public Projectile create(ServerLevel level, EntityNPCInterface owner, ItemStack item) {
      ThrowableGrenadeEntity grenade = ((GrenadeItem)item.getItem()).create(level, owner, Math.max(1, Math.min(1200, item.getUseDuration(owner))));
      grenade.setItem(item.copyWithCount(1));
      return grenade;
   }

   @Override
   public ThrowAdapter.Profile profile(Projectile projectile) {
      CgmThrowAccess nativeData = (CgmThrowAccess)projectile;
      return new ThrowAdapter.Profile(
         1.0,
         nativeData.cnpcgun$gravity(),
         0.99,
         Math.min(2.0, projectile.getBbWidth() * 0.5),
         Math.max(0.0, (Double)Config.COMMON.grenades.explosionRadius.get()),
         Math.max(1, Math.min(1200, nativeData.cnpcgun$life())),
         false
      );
   }

   @Override
   public void detonate(Projectile projectile) {
      projectile.discard();
      ((ThrowableGrenadeEntity)projectile).onDeath();
   }
}
