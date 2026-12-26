package dev.hz.undead;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.PriorityQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Incremental, loaded-only search. Only a reachable path can become a committed destination. */
final class StalkerCover {
    private static final int[] HEIGHTS = {0, -1, 1, -2, 2, -3, 3, -4};
    private static final int BATCH = 48;
    private record Spot(BlockPos pos, double cost) {}
    private final PriorityQueue<Spot> options = new PriorityQueue<>(Comparator.comparingDouble(Spot::cost));
    private final NightStalker mob;
    private Vec3 failed, opening, sampledAt;
    private int cursor, nearby;
    private long resume, retry, skipUntil, openingUntil;
    private Spot fallback;
    private boolean usedFallback, breakingAway, scouting;
    private Vec3 prior, forward;
    private long nextProbe, lastPath=Long.MIN_VALUE;
    private int probeFailures;

    StalkerCover(NightStalker mob) { this.mob = mob; }

    void reset() {
        options.clear();
        fallback = null;
        sampledAt = opening = null;
        cursor = nearby = 0;
        resume = retry = 0;
        usedFallback = breakingAway = scouting = false;
        prior = forward = null;
        nextProbe = probeFailures = 0;
    }

    void reject(Vec3 point, long now) {
        failed = point;
        skipUntil = now + 80;
        reset();
    }

    void prefer(Vec3 point){options.add(new Spot(BlockPos.containing(point),-100));}

    Vec3 passageHint(long now) { return opening != null && now < openingUntil && inRange(opening) ? opening : null; }

    boolean inRange(Vec3 point) {
        return StalkerRules.withinRadius(mob.position().distanceToSqr(point));
    }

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

    boolean breakingAway() { return breakingAway || scouting; }
    boolean scouting() { return scouting; }

    void endProbe(Vec3 rejected,long now){
        scouting=false;
        if(rejected!=null){ failed=rejected; skipUntil=now+80; }
    }

    private Vec3 surface(ServerLevel level,BlockPos pos){
        var point=Vec3.atBottomCenterOf(pos);
        var state=level.getBlockState(pos);
        if(state.is(Blocks.SNOW))return point.add(0,(state.getValue(SnowLayerBlock.LAYERS)-1)*.125,0);
        return point;
    }

    private boolean fits(ServerLevel level,Vec3 point){
        var box=mob.getBoundingBox().deflate(.002).move(point.subtract(mob.position()));
        return !level.getBlockCollisions(mob,box).iterator().hasNext() && !level.containsAnyLiquid(box);
    }

    // Travel while the exhaustive scan continues. Never reset its cursor on a scouting leg.
    Vec3 probe(ServerLevel level,Vec3 danger,double speed){
        long now=level.getGameTime();
        if(scouting || now<nextProbe || now==lastPath)return null;
        Vec3 here=mob.position();
        var base=BlockPos.containing(here);
        double current=danger==null?0:here.distanceTo(danger);
        var routes=new PriorityQueue<Spot>(Comparator.comparingDouble(Spot::cost));
        Vec3 heading=forward==null?Vec3.directionFromRotation(0,mob.getYRot()):forward;
        for(var cell:StalkerRules.PROBES){
            BlockPos col=base.offset(cell.x(),0,cell.z());
            Vec3 at=Vec3.atBottomCenterOf(col);
            if(!NightVision.loaded(level,here,at) || !NightVision.loaded(level,at.add(-1,0,-1),at.add(1,0,1))
                    || !level.getWorldBorder().isWithinBounds(col))continue;
            for(int i=0;i<3;i++){
                BlockPos pos=col.offset(0,HEIGHTS[i],0);
                if(!level.getBlockState(pos.below()).isSolid() || !level.getFluidState(pos).isEmpty())continue;
                Vec3 point=surface(level,pos);
                if(!inRange(point) || (now<skipUntil && failed.distanceToSqr(point)<9))continue;
                double away=danger==null?0:point.distanceTo(danger)-current;
                if(danger!=null && (current<StalkerRules.HIDE_DISTANCE ? away<3 :
                        !StalkerRules.separated(point.x-danger.x,point.z-danger.z)))continue;
                if(!fits(level,point))continue;
                BlockPos head=BlockPos.containing(point.add(0,1.55,0));
                int light=Math.max(level.getBrightness(LightLayer.SKY,head),level.getBrightness(LightLayer.BLOCK,head));
                Vec3 delta=point.subtract(here);
                double cost=StalkerRules.probeCost(delta.length(),away,heading.dot(delta.normalize()),light,
                        !level.canSeeSky(head),prior!=null && point.distanceToSqr(prior)<36);
                Vec3 hint=passageHint(now);
                // When standing navigation failed to a real dark location, bias
                // scouting toward its vicinity rather than racing away from it.
                if(hint!=null)cost+=Math.min(32,point.distanceTo(hint))*1.6;
                routes.add(new Spot(pos,cost));
                break;
            }
        }
        if(routes.isEmpty()){nextProbe=now+12;return null;}
        if(!mob.budget.reservePath(now)){nextProbe=now+2;return null;}
        lastPath=now;
        nextProbe=now+6;
        // Rotate alternatives when the best-looking building is sealed.
        var targets=new LinkedHashSet<BlockPos>();
        int skip=3*(probeFailures%((routes.size()+2)/3));
        while(skip-->0)routes.remove();
        while(!routes.isEmpty() && targets.size()<3)targets.add(routes.remove().pos());
        var nav=mob.getNavigation();
        var path=nav.createPath(targets,0);
        if(path==null || !path.canReach() || path.getNodeCount()<2 || !targets.contains(path.getTarget())
                || !nav.moveTo(path,speed)){
            probeFailures++;
            return null;
        }
        Vec3 chosen=surface(level,path.getTarget());
        prior=here;
        forward=chosen.subtract(here).multiply(1,0,1).normalize();
        scouting=true;
        probeFailures=0;
        return chosen;
    }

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

