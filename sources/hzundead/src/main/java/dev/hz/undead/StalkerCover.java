package dev.hz.undead;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.PriorityQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Incremental, loaded-only search. Only a reachable path can become a committed destination. */
final class StalkerCover {
    private static final int[] HEIGHTS = {0, -1, 1, -2, 2, -3, 3, -4};
    private static final int BATCH = 48;
    private record Spot(BlockPos pos, double cost) {}
    private final PriorityQueue<Spot> options = new PriorityQueue<>(Comparator.comparingDouble(Spot::cost));
    private final NightStalker mob;
    private Vec3 center, failed, opening;
    private int cursor;
    private long resume, retry, skipUntil, openingUntil;
    private Spot fallback;
    private boolean usedFallback;

    StalkerCover(NightStalker mob) { this.mob = mob; }

    void reset() {
        options.clear();
        fallback = null;
        center = opening = null;
        cursor = 0;
        resume = retry = 0;
        usedFallback = false;
    }

    void reject(Vec3 point, long now) {
        failed = point;
        skipUntil = now + 80;
        reset();
    }

    Vec3 passageHint(long now) { return now < openingUntil ? opening : null; }

    static boolean shaded(ServerLevel level, Vec3 point) {
        return !level.canSeeSky(BlockPos.containing(point.add(0,1.55,0)));
    }

    static boolean dark(ServerLevel level, Vec3 point) {
        var head = BlockPos.containing(point.add(0,1.55,0));
        return !level.canSeeSky(head) && level.getBrightness(LightLayer.BLOCK,head) <= 7;
    }

    boolean screened(ServerLevel level, Vec3 point, Vec3 danger) {
        if (danger == null) return false;
        var eye = point.add(0,1.35,0);
        if (eye.distanceToSqr(danger) < 36) return false;
        if (eye.distanceToSqr(danger) > 128*128 || !NightVision.loaded(level,eye,danger)) return true;
        return level.clip(new ClipContext(eye,danger,ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,mob)).getType() == HitResult.Type.BLOCK;
    }

    private void scan(ServerLevel level, Vec3 anchor, Vec3 danger, boolean day, boolean pressure, long now) {
        if (center == null) center = mob.position();
        var base = BlockPos.containing(center);
        double current = danger == null ? 0 : mob.position().distanceTo(danger);
        for (int n=0; n<BATCH && cursor<StalkerRules.COLUMNS.size(); n++) {
            var cell = StalkerRules.COLUMNS.get(cursor++);
            BlockPos column = base.offset(cell.x(),0,cell.z());
            Vec3 at = Vec3.atBottomCenterOf(column);
            if (!NightVision.loaded(level,mob.position(),at) ||
                    !NightVision.loaded(level,at.add(-2,0,-2),at.add(2,0,2))) continue;
            if (!level.getWorldBorder().isWithinBounds(column)) continue;
            for (int y : HEIGHTS) {
                BlockPos pos = column.offset(0,y,0);
                if (!level.getBlockState(pos.below()).isSolid() || !level.getFluidState(pos).isEmpty()) continue;
                Vec3 point = Vec3.atBottomCenterOf(pos);
                if (point.distanceToSqr(anchor)>1024 || point.distanceToSqr(mob.position())<.64 ||
                        (now<skipUntil && failed.distanceToSqr(point)<4)) continue;
                boolean shade = shaded(level,point);
                double away = danger == null ? 0 : point.distanceTo(danger) - current;
                boolean escape = pressure && current < 12 && !usedFallback && away >= 3 && away <= 12;
                if (day && !shade && !escape) continue;
                var box = mob.getBoundingBox().deflate(.002).move(point.subtract(mob.position()));
                if (level.getBlockCollisions(mob,box).iterator().hasNext() || level.containsAnyLiquid(box)) continue;
                double distance = point.distanceTo(mob.position());
                boolean hidden = (!day || (shade && pressure)) && screened(level,point,danger);
                if ((day ? shade : (danger == null ? shade : hidden)) &&
                        (!pressure || hidden || (day && away >= 2))) {
                    double cost = distance - Math.clamp(away,-8,8)*.45 - (hidden?8:0);
                    if (shade && dark(level,point)) cost -= 4;
                    options.add(new Spot(pos,cost));
                } else if (escape) {
                    double cost = distance - away*2;
                    if (fallback==null || cost<fallback.cost()) fallback = new Spot(pos,cost);
                }
                break;
            }
        }
    }

    Vec3 search(ServerLevel level, Vec3 anchor, Vec3 danger, boolean day, boolean pressure, double speed) {
        long now = level.getGameTime();
        if (now<resume || now<retry) return null;
        if (options.isEmpty()) scan(level,anchor,danger,day,pressure,now);
        if (options.isEmpty() && fallback!=null && !usedFallback && pressure && cursor>=144) {
            options.add(fallback);
            usedFallback = true;
        }
        if (options.isEmpty()) {
            if (cursor>=StalkerRules.COLUMNS.size()) {
                reset();
                resume = now + 40;
            }
            return null;
        }
        if (!mob.budget.reservePath(now)) return null;
        var targets = new LinkedHashSet<BlockPos>();
        while (!options.isEmpty() && targets.size()<8) {
            BlockPos pos = options.remove().pos();
            if (NightVision.loaded(level,mob.position(),Vec3.atBottomCenterOf(pos))) targets.add(pos);
        }
        if (targets.isEmpty()) return null;
        retry = now + 3;
        var nav = mob.getNavigation();
        var path = nav.createPath(targets,0);
        if (path!=null && path.canReach() && path.getNodeCount()>1 && targets.contains(path.getTarget())
                && nav.moveTo(path,speed)) {
            Vec3 chosen = Vec3.atBottomCenterOf(path.getTarget());
            reset();
            return chosen;
        }
        // A low passage can be traversable by the crawl goal but not by standing navigation.
        // Offer only a nearby direction for its own swept-box check, never follow a partial path.
        Vec3 point = Vec3.atBottomCenterOf(targets.iterator().next());
        if (point.distanceToSqr(mob.position())<=36 && now>=openingUntil) {
            opening = point;
            openingUntil = now + 10;
        }
        return null;
    }
}
