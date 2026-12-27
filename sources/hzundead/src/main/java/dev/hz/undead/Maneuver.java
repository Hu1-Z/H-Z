package dev.hz.undead;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import static dev.hz.undead.EliteRules.Mutant.*;

/** Short local moves. Normal navigation resumes around obstacles or at a ledge. */
final class Maneuver extends Goal {
    private final PathfinderMob mob;
    private final EliteRules.Mutant kind;
    private final EliteCombat.Strike melee;
    private ServerPlayer enemy;
    private Vec3 heading;
    private long ready, start, end, last = Long.MIN_VALUE;
    private int side;

    static boolean supports(EliteRules.Mutant role) {
        return role == CRAWLER || role == BLISTER || role == SPLIT || role == BRUTE;
    }

    Maneuver(PathfinderMob mob, EliteRules.Mutant kind, EliteCombat.Strike melee) {
        this.melee = melee;
        this.mob = mob;
        this.kind = kind;
        side = mob.getRandom().nextBoolean() ? 1 : -1;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }
    private long now() { return mob.level().getGameTime(); }
    private boolean visible(ServerPlayer p) {
        return NightVision.eligible(p) && p.level() == mob.level() && mob.canAttack(p)
                && NightVision.loaded(mob.level(), mob.position(), p.position())
                && mob.getSensing().hasLineOfSight(p);
    }
    @Override public boolean canUse() {
        if (now() < ready || !mob.onGround() || mob.isInWaterOrBubble() || Clinch.busy(mob)
                || !(mob.getTarget() instanceof ServerPlayer p)) return false;
        ready = now() + 4;
        double d = mob.distanceToSqr(p);
        if (d < 9 || d > (kind == BRUTE ? 256 : 144) || Math.abs(p.getY()-mob.getY()) > 1.8 || !visible(p)) return false;
        enemy = p;
        return true;
    }
    @Override public boolean requiresUpdateEveryTick() { return true; }
    @Override public void start() {
        start = now();
        end = start + (kind == BRUTE ? 22 : kind == CRAWLER ? 8 : 9);
        ready = start + (kind == BRUTE ? 90 : kind == CRAWLER ? 15 : kind == SPLIT ? 20 : 24);
        side = -side;
        heading = forward();
        if (kind == SPLIT || kind == BRUTE)
            mob.level().broadcastEntityEvent(mob,kind == SPLIT ? CombatMath.DASH : CombatMath.RAM);
        mob.getNavigation().stop();
    }
    private Vec3 forward() {
        return enemy.position().subtract(mob.position()).multiply(1,0,1).normalize();
    }
    @Override public boolean canContinueToUse() {
        return now() < end && enemy == mob.getTarget() && NightVision.eligible(enemy)
                && enemy.level() == mob.level() && !Clinch.busy(mob) && !mob.isInWaterOrBubble();
    }
    @Override public void stop() { enemy = null; }
    @Override public void tick() {
        long time = now();
        if (time == last || time >= end || enemy == null) return;
        last = time;
        if (!visible(enemy)) { end = time; return; }
        mob.getLookControl().setLookAt(enemy, 55, 45);
        long age = time - start;
        if (mob.isWithinMeleeAttackRange(enemy)) {
            end = time;
            boolean ram = kind == BRUTE && age >= 3;
            if (melee.hit(enemy,ram) && ram) {
                enemy.push(heading.x * .85, .3, heading.z * .85);
                enemy.hurtMarked = true;
            }
            return;
        }
        // The ram commits to its initial lane. A sidestep really evades it.
        Vec3 dir = kind == BRUTE ? heading : forward();
        if (kind == CRAWLER || kind == SPLIT) {
            double strafe = kind == CRAWLER ? (age < 5 ? .96 : -.20) : (age < 3 ? .5 : 0);
            dir = dir.add(-side * dir.z * strafe, 0, side * dir.x * strafe).normalize();
        }
        double speed = kind == BRUTE ? CombatMath.ramSpeed(age) : kind == CRAWLER ? .64 : kind == SPLIT ? CombatMath.splitSpeed(age) : .54;
        Vec3 step = dir.scale(speed);
        var level = mob.level();
        var box = mob.getBoundingBox();
        Vec3 next = mob.position().add(step);
        if (!NightVision.loaded(level, next.add(-2,0,-2), next.add(2,0,2))
                || !level.getWorldBorder().isWithinBounds(box.move(step))
                || level.getBlockCollisions(mob,box.expandTowards(step).deflate(.01)).iterator().hasNext()
                || !level.getBlockCollisions(mob,box.move(step).move(0,-1.2,0)).iterator().hasNext()
                || !level.getFluidState(BlockPos.containing(next)).isEmpty()) {
            end = time;
            return;
        }
        mob.setDeltaMovement(step.x, mob.getDeltaMovement().y, step.z);
        mob.hasImpulse = true;
    }
}
