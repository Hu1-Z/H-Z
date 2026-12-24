package dev.hz.undead;

import java.util.EnumSet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class StalkerLeap extends Goal {
    private final NightStalker mob;
    private ServerPlayer prey;
    private Vec3 aim;
    private long nextCheck, deadline;
    private int phase;

    StalkerLeap(NightStalker mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }
    private long now() { return mob.level().getGameTime(); }
    private boolean visible(ServerPlayer p) {
        return NightVision.eligible(p) && p.level() == mob.level() && mob.canAttack(p)
                && NightVision.canSee(mob, p, NightThreatMath.nightFactor(mob.level().getDayTime()), false);
    }
    @Override public boolean canUse() {
        if (now() < nextCheck || now() < mob.leapReady || !mob.hunting() || !mob.onGround()
                || mob.isInWaterOrBubble() || mob.isPassenger() || !(mob.getTarget() instanceof ServerPlayer p)) return false;
        nextCheck = now() + 10;
        if (mob.distanceToSqr(p) > 73 || !p.onGround() || !visible(p)) return false;
        aim = p.position();
        if (trajectory() == null) return false;
        prey = p;
        return true;
    }

    private Vec3 trajectory() {
        Vec3 delta = aim.subtract(mob.position());
        double distance = delta.horizontalDistance();
        LeapArc arc = LeapArc.solve(distance, delta.y);
        if (arc == null) return null;
        var level = mob.level();
        AABB corridor = mob.getBoundingBox().expandTowards(delta).inflate(2);
        if (!NightVision.loaded(level, new Vec3(corridor.minX, 0, corridor.minZ),
                new Vec3(corridor.maxX, 0, corridor.maxZ))) return null;
        Vec3 direction = new Vec3(delta.x / distance, 0, delta.z / distance);
        AABB box = mob.getBoundingBox().deflate(.015);
        if (!level.getBlockCollisions(mob, box.move(delta).move(0, -.15, 0)).iterator().hasNext()) return null;
        // Sweep the full body, not an eye ray. Ground and landing lips get a small rounding tolerance.
        Vec3 previous = Vec3.ZERO;
        for (int i = 1; i <= arc.ticks(); i++) {
            Vec3 point = direction.scale(arc.forward(i)).add(0, arc.up(i), 0);
            AABB swept = box.move(previous).expandTowards(point.subtract(previous));
            if (!level.getWorldBorder().isWithinBounds(swept) ||
                    level.getBlockCollisions(mob, swept).iterator().hasNext() || level.containsAnyLiquid(swept)) return null;
            previous = point;
        }
        return direction.scale(arc.horizontal()).add(0, arc.vertical(), 0);
    }

    @Override public boolean requiresUpdateEveryTick() { return true; }
    @Override public boolean canContinueToUse() { return phase != 0 && mob.isAlive(); }
    @Override public void start() {
        phase = 1;
        deadline = now() + EliteRules.WINDUP;
        mob.leapReady = now() + 160 + mob.getRandom().nextInt(81);
        mob.getNavigation().stop();
        mob.pose(NightStalker.CHARGE);
        mob.playSound(StalkerTypes.CALL.get(), .6f, 1.7f);
    }
    @Override public void tick() {
        mob.getNavigation().stop();
        if (phase == 1) {
            mob.getLookControl().setLookAt(aim.x, aim.y + 1, aim.z, 60, 40);
            if (now() < deadline) return;
            Vec3 velocity = trajectory();
            if (velocity == null || !mob.onGround() || !mob.hunting() || mob.getTarget() != prey || !visible(prey)) {
                recover();
                return;
            }
            mob.setOnGround(false);
            mob.setDeltaMovement(velocity);
            mob.hasImpulse = true;
            mob.pose(NightStalker.FLIGHT);
            phase = 2;
            deadline = now() + 32;
        } else if (phase == 2 && (mob.onGround() || now() >= deadline || mob.isInWaterOrBubble())) {
            if (mob.onGround() && mob.getTarget() == prey && mob.isWithinMeleeAttackRange(prey) && visible(prey))
                mob.doHurtTarget(prey);
            recover();
        } else if (phase == 3 && now() >= deadline) {
            phase = 0;
            mob.pose(NightStalker.NORMAL);
        }
    }
    private void recover() {
        phase = 3;
        deadline = now() + EliteRules.RECOVERY;
        mob.pose(NightStalker.LAND);
    }
    @Override public void stop() {
        phase = 0;
        prey = null;
        aim = null;
        mob.pose(NightStalker.NORMAL);
    }
}
