package dev.hz.undead;

import java.util.EnumSet;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Temporary, synchronized posture for narrow two-block entrances. */
public final class MutantDuck extends Goal {
    public static final float HEIGHT=1.78f,EYE=1.48f;
    private final NightThreat.Brain b;
    private final Mob mob;
    private Vec3 entry,direction,exit;
    private long retry,deadline,last=Long.MIN_VALUE,nextRecover;
    private boolean running,entered;
    MutantDuck(NightThreat.Brain b){this.b=b;mob=b.mob;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));}
    public static boolean supported(Mob m){return EliteRules.ducking(EliteCombat.role(m));}
    public static EntityDimensions crouched(EntityDimensions original){
        return EntityDimensions.scalable(original.width(),HEIGHT).withEyeHeight(EYE);
    }
    private long now(){return mob.level().getGameTime();}
    private AABB tall(Vec3 pos){return mob.getType().getDimensions().makeBoundingBox(pos).deflate(.006);}
    private AABB shortBox(Vec3 pos){return crouched(mob.getType().getDimensions()).makeBoundingBox(pos).deflate(.006);}
    private boolean clear(AABB box,Vec3 from,Vec3 to){
        var l=mob.level();var swept=box.expandTowards(to.subtract(from));
        return NightVision.loaded(l,new Vec3(swept.minX,0,swept.minZ),new Vec3(swept.maxX,0,swept.maxZ))
                && Sanctuary.clear(l,from,to)&&l.getWorldBorder().isWithinBounds(swept)
                &&!l.getBlockCollisions(mob,swept).iterator().hasNext()&&!l.containsAnyLiquid(swept);
    }
    private boolean floor(Vec3 pos){
        var a=shortBox(pos);
        return mob.level().getBlockCollisions(mob,new AABB(a.minX,pos.y-.16,a.minZ,a.maxX,pos.y+.005,a.maxZ)).iterator().hasNext();
    }
    private boolean walk(Vec3 from,Vec3 to,boolean low){
        int steps=Math.max(1,(int)Math.ceil(from.distanceTo(to)/.25));Vec3 prev=from;
        for(int i=1;i<=steps;i++){
            Vec3 p=from.lerp(to,i/(double)steps);
            if(!clear(low?shortBox(prev):tall(prev),prev,p)||!floor(p))return false;
            prev=p;
        }return true;
    }
    private boolean eligible(){return NightVision.applicable(mob)&&!mob.isInWaterOrBubble()&&!mob.isPassenger()
            &&!Clinch.busy(mob)&&!Sanctuary.inside(mob);}
    @Override public boolean canUse(){
        if(now()<retry||!eligible()||!mob.onGround()||mob.getPose()==Pose.CROUCHING)return false;
        retry=now()+6;
        Vec3 aim=SiegeGoal.intent(b,now()),here=mob.position();
        if(aim==null||Math.abs(aim.y-here.y)>1.4||aim.distanceToSqr(here)>144)return false;
        Vec3 towards=aim.subtract(here).multiply(1,0,1);
        if(towards.lengthSqr()<.6)return false;
        if(!NightVision.loaded(mob.level(),here.add(-4,0,-4),here.add(4,0,4)))return false;
        if(clear(tall(here),here,here.add(towards.normalize().scale(1.7))))return false;
        if(!b.context.siege.traverse(now()))return false;
        double best=Double.MAX_VALUE;
        for(Vec3 dir:new Vec3[]{new Vec3(1,0,0),new Vec3(-1,0,0),new Vec3(0,0,1),new Vec3(0,0,-1)}){
            double alignment=dir.dot(towards.normalize());if(alignment<.2)continue;
            for(int offset:new int[]{0,-1,1}){
                Vec3 aligned=dir.x!=0?new Vec3(here.x,here.y,Math.floor(here.z)+.5+offset)
                        :new Vec3(Math.floor(here.x)+.5+offset,here.y,here.z);
                if(aligned.distanceToSqr(here)>1.3*1.3||!walk(here,aligned,false))continue;
                // At least some standing collision must be present, yet the entire
                // shortened body and a continuous floor must fit the actual route.
                Vec3 end=aligned.add(dir.scale(2.6));
                if(clear(tall(aligned),aligned,end)||!walk(aligned,end,true))continue;
                double cost=aligned.distanceToSqr(here)+(1-alignment)*2;
                if(cost<best){best=cost;entry=aligned;exit=end;direction=dir;}
            }
        }return best<Double.MAX_VALUE;
    }
    private void crouch(){if(mob.getPose()!=Pose.CROUCHING){mob.setPose(Pose.CROUCHING);mob.refreshDimensions();}}
    void recover(){
        if(!eligible()||running)return;
        if(mob.getPose()!=Pose.CROUCHING && now()<nextRecover)return;
        nextRecover=now()+10;
        Vec3 here=mob.position();
        if(mob.getPose()==Pose.CROUCHING){
            Vec3 next=here.add(mob.getDeltaMovement().multiply(2,0,2));
            if(clear(tall(here),here,next)){mob.setPose(Pose.STANDING);mob.refreshDimensions();}
        }else if(!clear(tall(here),here,here)&&clear(shortBox(here),here,here))crouch();
    }
    @Override public void start(){running=true;entered=false;deadline=now()+36;mob.getNavigation().stop();}
    @Override public boolean canContinueToUse(){return running&&eligible()&&now()<deadline;}
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void tick(){
        if(now()==last)return;last=now();mob.getNavigation().stop();
        Vec3 here=mob.position(),toward=(entered?exit:entry).subtract(here).multiply(1,0,1);
        if(!entered&&toward.lengthSqr()<.0004){
            if(!walk(here,exit,true)){deadline=now();return;}
            crouch();entered=true;toward=exit.subtract(here).multiply(1,0,1);
        }
        if(entered&&toward.dot(direction)<=.06){deadline=now();mob.setDeltaMovement(0,mob.getDeltaMovement().y,0);return;}
        Vec3 step=toward.normalize().scale(Math.min(entered?.23:.17,toward.length()));
        if(!walk(here,here.add(step),entered)){deadline=now();return;}
        mob.getLookControl().setLookAt(here.x+direction.x*2,here.y+1.4,here.z+direction.z*2,60,35);
        mob.setDeltaMovement(step.x,mob.getDeltaMovement().y,step.z);mob.hasImpulse=true;
    }
    @Override public void stop(){running=false;retry=now()+8;recover();}
    boolean active(){return running;}
}
