package dev.hz.undead;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/** Find and commit to a real alternate entrance, separately from combat leaps or normal navigation. */
final class StalkerAccess extends Goal {
    private final NightStalker mob;
    private StalkerAccessGeometry.Portal route;
    private Vec3 anchor,roofAnchor,rejected,known;
    private int groundCursor,roofCursor;
    private boolean escape,active,crossing,complete;
    private long retry,expires,deadline,last=Long.MIN_VALUE,avoidUntil;
    private Path path;
    StalkerAccess(NightStalker mob){
        this.mob=mob;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));
    }
    boolean running(){return active;}
    boolean pending(){return route!=null&&now()<expires;}
    private long now(){return mob.level().getGameTime();}
    private boolean eligible(){
        return mob.isAlive()&&!mob.isNoAi()&&!mob.isPassenger()&&!mob.isInWaterOrBubble()&&!Clinch.busy(mob)
                && !Sanctuary.inside(mob) && (mob.accessSeeking() || mob.hunting()&&!mob.indoors());
    }
    private Vec3 huntAim(){
        var b=mob.budget.brains.get(mob.getUUID());if(b==null)return null;
        Vec3 point=SiegeGoal.intent(b,now());
        if(point!=null)return point;
        if(b.lastVisual!=null&&now()-b.lastSight<=400)return b.lastVisual;
        return b.active(now())&&now()-b.rememberedAt<=180?b.memory:null;
    }
    Vec3 ledgeHint(){
        return pending() && !escape && mob.hunting() && route.roof() && route.entry().y>mob.getY()+1.05
                ? route.entry():null;
    }
    private boolean validMode(){
        return eligible()&&(escape?mob.accessSeeking():mob.hunting()&&!mob.indoors());
    }
    private boolean refused(StalkerAccessGeometry.Portal p){
        return rejected!=null&&now()<avoidUntil&&rejected.distanceToSqr(p.entry())<.4;
    }
    private boolean helps(StalkerAccessGeometry.Portal p,Vec3 aim){
        if(refused(p)||p.entry().distanceToSqr(mob.position())>100)return false;
        if(escape){
            // A crawl is not itself a safe resting place. Check the room beyond it.
            Vec3 dir=p.exit().subtract(p.entry()).multiply(1,0,1).normalize();
            Vec3 previous=p.exit(),side=new Vec3(-dir.z,0,dir.x);
            for(int i=0;i<6;i++){
                Vec3 probe=p.exit().add(dir.scale(i));
                if(i>0&&!Traversal.groundedWalk(mob,previous,probe))break;
                if(mob.accessShelter(probe))return true;
                for(int offset:new int[]{1,-1,2,-2}){
                    Vec3 around=probe.add(side.scale(offset));
                    if(mob.accessShelter(around)&&Traversal.groundedWalk(mob,probe,around))return true;
                }
                previous=probe;
            }
            return false;
        }
        return aim!=null&&p.exit().distanceToSqr(aim)<p.entry().distanceToSqr(aim)-.5
                &&p.exit().distanceToSqr(aim)<49;
    }
    private StalkerAccessGeometry.Portal scan(Vec3 aim){
        Vec3 here=mob.position();
        if(anchor==null||anchor.distanceToSqr(here)>4){groundCursor=0;anchor=here;}
        if(roofAnchor==null||aim!=null&&roofAnchor.distanceToSqr(aim)>4){roofCursor=0;roofAnchor=aim;}
        StalkerAccessGeometry.Portal best=null;double cost=Double.MAX_VALUE;
        // A rotating, dense local scan; never require alignment with the remembered target.
        for(int i=0;i<24;i++){
            var c=StalkerRules.COLUMNS.get(groundCursor++);
            if(c.distance2()>36){groundCursor=0;break;}
            Vec3 p=new Vec3(Math.floor(anchor.x)+.5+c.x(),here.y,Math.floor(anchor.z)+.5+c.z());
            if(p.distanceToSqr(here)>42)continue;
            Vec3 floor=StalkerAccessGeometry.mouth(mob,p);
            if(floor==null)continue;
            for(Vec3 dir:StalkerAccessGeometry.DIRECTIONS){
                var portal=StalkerAccessGeometry.ground(mob,floor,dir);
                if(portal==null||!helps(portal,aim))continue;
                double d=portal.entry().distanceToSqr(here)+(escape?0:.35*portal.exit().distanceToSqr(aim));
                if(d<cost){best=portal;cost=d;}
            }
        }
        if(best!=null||escape||aim==null||here.distanceToSqr(aim)>144)return best;
        // Roof entries are sought in the neighborhood of a confirmed sighting or sound,
        // never by reading a hidden player's current location.
        for(int i=0;i<16;i++){
            var c=StalkerRules.COLUMNS.get(roofCursor++);
            if(c.distance2()>16){roofCursor=0;break;}
            Vec3 p=new Vec3(Math.floor(roofAnchor.x)+.5+c.x(),aim.y,Math.floor(roofAnchor.z)+.5+c.z());
            var portal=StalkerAccessGeometry.roof(mob,p,aim);
            if(portal==null||refused(portal)||portal.entry().distanceToSqr(here)>144||portal.entry().y-here.y>12)continue;
            double d=portal.entry().distanceToSqr(here)+portal.exit().distanceToSqr(aim);
            if(d<cost){best=portal;cost=d;}
        }
        return best;
    }
    private void abandon(){
        if(route!=null){rejected=route.entry();avoidUntil=now()+80;}
        route=null;path=null;retry=now()+8;
    }
    @Override public boolean canUse(){
        if(now()<retry||mob.budget==null||!eligible()||mob.low()||!mob.onGround())return false;
        retry=now()+4;
        if(route!=null&&(!validMode()||now()>=expires))abandon();
        if(route!=null&&!escape&&mob.getTarget()!=null&&mob.canClaw(mob.getTarget())){abandon();return false;}
        if(route==null){
            escape=mob.accessSeeking();
            Vec3 aim=escape?null:huntAim();
            if(!escape){
                if(aim==null||mob.position().distanceToSqr(aim)>144)return false;
                var target=mob.getTarget();
                if(target!=null&&mob.canClaw(target))return false;
                var ordinary=mob.getNavigation().getPath();
                if(ordinary!=null&&ordinary.canReach()&&!mob.getNavigation().isDone()&&!mob.horizontalCollision
                        && Vec3.atBottomCenterOf(ordinary.getTarget()).distanceToSqr(aim)<4)return false;
                if(Math.abs(aim.y-mob.getY())<.18 && Traversal.clear(mob,mob.position(),aim))return false;
                // Keep direct upward pursuit on the original ledge/climb logic.
                if(aim.y-mob.getY()>1.1)return false;
            }
            if(!mob.budget.reserveAccess(now()))return false;
            route=scan(aim);known=aim;
            if(route==null)return false;
            expires=now()+180;
        }
        if(!escape&&known!=null){
            Vec3 aim=huntAim();
            if(aim!=null&&aim.distanceToSqr(known)>25){abandon();return false;}
        }
        if(route.roof()&&route.entry().y>mob.getY()+1.05)return false; // ledge goal owns movement
        path=null;
        if(mob.position().distanceToSqr(route.entry())<.025||Traversal.groundedWalk(mob,mob.position(),route.entry()))return true;
        if(!mob.budget.reservePath(now()))return false;
        path=mob.getNavigation().createPath(BlockPos.containing(route.entry()),0);
        if(path==null||!path.canReach()){abandon();return false;}
        return true;
    }
    @Override public void start(){
        active=true;crossing=complete=false;deadline=now()+90;mob.getNavigation().stop();
        if(path!=null&&!mob.getNavigation().moveTo(path,escape?1.55:1.32))deadline=now();
        mob.leapStatus=route.roof()?"ищет вход через крышу":"ищет низкий вход";
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public boolean canContinueToUse(){return active&&!complete&&validMode()&&route!=null&&now()<deadline
                && (crossing||escape||mob.getTarget()==null||!mob.canClaw(mob.getTarget()));}
    private void motion(Vec3 target,double speed){
        Vec3 d=target.subtract(mob.position()).multiply(1,0,1);
        Vec3 v=d.normalize().scale(Math.min(speed,d.length()));
        mob.setDeltaMovement(v.x,mob.getDeltaMovement().y,v.z);mob.hasImpulse=true;
    }
    @Override public void tick(){
        if(last==now())return;last=now();
        Vec3 here=mob.position();
        if(!crossing){
            Vec3 entry=route.entry();
            if(Math.abs(here.y-entry.y)<.22&&here.subtract(entry).horizontalDistance()<.045){
                // Stop at the precise center before the synchronized crawl pose.
                mob.getNavigation().stop();mob.setDeltaMovement(0,mob.getDeltaMovement().y,0);
                if(!StalkerAccessGeometry.clear(mob,here,entry,true)){deadline=now();return;}
                mob.setPose(Pose.SWIMMING);mob.refreshDimensions();crossing=true;
                deadline=now()+55;
                mob.leapStatus=route.roof()?"спуск через пролом":"проходит низкий вход";
                return;
            }
            if(path!=null&&here.distanceToSqr(entry)>.9){
                if(mob.getNavigation().isDone())deadline=now();
                return;
            }
            mob.getNavigation().stop();path=null;
            Vec3 delta=entry.subtract(here).multiply(1,0,1);
            Vec3 next=here.add(delta.normalize().scale(Math.min(.22,delta.length())));
            if(!mob.onGround()||!Traversal.groundedWalk(mob,here,next)){deadline=now();return;}
            motion(entry,.22);return;
        }
        if(route.roof()){
            Vec3 shaft=route.shaft(),exit=route.exit();
            if(here.y<=exit.y+.12 && here.subtract(exit).horizontalDistance()<.18 && mob.onGround()){
                complete=true;return;
            }
            Vec3 delta=shaft.subtract(here).multiply(1,0,1);
            Vec3 next=here.add(delta.normalize().scale(Math.min(.18,delta.length())));
            // Natural gravity lowers the body after the lip. Center it over the hole.
            if(!StalkerAccessGeometry.clear(mob,here,next,true)){deadline=now();return;}
            motion(shaft,.18);
            return;
        }
        Vec3 exit=route.exit();
        if(here.subtract(exit).horizontalDistance()<.055 && Math.abs(here.y-exit.y)<.24){complete=true;return;}
        Vec3 delta=exit.subtract(here).multiply(1,0,1);
        Vec3 next=here.add(delta.normalize().scale(Math.min(.28,delta.length())));
        if(!StalkerAccessGeometry.walk(mob,here,next,true)){deadline=now();return;}
        mob.getLookControl().setLookAt(exit.x,exit.y+.55,exit.z,65,35);
        motion(exit,.28);
    }
    @Override public void stop(){
        active=false;mob.getNavigation().stop();
        if(mob.onGround())mob.setDeltaMovement(0,mob.getDeltaMovement().y,0);
        mob.riseIfClear();
        if(complete){
            mob.leapStatus=route.roof()?"проник через крышу":"низкий вход пройден";
            if(escape)mob.accessPassed(now());
            route=null;path=null;retry=now()+18;
        }else abandon();
    }
}
