package dev.hz.undead;

import java.util.EnumSet;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;

/** Only a physically traversable low barrier is climbed; normal chase handles the rest. */
public final class CrawlerFence extends Goal {
    private final NightThreat.Brain b;
    private final Mob mob;
    private Vec3 base,top,end;
    private long retry,until,last=Long.MIN_VALUE;
    private boolean crossing;
    CrawlerFence(NightThreat.Brain b){this.b=b;mob=b.mob;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));}
    public static boolean nativeClimbAllowed(Mob m){
        return !(m.level() instanceof ServerLevel l && l.dimension().equals(Level.OVERWORLD)
                && m.getPersistentData().getBoolean("hzundead_tracked"));
    }
    private long now(){return mob.level().getGameTime();}
    @Override public boolean canUse(){
        if(now()<retry||!mob.onGround()||!NightVision.applicable(mob)||mob.isInWaterOrBubble()
                ||mob.isPassenger()||Clinch.busy(mob)||Sanctuary.inside(mob))return false;
        retry=now()+6;
        Vec3 aim=SiegeGoal.intent(b,now());
        if(aim==null)return false;
        base=mob.position();
        Vec3 delta=aim.subtract(base).multiply(1,0,1);
        if(delta.lengthSqr()<1.2||delta.lengthSqr()>144)return false;
        Vec3 d=delta.normalize();
        if(!NightVision.loaded(mob.level(),base.add(-4,0,-4),base.add(4,0,4)))return false;
        if(Traversal.clear(mob,base,base.add(d.scale(.65))))return false;
        if(!b.context.siege.traverse(now()))return false;
        for(double h=.75;h<=3.0001;h+=.25){
            Vec3 high=base.add(0,h,0);
            if(!Traversal.clear(mob,base,high))break;
            for(double dist:new double[]{1.4,2.0,2.6,3.1}){
                Vec3 over=high.add(d.scale(dist));
                if(!Traversal.clear(mob,high,over))continue;
                // Require a real top along the crossing, and solid ground beyond it.
                boolean obstacle=false;
                for(double t=.4;t<dist;t+=.35)if(Traversal.support(mob,high.add(d.scale(t)))){obstacle=true;break;}
                if(!obstacle)continue;
                for(double down=0;down<=h+.01;down+=.25){
                    Vec3 landing=over.add(0,-down,0);
                    if(!Traversal.clear(mob,over,landing))break;
                    if(Traversal.support(mob,landing)){top=high;end=over;return true;}
                }
            }
        }return false;
    }
    @Override public void start(){until=now()+42;crossing=false;mob.getNavigation().stop();}
    @Override public boolean canContinueToUse(){return now()<until&&mob.isAlive()&&!mob.isInWaterOrBubble()
            &&!Sanctuary.inside(mob)&&!Clinch.busy(mob)&&mob.getY()<=base.y+3.08&&SiegeGoal.intent(b,now())!=null;}
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void tick(){
        if(last==now())return;last=now();
        Vec3 pos=mob.position();mob.getNavigation().stop();
        if(!crossing && pos.y>=top.y-.035)crossing=true;
        Vec3 step;
        if(!crossing)step=new Vec3(0,Math.min(.34,top.y-pos.y),0);
        else{
            Vec3 remaining=end.subtract(pos);
            if(remaining.horizontalDistance()<.08){until=now();mob.setDeltaMovement(Vec3.ZERO);return;}
            Vec3 forward=remaining.multiply(1,0,1);
            step=forward.normalize().scale(Math.min(.30,forward.length())).add(0,Math.clamp(remaining.y,-.10,.10),0);
        }
        if(!Traversal.clear(mob,pos,pos.add(step))){until=now();return;}
        mob.getLookControl().setLookAt(end.x,end.y+.3,end.z,55,35);
        mob.fallDistance=0;mob.setDeltaMovement(step);mob.hasImpulse=true;
    }
    @Override public void stop(){retry=now()+16;}
}
