package dev.hz.undead;

import java.util.EnumSet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/** Drive toward a seen ledge, then use a physical wall for support. Stop under overhangs. */
final class StalkerClimb extends Goal {
    private final NightStalker mob;
    private long retry, until, last=Long.MIN_VALUE;
    private Vec3 heading;
    private double bottom, ledge;
    private boolean onWall;
    StalkerClimb(NightStalker mob) {
        this.mob=mob;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));
    }
    private long now() { return mob.level().getGameTime(); }
    private boolean wall(double distance) {
        var box=mob.getBoundingBox().deflate(.025).move(heading.scale(distance));
        return mob.level().getBlockCollisions(mob,box).iterator().hasNext();
    }
    @Override public boolean canUse() {
        if(mob.indoors())return false;
        if (mob.low() || !mob.hunting() || now()<retry || now()<mob.lipUntil || mob.budget==null || mob.isPassenger()
                || mob.isInWaterOrBubble() || Clinch.busy(mob)) return false;
        retry=now()+4;
        var b=mob.budget.brains.get(mob.getUUID());
        Vec3 aim=null;
        if (mob.getTarget() instanceof ServerPlayer p && NightVision.eligible(p) && p.level()==mob.level()
                && p.getY()>mob.getY()+1 && mob.distanceToSqr(p)<225
                && NightVision.loaded(mob.level(),mob.position(),p.position()) && mob.getSensing().hasLineOfSight(p))
            aim=p.position();
        else if (b!=null) {
            aim=SiegeGoal.intent(b,now());
            if(aim==null && b.active(now()) && b.kind==NightThreat.Kind.SIGHT)aim=b.memory;
            if(aim==null && b.lastVisual!=null && now()-b.lastSight<=400)aim=b.lastVisual;
        }
        Vec3 access=mob.accessLedge();if(access!=null)aim=access;
        if (aim==null || aim.y-mob.getY()<1.1 || aim.y-mob.getY()>10) return false;
        Vec3 d=aim.subtract(mob.position()).multiply(1,0,1);
        if (d.lengthSqr()<.04 || d.lengthSqr()>16) return false;
        heading=d.normalize();
        if (!NightVision.loaded(mob.level(),mob.position().add(-3,0,-3),mob.position().add(3,0,3))
                || !(wall(.35) || wall(.9) || wall(1.45))) return false;
        ledge=aim.y;
        return true;
    }
    @Override public boolean canContinueToUse() {
        return now()<until && !mob.indoors() && mob.hunting() && !mob.isInWaterOrBubble() && mob.getY()<bottom+10;
    }
    @Override public boolean requiresUpdateEveryTick() { return true; }
    @Override public void start() {
        bottom=mob.getY(); until=now()+38; onWall=false;
        mob.getNavigation().stop();
    }
    @Override public void tick() {
        if (last==now()) return;
        last=now();
        if (mob.verticalCollision && !mob.onGround() && mob.getDeltaMovement().y<=0
                || !NightVision.loaded(mob.level(),mob.position().add(-2,0,-2),mob.position().add(2,0,2))) {
            until=now(); return;
        }
        boolean contact=wall(.33);
        double up=0, push=.24;
        if (contact) {
            // A real ceiling above the climbing body is not another wall to push into.
            if(!Traversal.clear(mob,mob.position(),mob.position().add(0,.34,0))){
                mob.lipUntil=now()+45;mob.leapStatus="карниз: нужен заход";
                mob.setDeltaMovement(0,Math.min(0,mob.getDeltaMovement().y),0);until=now();return;
            }
            onWall=true;
            mob.pose(NightStalker.CLIMB);
            up=.38; push=.14;
            mob.fallDistance=0;
        } else if (onWall) {
            up=.16; push=.36; until=now();
        } else if (now()>=until-30) { until=now(); return; }
        if (mob.getY()>ledge+1) { until=now(); return; }
        mob.getLookControl().setLookAt(mob.getX()+heading.x,mob.getEyeY()+.7,mob.getZ()+heading.z,55,50);
        mob.setDeltaMovement(heading.x*push,up,heading.z*push);
        mob.hasImpulse=true;
    }
    @Override public void stop() { retry=now()+15; mob.pose(NightStalker.NORMAL); }
}
