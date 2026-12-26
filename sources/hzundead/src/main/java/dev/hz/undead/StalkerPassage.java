package dev.hz.undead;

import java.util.EnumSet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Look for a short supported, straight passage. Never shrink to cross a solid wall. */
final class StalkerPassage extends Goal {
    private final NightStalker mob;
    private Vec3 heading,origin;
    private Vec3 entrance,exit;
    private long forget,lost,alignUntil;
    private boolean approach,reverse,visible,returningToCover;
    private double travel;
    private long retry,deadline,last=Long.MIN_VALUE;
    private boolean vault,active;
    boolean running() { return active; }
    StalkerPassage(NightStalker mob) {
        this.mob=mob;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));
    }
    private long now() { return mob.level().getGameTime(); }
    private boolean clear(AABB box) {
        return mob.level().getWorldBorder().isWithinBounds(box)
                && !mob.level().getBlockCollisions(mob,box).iterator().hasNext()
                && !mob.level().containsAnyLiquid(box);
    }
    private boolean floor(AABB box) {
        return mob.level().getBlockCollisions(mob,new AABB(box.minX,box.minY-.22,box.minZ,
                box.maxX,box.minY-.01,box.maxZ)).iterator().hasNext();
    }
    private Vec3 aim() {
        visible=false;
        if(mob.escaping())return mob.fleePoint();
        var b=mob.budget.brains.get(mob.getUUID());
        if (mob.getTarget() instanceof ServerPlayer p && NightVision.eligible(p) && p.level()==mob.level()
                && mob.distanceToSqr(p)<144 && NightVision.loaded(mob.level(),mob.position(),p.position())) {
            // A crouched view through the actual opening, without tracking a hidden player through blocks.
            var ray=new ClipContext(mob.position().add(0,.43,0),p.position().add(0,.4,0),
                    ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,mob);
            if (mob.getSensing().hasLineOfSight(p) || mob.level().clip(ray).getType()==HitResult.Type.MISS){
                visible=true;
                lost=now()+24;
                return p.position();
            }
        }
        return b!=null && b.kind==NightThreat.Kind.SIGHT && b.active(now()) ? b.memory : null;
    }
    private boolean local(){
        return NightVision.loaded(mob.level(),origin.add(-6,0,-6),origin.add(6,0,6));
    }
    // Recover even if a block changed, or a save/reload happened while crawling.
    private boolean unstick(){
        AABB low=NightStalker.LOW.makeBoundingBox(origin).deflate(.003);
        Pose exitPose=mob.escaping() && !EliteRules.darkHours(mob.level().getDayTime()) ? Pose.CROUCHING : Pose.STANDING;
        AABB tall=mob.getDefaultDimensions(exitPose).makeBoundingBox(origin).deflate(.005);
        for(int i=1;i<=CombatMath.LOW_TUNNEL_STEPS;i++)for(int j=0;j<4;j++){
            Vec3 dir=Vec3.directionFromRotation(0,90*j);
            Vec3 d=dir.scale(i*.32);
            if(clear(tall.move(d)) && clear(low.expandTowards(d)) && floor(low.move(d))){
                heading=dir;travel=i*.32;vault=false;reverse=true;return true;
            }
        }
        return false;
    }
    private boolean lineUp(){
        if(exit==null || Math.abs(mob.getY()-exit.y)>.38 || !local())return false;
        Vec3 to=exit.subtract(origin).multiply(1,0,1);
        if(to.lengthSqr()>.0025) {
            if(to.lengthSqr()>2.25 || !clear(mob.getBoundingBox().deflate(.005).expandTowards(to)))return false;
            mob.setDeltaMovement(to.normalize().scale(Math.min(.23,to.length())).add(0,mob.getDeltaMovement().y,0));
            mob.hasImpulse=true;
            return true;
        }
        heading=entrance.subtract(exit).multiply(1,0,1).normalize();
        if(!plan(mob.getBoundingBox().deflate(.005)) || vault)return false;
        approach=false;
        begin();
        return true;
    }
    @Override public boolean canUse() {
        if (now()<retry || mob.budget==null || !mob.onGround() || mob.isPassenger()
                || Clinch.busy(mob) || mob.isInWaterOrBubble()) return false;
        retry=now()+5;
        approach=reverse=false;
        origin=mob.position();
        if(mob.low())return local() && unstick();
        if(mob.indoors()||mob.accessClimb())return false;
        Vec3 goal=aim();
        if(exit!=null && now()>=forget)entrance=exit=null;
        if(exit!=null && now()>=lost && !visible && mob.position().distanceToSqr(exit)<24*24
                && (mob.hunting() || (goal!=null && goal.distanceToSqr(entrance)<goal.distanceToSqr(exit)))
                && NightVision.loaded(mob.level(),origin,exit)){
            if(origin.distanceToSqr(exit)>1.44 && !mob.budget.reservePath(now()))return false;
            returningToCover=mob.escaping();
            approach=reverse=true;
            return true;
        }
        if (goal==null || Math.abs(goal.y-mob.getY())>1.3) return false;
        Vec3 d=goal.subtract(mob.position()).multiply(1,0,1);
        if (d.lengthSqr()<.25) return false;
        heading=d.normalize();
        if (!local()) return false;
        AABB tall=mob.getBoundingBox().deflate(.005);
        if(clear(tall.expandTowards(heading.scale(1.38)))) return false;
        if(plan(tall))return true;
        // Aiming slightly across a corridor can catch its side jamb. Try the dominant axis.
        heading=Math.abs(d.x)>Math.abs(d.z) ? new Vec3(Math.signum(d.x),0,0) : new Vec3(0,0,Math.signum(d.z));
        return plan(tall);
    }
    private boolean plan(AABB tall) {
        AABB shortBox=NightStalker.LOW.makeBoundingBox(origin).deflate(.003);
        boolean entered=false;
        for(int i=1;i<=CombatMath.LOW_TUNNEL_STEPS;i++) {
            Vec3 step=heading.scale(i*.32);
            if(!clear(shortBox.expandTowards(step)) || !floor(shortBox.move(step))) {
                if(entered || i>4 || !clear(tall.move(0,1.08,0).expandTowards(heading.scale(1.7))))return false;
                var top=tall.move(heading.scale(i*.32+.36)).move(0,1,0);
                if(!clear(top) || !floor(top))return false;
                travel=i*.32+.82;
                vault=true;
                return true;
            }
            if(!clear(tall.move(step)))entered=true;
            else if(entered){ travel=i*.32; vault=false; return true; }
            if(i==5&&!entered)return false;
        }
        return false;
    }
    @Override public void start() {
        active=true;
        if(approach){
            alignUntil=now()+80;
            mob.getNavigation().stop();
            if(origin.distanceToSqr(exit)>1.44 && !mob.getNavigation().moveTo(exit.x,exit.y,exit.z,1.45))alignUntil=now();
        }else begin();
    }
    private void begin(){
        deadline=now()+(vault ? 11 : 19);
        mob.getNavigation().stop();
        if (vault) {
            mob.setDeltaMovement(heading.x*.31,.47,heading.z*.31);
            mob.setOnGround(false);
            mob.hasImpulse=true;
        } else {
            mob.setPose(Pose.SWIMMING);
            mob.refreshDimensions();
        }
    }
    @Override public boolean requiresUpdateEveryTick() { return true; }
    @Override public boolean canContinueToUse() {
        return mob.isAlive() && !mob.isInWaterOrBubble() && (approach ? now()<alignUntil :
                now()<deadline && mob.position().subtract(origin).dot(heading)<travel);
    }
    @Override public void tick() {
        if (last==now())return;
        last=now();
        if(approach){
            if(mob.escaping() || (mob.hunting() && mob.getTarget()!=null)){
                aim();
                if(visible || (mob.escaping() && mob.fleePoint()==null && !returningToCover)){alignUntil=now();return;}
            }
            origin=mob.position();
            if(origin.distanceToSqr(exit)>1.44){
                if(mob.getNavigation().isDone())alignUntil=now();
                return;
            }
            mob.getNavigation().stop();
            if(!lineUp())alignUntil=now();
            return;
        }
        mob.getLookControl().setLookAt(mob.getX()+heading.x,mob.getEyeY(),mob.getZ()+heading.z,65,35);
        double speed=vault?.32:.43;
        Vec3 forward=heading.scale(speed);
        AABB box=mob.getBoundingBox().deflate(.003);
        if(!NightVision.loaded(mob.level(),mob.position().add(-2,0,-2),mob.position().add(2,0,2))
                || (!vault && (!clear(box.expandTowards(forward)) || !floor(box.move(forward))))) {
            deadline=now();return;
        }
        mob.setDeltaMovement(forward.x,mob.getDeltaMovement().y,forward.z);
        mob.hasImpulse=true;
    }
    @Override public void stop() {
        active=false;
        retry=now()+10;
        if(approach){
            mob.getNavigation().stop();
            retry=now()+20;
            if(!visible)entrance=exit=null;
            return;
        }
        if(!vault){
            mob.riseIfClear();
            if(reverse){
                entrance=exit=null;retry=now()+24;
            }else if(!mob.low() && mob.position().subtract(origin).dot(heading)>=travel-.14){
                entrance=origin;
                exit=origin.add(heading.scale(travel));
                forget=now()+1200;
                lost=now()+32;
            }
        }
    }
}
