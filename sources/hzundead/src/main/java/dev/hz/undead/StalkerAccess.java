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
    private Vec3 roofAnchor,rejected,known,shelter,selectedShelter;
    private int groundCursor,nearCursor,hintCursor,roofCursor;
    private static final java.util.List<StalkerRules.Column> DENSE=StalkerRules.COLUMNS.stream()
            .sorted(java.util.Comparator.comparingInt(StalkerRules.Column::distance2)).toList();
    private boolean escape,active,crossing,complete,atLip,entered;
    private long retry,expires,deadline,last=Long.MIN_VALUE,avoidUntil;
    private Path path;
    StalkerAccess(NightStalker mob){
        this.mob=mob;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));
    }
    boolean running(){return active;}
    boolean pending(){return route!=null&&now()<expires;}
    boolean climbPending(){return pending()&&route.raised();}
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
        selectedShelter=null;
        if(refused(p)||!StalkerRules.withinRadius(p.entry().distanceToSqr(mob.position())))return false;
        if(escape){
            // Search beyond the lit threshold, along physically traversable floor.
            // A large hall may only become dark 8–12 blocks past its entrance.
            Vec3 dir=p.exit().subtract(p.entry()).multiply(1,0,1).normalize();
            Vec3 previous=p.exit(),side=new Vec3(-dir.z,0,dir.x);
            for(int i=0;i<=16;i++){
                Vec3 probe=roomFloor(p.exit().add(dir.scale(i)),previous.y);
                if(probe==null||i>0&&!StalkerAccessGeometry.walk(mob,previous,probe,false))break;
                if(mob.accessShelter(probe)){selectedShelter=probe;return true;}
                for(int sign:new int[]{1,-1}){
                    Vec3 turn=probe;
                    for(int offset=1;offset<=4;offset++){
                        Vec3 around=roomFloor(probe.add(side.scale(sign*offset)),turn.y);
                        if(around==null||!StalkerAccessGeometry.walk(mob,turn,around,false))break;
                        if(mob.accessShelter(around)){selectedShelter=around;return true;}
                        turn=around;
                    }
                }
                previous=probe;
            }
            return false;
        }
        return aim!=null&&p.exit().distanceToSqr(aim)<p.entry().distanceToSqr(aim)-.5
                &&p.exit().distanceToSqr(aim)<64;
    }
    private Vec3 roomFloor(Vec3 p,double y){
        Vec3 floor=StalkerAccessGeometry.surface(mob,p.x,p.z,y+.17,y-.17);
        return floor!=null&&StalkerAccessGeometry.clear(mob,floor,floor,false)?floor:null;
    }
    private StalkerAccessGeometry.Portal scan(Vec3 aim){
        Vec3 here=mob.position();
        if(roofAnchor==null||aim!=null&&roofAnchor.distanceToSqr(aim)>4){roofCursor=0;roofAnchor=aim;}
        StalkerAccessGeometry.Portal best=null;double cost=Double.MAX_VALUE;
        // Always revisit immediate entrances, but never restart the outer sweep
        // when a fast scouting leg moves by two blocks. Translate with the mob.
        // On failed standing paths, also inspect around the real cover hint.
        Vec3 hint=escape?mob.accessCoverHint():null;
        for(int i=0;i<48;i++){
            boolean near=i<16,aroundHint=hint!=null&&i>=32;
            int index=near?nearCursor++:aroundHint?hintCursor++:groundCursor++;
            if(nearCursor>=49)nearCursor=0;
            if(groundCursor>=DENSE.size())groundCursor=0;
            if(hintCursor>=DENSE.size())hintCursor=0;
            var c=DENSE.get(index);
            if(!escape&&c.distance2()>100){groundCursor=0;continue;}
            if(aroundHint&&c.distance2()>225){hintCursor=0;continue;}
            Vec3 base=aroundHint?hint:here;
            Vec3 p=new Vec3(Math.floor(base.x)+.5,here.y,Math.floor(base.z)+.5).add(c.x(),0,c.z());
            double distance=p.distanceToSqr(here);
            if(!StalkerRules.withinRadius(distance)||!NightVision.loaded(mob.level(),here,p))continue;
            // Ground openings can be anywhere in the 32-block cover radius.
            // Raised sills are checked nearby, not on all distant columns.
            for(double height:distance<=64?new double[]{0,1,2,3}:new double[]{0}){
                Vec3 probe=p.add(0,height,0);
                Vec3 floor=height==0?StalkerAccessGeometry.mouth(mob,probe):
                    StalkerAccessGeometry.surface(mob,probe.x,probe.z,probe.y+.38,probe.y-.38);
                if(floor==null||height>0&&!StalkerAccessGeometry.clear(mob,floor,floor,true))continue;
                for(Vec3 dir:StalkerAccessGeometry.DIRECTIONS){
                    var portal=height==0?StalkerAccessGeometry.ground(mob,floor,dir):StalkerAccessGeometry.raised(mob,floor,dir);
                    if(portal==null||!helps(portal,aim))continue;
                    double d=portal.entry().distanceToSqr(here)+(escape?.15*portal.exit().distanceToSqr(selectedShelter):.35*portal.exit().distanceToSqr(aim));
                    if(d<cost){best=portal;cost=d;shelter=selectedShelter;}
                }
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
        route=null;path=null;shelter=null;retry=now()+8;
    }
    private boolean alreadyFighting(){
        return mob.getTarget()!=null&&mob.canClaw(mob.getTarget())
                && Traversal.clear(mob,mob.position(),mob.getTarget().position());
    }
    @Override public boolean canUse(){
        if(now()<retry||mob.budget==null||!eligible()||mob.low()||!mob.onGround())return false;
        retry=now()+4;
        if(route!=null&&(!validMode()||now()>=expires))abandon();
        if(route!=null&&!escape&&alreadyFighting()){abandon();return false;}
        if(route==null){
            escape=mob.accessSeeking();
            Vec3 aim=escape?null:huntAim();
            if(!escape){
                if(aim==null||mob.position().distanceToSqr(aim)>144)return false;
                if(alreadyFighting())return false;
                var ordinary=mob.getNavigation().getPath();
                if(ordinary!=null&&ordinary.canReach()&&!mob.getNavigation().isDone()&&!mob.horizontalCollision
                        && Vec3.atBottomCenterOf(ordinary.getTarget()).distanceToSqr(aim)<4)return false;
                if(Math.abs(aim.y-mob.getY())<.18 && Traversal.clear(mob,mob.position(),aim))return false;
                // Raised apertures are now considered even when the target is above us.
            }
            if(!mob.budget.reserveAccess(now()))return false;
            shelter=null;route=scan(aim);known=aim;
            if(route==null)return false;
            expires=now()+180;
        }
        if(!escape&&known!=null){
            Vec3 aim=huntAim();
            if(aim!=null&&aim.distanceToSqr(known)>25){abandon();return false;}
        }
        if(route.roof()&&route.entry().y>mob.getY()+1.05)return false; // ledge goal owns movement
        path=null;
        if(mob.position().distanceToSqr(route.entry())<.025||approachWalk(mob.position(),route.entry()))return true;
        if(!mob.budget.reservePath(now()))return false;
        path=mob.getNavigation().createPath(BlockPos.containing(route.entry()),0);
        if(path==null||!path.canReach()){abandon();return false;}
        return true;
    }
    @Override public void start(){
        active=true;crossing=complete=atLip=entered=false;deadline=now()+160;mob.getNavigation().stop();
        if(path!=null&&!mob.getNavigation().moveTo(path,escape?1.55:1.32))deadline=now();
        mob.leapStatus=route.roof()?"ищет вход через крышу":route.raised()?"подход к окну":"ищет низкий вход";
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public boolean canContinueToUse(){return active&&!complete&&validMode()&&route!=null&&now()<deadline
                && (crossing||escape||!alreadyFighting());}
    private boolean approachWalk(Vec3 from,Vec3 to){
        return Traversal.groundedWalk(mob,from,to) || (mob.getPose()==Pose.CROUCHING && StalkerAccessGeometry.walk(mob,from,to,false));
    }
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
                mob.leapStatus=route.roof()?"спуск через пролом":route.raised()?"лезет к окну":"проходит низкий вход";
                return;
            }
            if(path!=null&&here.distanceToSqr(entry)>.9){
                if(mob.getNavigation().isDone())deadline=now();
                return;
            }
            mob.getNavigation().stop();path=null;
            Vec3 delta=entry.subtract(here).multiply(1,0,1);
            Vec3 next=here.add(delta.normalize().scale(Math.min(.22,delta.length())));
            if(!mob.onGround()||!approachWalk(here,next)){deadline=now();return;}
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
        if(route.raised()){
            Vec3 lip=route.lip(),inside=route.inside(),exit=route.exit();
            Vec3 dir=inside.subtract(lip).multiply(1,0,1).normalize();
            if(!atLip){
                double rise=lip.y-here.y;
                if(rise<=.045){atLip=true;mob.pose(NightStalker.NORMAL);}
                else{
                    Vec3 next=here.add(0,Math.min(.31,rise),0);
                    if(!StalkerAccessGeometry.wallContact(mob,here,dir)||!StalkerAccessGeometry.clear(mob,here,next,true)){deadline=now();return;}
                    mob.pose(NightStalker.CLIMB);
                    mob.fallDistance=0;
                    mob.getLookControl().setLookAt(lip.x+dir.x,lip.y+.55,lip.z+dir.z,65,50);
                    mob.setDeltaMovement(0,Math.min(.31,rise),0);mob.hasImpulse=true;return;
                }
            }
            if(here.subtract(inside).horizontalDistance()<.055)entered=true;
            if(entered){
                if(here.y<=exit.y+.12 && mob.onGround()){complete=true;return;}
                if(!StalkerAccessGeometry.clear(mob,here,exit,true)){deadline=now();return;}
                motion(inside,.10);return; // gravity, never teleport down to the interior floor
            }
            Vec3 delta=inside.subtract(here).multiply(1,0,1);
            Vec3 next=here.add(delta.normalize().scale(Math.min(.27,delta.length())));
            if(!StalkerAccessGeometry.clear(mob,here,next,true)){deadline=now();return;}
            // Hold the sill height only while crossing the opening. The last
            // horizontal step reaches the interior, where natural gravity takes over.
            Vec3 v=next.subtract(here);
            mob.setDeltaMovement(v.x,Math.clamp(lip.y-here.y,-.08,.12),v.z);
            mob.hasImpulse=true;mob.fallDistance=0;
            mob.getLookControl().setLookAt(inside.x,inside.y+.55,inside.z,65,35);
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
        if(route!=null&&route.raised())mob.pose(NightStalker.NORMAL);
        if(complete){
            mob.leapStatus=route.roof()?"проник через крышу":route.raised()?"пролез через окно":"низкий вход пройден";
            if(escape)mob.accessPassed(now(),shelter);
            route=null;path=null;shelter=null;retry=now()+18;
        }else abandon();
    }
}
