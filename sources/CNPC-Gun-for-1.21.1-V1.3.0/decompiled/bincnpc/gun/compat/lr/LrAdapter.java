package bincnpc.gun.compat.lr;

import bincnpc.gun.common.api.Result;
import bincnpc.gun.common.api.Views;
import bincnpc.gun.common.combat.CombatContext;
import bincnpc.gun.common.combat.CombatService;
import bincnpc.gun.common.network.GunNetwork;
import bincnpc.gun.common.script.EventBridge;
import bincnpc.gun.gun.adapter.GunAdapter;
import java.util.UUID;
import me.xjqsh.lrtactical.api.item.IThrowable;
import me.xjqsh.lrtactical.capability.CustomItemCoolDowns;
import me.xjqsh.lrtactical.item.ThrowableItem;
import me.xjqsh.lrtactical.item.index.ThrowableIndex;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class LrAdapter implements GunAdapter {
   private LrAdapter.State state(CombatContext ctx) {
      return (LrAdapter.State)ctx.runtime.adapterState.computeIfAbsent(this.id(), key -> new LrAdapter.State());
   }

   @Override
   public String id() {
      return "lrtactical";
   }

   @Override
   public boolean matches(ItemStack stack) {
      return stack != null
         && !stack.isEmpty()
         && stack.getItem() instanceof ThrowableItem item
         && item.getThrowableIndex(stack)
            .filter(index -> index.getData() != null && index.getData().getEntityData() != null && index.getType() != null && index.getType().factory() != null)
            .isPresent();
   }

   @Override
   public String weaponId(ItemStack stack) {
      return "lrtactical:" + ((IThrowable)stack.getItem()).getId(stack);
   }

   @Override
   public Views.GunCaps capabilities(ItemStack stack) {
      Views.GunCaps c = new Views.GunCaps();
      c.canFire = true;
      c.supportsSingleShot = true;
      c.firingModes = new String[]{"NATIVE", "SINGLE"};
      c.canConsumeAmmo = true;
      c.projectileModel = "ENTITY_PROJECTILE";
      c.supportsSpecialMechanics = true;
      c.specialMechanics = new String[]{"PREPARE", "COOK", "REMOTE_DETONATION"};
      return c;
   }

   @Override
   public Views.AmmoState ammo(CombatContext ctx) {
      return new Views.AmmoState(false, null, null, false, null, false, false);
   }

   @Override
   public Result fire(CombatContext ctx) {
      if (!CombatService.serverThread(ctx.npc) || !CombatService.validNpc(ctx.npc) || ctx.runtime.editorPaused || !ctx.validTarget()) {
         return Result.fail("PERMISSION_DENIED");
      }

      if (!this.matches(ctx.weapon)) {
         return Result.fail("NO_COMPATIBLE_WEAPON");
      }

      ThrowableItem item = (ThrowableItem)ctx.weapon.getItem();
      ThrowableIndex<?, ?> index = (ThrowableIndex<?, ?>)item.getThrowableIndex(ctx.weapon).orElse(null);
      if (index != null && index.getData() != null) {
         LrAdapter.State state = this.state(ctx);
         if (state.preparing) {
            return Result.fail("BUSY");
         }

         ResourceLocation category = index.getData().getCooldownCategory();
         boolean cooldown = category != null && CustomItemCoolDowns.get(ctx.npc).map(cap -> cap.isOnCooldown(category)).orElse(false);
         if (cooldown) {
            return Result.fail("COOLDOWN");
         }

         if (ctx.weapon.isEmpty()) {
            return Result.fail("NO_AMMO");
         }

         int prepareTicks = item.getMaxUsingTick(ctx.weapon);
         if (prepareTicks >= 0 && prepareTicks <= 1200) {
            ctx.npc.startUsingItem(InteractionHand.MAIN_HAND);
            if (ctx.npc.isUsingItem() && ctx.npc.getUseItem() == ctx.weapon) {
               state.preparing = true;
               state.stack = ctx.weapon;
               state.target = ctx.target.getUUID();
               state.revision = ctx.config.revision;
               state.weaponEpoch = ctx.runtime.weaponEpoch;
               state.prepareTicks = prepareTicks;
               state.expires = ctx.now + prepareTicks + 4L;
               ctx.runtime.scheduler.channel = "THROW";
               ctx.runtime.scheduler.until = state.expires;
               ctx.runtime.scheduler.interruptible = false;
               return Result.success("PENDING");
            } else {
               return Result.fail("BUSY");
            }
         } else {
            return Result.fail("CONDITION_NOT_MET");
         }
      } else {
         return Result.fail("NO_COMPATIBLE_WEAPON");
      }
   }

   @Override
   public void tick(CombatContext ctx) {
      if (CombatService.serverThread(ctx.npc) && ctx.runtime.adapterState.get(this.id()) instanceof LrAdapter.State state && state.preparing) {
         if (CombatService.validNpc(ctx.npc)
            && !ctx.runtime.editorPaused
            && ctx.config.bool("combat.enabled")
            && ctx.config.bool("gun.enabled")
            && ctx.runtime.command.equals("AUTO")
            && ctx.validTarget()
            && ctx.target.getUUID().equals(state.target)
            && ctx.config.revision == state.revision
            && ctx.runtime.weaponEpoch == state.weaponEpoch
            && ctx.now <= state.expires
            && state.stack != null
            && this.matches(state.stack)
            && ctx.npc.getMainHandItem() == state.stack
            && ctx.weapon == state.stack
            && ctx.npc.isUsingItem()
            && ctx.npc.getUseItem() == state.stack
            && !(ctx.distance > ctx.gunRange())
            && !(ctx.distance < ctx.config.number("gun.minRange"))
            && (ctx.npc.getSensing().hasLineOfSight(ctx.target) || ctx.canFireWithoutSight())) {
            ThrowableItem item = (ThrowableItem)state.stack.getItem();
            if (item.getMaxUsingTick(state.stack) != state.prepareTicks) {
               this.cancel(ctx);
            } else {
               if (ctx.npc.getTicksUsingItem() >= state.prepareTicks) {
                  ItemStack released = state.stack;
                  int count = released.getCount();
                  state.preparing = false;
                  ctx.npc.releaseUsingItem();
                  boolean fired = released.getCount() < count;
                  if (fired
                     && ctx.config.bool("ammo.infinite")
                     && CombatService.validNpc(ctx.npc)
                     && !ctx.runtime.editorPaused
                     && ctx.config.revision == state.revision
                     && ctx.runtime.weaponEpoch == state.weaponEpoch
                     && (ctx.npc.getMainHandItem() == released || ctx.npc.getMainHandItem().isEmpty())) {
                     released.setCount(count);
                     ctx.npc.setItemSlot(EquipmentSlot.MAINHAND, released);
                  }

                  state.stack = null;
                  ctx.runtime.adapterState.remove(this.id(), state);
                  if (ctx.runtime.scheduler.channel.equals("THROW")) {
                     ctx.runtime.scheduler.release();
                  }

                  if (fired) {
                     ctx.runtime.lastFired = ctx.now;
                     EventBridge.emit(ctx, "gun.fired", "", Result.success());
                     GunNetwork.animation(ctx, "FIRE", 8);
                  }

                  ctx.npc.updateClient = true;
               }
            }
         } else {
            this.cancel(ctx);
         }
      }
   }

   @Override
   public Result reload(CombatContext ctx) {
      return Result.fail("UNSUPPORTED");
   }

   @Override
   public void stopFire(CombatContext ctx) {
      this.cancel(ctx);
   }

   @Override
   public void cancel(CombatContext ctx) {
      if (CombatService.serverThread(ctx.npc) && ctx.runtime.adapterState.remove(this.id()) instanceof LrAdapter.State state) {
         state.preparing = false;
         if (state.stack != null && ctx.npc.isUsingItem() && ctx.npc.getUseItem() == state.stack) {
            ctx.npc.stopUsingItem();
         }

         state.stack = null;
         if (ctx.runtime.scheduler.channel.equals("THROW")) {
            ctx.runtime.scheduler.release();
         }
      }
   }

   private static final class State {
      boolean preparing;
      ItemStack stack;
      UUID target;
      long revision;
      long weaponEpoch;
      long expires;
      int prepareTicks;
   }
}
