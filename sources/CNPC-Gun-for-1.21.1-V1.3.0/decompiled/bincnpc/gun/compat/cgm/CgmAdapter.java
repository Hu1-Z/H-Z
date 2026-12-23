package bincnpc.gun.compat.cgm;

import bincnpc.gun.common.api.Result;
import bincnpc.gun.common.api.Views;
import bincnpc.gun.common.combat.CombatContext;
import bincnpc.gun.gun.adapter.GunAdapter;
import bincnpc.gun.gun.controller.ReloadTiming;
import com.mrcrayfish.framework.api.network.LevelLocation;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import top.ribs.scguns.common.Gun;
import top.ribs.scguns.common.ProjectileManager;
import top.ribs.scguns.common.Gun.Projectile;
import top.ribs.scguns.entity.projectile.ProjectileEntity;
import top.ribs.scguns.init.ModEnchantments;
import top.ribs.scguns.interfaces.IProjectileFactory;
import top.ribs.scguns.item.GunItem;
import top.ribs.scguns.network.PacketHandler;
import top.ribs.scguns.network.message.S2CMessageBulletTrail;
import top.ribs.scguns.network.message.S2CMessageGunSound;
import top.ribs.scguns.util.GunEnchantmentHelper;
import top.ribs.scguns.util.GunModifierHelper;

public final class CgmAdapter implements GunAdapter {
   private CgmAdapter.State state(CombatContext ctx) {
      return (CgmAdapter.State)ctx.runtime.adapterState.computeIfAbsent(this.id(), key -> new CgmAdapter.State());
   }

   private Gun gun(ItemStack stack) {
      return ((GunItem)stack.getItem()).getModifiedGun(stack);
   }

   @Override
   public String id() {
      return "scguns";
   }

   @Override
   public boolean matches(ItemStack stack) {
      return stack != null && stack.getItem() instanceof GunItem && this.gun(stack) != null;
   }

   @Override
   public String ammoKey(ItemStack stack) {
      return "scguns:" + BuiltInRegistries.ITEM.getKey(Gun.getSelectedProjectile(stack, this.gun(stack)).getItem());
   }

   @Override
   public boolean matchesAmmo(ItemStack weapon, ItemStack item) {
      return item.is(Gun.getSelectedProjectile(weapon, this.gun(weapon)).getItem());
   }

