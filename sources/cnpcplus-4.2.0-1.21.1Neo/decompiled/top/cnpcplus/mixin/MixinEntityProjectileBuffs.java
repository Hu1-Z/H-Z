package top.cnpcplus.mixin;

import bin.cnpcplus.melee.MeleeBuff;
import bin.cnpcplus.melee.MeleeBuffUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.phys.HitResult;
import noppes.npcs.entity.EntityProjectile;
import noppes.npcs.entity.data.DataRanged;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.drop.fx.DropFxConfig;
import top.cnpcplus.drop.fx.runtime.ProjectileFxTracker;
import top.cnpcplus.ranged.ProjectileExplosionBuffs;
import top.cnpcplus.ranged.RangedBuffStore;
import top.cnpcplus.ranged.RangedFxStore;

@Mixin(value = EntityProjectile.class, remap = false)
public abstract class MixinEntityProjectileBuffs {
   @Unique
   private Map<String, int[]> cnpcplus$buffs = Collections.emptyMap();
   @Unique
   private List<DropFxConfig> cnpcplus$fxs = Collections.emptyList();
   @Unique
   private Set<LivingEntity> cnpcplus$splashVictims = Set.of();

   @Inject(method = "getStatProperties", at = @At("RETURN"), remap = false)
   private void cnpcplus$snapshotOnLaunch(DataRanged stats, CallbackInfo ci) {
      if (stats != null) {
         Map<String, int[]> buffs = RangedBuffStore.peek(stats);
         if (buffs != null && !buffs.isEmpty()) {
            Map<String, int[]> copy = new LinkedHashMap<>();

            for (Entry<String, int[]> e : buffs.entrySet()) {
               int[] v = e.getValue();
               copy.put(e.getKey(), v == null ? new int[0] : Arrays.copyOf(v, v.length));
            }

            this.cnpcplus$buffs = copy;
         } else {
            this.cnpcplus$buffs = Collections.emptyMap();
         }

         List<DropFxConfig> fxs = RangedFxStore.peek(stats);
         if (fxs != null && !fxs.isEmpty()) {
            List<DropFxConfig> copy = new ArrayList<>(fxs.size());

            for (DropFxConfig c : fxs) {
               copy.add(c.copy());
            }

            this.cnpcplus$fxs = copy;
            ProjectileFxTracker.track((EntityProjectile)this, copy, RangedFxStore.follows(stats));
         } else {
            this.cnpcplus$fxs = Collections.emptyList();
         }
      }
   }

   @Redirect(
      method = "onHit",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"),
      require = 1
   )
   private boolean cnpcplus$applyBuffsOnHit(Entity target, DamageSource source, float damage) {
      if (!(target instanceof LivingEntity victim && victim.level() instanceof ServerLevel)) {
         return target.hurt(source, damage);
      } else {
         if (!ProjectileExplosionBuffs.didDamage(victim, source, damage)) {
            return false;
         }

         this.cnpcplus$applyBuffs(victim);
         return true;
      }
   }

   @Unique
   private void cnpcplus$applyBuffs(LivingEntity victim) {
      for (Entry<String, int[]> entry : this.cnpcplus$buffs.entrySet()) {
         int[] value = entry.getValue();
         if (value != null && value.length >= 2) {
            if ("cnpcplus:fire".equals(entry.getKey())) {
               victim.igniteForSeconds(MeleeBuff.clampSeconds(value[1]));
            } else {
               Holder<MobEffect> effect = MeleeBuffUtil.holderOf(entry.getKey());
               if (effect != null) {
                  victim.addEffect(new MobEffectInstance(effect, MeleeBuff.clampSeconds(value[1]) * 20, MeleeBuff.clampAmp(value[0])));
               }
            }
         }
      }
   }

   @Redirect(
      method = "onHit",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/Level;explode(Lnet/minecraft/world/entity/Entity;DDDFZLnet/minecraft/world/level/Level$ExplosionInteraction;)Lnet/minecraft/world/level/Explosion;"
      ),
      require = 1
   )
   private Explosion cnpcplus$explode(Level level, Entity source, double x, double y, double z, float radius, boolean fire, ExplosionInteraction interaction) {
      this.cnpcplus$splashVictims = Set.of();
      if (!(level instanceof ServerLevel)) {
         return level.explode(source, x, y, z, radius, fire, interaction);
      }

      ProjectileExplosionBuffs.Impact previous = ProjectileExplosionBuffs.ACTIVE.get();
      ProjectileExplosionBuffs.Impact impact = new ProjectileExplosionBuffs.Impact();
      ProjectileExplosionBuffs.ACTIVE.set(impact);

      Explosion explosion;
      try {
         explosion = level.explode(source, x, y, z, radius, fire, interaction);
      } finally {
         if (previous == null) {
            ProjectileExplosionBuffs.ACTIVE.remove();
         } else {
            ProjectileExplosionBuffs.ACTIVE.set(previous);
         }
      }

      if (explosion == impact.explosion) {
         this.cnpcplus$splashVictims = impact.damaged;

         for (LivingEntity victim : impact.damaged) {
            this.cnpcplus$applyBuffs(victim);
         }
      }

      return explosion;
   }

   @Redirect(
      method = "onHit",
      at = @At(value = "INVOKE", ordinal = 1, target = "Lnet/minecraft/world/entity/LivingEntity;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)Z"),
      require = 1
   )
   private boolean cnpcplus$applyStockSplash(LivingEntity victim, MobEffectInstance effect) {
      return this.cnpcplus$splashVictims.contains(victim) && victim.addEffect(effect);
   }

   @Redirect(
      method = "onHit",
      at = @At(value = "INVOKE", ordinal = 1, target = "Lnet/minecraft/world/entity/LivingEntity;setRemainingFireTicks(I)V"),
      require = 1
   )
   private void cnpcplus$applyStockSplashFire(LivingEntity victim, int ticks) {
      if (this.cnpcplus$splashVictims.contains(victim)) {
         victim.setRemainingFireTicks(ticks);
      }
   }

   @Inject(method = "onHit", at = @At("RETURN"), require = 1)
   private void cnpcplus$clearSplashVictims(HitResult hit, CallbackInfo ci) {
      this.cnpcplus$splashVictims = Set.of();
   }
}