    private void scan(ServerLevel level, Vec3 danger, boolean day, boolean pressure, long now) {
        // Translate each batch with the mob. Revisit the nearest 48 columns on the
        // move without restarting the outer sweep or increasing the work per tick.
        Vec3 here = mob.position();
        var base = BlockPos.containing(here);
        if (sampledAt == null || here.distanceToSqr(sampledAt) >= 4) {
            sampledAt = here;
            if (cursor >= BATCH && nearby == 0) nearby = BATCH;
        }
        int local = Math.min(nearby, BATCH / 3);
        double current = danger == null ? 0 : here.distanceTo(danger);
        for (int n=0; n<BATCH && cursor<StalkerRules.COLUMNS.size(); n++) {
            int index = n < local ? BATCH - nearby-- : cursor++;
            var cell = StalkerRules.COLUMNS.get(index);
            BlockPos column = base.offset(cell.x(),0,cell.z());
            Vec3 at = Vec3.atBottomCenterOf(column);
            if (!NightVision.loaded(level,mob.position(),at) ||
                    !NightVision.loaded(level,at.add(-2,0,-2),at.add(2,0,2))) continue;
            if (!level.getWorldBorder().isWithinBounds(column)) continue;
            for (int y : HEIGHTS) {
                BlockPos pos = column.offset(0,y,0);
                if (!level.getBlockState(pos.below()).isSolid() || !level.getFluidState(pos).isEmpty()) continue;
                Vec3 point = surface(level,pos);
                if (!inRange(point) || point.distanceToSqr(mob.position())<.64 ||
                        (now<skipUntil && failed.distanceToSqr(point)<4)) continue;
                boolean shelter = usable(level,point,day,danger);
                double away = danger == null ? 0 : point.distanceTo(danger) - current;
                boolean escape = !day && pressure && current < StalkerRules.HIDE_DISTANCE && !usedFallback
                        && away >= 3 && away <= 12;
                if (!shelter && !escape) continue;
                if (!fits(level,point))continue;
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

    Vec3 search(ServerLevel level, Vec3 danger, boolean day, boolean pressure, double speed) {
        long now = level.getGameTime();
        if (now<resume || now<retry) return null;
        if (sampledAt != null && mob.position().distanceToSqr(sampledAt) >= 16) {
            options.clear();
            fallback = null;
        }
        if (options.isEmpty()) scan(level,danger,day,pressure,now);
        var targets = new LinkedHashSet<BlockPos>();
        for (int n=0; n<12 && !options.isEmpty() && targets.size()<8; n++) {
            BlockPos pos = options.remove().pos();
            if(!NightVision.loaded(level,mob.position(),Vec3.atBottomCenterOf(pos)))continue;
            Vec3 point = surface(level,pos);
            if (inRange(point) && point.distanceToSqr(mob.position()) >= .64
                    && usable(level,point,day,danger) && fits(level,point) && screened(level,point,danger))targets.add(pos);
        }
        boolean leg = targets.isEmpty() && fallback!=null && !usedFallback && pressure && cursor>=144;
        if (leg && NightVision.loaded(level,mob.position(),Vec3.atBottomCenterOf(fallback.pos()))) {
            Vec3 escape = surface(level, fallback.pos());
            if (inRange(escape) && fits(level, escape) && danger != null
                    && escape.distanceTo(danger) >= mob.position().distanceTo(danger) + 3)
                targets.add(fallback.pos());
            else fallback = null;
        }
        if (targets.isEmpty()) {
            if (options.isEmpty() && cursor>=StalkerRules.COLUMNS.size()) {
                if(day){
                    cursor=0;
                    resume=now+4;
                }else{
                    reset();
                    resume=now+40;
                }
            }
            return null;
        }
        if (!mob.budget.reservePath(now)) {
            if (!leg) for (var pos:targets) options.add(new Spot(pos,-100));
            return null;
        }
        lastPath=now;
        if (leg) usedFallback=true;
        retry = now + 3;
        var nav = mob.getNavigation();
        var path = nav.createPath(targets,0);
        if (path!=null && path.canReach() && path.getNodeCount()>1 && targets.contains(path.getTarget())
                && nav.moveTo(path,speed)) {
            Vec3 chosen = surface(level,path.getTarget());
            reset();
            breakingAway = leg;
            return chosen;
        }
        // A low passage can be traversable by the crawl goal but not by standing navigation.
        // Offer only a nearby direction for its own swept-box check, never follow a partial path.
        Vec3 point = Vec3.atBottomCenterOf(targets.iterator().next());
        if (!leg && inRange(point) && (now>=openingUntil || opening==null
                || point.distanceToSqr(mob.position())<opening.distanceToSqr(mob.position()))) {
            opening = surface(level,BlockPos.containing(point));
            openingUntil = now + 80;
        }
        return null;
    }
}