   private boolean infinite(ItemStack stack) {
      return this.gun(stack).getReloads().getInfiniteAmmo()
         || ((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getBoolean("IgnoreAmmo");
   }

   private boolean infinite(CombatContext ctx) {
      return this.infinite(ctx.weapon) || ctx.config.bool("ammo.infinite");
   }

   @Override
   public int loadedRounds(ItemStack stack) {
      return Gun.getAmmoCount(stack);
   }

   @Override
   public int magazineCapacity(ItemStack stack) {
      return GunModifierHelper.getModifiedAmmoCapacity(stack, this.gun(stack));
   }

   private void setRounds(ItemStack stack, int rounds) {
      CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt("AmmoCount", rounds));
   }

   @Override
   public boolean canUse(CombatContext ctx, ItemStack stack) {
      return ctx.config.bool("ammo.infinite") || this.infinite(stack) || this.loadedRounds(stack) > 0 || ctx.data.ammo.available(ctx, this, stack) > 0;
   }

   @Override
   public Views.GunCaps capabilities(ItemStack stack) {
      Views.GunCaps c = new Views.GunCaps();
      Gun nativeGun = this.gun(stack);
      c.canFire = true;
      c.canControlFireRate = true;
      c.canOverrideNativeRate = true;
      c.hasMagazine = true;
      c.canReadAmmo = !this.infinite(stack);
      c.canConsumeAmmo = !this.infinite(stack);
      c.canReload = !this.infinite(stack);
      c.hasReserveAmmo = !this.infinite(stack);
      c.supportsPartialReload = true;
      c.hasRecoil = nativeGun.getGeneral().getRecoilAngle() > 0.0F || nativeGun.getGeneral().getRecoilKick() > 0.0F;
      c.canControlRecoil = c.hasRecoil;
      c.hasSpread = nativeGun.getGeneral().getSpread() > 0.0F;
      c.canControlSpread = c.hasSpread;
      c.canControlSpreadLimit = c.hasSpread;
      c.hasAimState = nativeGun.canAimDownSight();
      c.canAim = c.hasAimState;
      c.supportsBurst = true;
      c.supportsAutomaticFire = true;
      c.supportsSingleShot = true;
      c.firingModes = new String[]{"NATIVE", "SINGLE", "SEMI", "AUTO", "BURST", "CUSTOM"};
      c.projectileModel = "CUSTOM_PROJECTILE";
      return c.withNpcControls();
   }

   @Override
   public Views.AmmoState ammo(CombatContext ctx) {
      Gun nativeGun = this.gun(ctx.weapon);
      boolean infinite = this.infinite(ctx);
      int count = this.loadedRounds(ctx.weapon);
      int cap = this.magazineCapacity(ctx.weapon);
      int reserve = ctx.data.ammo.available(ctx, this);
      Integer var10003 = infinite ? null : count;
      Integer var10004 = cap;
      boolean var10005 = !infinite;
      Integer var10006 = infinite ? null : reserve;
      boolean var10008 = !infinite && !this.state(ctx).reloading && count < cap && reserve > 0;
      return new Views.AmmoState(true, var10003, var10004, var10005, var10006, this.state(ctx).reloading, var10008);
   }

   @Override
   public int baseInterval(ItemStack stack) {
      return Math.max(1, GunEnchantmentHelper.getRate(stack, this.gun(stack)));
   }

   @Override
   public Double spread(ItemStack stack) {
      return (double)this.gun(stack).getGeneral().getSpread();
   }

   @Override
   public Double recoil(ItemStack stack) {
      return (double)this.gun(stack).getGeneral().getRecoilAngle();
   }

   @Override
   public Result aim(CombatContext ctx, boolean aiming) {
      if (!this.gun(ctx.weapon).canAimDownSight()) {
         return Result.fail("UNSUPPORTED");
      }

      this.state(ctx).aim = aiming;
      return Result.success();
   }

   @Override
   public Object aimState(CombatContext ctx) {
      return this.state(ctx).aim;
   }

   @Override
   public Result fire(CombatContext ctx) {
      CgmAdapter.State s = this.state(ctx);
      if (s.reloading) {
         return Result.fail("BUSY");
      }

      if (!this.infinite(ctx) && this.loadedRounds(ctx.weapon) <= 0) {
         return Result.fail("NO_AMMO");
      }

      Gun nativeGun = this.gun(ctx.weapon).copy();
      Projectile activeProjectile = Gun.getLoadedProjectile(ctx.weapon, nativeGun);
      CompoundTag general = nativeGun.getGeneral().serializeNBT();
      general.putFloat("Spread", (float)Math.min(ctx.config.number("gun.maxSpread"), nativeGun.getGeneral().getSpread() * ctx.spreadMultiplier()));
      nativeGun.getGeneral().deserializeNBT(general);
      int count = Math.min(64, Math.max(1, nativeGun.getGeneral().getProjectileAmount()));
      List<ProjectileEntity> projectiles = new ArrayList<>();
      IProjectileFactory factory = ProjectileManager.getInstance().getFactory(BuiltInRegistries.ITEM.getKey(activeProjectile.getItem()));
      if (factory == null) {
         return Result.fail("UNSUPPORTED");
      }

      for (int i = 0; i < count; i++) {
         ProjectileEntity projectile = factory.create(ctx.npc.level(), ctx.npc, ctx.weapon, (GunItem)ctx.weapon.getItem(), nativeGun);
         if (projectile != null) {
            projectile.setWeapon(ctx.weapon);
            projectile.setAdditionalDamage(Gun.getAdditionalDamage(ctx.weapon));
            if (ctx.npc.level().addFreshEntity(projectile)) {
               projectiles.add(projectile);
               if (projectiles.size() == 1) {
                  this.commitShot(ctx);
               }

               projectile.tick();
            }
         }
      }

      if (projectiles.isEmpty()) {
         return Result.fail("INTERNAL_ERROR");
      }

      if (!activeProjectile.shouldHideProjectile() && !activeProjectile.shouldHideTrail()) {
         S2CMessageBulletTrail trail = new S2CMessageBulletTrail(
            projectiles.toArray(ProjectileEntity[]::new), activeProjectile, ctx.npc.getId(), GunEnchantmentHelper.getParticle(ctx.weapon)
         );
         PacketHandler.getPlayChannel()
            .sendToNearbyPlayers(() -> LevelLocation.create((ServerLevel)ctx.npc.level(), ctx.npc.getX(), ctx.npc.getY(), ctx.npc.getZ(), 96.0), trail);
      }

      this.sound(ctx, nativeGun, false);
      return Result.success();
   }

   @Override
   public double projectileSpeed(CombatContext ctx) {
      return GunModifierHelper.getModifiedProjectileSpeed(
         ctx.weapon, Gun.getLoadedProjectile(ctx.weapon, this.gun(ctx.weapon)).getSpeed() * GunEnchantmentHelper.getProjectileSpeedModifier(ctx.weapon)
      );
   }

   private void commitShot(CombatContext ctx) {
      if (!this.infinite(ctx)) {
         int level = EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.RECLAIMED, ctx.weapon);
         if (level == 0 || ctx.npc.getRandom().nextInt(4 - Math.max(1, Math.min(2, level))) != 0) {
            this.setRounds(ctx.weapon, Math.max(0, this.loadedRounds(ctx.weapon) - 1));
         }
      }

      ctx.npc.updateClient = true;
   }

