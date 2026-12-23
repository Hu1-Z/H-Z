package bincnpc.gun.compat.superb;

import bincnpc.gun.CNPCGun;
import bincnpc.gun.common.api.Result;
import bincnpc.gun.common.api.Views;
import bincnpc.gun.common.combat.CombatContext;
import bincnpc.gun.gun.adapter.GunAdapter;
import bincnpc.gun.gun.ammo.AmmoController;
import bincnpc.gun.gun.ammo.AmmoInventory;
import bincnpc.gun.gun.controller.GunController;
import bincnpc.gun.gun.controller.ReloadTiming;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.data.gun.FireModeInfo;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer.AmmoConsumeType;
import com.atsuishio.superbwarfare.data.gun.value.ReloadState;
import com.atsuishio.superbwarfare.event.GunEventHandler;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

public final class SuperbAdapter implements GunAdapter {
   private final Set<String> invalidItems = ConcurrentHashMap.newKeySet();

   @Override
   public String id() {
      return "superbwarfare";
   }

   private GunData gun(ItemStack stack) {
      return GunData.from(stack);
   }

   @Override
   public boolean matches(ItemStack stack) {
      if (stack != null && !stack.isEmpty() && stack.getItem() instanceof GunItem) {
         try {
            GunData data = this.gun(stack);
            if (data != null && !data.meleeOnly()) {
               SuperbAmmo.selected(data);
               return true;
            } else {
               return false;
            }
         } catch (RuntimeException error) {
            String item = String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem()));
            if (this.invalidItems.size() < 16 && this.invalidItems.add(item)) {
               CNPCGun.LOGGER.warn("Cannot read native Superbwarfare gun {}", item, error);
            }

            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public String weaponId(ItemStack stack) {
      return this.gun(stack).id;
   }

   @Override
   public String ammoKey(ItemStack stack) {
      return SuperbAmmo.reserveKey(this.gun(stack));
   }

   @Override
   public boolean matchesAmmo(ItemStack weapon, ItemStack ammo) {
      return this.ammoUnits(weapon, ammo) > 0;
   }

   @Override
   public int ammoUnits(ItemStack weapon, ItemStack ammo) {
      return weapon != null && !weapon.isEmpty() && weapon.getItem() instanceof GunItem ? SuperbAmmo.itemUnits(this.gun(weapon), ammo) : 0;
   }

   @Override
   public int extractAmmo(ItemStack weapon, ItemStack ammo, int requested) {
      return SuperbAmmo.extractUnits(this.gun(weapon), ammo, requested);
   }

   @Override
   public int loadedRounds(ItemStack stack) {
      return this.gun(stack).ammo.get();
   }

   @Override
   public int magazineCapacity(ItemStack stack) {
      return (Integer)this.gun(stack).get(GunProp.MAGAZINE);
   }

   @Override
   public void resetReserve(CombatContext ctx, ItemStack stack) {
      GunData data = this.gun(stack);
      data.virtualAmmo.set(0);
      data.cachedBackupAmmo = -1;
      data.save();
   }

   private boolean finite(GunData gun) {
      return SuperbAmmo.selected(gun).getType() != AmmoConsumeType.INFINITE;
   }

   private int nativeReserve(CombatContext ctx, GunData data) {
      if ((Integer)data.get(GunProp.AMMO_COST_PER_SHOOT) <= 0) {
         return 0;
      } else {
         return ctx.config.bool("ammo.infinite")
            ? Integer.MAX_VALUE
            : Math.max(
               0,
               SuperbAmmo.inventory(data) ? data.countBackupAmmo(new AmmoInventory(ctx.npc, AmmoController.allowsItems(ctx))) : data.countBackupAmmo(ctx.npc)
            );
      }
   }

   @Override
   public Views.GunCaps capabilities(ItemStack stack) {
      GunData gun = this.gun(stack);
      Views.GunCaps c = new Views.GunCaps();
      boolean needsAmmo = (Integer)gun.get(GunProp.AMMO_COST_PER_SHOOT) > 0;
      c.canFire = !needsAmmo || SuperbAmmo.selected(gun).getType() != AmmoConsumeType.INVALID;
      c.canControlFireRate = true;
      c.canOverrideNativeRate = true;
      c.hasMagazine = needsAmmo && (Integer)gun.get(GunProp.MAGAZINE) > 0;
      c.canReload = c.canFire && c.hasMagazine;
      c.canReadAmmo = needsAmmo && (c.hasMagazine || this.finite(gun));
      c.canConsumeAmmo = c.canReadAmmo;
      c.hasReserveAmmo = needsAmmo && SuperbAmmo.inventory(gun);
      c.supportsPartialReload = c.canReload;
      c.hasAimState = true;
      c.canAim = true;
      c.hasRecoil = (Double)gun.get(GunProp.RECOIL) != 0.0 || (Float)gun.get(GunProp.RECOIL_FORCE) != 0.0F;
      c.canControlRecoil = c.hasRecoil;
      c.hasSpread = (Double)gun.get(GunProp.SPREAD) > 0.0;
      c.canControlSpread = c.hasSpread;
      c.canControlSpreadLimit = c.hasSpread;
      c.canControlRange = true;
      c.supportsSingleShot = true;
      c.supportsAutomaticFire = true;
      c.supportsBurst = true;
      c.firingModes = new String[]{"NATIVE", "SINGLE", "SEMI", "AUTO", "BURST", "CUSTOM"};
      c.projectileModel = "INTERNAL";
      c.supportsSpecialMechanics = true;
      c.specialMechanics = new String[]{"CHARGE", "HEAT", "BOLT", "NATIVE_PROJECTILE", "ENERGY"};
      return c.withNpcControls();
   }

   @Override
   public Views.AmmoState ammo(CombatContext ctx) {
      GunData gun = this.gun(ctx.weapon);
      boolean needsAmmo = (Integer)gun.get(GunProp.AMMO_COST_PER_SHOOT) > 0;
      boolean finite = needsAmmo && this.finite(gun);
      int nativeReserve = this.nativeReserve(ctx, gun);
      int own = needsAmmo && SuperbAmmo.inventory(gun) && AmmoController.allowsIndependent(ctx)
         ? Math.max(0, ctx.data.ammo.independent(ctx, this, ctx.weapon) - ctx.config.integer("ammo.minimumReserve"))
         : 0;
      int capacity = needsAmmo ? (Integer)gun.get(GunProp.MAGAZINE) : 0;
      return new Views.AmmoState(
         capacity > 0,
         capacity > 0 ? gun.ammo.get() : null,
         capacity > 0 ? capacity : null,
         finite,
         finite && nativeReserve < Integer.MAX_VALUE ? (int)Math.min(100000L, (long)nativeReserve + own) : null,
         gun.reloading(),
         capacity > 0 && !gun.reloading() && gun.ammo.get() < capacity && (long)nativeReserve + own > 0L
      );
   }

   @Override
   public boolean canUse(CombatContext ctx, ItemStack stack) {
      GunData data = this.gun(stack);
      int cost = (Integer)data.get(GunProp.AMMO_COST_PER_SHOOT);
      if (cost <= 0) {
         return true;
      }

      if (SuperbAmmo.selected(data).getType() == AmmoConsumeType.INVALID) {
         return false;
      }

      if (!ctx.config.bool("ammo.infinite") && this.finite(data)) {
         int loaded = Math.max(0, data.ammo.get());
         int capacity = (Integer)data.get(GunProp.MAGAZINE);
         if (capacity > 0 && loaded >= cost) {
            return true;
         }

         long reserve = this.nativeReserve(ctx, data);
         if (SuperbAmmo.inventory(data) && AmmoController.allowsIndependent(ctx)) {
            reserve += Math.max(0, ctx.data.ammo.independent(ctx, this, stack) - ctx.config.integer("ammo.minimumReserve"));
         }

         if (data.useBackpackAmmo()) {
            return reserve >= cost;
         }

         int missing = Math.max(0, capacity - loaded);
         return loaded + Math.min(reserve, missing) >= cost && (ctx.config.bool("ammo.partialReload") || reserve >= missing);
      } else {
         return true;
      }
   }

   private void feedReserve(CombatContext ctx, int amount) {
      GunData gun = this.gun(ctx.weapon);
      if (SuperbAmmo.inventory(gun)) {
         int available = AmmoController.reserveFirst(ctx)
            ? Math.max(0, gun.virtualAmmo.get())
            : gun.countBackupAmmo(new AmmoInventory(ctx.npc, AmmoController.allowsItems(ctx)));
         int count = ctx.data.ammo.takeReserve(ctx, this.ammoKey(ctx.weapon), (int)Math.max(0L, (long)amount - available));
         if (count > 0) {
            gun.virtualAmmo.add(count);
            gun.cachedBackupAmmo = -1;
            gun.save();
         }
      }
   }

   @Override
   public Result fire(CombatContext ctx) {
      return SuperbFireRate.fire(ctx, () -> this.fireNative(ctx));
   }

   @Override
   public double projectileSpeed(CombatContext ctx) {
      return (Double)this.gun(ctx.weapon).get(GunProp.VELOCITY);
   }

   private Result fireNative(CombatContext ctx) {
      GunData gun = this.gun(ctx.weapon);
      if (gun.reloading()) {
         SuperbBow.cancel(ctx);
         return Result.fail("BUSY");
      }

      if (ctx.config.bool("ammo.infinite") && (Integer)gun.get(GunProp.MAGAZINE) > 0) {
         gun.ammo.set(Math.max(1, (Integer)gun.get(GunProp.MAGAZINE)));
         gun.cachedBackupAmmo = -1;
         gun.save();
      }

      if (gun.useBackpackAmmo()) {
         this.feedReserve(ctx, Math.max(1, (Integer)gun.get(GunProp.AMMO_COST_PER_SHOOT)));
      }

      if (!gun.hasEnoughAmmoToShoot(ctx.npc)) {
         SuperbBow.cancel(ctx);
         return Result.fail("NO_AMMO");
      }

      if (ctx.config.bool("gun.overrideNativeRate")) {
         this.applyParameters(ctx);
      }

      if (!gun.canShoot(ctx.npc)) {
         SuperbBow.cancel(ctx);
         return Result.fail(gun.charging() ? "BUSY" : "COOLDOWN");
      }

      if (SuperbBow.matches(gun)) {
         return SuperbBow.fire(ctx, gun);
      }

      gun.shoot(
         ctx.npc,
         Math.min(ctx.config.number("gun.maxSpread"), (Double)gun.get(GunProp.SPREAD) * ctx.spreadMultiplier()),
         gun.zooming.get(),
         ctx.target.getUUID()
      );
      return Result.success();
   }

   @Override
   public Result prepareFire(CombatContext ctx) {
      GunData gun = this.gun(ctx.weapon);
      String requested = ctx.config.text("gun.firingMode");
      if (!requested.equals("NATIVE")) {
         String nativeMode = requested.equals("AUTO") ? "AUTO" : "SEMI";
         List<FireModeInfo> modes = (List<FireModeInfo>)gun.get(GunProp.AVAILABLE_FIRE_MODES);
         int selected = -1;
         int fallback = -1;

         for (int i = 0; i < modes.size(); i++) {
            String mode = modes.get(i).mode.name();
            if (mode.equals(nativeMode)) {
               selected = i;
            }

            if (fallback < 0 && (mode.equals("SEMI") || mode.equals("AUTO"))) {
               fallback = i;
            }
         }

         int selector = selected >= 0 ? selected : fallback;
         if (selector >= 0 && gun.selectedFireMode.get() != selector) {
            gun.selectedFireMode.set(selector);
         }
      }

      return Result.success();
   }

   @Override
   public Result reload(CombatContext ctx) {
      SuperbBow.cancel(ctx);
      GunData gun = this.gun(ctx.weapon);
      if (!this.capabilities(ctx.weapon).canReload) {
         return Result.fail("UNSUPPORTED");
      }

      if (gun.reloading()) {
         return Result.fail("BUSY");
      }

      this.feedReserve(ctx, Math.max(0, (Integer)gun.get(GunProp.MAGAZINE) - gun.ammo.get()));
      gun.cachedBackupAmmo = -1;
      int available = gun.countBackupAmmo(ctx.npc);
      if (available <= 0) {
         return Result.fail("NO_AMMO");
      }

      ctx.runtime
         .adapterState
         .put("superb.reloadRounds", Math.max(0, Math.min(available, Math.min(100000, (Integer)gun.get(GunProp.MAGAZINE) - gun.ammo.get()))));
      this.applyParameters(ctx);
      GunEventHandler.INSTANCE.tryStartReload(ctx.npc, gun, true);
      return !gun.reloading() && !gun.reload.reloadStarter.shouldStart() && !gun.reload.singleReloadStarter.shouldStart()
         ? Result.fail("BUSY")
         : Result.success();
   }

   @Override
   public int ammoPerShot(ItemStack stack) {
      return Math.max(1, (Integer)this.gun(stack).get(GunProp.AMMO_COST_PER_SHOOT));
   }

   @Override
   public int baseInterval(ItemStack stack) {
      return Math.max(1, (int)Math.ceil(1200.0 / Math.max(1, (Integer)this.gun(stack).get(GunProp.RPM))));
   }

   @Override
   public Double spread(ItemStack stack) {
      return (Double)this.gun(stack).get(GunProp.SPREAD);
   }

   @Override
   public Double recoil(ItemStack stack) {
      return (Double)this.gun(stack).get(GunProp.RECOIL);
   }

   @Override
   public double configuredRecoil(CombatContext ctx) {
      return ctx.config.bool("gun.applyRecoil") ? Math.abs((Double)this.gun(ctx.weapon).get(GunProp.RECOIL)) : 0.0;
   }

   @Override
   public Result aim(CombatContext ctx, boolean aim) {
      this.gun(ctx.weapon).zooming.set(aim);
      return Result.success();
   }

   @Override
   public Object aimState(CombatContext ctx) {
      return this.gun(ctx.weapon).zooming.get();
   }

   @Override
   public void onEquip(CombatContext ctx) {
      SuperbBow.cancel(ctx);
      SuperbBow.clearWrongCharge(this.gun(ctx.weapon));
      this.applyParameters(ctx);
   }

   @Override
   public void stopFire(CombatContext ctx) {
      SuperbBow.cancel(ctx);
   }

   private void applyParameters(CombatContext ctx) {
      GunData gun = this.gun(ctx.weapon);
      double recoil = ctx.config.bool("gun.applyRecoil") ? ctx.config.number("gun.recoilMultiplier") : 0.0;
      boolean override = ctx.config.bool("gun.overrideNativeRate");
      int rpm = Math.max(1, (int)Math.ceil(1200.0 / GunController.configuredNativeInterval(ctx)));
      int range = ctx.gunRange();
      int reloadTicks = ctx.runtime.reloadTargetTicks;
      int rounds = ctx.runtime.adapterState.get("superb.reloadRounds") instanceof Integer count
         ? count
         : Math.max(0, (Integer)gun.get(GunProp.MAGAZINE) - gun.ammo.get());
      boolean empty = !gun.hasEnoughAmmoToShoot(ctx.npc);
      boolean openBolt = gun.item.isOpenBolt(gun);
      gun.setTempModifications(
         original -> {
            DefaultGunData changed = (DefaultGunData)original.copy();
            changed.setRecoil(original.getRecoil() * recoil);
            changed.setRecoilForce((float)(original.getRecoilForce() * recoil));
            if (override) {
               changed.setRpm(rpm);
            }

            changed.setRange(range);
            changed.setAutoReload(false);
            if (reloadTicks > 0) {
               changed.setNormalReloadTime(reloadTicks);
               changed.setEmptyReloadTime(Math.max(0, reloadTicks - (openBolt ? 0 : 1)));
               int prepare = original.getPrepareLoadTime() > 0 && !empty
                  ? original.getPrepareLoadTime()
                  : (empty && original.getPrepareEmptyTime() > 0 ? original.getPrepareEmptyTime() : original.getPrepareTime());
               int loops = ReloadTiming.steps(
                  Math.max(0, rounds - (original.getPrepareLoadTime() > 0 && !empty ? 1 : 0)), Math.max(1, original.getIterativeLoadAmount())
               );
               double total = Math.max(1.0, prepare + (double)loops * Math.max(1, original.getIterativeTime()) + original.getFinishTime() + 2.0);
               double scale = reloadTicks / total;
               changed.setPrepareTime(phaseTime(original.getPrepareTime(), scale));
               changed.setPrepareEmptyTime(phaseTime(original.getPrepareEmptyTime(), scale));
               changed.setPrepareLoadTime(phaseTime(original.getPrepareLoadTime(), scale));
               changed.setPrepareAmmoLoadTime(Math.min(changed.getPrepareLoadTime(), phaseTime(original.getPrepareAmmoLoadTime(), scale)));
               changed.setIterativeTime(Math.max(1, phaseTime(original.getIterativeTime(), scale)));
               changed.setIterativeAmmoLoadTime(Math.max(1, Math.min(changed.getIterativeTime(), phaseTime(original.getIterativeAmmoLoadTime(), scale))));
               changed.setFinishTime(phaseTime(original.getFinishTime(), scale));
            }

            return changed;
         }
      );
      ctx.runtime.adapterState.put("superb.reloadTicks", reloadTicks);
   }

   private static int phaseTime(int nativeTime, double scale) {
      return nativeTime <= 0 ? 0 : Math.max(1, Math.min(1200, (int)Math.round(nativeTime * scale)));
   }

   @Override
   public void tick(CombatContext ctx) {
      GunData gun = this.gun(ctx.weapon);
      if (!(
         ctx.runtime.adapterState.get("revision") instanceof Long revision
            && revision == ctx.config.revision
            && Objects.equals(ctx.runtime.adapterState.get("superb.reloadTicks"), ctx.runtime.reloadTargetTicks)
            && Objects.equals(ctx.runtime.adapterState.get("superb.range"), ctx.gunRange())
      )) {
         this.applyParameters(ctx);
         ctx.runtime.adapterState.put("revision", ctx.config.revision);
         ctx.runtime.adapterState.put("superb.range", ctx.gunRange());
      }

      gun.tick(ctx.npc, true);
      if (gun.shouldStartBolt()) {
         gun.startBolt();
      }

      SuperbBow.tick(ctx, gun);
   }

   @Override
   public void cancel(CombatContext ctx) {
      SuperbBow.cancel(ctx);
      if (ctx.weapon.getItem() instanceof GunItem) {
         GunData data = this.gun(ctx.weapon);
         SuperbBow.clearWrongCharge(data);
         data.reload.reloadStarter.finish();
         data.reload.singleReloadStarter.finish();
         data.reload.stage3Starter.finish();
         data.reload.setTime(0);
         data.reload.setStage(0);
         data.reload.prepareTimer.set(0);
         data.reload.prepareLoadTimer.set(0);
         data.reload.iterativeLoadTimer.set(0);
         data.reload.finishTimer.set(0);
         data.reload.setState(ReloadState.NOT_RELOADING);
         data.save();
         data.clearTempModifications();
      }
   }
}
