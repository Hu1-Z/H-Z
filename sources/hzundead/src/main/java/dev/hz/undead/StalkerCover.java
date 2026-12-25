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
    private boolean usedFallback, breakingAway;

    StalkerCover(NightStalker mob) { this.mob = mob; }

    void reset() {
        options.clear();
        fallback = null;
        center = opening = null;
        cursor = 0;
        resume = retry = 0;
        usedFallback = breakingAway = false;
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

    static boolean dark(ServerLevel level, Vec3 point, StalkerRules.LightLimit limit) {
        var feet = BlockPos.containing(point);
        var head = BlockPos.containing(point.add(0,1.55,0));
        if(level.canSeeSky(head) || !limit.accepts(
                level.getBrightness(LightLayer.SKY,feet),level.getBrightness(LightLayer.SKY,head),
                level.getBrightness(LightLayer.BLOCK,feet),level.getBrightness(LightLayer.BLOCK,head)))return false;
        // Reject a roof lip even during weather or a light update.
        if(!NightVision.loaded(level,point.add(-1,0,-1),point.add(1,0,1)))return false;
        return !level.canSeeSky(head.offset(1,0,0)) && !level.canSeeSky(head.offset(-1,0,0))
                && !level.canSeeSky(head.offset(0,0,1)) && !level.canSeeSky(head.offset(0,0,-1));
    }

    static boolean usable(ServerLevel level,Vec3 point,boolean day,Vec3 danger){
        if(day)return dark(level,point,StalkerRules.LightLimit.DAY_REST);
        if(danger==null)return dark(level,point,StalkerRules.LightLimit.NIGHT_COVER);
        return level.getBrightness(LightLayer.BLOCK,BlockPos.containing(point))<=7;
    }

    boolean breakingAway() { return breakingAway; }

    private boolean blocked(ServerLevel level, Vec3 from, Vec3 to) {
        var hit = level.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,mob));
        // Transparent glass or a rail alone must not qualify as a hiding place.
        return hit.getType()==HitResult.Type.BLOCK && level.getBlockState(hit.getBlockPos()).canOcclude();
    }

    private boolean concealedFrom(ServerLevel level, Vec3 point, Vec3 eyes) {
        if (!StalkerRules.separated(point.x-eyes.x,point.z-eyes.z)) return false;
        if (!NightVision.loaded(level,eyes,point)) return false;
        return blocked(level,eyes,point.add(0,1.9,0)) && blocked(level,eyes,point.add(0,.98,0))
                && blocked(level,eyes,point.add(0,.25,0));
    }

    // Observers can veto a spot, never become combat targets through this test.
    // Use eye positions, independent of which way either party is currently facing.
    boolean screened(ServerLevel level, Vec3 point, Vec3 danger) {
        for (var player:level.players()) {
            if (!NightVision.eligible(player) || player.distanceToSqr(point)>56*56) continue;
            if (!concealedFrom(level,point,player.getEyePosition())) return false;
        }
        return danger==null || danger.distanceToSqr(point)>64*64 || concealedFrom(level,point,danger);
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
                boolean shelter = usable(level,point,day,danger);
                double away = danger == null ? 0 : point.distanceTo(danger) - current;
                boolean escape = pressure && current < StalkerRules.HIDE_DISTANCE && !usedFallback
                        && away >= 3 && away <= 12;
                if (!shelter && !escape) continue;
                var box = mob.getBoundingBox().deflate(.002).move(point.subtract(mob.position()));
                if (level.getBlockCollisions(mob,box).iterator().hasNext() || level.containsAnyLiquid(box)) continue;
                double distance = point.distanceTo(mob.position());
                if (escape) {
                    double cost = distance - away*2;
                    if (fallback==null || cost<fallback.cost()) fallback = new Spot(pos,cost);
                }
                // Do the expensive visibility checks only on a bounded batch of finalists.
                if (shelter &&
                        (danger==null || StalkerRules.separated(point.x-danger.x,point.z-danger.z))) {
                    double cost = distance - Math.clamp(away,-8,8)*.45;
                    cost+=level.getBrightness(LightLayer.BLOCK,pos)*.65
                            +level.getBrightness(LightLayer.SKY,pos)*(day?.65:.12);
                    options.add(new Spot(pos,cost));
                }
                break;
            }
        }
    }

    Vec3 search(ServerLevel level, Vec3 anchor, Vec3 danger, boolean day, boolean pressure, double speed) {
        long now = level.getGameTime();
        if (now<resume || now<retry) return null;
        if (options.isEmpty()) scan(level,anchor,danger,day,pressure,now);
        var targets = new LinkedHashSet<BlockPos>();
        for (int n=0; n<12 && !options.isEmpty() && targets.size()<8; n++) {
            BlockPos pos = options.remove().pos();
            Vec3 point = Vec3.atBottomCenterOf(pos);
            if (NightVision.loaded(level,mob.position(),point) && usable(level,point,day,danger)
                    && screened(level,point,danger)) targets.add(pos);
        }
        boolean leg = targets.isEmpty() && fallback!=null && !usedFallback && pressure && cursor>=144;
        if (leg && NightVision.loaded(level,mob.position(),Vec3.atBottomCenterOf(fallback.pos())))
            targets.add(fallback.pos());
        if (targets.isEmpty()) {
            if (options.isEmpty() && cursor>=StalkerRules.COLUMNS.size()) {
                reset();
                resume = now + 40;
            }
            return null;
        }
        if (!mob.budget.reservePath(now)) {
            if (!leg) for (var pos:targets) options.add(new Spot(pos,-100));
            return null;
        }
        if (leg) usedFallback=true;
        retry = now + 3;
        var nav = mob.getNavigation();
        var path = nav.createPath(targets,0);
        if (path!=null && path.canReach() && path.getNodeCount()>1 && targets.contains(path.getTarget())
                && nav.moveTo(path,speed)) {
            Vec3 chosen = Vec3.atBottomCenterOf(path.getTarget());
            reset();
            breakingAway = leg;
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
