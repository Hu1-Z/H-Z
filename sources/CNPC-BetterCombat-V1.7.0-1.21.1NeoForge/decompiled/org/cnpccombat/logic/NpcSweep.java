package org.cnpccombat.logic;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.bettercombat.api.AttackHand;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.NpcDamageSource;
import noppes.npcs.entity.EntityNPCInterface;
import org.cnpccombat.config.CnpcCombatConfig;

public final class NpcSweep {
   private static final int DEFAULT_EXTRA_TARGETS = 4;
   private static final float DEFAULT_MAX_PENALTY = 0.5F;
   private static final double CONE_DOT_THRESHOLD = -0.5;

   private NpcSweep() {
   }

   public static void sweep(Mob mob, AttackHand hand, LivingEntity intendedTarget) {
      if (CnpcCombatConfig.npcSweepingEnabled()) {
         if (bcConfigBoolean("allow_reworked_sweeping", true)) {
            int extraCap = Math.max(0, bcConfigInt("reworked_sweeping_extra_target_count", 4));
            if (extraCap != 0) {
               List<LivingEntity> extras = findExtras(mob, hand, intendedTarget, extraCap);
               if (!extras.isEmpty()) {
                  float maxPenalty = bcConfigFloat("reworked_sweeping_maximum_damage_penalty", 0.5F);
                  double multiplier = -(maxPenalty / extraCap) * Math.min(extraCap, extras.size());
                  double factor = Math.max(0.0, 1.0 + multiplier);
                  float baseDamage = (float)(((EntityNPCInterface)mob).stats.melee.getStrength() * Math.max(0.0, hand.attack().damageMultiplier()));
                  DamageSource source = npcDamageSource(mob);
                  if (source != null) {
                     for (LivingEntity extra : extras) {
                        extra.hurt(source, (float)(baseDamage * factor));
                     }

                     boolean forSwordsOnly = bcConfigBoolean("reworked_sweeping_sound_and_particles_only_for_swords", true);
                     boolean playEffects = !forSwordsOnly || isSword(hand);
                     if (playEffects && bcConfigBoolean("reworked_sweeping_plays_sound", true)) {
                        mob.level().playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, mob.getSoundSource(), 1.0F, 1.0F);
                     }
                  }
               }
            }
         }
      }
   }

   private static List<LivingEntity> findExtras(Mob mob, AttackHand hand, LivingEntity intendedTarget, int cap) {
      double range = NpcCombatMath.attackRange(mob, hand);
      AABB box = mob.getBoundingBox().inflate(range, range * 0.5, range);
      Vec3 look = Vec3.directionFromRotation(0.0F, mob.getYRot());
      List<LivingEntity> found = new ArrayList<>();

      for (LivingEntity candidate : mob.level().getEntitiesOfClass(LivingEntity.class, box)) {
         if (candidate != mob && candidate != intendedTarget && candidate.isAlive() && !(mob.distanceTo(candidate) > range + candidate.getBbWidth() * 0.5)) {
            Vec3 toTarget = candidate.position().subtract(mob.position()).normalize();
            if (!(look.dot(toTarget) < -0.5)
               && !(candidate instanceof EntityNPCInterface npcTarget && npcTarget.faction.id == ((EntityNPCInterface)mob).faction.id)
               && FriendlyFireGuard.canDamage(mob, candidate)) {
               found.add(candidate);
               if (found.size() >= cap) {
                  break;
               }
            }
         }
      }

      found.sort(Comparator.comparingDouble(mob::distanceTo));
      return found;
   }

   private static DamageSource npcDamageSource(Mob mob) {
      Reference<DamageType> holder = mob.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(NpcDamageSource.NPC);
      return new DamageSource(holder, mob);
   }

   private static boolean isSword(AttackHand hand) {
      return hand.itemStack().getItem() instanceof SwordItem;
   }

   private static boolean bcConfigBoolean(String field, boolean fallback) {
      return bcConfigField(field) instanceof Boolean b ? b : fallback;
   }

   private static int bcConfigInt(String field, int fallback) {
      return bcConfigField(field) instanceof Number n ? n.intValue() : fallback;
   }

   private static float bcConfigFloat(String field, float fallback) {
      return bcConfigField(field) instanceof Number n ? n.floatValue() : fallback;
   }

   private static Object bcConfigField(String field) {
      try {
         Object config = Class.forName("net.bettercombat.BetterCombatMod").getMethod("getConfig").invoke(null);
         if (config != null) {
            return config.getClass().getField(field).get(config);
         }
      } catch (Throwable var2) {
      }

      return null;
   }
}
