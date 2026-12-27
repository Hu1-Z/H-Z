package dev.hz.undead;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;

/** Hunter reaches the roof in stages; never require a landing at the prey's exact feet. */
final class StalkerLedge extends Goal {
    private final NightStalker mob;
    private Vec3 launch,landing,impulse,known;
    private long retry,deadline,last=Long.MIN_VALUE,launched;
    private boolean flying,landed,reposition;
    private int arcBudget;
    StalkerLedge(NightStalker mob){this.mob=mob;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));}
    private long now(){return mob.level().getGameTime();}
    private boolean eligible(){return mob.hunting()&&!mob.indoors()&&!mob.low()&&!mob.isPassenger()
            &&!mob.isInWaterOrBubble()&&!Clinch.busy(mob)&&mob.isAlive();}
    private Vec3 aim(NightThreat.Brain b){
        Vec3 access=mob.accessLedge();if(access!=null)return access;
        Vec3 point=SiegeGoal.intent(b,now());
        if(point!=null)return point;
        if(b.active(now())&&b.clue()&&now()-b.rememberedAt<=100&&b.memory.y>mob.getY()+1.1)return b.memory;
        // A confirmed observation of the roof survives a short loss of sight at its eave.
        return b.lastVisual!=null&&now()-b.lastSight<=400?b.lastVisual:null;
    }
    private Vec3 surface(Vec3 point,double top,double bottom){
        var level=mob.level();double y=Double.NEGATIVE_INFINITY;
        // Account for a stair riser or a snow layer beneath the full landing footprint.
        for(double[] o:new double[][]{{0,0},{.31,0},{-.31,0},{0,.31},{0,-.31}}){
            Vec3 from=new Vec3(point.x+o[0],top,point.z+o[1]),to=new Vec3(from.x,bottom,from.z);
            if(!NightVision.loaded(level,from,to))return null;
            var hit=level.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,mob));
            if(hit.getType()==HitResult.Type.BLOCK)y=Math.max(y,hit.getLocation().y);
        }
        if(!Double.isFinite(y))return null;
        Vec3 p=new Vec3(point.x,y,point.z);
        return Traversal.clear(mob,p,p)&&Traversal.support(mob,p)?p:null;
    }
    @Override public boolean canUse(){
        // The combat pounce's 4–6 s cooldown is independent from roof traversal.
        if(now()<retry||!eligible()||!mob.onGround()||mob.budget==null||mob.accessClimb())return false;
        retry=now()+5;reposition=false;
        var b=mob.budget.brains.get(mob.getUUID());
        if(b==null)return false;
        Vec3 target=aim(b),here=mob.position();
        if(target==null||target.y-here.y<1.05||target.y-here.y>12)return false;
        Vec3 d=target.subtract(here).multiply(1,0,1);
        if(d.lengthSqr()>100)return false;
        Vec3 heading=d.lengthSqr()<.01?new Vec3(1,0,0):d.normalize(),side=new Vec3(-heading.z,0,heading.x);
        if(!NightVision.loaded(mob.level(),here,target)||!Sanctuary.clear(mob.level(),here,target))return false;
        if(mob.accessLedge()==null && StalkerAccessGeometry.ordinaryClimb(mob,target))return false;
        if(!b.context.siege.roof(now()))return false;
        known=target;arcBudget=110;
        ArrayList<Vec3> shelves=new ArrayList<>();
        // Search the player location, ridge and nearer eaves. If the ridge is too
        // high, the lower roof is a legitimate intermediate destination.
        for(double back:new double[]{0,.8,1.6,2.4,3.2,4.0,5.0,6.0}){
            if(back>d.length()+.2)break;
            for(double offset:new double[]{0,.7,-.7}){
                Vec3 probe=target.subtract(heading.scale(back)).add(side.scale(offset));
                Vec3 p=surface(probe,target.y+.55,here.y+1.05);
                if(p==null||p.y-here.y<1.05||p.y-here.y>7||p.distanceToSqr(target)>64
                        ||!Sanctuary.clear(mob.level(),here,p))continue;
                if(shelves.stream().noneMatch(q->q.distanceToSqr(p)<.12))shelves.add(p);
            }
        }
        shelves.sort(Comparator.comparingDouble(p->p.distanceToSqr(target)*.22+Math.max(0,p.y-here.y-4)*1.7));
        // Round-robin launch distances across the first several physical shelves.
        // This avoids exhausting the budget on an impossible ridge.
        int n=Math.min(7,shelves.size());
        for(double back:new double[]{0,3.5,4.5,2.5,5.5,1.5}){
            for(int i=0;i<n&&arcBudget>0;i++){
                landing=shelves.get(i);
                Vec3 dir=landing.subtract(here).multiply(1,0,1).normalize(); if(dir.lengthSqr()<.01)dir=heading;
                Vec3 flank=new Vec3(-dir.z,0,dir.x);
                for(double lateral:back<1?new double[]{0}:new double[]{0,.8,-.8}){
                    Vec3 start=here.subtract(dir.scale(back)).add(flank.scale(lateral));
                    if(!Traversal.groundedWalk(mob,here,start))continue;
                    Vec3 candidate=trajectory(start);
                    if(candidate!=null){launch=start;impulse=candidate;return true;}
                }
            }
        }
        // If a wall climb genuinely ran into an overhang, take a short alternate
        // approach rather than repeatedly driving the body into the same wall.
        if(now()<mob.lipUntil||mob.horizontalCollision){
            for(double angle:new double[]{1,-1,0}){
                Vec3 p=here.subtract(heading.scale(1.7)).add(side.scale(angle*1.6));
                if(Traversal.groundedWalk(mob,here,p)){launch=p;landing=known;reposition=true;return true;}
            }
        }
        return false;
    }
    private Vec3 trajectory(Vec3 start){
        Vec3 d=landing.subtract(start);
        double distance=d.horizontalDistance();
        for(int ticks:new int[]{18,20,22,24,26,28,30,32}){
            LeapArc a=LeapArc.ledge(distance,d.y,ticks);
            if(a==null)continue;
            if(arcBudget--<=0)return null;
            Vec3 dir=d.multiply(1,0,1).normalize(),prev=start;
            boolean free=true;
            for(int i=1;i<=ticks;i++){
                Vec3 p=start.add(dir.scale(a.forward(i))).add(0,a.up(i),0);
                if(!Traversal.clear(mob,prev,p)){free=false;break;}
                prev=p;
            }
            if(free)return dir.scale(a.horizontal()).add(0,a.vertical(),0);
        }return null;
    }
    @Override public void start(){flying=landed=false;deadline=now()+55;mob.getNavigation().stop();mob.leapStatus=reposition?"обход карниза":"подход к прыжку";}
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public boolean canContinueToUse(){return eligible()&&now()<deadline;}
    @Override public void tick(){
        if(last==now())return;last=now();mob.getNavigation().stop();
        if(landed)return;
        if(flying){
            if(now()>launched+1&&(mob.onGround()||mob.horizontalCollision||mob.verticalCollision&&mob.getDeltaMovement().y>0)){
                flying=false;landed=true;mob.pose(NightStalker.LAND);
                boolean reached=mob.getY()>=landing.y-.32&&mob.position().subtract(landing).horizontalDistance()<1.6;
                mob.leapStatus=reached?"козырёк преодолён":"повторный заход";
                if(mob.onGround())mob.setDeltaMovement(0,mob.getDeltaMovement().y,0);
                if(!reached)mob.lipUntil=now()+24;
                deadline=now()+EliteRules.RECOVERY;
            }return;
        }
        Vec3 here=mob.position(),d=launch.subtract(here).multiply(1,0,1);
        mob.getLookControl().setLookAt(known.x,known.y+.6,known.z,55,45);
        if(reposition&&d.horizontalDistance()<.04){deadline=now();mob.setDeltaMovement(0,mob.getDeltaMovement().y,0);return;}
        if(!reposition&&d.horizontalDistance()<.26&&mob.onGround()){
            arcBudget=12;impulse=trajectory(here);
            if(impulse!=null){
                flying=true;launched=now();deadline=now()+40;
                mob.setOnGround(false);mob.setDeltaMovement(impulse);mob.hasImpulse=true;
                mob.pose(NightStalker.FLIGHT);mob.leapCount++;
                mob.leapStatus="прыжок через козырёк";return;
            }
            if(d.horizontalDistance()<.006){deadline=now();mob.lipUntil=now()+20;return;}
        }
        Vec3 step=d.normalize().scale(Math.min(.27,d.length()));
        if(!mob.onGround()||!Traversal.groundedWalk(mob,here,here.add(step))){deadline=now();return;}
        mob.setDeltaMovement(step.x,mob.getDeltaMovement().y,step.z);mob.hasImpulse=true;
    }
    @Override public void stop(){retry=now()+5;if(!Clinch.busy(mob))mob.pose(NightStalker.NORMAL);}
}
