package dev.hz.undead;

import net.minecraft.server.level.ServerPlayer;
import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;


final class EliteCombat {
    private static final ResourceLocation PROFILE = ResourceLocation.fromNamespaceAndPath("hzundead", "elite_profile");

    private static final ResourceLocation SENSES = ResourceLocation.fromNamespaceAndPath("hzundead", "hunter_range");
    static EliteRules.Mutant role(Mob mob) {
        var id = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        return id.getNamespace().equals("mutantszombies") ? EliteRules.mutant(id.getPath()) : null;
    }

    static void apply(Mob entity) {
        if (!(entity instanceof PathfinderMob mob)) return;
        var profile = role(mob);
        if (profile == null) return;
        var follow=mob.getAttribute(Attributes.FOLLOW_RANGE);
        if(follow!=null){
            follow.removeModifier(SENSES);
            double extra=HunterRules.MUTANT_RANGE-follow.getValue();
            if(extra>0)follow.addTransientModifier(new AttributeModifier(SENSES,extra,AttributeModifier.Operation.ADD_VALUE));
        }
        float fraction = mob.getHealth() / Math.max(1f, mob.getMaxHealth());
        // Store the HP modifier with the mob. Otherwise loading Health before join clamps it to vanilla HP.
        if (adjust(mob.getAttribute(Attributes.MAX_HEALTH), profile.health, true))
            mob.setHealth(fraction * mob.getMaxHealth());
        adjust(mob.getAttribute(Attributes.ATTACK_DAMAGE), profile.damage, false);
        adjust(mob.getAttribute(Attributes.MOVEMENT_SPEED), profile.speed, false);

        if (profile == EliteRules.Mutant.BLISTER)
            adjust(mob.getAttribute(Attributes.KNOCKBACK_RESISTANCE), 8, false);
        // Replace only stock goals used by 1.3.1, preserving priorities, climbing, leaps and native attack callbacks.
        Strike melee = null;
        for (var wrapped : List.copyOf(mob.goalSelector.getAvailableGoals())) {
            Goal old = wrapped.getGoal();
            Goal replacement;
            if (old.getClass() == MeleeAttackGoal.class)
                replacement = melee = new Strike(mob, profile.pursuit, profile);
            else if (profile == EliteRules.Mutant.SPITTER && old.getClass() == RangedAttackGoal.class){
                mob.goalSelector.removeGoal(old);continue; // brain owns the memory-aware attack goal
            }
            else continue;
            mob.goalSelector.removeGoal(old);
            mob.goalSelector.addGoal(wrapped.getPriority(), replacement);
        }
        if (melee != null && Maneuver.supports(profile)) mob.goalSelector.addGoal(1, new Maneuver(mob, profile, melee));
    }

    private static boolean adjust(AttributeInstance attribute, double amount, boolean permanent) {
        if (attribute == null) return false;
        var old = attribute.getModifier(PROFILE);
        if (old != null && old.amount() == amount) return false;
        if (old != null) attribute.removeModifier(PROFILE);
        if (amount != 0) {
            var modifier = new AttributeModifier(PROFILE, amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            if (permanent) attribute.addPermanentModifier(modifier);
            else attribute.addTransientModifier(modifier);
        }
        return old != null || amount != 0;
    }

    static final class Strike extends MeleeAttackGoal {
        private final EliteRules.Mutant role;
        private final int interval;
        private long ready, lastTick = Long.MIN_VALUE;
        private int combo;
        private boolean left;

        Strike(PathfinderMob mob, double speed, EliteRules.Mutant role) {
            super(mob, speed, false);
            this.role = role;
            this.interval = role == null ? 10 : role.interval;
        }

        private boolean active;
        @Override public void start() { super.start(); active=true; }
        @Override public void stop() { active=false; super.stop(); }
        void afterTravel(LivingEntity target) {
            if (active && mob.level().getGameTime()>=ready && hit(target,false))
                mob.getLookControl().setLookAt(target,75,45);
        }
        private boolean inReach(LivingEntity target) {
            if (target == null || !target.isAlive() || !mob.canAttack(target)) return false;
            if (mob instanceof NightStalker stalker) return stalker.canClaw(target);
            if (!mob.isWithinMeleeAttackRange(target)) return false;
            return NightVision.loaded(mob.level(), mob.position(), target.position())
                    && mob.getSensing().hasLineOfSight(target);
        }

        // Vanilla path creation can fail at point-blank range even on flat ground.
        @Override public boolean canUse() {
            if(mob instanceof NightStalker stalker && !stalker.hunting()) return false;
            return inReach(mob.getTarget()) || super.canUse();
        }
        @Override public boolean canContinueToUse() {
            if(mob instanceof NightStalker stalker && !stalker.hunting()) return false;
            return inReach(mob.getTarget()) || super.canContinueToUse();
        }

        @Override public void tick() {
            long now = mob.level().getGameTime();
            if (now == lastTick || Clinch.busy(mob) || mob instanceof NightStalker s && !s.hunting()) return;
            lastTick = now;
            LivingEntity target = mob.getTarget();
            if (target == null) return;
            if (inReach(target)) {
                mob.getLookControl().setLookAt(target, 45, 40);
                checkAndPerformAttack(target);
            } else {
                if (now > ready + 10) combo = 0;
                super.tick();
            }
        }

        @Override protected void checkAndPerformAttack(LivingEntity target) { hit(target,false); }
        boolean hit(LivingEntity target, boolean ram) {
            long now = mob.level().getGameTime();
            if (now < ready || Clinch.busy(mob) || !inReach(target)) return false;
            boolean beast = role == EliteRules.Mutant.MUTANT_BRUTE;
            ready = now + (beast && Vanguard.phase(mob)==2 ? 12 : interval);
            if (!ram && role == EliteRules.Mutant.BRUTE && target instanceof ServerPlayer player
                    && Clinch.tryLift(mob, player)) return true;
            if (!ram && target instanceof ServerPlayer player && CrowdCombat.tryGrab(mob,player)) return true;
            if (mob instanceof NightStalker stalker) {
                stalker.lookAt(target,90,55);
                stalker.setYBodyRot(stalker.getYRot());
                stalker.strike();
            }
            else {
                left = !left;
                mob.level().broadcastEntityEvent(mob,beast ? CombatMath.SWEEP : left ? CombatMath.LEFT : CombatMath.RIGHT);
            }
            mob.swing(InteractionHand.MAIN_HAND);
            boolean landed = mob.doHurtTarget(target);
            if (beast && target instanceof ServerPlayer player) Vanguard.sweep(mob,player);
            if (role == EliteRules.Mutant.SPLIT && ++combo == 3) {
                combo = 0;
                ready = now + 18;
            }
            if (landed && role == EliteRules.Mutant.BLISTER && target instanceof ServerPlayer player)
                Afflictions.infect(player);
            return landed;
        }
    }
}