   private void sound(CombatContext ctx, Gun gun, boolean reload) {
      ResourceLocation sound = reload
         ? gun.getSounds().getReload()
         : (GunModifierHelper.isSilencedFire(ctx.weapon) ? gun.getSounds().getSilencedFire() : gun.getSounds().getFire());
      if (sound != null) {
         S2CMessageGunSound packet = new S2CMessageGunSound(
            sound,
            SoundSource.HOSTILE,
            (float)ctx.npc.getX(),
            (float)ctx.npc.getEyeY(),
            (float)ctx.npc.getZ(),
            reload ? 1.0F : GunModifierHelper.getFireSoundVolume(ctx.weapon),
            1.0F,
            ctx.npc.getId(),
            !reload && gun.getDisplay().getFlash() != null,
            reload
         );
         PacketHandler.getPlayChannel()
            .sendToNearbyPlayers(() -> LevelLocation.create((ServerLevel)ctx.npc.level(), ctx.npc.getX(), ctx.npc.getY(), ctx.npc.getZ(), 96.0), packet);
      }
   }

   @Override
   public Result reload(CombatContext ctx) {
      if (this.infinite(ctx)) {
         return Result.fail("UNSUPPORTED");
      }

      CgmAdapter.State s = this.state(ctx);
      if (s.reloading) {
         return Result.fail("BUSY");
      }

      if (ctx.data.ammo.available(ctx, this) <= 0) {
         return Result.fail("NO_AMMO");
      }

      if (this.loadedRounds(ctx.weapon) >= this.magazineCapacity(ctx.weapon)) {
         return Result.fail("CONDITION_NOT_MET");
      }

      int missing = this.magazineCapacity(ctx.weapon) - this.loadedRounds(ctx.weapon);
      s.reloadSteps = ReloadTiming.steps(
         Math.min(missing, ctx.data.ammo.available(ctx, this)), Math.max(1, this.gun(ctx.weapon).getReloads().getReloadAmount())
      );
      s.reloadStart = ctx.now;
      s.reloadDuration = ctx.runtime.reloadTargetTicks;
      s.loadedSteps = 0;
      s.reloading = true;
      s.nextLoad = s.reloadDuration > 0
         ? ReloadTiming.stepAt(ctx.now, s.reloadDuration, 1, s.reloadSteps)
         : ctx.now + Math.max(1, GunEnchantmentHelper.getReloadInterval(ctx.weapon));
      this.sound(ctx, this.gun(ctx.weapon), true);
      return Result.success();
   }

   @Override
   public void tick(CombatContext ctx) {
      CgmAdapter.State s = this.state(ctx);
      if (s.reloading && ctx.now >= s.nextLoad) {
         Gun nativeGun = this.gun(ctx.weapon);
         int cap = this.magazineCapacity(ctx.weapon);
         int count = this.loadedRounds(ctx.weapon);
         int dueSteps = 1;
         if (s.reloadDuration > 0) {
            int dueTotal = (int)Math.min(s.reloadSteps, Math.max(0L, ctx.now - s.reloadStart) * s.reloadSteps / s.reloadDuration);
            dueSteps = Math.max(1, dueTotal - s.loadedSteps);
         }

         int toLoad = (int)Math.min(Math.max(0, cap - count), (long)Math.max(1, nativeGun.getReloads().getReloadAmount()) * dueSteps);
         int loaded = ctx.data.ammo.take(ctx, this, toLoad);
         this.setRounds(ctx.weapon, count + loaded);
         if (loaded > 0) {
            Gun.setLoadedProjectileItem(ctx.weapon, nativeGun, Gun.getSelectedProjectileItem(ctx.weapon, nativeGun));
         }

         ctx.npc.updateClient = true;
         if (loaded == 0 || count + loaded >= cap || ctx.data.ammo.available(ctx, this) <= 0) {
            s.reloading = false;
         } else if (s.reloadDuration > 0) {
            s.loadedSteps += dueSteps;
            if (s.loadedSteps >= s.reloadSteps) {
               s.reloading = false;
            } else {
               s.nextLoad = ReloadTiming.stepAt(s.reloadStart, s.reloadDuration, s.loadedSteps + 1, s.reloadSteps);
            }
         } else {
            s.nextLoad = ctx.now + Math.max(1, GunEnchantmentHelper.getReloadInterval(ctx.weapon));
         }
      }
   }

   @Override
   public void cancel(CombatContext ctx) {
      this.state(ctx).reloading = false;
   }

   private static final class State {
      long nextLoad;
      long reloadStart;
      int reloadDuration;
      int reloadSteps;
      int loadedSteps;
      boolean reloading;
      boolean aim;
   }
}
