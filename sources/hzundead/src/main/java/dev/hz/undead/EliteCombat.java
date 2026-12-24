package dev.hz.undead;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.entity.monster.RangedAttackMob;

final class EliteCombat {
    private static final ResourceLocation PROFILE = ResourceLocation.fromNamespaceAndPath("hzundead", "elite_profile");

    static void apply(Mob entity) {
        if (!(entity instanceof PathfinderMob mob)) return;
        var id = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        if (!id.getNamespace().equals("mutantszombies")) return;
        var profile = EliteRules.mutant(id.getPath());
        if (profile == null) return;
        float fraction = mob.getHealth() / Math.max(1f, mob.getMaxHealth());
        // Store the HP modifier with the mob. Otherwise loading Health before join clamps it to vanilla HP.
        if (adjust(mob.getAttribute(Attributes.MAX_HEALTH), profile.health, true))
            mob.setHealth(fraction * mob.getMaxHealth());
        adjust(mob.getAttribute(Attributes.ATTACK_DAMAGE), profile.damage, false);
        adjust(mob.getAttribute(Attributes.MOVEMENT_SPEED), profile.speed, false);

        // Replace only stock goals used by 1.3.1, preserving priorities, climbing, leaps and native attack callbacks.
        for (var wrapped : List.copyOf(mob.goalSelector.getAvailableGoals())) {
            Goal old = wrapped.getGoal();
            Goal replacement;
            if (old.getClass() == MeleeAttackGoal.class)
                replacement = new Strike(mob, profile.pursuit, profile.warning);
            else if (profile == EliteRules.Mutant.SPITTER && old.getClass() == RangedAttackGoal.class
                    && mob instanceof RangedAttackMob spitter)
                replacement = new Spit(mob, spitter);
            else continue;
            mob.goalSelector.removeGoal(old);
            mob.goalSelector.addGoal(wrapped.getPriority(), replacement);
        }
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
        private final int warning;
        private LivingEntity victim;
        private long impact, ready, lastTick = Long.MIN_VALUE;

        Strike(PathfinderMob mob, double speed, int warning) {
            super(mob, speed, false);
            this.warning = warning;
        }

        @Override public boolean canContinueToUse() {
            if (victim == null) return super.canContinueToUse();
            return mob.getTarget() == victim && victim.isAlive() && mob.canAttack(victim);
        }

        @Override public void stop() {
            victim = null;
            super.stop();
        }

        @Override public void tick() {
            long now = mob.level().getGameTime();
            if (now == lastTick) return;
            lastTick = now;
            if (victim == null) { super.tick(); return; }
            if (now < impact) return;
            LivingEntity target = victim;
            victim = null;
            ready = now + 20;
            if (mob.getTarget() == target && mob.canAttack(target) && canPerformAttack(target)) {
                mob.swing(InteractionHand.MAIN_HAND);
                mob.doHurtTarget(target);
            }
        }

        @Override protected void checkAndPerformAttack(LivingEntity target) {
            long now = mob.level().getGameTime();
            if (now < ready || !canPerformAttack(target)) return;
            victim = target;
            impact = now + warning;
            mob.getNavigation().stop();
            if (mob instanceof NightStalker stalker) stalker.windUpStrike();
            else mob.swing(InteractionHand.MAIN_HAND);
            if (mob.level() instanceof ServerLevel level)
                level.sendParticles(ParticleTypes.ANGRY_VILLAGER, mob.getX(), mob.getEyeY() + .2, mob.getZ(),
                        warning >= 10 ? 4 : 1, .18, .1, .18, 0);
        }
    }

    private static final class Spit extends Goal {
        private final PathfinderMob mob;
        private final RangedAttackMob ranged;
        private LivingEntity victim;
        private long release, ready;
        Spit(PathfinderMob mob, RangedAttackMob ranged) {
            this.mob = mob;
            this.ranged = ranged;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }
        private boolean clear(LivingEntity target) {
            if (target == null || !target.isAlive() || !mob.canAttack(target)) return false;
            double d = mob.distanceToSqr(target);
            return d >= 16 && d <= 14 * 14 && NightVision.loaded(mob.level(), mob.position(), target.position())
                    && mob.getSensing().hasLineOfSight(target);
        }
        @Override public boolean canUse() { return mob.level().getGameTime() >= ready && clear(mob.getTarget()); }
        @Override public boolean canContinueToUse() { return victim != null && victim == mob.getTarget() && clear(victim); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void start() {
            victim = mob.getTarget();
            release = mob.level().getGameTime() + 12;
            ready = release + 38;
            mob.getNavigation().stop();
            if (mob.level() instanceof ServerLevel level)
                level.sendParticles(ParticleTypes.SNEEZE, mob.getX(), mob.getEyeY(), mob.getZ(), 9, .25, .12, .25, .025);
        }
        @Override public void stop() { victim = null; }
        @Override public void tick() {
            if (victim == null) return;
            mob.getLookControl().setLookAt(victim, 30, 30);
            if (mob.level().getGameTime() >= release) {
                if (victim == mob.getTarget() && clear(victim)) ranged.performRangedAttack(victim, 1f);
                victim = null;
            }
        }
    }
}
