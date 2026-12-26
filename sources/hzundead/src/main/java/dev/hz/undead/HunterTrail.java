package dev.hz.undead;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Transient, per-level observations. The search goal receives only a location and a finite expiry. */
final class HunterTrail {
    private record Trace(ServerPlayer source, Vec3 point, long time, boolean moving,
                         boolean sprint, boolean quiet, boolean wet, boolean invisible) {}
    private final Map<UUID,Vec3> previous=new HashMap<>();
    private final ArrayDeque<Trace> traces=new ArrayDeque<>();

    void clear(){ previous.clear(); traces.clear(); }

    void sample(ServerLevel level,long now) {
        if(now%5!=0)return;
        traces.removeIf(t->now-t.time>=280 || !valid(t.source,level));
        previous.keySet().removeIf(id->level.getPlayerByUUID(id)==null);
        for(var p:level.players()){
            if(!valid(p,level) || p.isPassenger()){
                previous.remove(p.getUUID());
                continue;
            }
            Vec3 here=p.position(), last=previous.put(p.getUUID(),here);
            boolean wet=p.isInWaterOrBubble();
            if(last==null || here.distanceToSqr(last)>64 || (!wet && !p.onGround())) continue;
            boolean moving=here.distanceToSqr(last)>.025;
            if(!moving && (wet || now%20!=0)) continue;
            // Use the actual block so quantization cannot move a scent across a wall.
            Vec3 cell=Vec3.atBottomCenterOf(p.blockPosition());
            traces.addFirst(new Trace(p,cell,now,moving,p.isSprinting(),p.isCrouching(),wet,
                    p.hasEffect(MobEffects.INVISIBILITY)));
            if(traces.size()>256)traces.removeLast();
        }
    }

    private static boolean valid(ServerPlayer player, ServerLevel level) {
        return player.level()==level && !player.isRemoved() && NightVision.eligible(player);
    }

    void investigate(ServerLevel level,NightThreat.Brain b,long now) {
        if(now<b.nextSniff || now-b.lastSight<20 || (b.active(now) && now-b.rememberedAt<20
                && b.kind!=NightThreat.Kind.STEP && b.kind!=NightThreat.Kind.SCENT))return;
        b.nextSniff=now+10;
        var mob=b.mob;
        var eye=mob.getEyePosition();
        boolean stalker=mob instanceof NightStalker;
        int rays=0;
        for(var t:traces){
            if(t.time<=b.lastClue || t.time<=b.lastSight)break;
            double distance=mob.distanceToSqr(t.point);
            if(distance>31*31 || Math.abs(mob.getY()-t.point.y)>(stalker?10:6))continue;
            long age=now-t.time;
            double hearing=t.moving?HunterRules.hearing(stalker,t.sprint,t.quiet,t.wet,false,age):0;
            double scent=t.wet?0:HunterRules.scent(stalker,age,t.quiet,t.invisible);
            if((hearing==0 || distance>hearing*hearing) && (scent==0 || distance>scent*scent))continue;
            if(!valid(t.source,level) || !NightVision.loaded(level,eye,t.point))continue;
            if(++rays>4)break;
            boolean wall=level.clip(new ClipContext(eye,t.point.add(0,.65,0),ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE,mob)).getType()==HitResult.Type.BLOCK;
            double audible=t.moving?HunterRules.hearing(stalker,t.sprint,t.quiet,t.wet,wall,age):0;
            boolean heard=audible>0 && distance<=audible*audible;
            if(!heard && (wall || scent==0 || distance>scent*scent))continue;
            b.lastClue=t.time;
            var kind=heard?NightThreat.Kind.STEP:NightThreat.Kind.SCENT;
            if(b.active(now) && b.memory.distanceToSqr(t.point)<9 &&
                    (b.kind==kind || b.kind==NightThreat.Kind.SIGHT || b.kind==NightThreat.Kind.STEP))return;
            b.remember(t.point,kind,now);
            mob.getLookControl().setLookAt(t.point.x,t.point.y+1,t.point.z,20,10);
            return;
        }
    }
}
