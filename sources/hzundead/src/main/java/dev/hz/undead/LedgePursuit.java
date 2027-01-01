package dev.hz.undead;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Shared short ledge leap for the crawler and infected. A real swept flight,
 * optionally followed by a face-supported pull-up; never a teleport or wall bypass. */
final class LedgePursuit extends Goal {
    private static final double SEARCH=24, MAX_RISE=3.0;
    private static final int[][] SIDES={{1,0},{-1,0},{0,1},{0,-1},{1,1},{-1,1},{1,-1},{-1,-1}};
    private static final double[] STAGES={1.25,2.4,3.6,5.0,6.5,8.0};
    private record Route(Vec3 start,Vec3 end,Vec3 grip,Vec3 impulse,int ticks){}
    private final NightThreat.Brain b;
    private final Mob m;
    private Route plan;
    private Path approach;
    private Vec3 known,launchPoint;
    private long retry,deadline,launched,last=Long.MIN_VALUE;
    private int cursor,arcBudget,phase;
    private boolean running;
    LedgePursuit(NightThreat.Brain b){this.b=b;m=b.mob;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));}
    private long now(){return m.level().getGameTime();}
    private boolean valid(){return m.isAlive()&&NightVision.applicable(m)&&!m.isPassenger()&&!m.isInWaterOrBubble()
            &&!Clinch.busy(m)&&!Sanctuary.inside(m);}
    /** Actual support, including snow/steps. No arbitrary Y interpolation. */
    static Vec3 surface(Mob m,Vec3 p,double top,double bottom){
        Vec3 from=new Vec3(p.x,top,p.z),to=new Vec3(p.x,bottom,p.z);
        if(!NightVision.loaded(m.level(),from,to))return null;
        var hit=m.level().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,m));
        if(hit.getType()!=HitResult.Type.BLOCK)return null;
        Vec3 pos=new Vec3(p.x,hit.getLocation().y,p.z);
        return Traversal.clear(m,pos,pos)&&Traversal.support(m,pos)?pos:null;
    }
    private List<Vec3> shelves(Vec3 start,Vec3 aim){
        Vec3 d=aim.subtract(start).multiply(1,0,1);
        Vec3 dir=d.lengthSqr()<.01?new Vec3(1,0,0):d.normalize(),side=new Vec3(-dir.z,0,dir.x);
        var points=new ArrayList<Vec3>();
        // Include exact centers in the target direction, the near lip and intermediate towers.
        for(double dist:new double[]{1.25,2.0,2.8,3.6,4.3})for(double offset:new double[]{0,-.8,.8,-1.5,1.5}){
            Vec3 raw=start.add(dir.scale(dist)).add(side.scale(offset));
            Vec3 at=new Vec3(Math.floor(raw.x)+.5,raw.y,Math.floor(raw.z)+.5);
            Vec3 end=surface(m,at,start.y+MAX_RISE+.03,start.y-.58);
            if(end==null||points.stream().anyMatch(p->p.distanceToSqr(end)<.04))continue;
            double distance=end.subtract(start).horizontalDistance(),rise=end.y-start.y;
            if(distance<.75||distance>4.6||rise>MAX_RISE+.001||rise<-.58)continue;
            if(end.distanceToSqr(aim)>=start.distanceToSqr(aim)-.22)continue;
            // Flat walkable ground is the ordinary pathfinder's business, not a leap.
            if(rise<.65&&Traversal.groundedWalk(m,start,end))continue;
            // On ground near a taller target, don't waste time jumping onto ordinary flat floor.
            if(aim.y>start.y+1.4&&rise<.45)continue;
            points.add(end);
        }
        points.sort(Comparator.comparingDouble(p->p.distanceToSqr(aim)+.22*p.distanceToSqr(start)));
        return points;
    }
    private Route arc(Vec3 start,Vec3 end,Vec3 grip){
        Vec3 dest=grip==null?end:grip,d=dest.subtract(start);
        double dist=d.horizontalDistance(),rise=d.y, maxRise=end.y-start.y;
        if(maxRise>MAX_RISE+.001)return null;
        Vec3 dir=d.multiply(1,0,1).normalize();
        for(int ticks:new int[]{12,15,18,21,24,10}){
            var a=LeapArc.shortLedge(dist,rise,ticks);
            if(a==null)continue;
            if(arcBudget--<=0)return null;
            Vec3 prev=start;boolean clear=true;
            for(int i=1;i<=ticks;i++){
                Vec3 next=start.add(dir.scale(a.forward(i))).add(0,a.up(i),0);
                if(!Traversal.clear(m,prev,next)){clear=false;break;}
                prev=next;
            }
            if(clear)return new Route(start,end,grip,dir.scale(a.horizontal()).add(0,a.vertical(),0),ticks);
        }return null;
    }
    private Route route(Vec3 start,Vec3 aim){
        var shelves=shelves(start,aim);
        for(int i=0;i<Math.min(7,shelves.size())&&arcBudget>0;i++){
            Vec3 end=shelves.get(i);
            Route fly=arc(start,end,null);if(fly!=null)return fly;
            if(end.y<start.y+.3)continue;
            Vec3 dir=end.subtract(start).multiply(1,0,1).normalize();
            // A real edge must block horizontal entry at grip height, while the
            // vertical lift and subsequent movement onto its top are clear.
            for(double off:new double[]{.85,1.12,1.4})for(double drop:new double[]{.55,.90}){
                if(arcBudget<=0)return null;
                Vec3 grip=end.subtract(dir.scale(off)).add(0,-drop,0);
                Vec3 raised=new Vec3(grip.x,end.y+.03,grip.z);
                if(grip.distanceToSqr(start)<.55||!Traversal.clear(m,grip,grip)||Traversal.clear(m,grip,new Vec3(end.x,grip.y,end.z))
                        ||!Traversal.clear(m,grip,raised)||!Traversal.clear(m,raised,end.add(0,.03,0)))continue;
                Route grab=arc(start,end,grip);if(grab!=null)return grab;
            }
        }return null;
    }
    @Override public boolean canUse(){
        if(now()<retry||!valid()||!m.onGround())return false;
        retry=now()+9+Math.floorMod(m.getUUID().hashCode(),7);plan=null;approach=null;
        Vec3 here=m.position(),aim=SiegeGoal.intent(b,now());
        if(aim==null||aim.y<here.y-.60||aim.y>here.y+12||here.distanceToSqr(aim)>SEARCH*SEARCH
                ||!Sanctuary.clear(m.level(),here,aim))return false;
        // Leave useful ordinary paths alone, unless the target is above us or
        // separated by a real gap and the navigation is stalled.
        var path=m.getNavigation().getPath();
        if(path!=null&&path.canReach()&&!m.getNavigation().isDone()&&!m.horizontalCollision&&aim.y<here.y+.65)return false;
        if(aim.y<here.y+.65&&here.distanceToSqr(aim)<36&&Traversal.groundedWalk(m,here,aim))return false;
        if(!b.context.reserveLedge(now()))return false;
        known=aim;arcBudget=30;plan=route(here,aim);
        if(plan!=null)return true;
        // Search much farther than the old 3-block ring. Rotate across a fixed
        // budget rather than testing all 48 stages for every mob on one tick.
        for(int attempt=0;attempt<3;attempt++){
            int n=cursor++%48;if(cursor>=48)cursor=0;
            int[] side=SIDES[n%8];
            Vec3 raw=here.add(new Vec3(side[0],0,side[1]).normalize().scale(STAGES[n/8]));
            Vec3 aligned=new Vec3(Math.floor(raw.x)+.5,here.y,Math.floor(raw.z)+.5);
            Vec3 start=surface(m,aligned,here.y+.70,here.y-.68);
            if(start==null||start.distanceToSqr(aim)>here.distanceToSqr(aim)+32)continue;
            arcBudget=14;Route found=route(start,aim);if(found==null)continue;
            if(Traversal.groundedWalk(m,here,start)){plan=found;return true;}
            if(!b.context.reservePath(now()))continue;
            approach=m.getNavigation().createPath(BlockPos.containing(start),0);
            if(approach!=null&&approach.canReach()){plan=found;return true;}
        }
        return false;
    }
    @Override public void start(){
        running=true;phase=0;deadline=now()+100;m.getNavigation().stop();
        if(approach!=null&&!m.getNavigation().moveTo(approach,1.12))running=false;
    }
    @Override public boolean canContinueToUse(){
        if(!running||!valid()||now()>=deadline)return false;
        Vec3 aim=SiegeGoal.intent(b,now());return aim!=null&&aim.distanceToSqr(known)<64;
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void tick(){
        if(last==now())return;last=now();Vec3 here=m.position();
        m.getLookControl().setLookAt(plan.end.x,plan.end.y+.7,plan.end.z,60,40);
        if(phase==0){
            if(here.subtract(plan.start).horizontalDistance()>.22||Math.abs(here.y-plan.start.y)>.20){
                if(approach!=null&&!m.getNavigation().isDone())return;
                Vec3 diff=plan.start.subtract(here).multiply(1,0,1);
                Vec3 step=diff.normalize().scale(Math.min(.20,diff.length()));
                if(!m.onGround()||!Traversal.groundedWalk(m,here,here.add(step))){running=false;return;}
                m.setDeltaMovement(step.x,m.getDeltaMovement().y,step.z);m.hasImpulse=true;return;
            }
            if(!m.onGround())return;
            m.getNavigation().stop();arcBudget=9;
            Route exact=arc(here,plan.end,plan.grip);
            if(exact==null){running=false;return;}
            plan=exact;launchPoint=here;phase=1;launched=now();deadline=now()+plan.ticks+30;
            m.setOnGround(false);m.setDeltaMovement(plan.impulse);m.hasImpulse=true;return;
        }
        m.getNavigation().stop();
        if(phase==1){
            if(plan.grip!=null&&here.subtract(plan.grip).horizontalDistance()<.38&&here.y>=plan.grip.y-.23
                    &&here.y<plan.end.y+.8){
                Vec3 raised=new Vec3(here.x,plan.end.y+.04,here.z);
                // Re-check actual world and actual body at the moment of grabbing.
                if(!Traversal.clear(m,here,raised)||Traversal.clear(m,here,new Vec3(plan.end.x,here.y,plan.end.z))){running=false;return;}
                phase=2;m.setDeltaMovement(Vec3.ZERO);return;
            }
            if(now()>launched+2&&(m.onGround()||m.horizontalCollision||m.verticalCollision&&m.getDeltaMovement().y>0)){
                running=false;return;
            }
            if(now()>launched+plan.ticks+5){running=false;return;}
            // Flight is server physics. Abort blocked motion rather than force the body through.
            if(!Traversal.clear(m,here,here.add(m.getDeltaMovement()))&&!m.onGround()){
                // Allow natural landing collision only while descending near the planned top.
                if(m.getDeltaMovement().y>0||here.subtract(plan.end).horizontalDistance()>1.0)running=false;
            }
            return;
        }
        Vec3 step;
        if(here.y<plan.end.y+.025)step=new Vec3(0,Math.min(.30,plan.end.y+.045-here.y),0);
        else if(here.y>plan.end.y+.055)step=new Vec3(0,Math.max(-.20,plan.end.y+.035-here.y),0);
        else{
            Vec3 d=plan.end.subtract(here).multiply(1,0,1);
            if(d.length()<.11){running=false;m.setDeltaMovement(Vec3.ZERO);return;}
            step=d.normalize().scale(Math.min(.24,d.length())).add(0,Math.clamp(plan.end.y+.05-here.y,-.08,.10),0);
        }
        // Hold only at the actual edge during the short pull-up.
        if(!Traversal.clear(m,here,here.add(step))||here.y-launchPoint.y>3.50){running=false;return;}
        m.fallDistance=0;m.setDeltaMovement(step);m.hasImpulse=true;
    }
    @Override public void stop(){running=false;m.getNavigation().stop();retry=now()+12;}
}
