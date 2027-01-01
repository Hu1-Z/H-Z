package dev.hz.undead;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/** Claims MOVE and LOOK only during investigation; vanilla melee retains combat control. */
final class NightSearchGoal extends Goal {
    private final NightThreat.Brain b;
    private Path ownedPath;
    NightSearchGoal(NightThreat.Brain b){this.b=b;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
    @Override public boolean canUse(){return (!(b.mob instanceof NightStalker stalker)||stalker.hunting())&&NightVision.applicable(b.mob)&&!b.siegeGoal.active()&&b.mob.getTarget()==null&&b.active(b.mob.level().getGameTime());}
    @Override public boolean canContinueToUse(){return canUse();}
    @Override public void start(){b.nextPath=b.mob.level().getGameTime();}
    @Override public void stop(){
        if(ownedPath!=null&&b.mob.getNavigation().getPath()==ownedPath)b.mob.getNavigation().stop();
        ownedPath=null;
    }
    @Override public void tick(){
        Mob mob=b.mob;long now=mob.level().getGameTime();
        if(!canUse()||!(mob.level() instanceof ServerLevel l))return;
        if(b.clue() && !b.searching){
            mob.getLookControl().setLookAt(b.memory.x,b.memory.y+1,b.memory.z,20,10);
            if(now-b.rememberedAt<16 && mob.position().distanceToSqr(b.memory)<=9)return;
        }
        if(now<b.nextPath)return;
        if(!b.context.reservePath(now)){b.nextPath=now+2;return;}
        b.nextPath=now+20;
        Vec3 pos=mob.position();
        if(!b.searching&&pos.distanceToSqr(b.memory)<=9)beginSearch(now);
        // Keep a useful path while progress is being made; don't constantly restart it.
        if(ownedPath!=null&&mob.getNavigation().getPath()==ownedPath&&!mob.getNavigation().isDone()
            &&b.lastPathStart!=null&&pos.distanceToSqr(b.lastPathStart)>0.36){
            b.lastPathStart=pos;return;
        }
        if(b.searching){
            if(b.waypoint==null||pos.distanceToSqr(b.waypoint)<=4||mob.getNavigation().isDone()
                ||(b.lastPathStart!=null&&pos.distanceToSqr(b.lastPathStart)<=0.36)){
                if(b.attempts>=(ZombieVariant.is(mob)?12:8)){b.clear();return;}
                b.waypoint=searchPoint();b.attempts++;
            }
        }else b.waypoint=b.memory;
        Vec3 desired=b.waypoint,delta=desired.subtract(pos);
        // Distant gunfire/explosion memory: navigate in short segments.
        double segment=ZombieVariant.is(mob)?24:18;
        if(delta.length()>segment)desired=pos.add(delta.normalize().scale(segment));
        if(!NightVision.loaded(l,pos,desired)||!Sanctuary.clear(l,pos,desired)){failed(now);return;}
        Path path=mob.getNavigation().createPath(BlockPos.containing(desired),1);
        if(path==null||(!path.canReach()&&path.getNodeCount()<2)){failed(now);return;}
        boolean stalled=b.lastPathStart!=null&&pos.distanceToSqr(b.lastPathStart)<=0.36;
        if(!path.canReach()&&stalled){failed(now);return;}
        if(!mob.getNavigation().moveTo(path,mob instanceof NightStalker?1.32:b.clue()?1.12:1.0)){failed(now);return;}
        ownedPath=path;b.lastPathStart=pos;b.failures=0;
        mob.getLookControl().setLookAt(desired.x,desired.y+1,desired.z,7,5);
    }
    private void beginSearch(long now){
        b.searching=true;b.waypoint=null;b.lastPathStart=null;b.attempts=0;b.failures=0;
        int duration=b.kind==NightThreat.Kind.EXPLOSION?600:b.kind==NightThreat.Kind.SHOT?400:NightThreatMath.memoryTicks(b.night);
        if(!b.clue())b.expires=now+duration;
    }
    private Vec3 searchPoint(){
        // Distinct deterministic starting sectors, then rotate around the remembered point.
        double seed=Math.floorMod(b.mob.getUUID().hashCode(),360)*Math.PI/180;
        double angle=seed+b.attempts*2.399963229728653;
        double radius=NightThreatMath.searchRadius(b.night)*(0.4+0.15*(b.attempts%4));
        return b.memory.add(Math.cos(angle)*radius,0,Math.sin(angle)*radius);
    }
    private void failed(long now){
        b.failures++;
        if(ownedPath!=null&&b.mob.getNavigation().getPath()==ownedPath)b.mob.getNavigation().stop();
        ownedPath=null;
        if(!b.searching&&b.failures>=2)beginSearch(now);
        else if(b.searching){b.waypoint=null;if(b.failures>=(ZombieVariant.is(b.mob)?8:5))b.clear();}
    }
}
