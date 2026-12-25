package dev.hz.undead;

import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;

/** Ballistic approach to a high landing shelf. Back away first if the lip blocks takeoff. */
final class StalkerLedge extends Goal {
    private final NightStalker mob;
    private Vec3 launch,landing,impulse;
    private long retry,deadline,last=Long.MIN_VALUE,launched;
    private boolean flying,landed;
    StalkerLedge(NightStalker mob){this.mob=mob;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));}
    private long now(){return mob.level().getGameTime();}
    private boolean eligible(){return mob.hunting()&&!mob.indoors()&&!mob.low()&&!mob.isPassenger()
            &&!mob.isInWaterOrBubble()&&!Clinch.busy(mob)&&mob.isAlive();}
    @Override public boolean canUse(){
        if(now()<retry||now()<mob.leapReady||!eligible()||!mob.onGround()||mob.budget==null)return false;
        retry=now()+8;
        var b=mob.budget.brains.get(mob.getUUID());
        if(b==null)return false;
        Vec3 aim=SiegeGoal.intent(b,now()),here=mob.position();
        if(aim==null||aim.y-here.y<1.1||aim.y-here.y>5.2)return false;
        Vec3 d=aim.subtract(here).multiply(1,0,1);
        if(d.lengthSqr()<.4||d.lengthSqr()>36)return false;
        Vec3 heading=d.normalize();
        if(!NightVision.loaded(mob.level(),here.add(-5,0,-5),here.add(5,0,5))
                ||!NightVision.loaded(mob.level(),here,aim)||!Sanctuary.clear(mob.level(),here,aim))return false;
        if(Traversal.clear(mob,here,here.add(heading.scale(1.5))))return false;
        if(!b.context.siege.traverse(now()))return false;
        var ground=mob.level().clip(new ClipContext(aim.add(0,.25,0),aim.add(0,-1.2,0),
                ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,mob));
        if(ground.getType()!=HitResult.Type.BLOCK)return false;
        landing=ground.getLocation();
        if(!Traversal.clear(mob,landing,landing)||!Traversal.support(mob,landing))return false;
        for(double back:new double[]{0,1.0,1.75,2.5,3.25,4}){
            Vec3 start=here.subtract(heading.scale(back));
            if(!Traversal.groundedWalk(mob,here,start))continue;
            Vec3 candidate=trajectory(start);
            if(candidate!=null){launch=start;impulse=candidate;return true;}
        }
        return false;
    }
    private Vec3 trajectory(Vec3 start){
        Vec3 d=landing.subtract(start);
        double distance=d.horizontalDistance();
        for(int ticks:new int[]{18,22,26,28}){
            LeapArc a=LeapArc.ledge(distance,d.y,ticks);
            if(a==null)continue;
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
    @Override public void start(){flying=landed=false;deadline=now()+30;mob.getNavigation().stop();}
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public boolean canContinueToUse(){return eligible()&&now()<deadline;}
    @Override public void tick(){
        if(last==now())return;last=now();mob.getNavigation().stop();
        if(landed)return;
        if(flying){
            if(now()>launched&&(mob.onGround()||mob.horizontalCollision||mob.verticalCollision&&mob.getDeltaMovement().y>0)){
                flying=false;landed=true;mob.pose(NightStalker.LAND);
                mob.leapStatus=mob.getY()>=landing.y-.3?"козырёк преодолён":"прыжок прерван";
                deadline=now()+EliteRules.RECOVERY;
            }return;
        }
        Vec3 here=mob.position(),d=launch.subtract(here).multiply(1,0,1);
        mob.getLookControl().setLookAt(landing.x,landing.y+.6,landing.z,55,45);
        if(d.horizontalDistance()>.008){
            Vec3 step=d.normalize().scale(Math.min(.24,d.length()));
            if(!mob.onGround()||!Traversal.groundedWalk(mob,here,here.add(step))){deadline=now();return;}
            mob.setDeltaMovement(step.x,mob.getDeltaMovement().y,step.z);mob.hasImpulse=true;return;
        }
        impulse=trajectory(here);
        if(impulse==null||!mob.onGround()){deadline=now();return;}
        flying=true;launched=now();deadline=now()+35;
        mob.setOnGround(false);mob.setDeltaMovement(impulse);mob.hasImpulse=true;
        mob.pose(NightStalker.FLIGHT);mob.leapReady=now()+80+mob.getRandom().nextInt(41);mob.leapCount++;
        mob.leapStatus="прыжок через козырёк";
    }
    @Override public void stop(){retry=now()+15;if(!Clinch.busy(mob))mob.pose(NightStalker.NORMAL);}
}
