package dev.hz.undead;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Local correction for a missed turn into a one-wide doorway during daylight flight. */
final class StalkerEntrance {
    private static final int BRAKE = 2, TIMEOUT = 22;
    private static final int[] AXES = {1,0,-1,0,1};
    private final NightStalker mob;
    private Vec3 outside, inside;
    private long start, retry, last = Long.MIN_VALUE;
    private boolean crossing;

    StalkerEntrance(NightStalker mob) { this.mob = mob; }
    boolean active() { return inside != null; }
    void cancel(long now) {
        if (!active()) return;
        inside = outside = null;
        retry = now + 20;
    }

    private boolean clear(ServerLevel level, Vec3 from, Vec3 to) {
        var body = mob.getBoundingBox().deflate(.001).move(from.subtract(mob.position()));
        var swept = body.expandTowards(to.subtract(from));
        if (!level.getWorldBorder().isWithinBounds(swept) || level.containsAnyLiquid(swept)
                || level.getBlockCollisions(mob,swept).iterator().hasNext()) return false;
        // Test the centre line too. A clear exit across a hole is not a walkable threshold.
        Vec3 delta = to.subtract(from);
        int steps = Math.max(1,(int)Math.ceil(delta.length() * 2));
        for (int i=0; i<=steps; i++) {
            Vec3 p = from.add(delta.scale((double)i / steps));
            var foot = new AABB(p.x-.08,p.y-.14,p.z-.08,p.x+.08,p.y-.001,p.z+.08);
            if (!level.getBlockCollisions(mob,foot).iterator().hasNext()) return false;
        }
        return true;
    }

    private boolean onRoute(BlockPos door) {
        var path = mob.getNavigation().getPath();
        if (path == null || !path.canReach()) return false;
        int first = path.getNextNodeIndex();
        for (int n=Math.max(0,first-1); n<Math.min(path.getNodeCount(),first+4); n++)
            if (door.equals(path.getNodePos(n))) return true;
        return false;
    }

    // During scouting, a visible opening may be useful even if vanilla navigation
    // missed it. Only divert for a walkable, genuinely concealed resting place.
    private boolean room(ServerLevel level, StalkerCover cover, Vec3 danger, Vec3 exit, Vec3 dir) {
        Vec3 point = exit;
        for (int i=0; i<3; i++) {
            if (StalkerCover.usable(level,point,true,danger) && cover.screened(level,point,danger))
                return true;
            Vec3 next = point.add(dir);
            if (i==2 || !clear(level,point,next)) break;
            point = next;
        }
        return false;
    }

    private boolean find(ServerLevel level, StalkerCover cover, Vec3 danger, boolean scouting, boolean stuck) {
        Vec3 here = mob.position(), v = mob.getDeltaMovement();
        if (!stuck && Math.max(Math.abs(v.x),Math.abs(v.z)) < .10) return false;
        BlockPos base = BlockPos.containing(here);
        for (int axis=0; axis<4; axis++) {
            int x=AXES[axis], z=AXES[axis+1];
            Vec3 dir = new Vec3(x,0,z), side = new Vec3(-z,0,x);
            double lateral = v.dot(side), forward = v.dot(dir);
            if (!stuck && Math.abs(lateral)<.10) continue;
            for (int offset=-2; offset<=2; offset++) {
                BlockPos door = base.offset(x-offset*z,0,z+offset*x);
                Vec3 delta = Vec3.atBottomCenterOf(door).subtract(here);
                double shift = delta.dot(side), depth = delta.dot(dir);
                if (depth<.93 || !StalkerRules.missedTurn(shift,lateral,forward,stuck)) continue;
                if (!level.getBlockState(door.offset(-z,0,x)).isSolid()
                        || !level.getBlockState(door.offset(z,0,-x)).isSolid()
                        || !level.getBlockState(door.below()).isSolid()) continue;
                boolean routed = onRoute(door);
                if (!routed && !scouting) continue;
                Vec3 line = here.add(side.scale(shift));
                Vec3 exit = line.add(dir.scale(depth+1));
                if (!clear(level,here,line) || !clear(level,line,exit)) continue;
                if (!routed && !room(level,cover,danger,exit,dir)) continue;
                outside = line;
                inside = exit;
                return true;
            }
        }
        return false;
    }

    boolean assist(ServerLevel level, StalkerCover cover, Vec3 danger, boolean scouting, boolean stuck) {
        long now = level.getGameTime();
        Vec3 here = mob.position();
        if (now<retry || !mob.onGround() || mob.isInWaterOrBubble() || mob.isPassenger()
                || !NightVision.loaded(level,here.add(-6,0,-6),here.add(6,0,6))) {
            cancel(now);
            return false;
        }
        if (last==now) return active();
        last=now;
        if (!active()) {
            if (!find(level,cover,danger,scouting,stuck)) return false;
            start=now;
            crossing=false;
            mob.getNavigation().stop();
        }
        Vec3 alignment = outside.subtract(here).multiply(1,0,1);
        if (alignment.lengthSqr() < .0016) crossing=true;
        Vec3 aim = crossing ? inside : outside;
        Vec3 delta = aim.subtract(here).multiply(1,0,1);
        if (now-start >= TIMEOUT || Math.abs(here.y-inside.y)>.14 || delta.lengthSqr()<.0016
                || !clear(level,here,aim) || (!crossing && !clear(level,outside,inside))) {
            cancel(now);
            return false;
        }
        mob.getLookControl().setLookAt(inside.x,mob.getEyeY(),inside.z,65,35);
        double step = now-start < BRAKE ? 0 : Math.min(crossing ? .29 : .22,delta.length());
        Vec3 motion = delta.normalize().scale(step);
        mob.setDeltaMovement(motion.x,mob.getDeltaMovement().y,motion.z);
        mob.hasImpulse=true;
        return true;
    }
}
