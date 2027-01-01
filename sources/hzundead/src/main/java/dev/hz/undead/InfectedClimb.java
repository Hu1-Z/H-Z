package dev.hz.undead;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/** Bounded ledge/awning search: choose a walkable launch point at the side of the
 * actual obstruction, test a swept full-sized zombie body, then climb using motion.
 * Never move or teleport through a solid block. Ladders are a separate route. */
final class InfectedClimb extends Goal {
    private final NightThreat.Brain brain;
    private final Mob mob;
    private Vec3 stage,top,landing,known,progress;
    private record LadderRoute(Vec3 entry, Vec3 exit, double score){}
    private record Recent(Vec3 column, Vec3 aim, long until){}
    private final ArrayDeque<Recent> recent=new ArrayDeque<>();
    private Path approach;
    private long retry,deadline,last=Long.MIN_VALUE;
    private boolean active,crossing,ladder,exiting;
    private int stageCursor,ladderCursor,stalled;
    private static final int[][] SIDES={{1,0},{-1,0},{0,1},{0,-1},{1,1},{-1,1},{1,-1},{-1,-1}};
    InfectedClimb(NightThreat.Brain b){brain=b;mob=b.mob;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));}
    private long now(){return mob.level().getGameTime();}
    private boolean valid(){return ZombieVariant.is(mob)&&NightVision.applicable(mob)&&!mob.isPassenger()
            &&!mob.isInWaterOrBubble()&&!Clinch.busy(mob)&&!Sanctuary.inside(mob);}
    private boolean ladderAt(Vec3 p){BlockPos b=BlockPos.containing(p);return mob.level().hasChunkAt(b)&&mob.level().getBlockState(b).is(BlockTags.CLIMBABLE);}
    // Ivy, vines, ladders and the installed Immersive Weathering roots are all in
    // minecraft:climbable. A hand can reach the next patch across one small gap;
    // no sustained ascent without actual contact and a collision-checked exit.
    private boolean contact(Vec3 p){return ladderAt(p)||ladderAt(p.add(0,.95,0))||ladderAt(p.add(0,-.32,0));}
    private boolean recent(Vec3 column,Vec3 aim){
        recent.removeIf(r->r.until<=now());
        return recent.stream().anyMatch(r->r.column.subtract(column).horizontalDistanceSqr()<2.25&&column.y<=r.column.y+.75
                &&r.aim.distanceToSqr(aim)<12.25);
    }
    private boolean usefulExit(Vec3 here,Vec3 aim,Vec3 exit){
        if(exit.y<here.y+.60||exit.y>aim.y+.75||exit.distanceToSqr(aim)>=here.distanceToSqr(aim)-.60)return false;
        double h=exit.subtract(aim).horizontalDistance();
        // A different building at the player's elevation is not a destination.
        // Permit a nearby actual ledge route or an already walkable approach;
        // never just because the player happens to be higher than us.
        if(h<=4.6&&h<=here.subtract(aim).horizontalDistance()+.65){
            if(Traversal.groundedWalk(mob,exit,aim))return true;
            // A nearby target across a gap may be a valid next ledge leap. Reject
            // an obvious solid barrier instead of treating mere height as progress.
            double y=Math.max(exit.y,Math.min(aim.y,exit.y+3))+.05;
            Vec3 from=new Vec3(exit.x,y,exit.z),to=new Vec3(aim.x,y,aim.z);
            return Traversal.clear(mob,exit,from)&&Traversal.clear(mob,from,to);
        }
        return h<=16&&Math.abs(exit.y-aim.y)<.65&&Traversal.groundedWalk(mob,exit,aim);
    }
    private LadderRoute ladderRoute(Vec3 here,Vec3 aim,Vec3 entry){
        if(!contact(entry)||recent(entry,aim)||!Traversal.clear(mob,entry,entry))return null;
        LadderRoute best=null;
        // Examine a bounded column, not arbitrary height based on the target.
        // A route must remain in contact at quarter-block samples, and end on
        // real collision support beside the climber (window, landing or roof).
        double ceiling=Math.min(entry.y+16,aim.y+.85);
        Vec3 prev=entry;
        for(double y=entry.y+.25;y<=ceiling+.001;y+=.25){
            Vec3 up=new Vec3(entry.x,y,entry.z);
            if(!contact(up)||!Traversal.clear(mob,prev,up))break;
            prev=up;
            if(y<here.y+.45||Math.abs(y-Math.rint(y*2)/2)>.14)continue;
            for(int[] side:SIDES){
                Vec3 raw=up.add(side[0],0,side[1]);
                Vec3 exit=LedgePursuit.surface(mob,raw,y+.25,y-.25);
                if(exit==null||!usefulExit(here,aim,exit))continue;
                Vec3 raised=new Vec3(entry.x,exit.y+.035,entry.z);
                if(!contact(raised.add(0,-.08,0))||!Traversal.clear(mob,entry,raised)
                        ||!Traversal.clear(mob,raised,exit.add(0,.035,0)))continue;
                double score=exit.distanceToSqr(aim)+.30*here.distanceToSqr(entry)+.15*(exit.y-entry.y);
                if(best==null||score<best.score)best=new LadderRoute(entry,exit,score);
            }
        }
        return best;
    }
    private boolean chooseLadder(Vec3 here,Vec3 aim){
        var candidates=new ArrayList<LadderRoute>();
        if(!mob.onGround()){
            // Already on a vine: resume only that column, never drift to a
            // different column through air to begin another ascent.
            LadderRoute found=ladderRoute(here,aim,here);
            if(found!=null)candidates.add(found);
        }else{
            var entries=new ArrayList<Vec3>();
            for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++){
                Vec3 raw=Vec3.atBottomCenterOf(BlockPos.containing(here).offset(x,0,z));
                if(!contact(raw)&&!contact(raw.add(0,.5,0)))continue;
                Vec3 entry=LedgePursuit.surface(mob,raw,here.y+.65,here.y-.65);
                if(entry!=null&&!recent(entry,aim))entries.add(entry);
            }
            entries.sort(Comparator.comparingDouble(e->e.distanceToSqr(here)+.10*e.distanceToSqr(aim)));
            // At most four complete column scans per world access-query budget.
            // Keep the closest entry, and rotate the remaining ones over retries.
            if(!entries.isEmpty()){
                LadderRoute closest=ladderRoute(here,aim,entries.getFirst());
                if(closest!=null)candidates.add(closest);
                for(int i=0;i<Math.min(3,entries.size()-1);i++){
                    int n=1+Math.floorMod(ladderCursor++,entries.size()-1);
                    LadderRoute found=ladderRoute(here,aim,entries.get(n));
                    if(found!=null)candidates.add(found);
                }
            }
        }
        candidates.sort(Comparator.comparingDouble(LadderRoute::score));
        for(int i=0;i<Math.min(4,candidates.size());i++){
            LadderRoute found=candidates.get(i);
            Path path=null;
            if(here.distanceToSqr(found.entry)>.30&&!Traversal.groundedWalk(mob,here,found.entry)){
                if(!mob.onGround()||!brain.context.reservePath(now()))continue;
                path=mob.getNavigation().createPath(BlockPos.containing(found.entry),0);
                if(path==null||!path.canReach())continue;
            }
            stage=found.entry;landing=found.exit;top=new Vec3(stage.x,landing.y+.035,stage.z);
            approach=path;ladder=true;known=aim;return true;
        }
        return false;
    }
    private boolean route(Vec3 here,Vec3 aim,Vec3 start){
        // Vertical climb is bounded by the initial foot height, not by an arbitrary target roof.
        if(!Traversal.support(mob,start)||!Traversal.clear(mob,start,start)||contact(start)&&recent(start,aim))return false;
        Vec3 heading=aim.subtract(start).multiply(1,0,1);
        for(double rise=.75;rise<=3.001;rise+=.25){
            Vec3 up=start.add(0,rise,0);
            if(!Traversal.clear(mob,start,up))break;
            for(int[] side:SIDES){
                Vec3 d=new Vec3(side[0],0,side[1]).normalize();
                if(heading.lengthSqr()>1&&heading.normalize().dot(d)<-.15)continue;
                for(double span:new double[]{.85,1.35,1.75}){
                    Vec3 end=up.add(d.scale(span));
                    if(end.distanceToSqr(aim)>=start.distanceToSqr(aim)-.25)continue;
                    if(!Traversal.support(mob,end)||!Traversal.clear(mob,up,end))continue;
                    // Need a real climbable face: the lower body is obstructed at
                    // the landing's horizontal position. No air-only elevator.
                    if(Traversal.clear(mob,start,new Vec3(end.x,start.y,end.z)))continue;
                    stage=start;top=up;landing=end;return true;
                }
            }
        }
        return false;
    }
    @Override public boolean canUse(){
        if(now()<retry||!valid()||!mob.onGround()&&!mob.onClimbable()&&!contact(mob.position()))return false;
        retry=now()+14;active=false;ladder=false;approach=null;
        Vec3 aim=SiegeGoal.intent(brain,now()),here=mob.position();
        if(aim==null||aim.y<here.y+.75||here.distanceToSqr(aim)>28*28)return false;
        if(!brain.context.reserveAccess(now()))return false;
        var path=mob.getNavigation().getPath();
        if(mob.onGround()&&path!=null&&path.canReach()&&!mob.getNavigation().isDone()&&!mob.horizontalCollision
                &&Vec3.atBottomCenterOf(path.getTarget()).distanceToSqr(aim)<4)return false;
        if(chooseLadder(here,aim))return true;
        if(!mob.onGround()||here.distanceToSqr(aim)>24*24)return false;
        if(path!=null&&path.canReach()&&!mob.getNavigation().isDone()&&!mob.horizontalCollision)return false;
        // First try the actual foot position; if blocked by an overhang, test
        // both sides and further stage points rather than jumping into its underside.
        if(route(here,aim,here))return true;
        for(int i=0;i<6;i++){
            int n=stageCursor++%48;if(stageCursor>=48)stageCursor=0;
            double offset=(new double[]{1.1,2.1,3.0,4.25,6.0,8.0})[n/8];int[] side=SIDES[n%8];
            Vec3 raw=here.add(new Vec3(side[0],0,side[1]).normalize().scale(offset));
            Vec3 start=LedgePursuit.surface(mob,new Vec3(Math.floor(raw.x)+.5,raw.y,Math.floor(raw.z)+.5),here.y+.65,here.y-.65);
            if(start==null||!route(here,aim,start))continue;
            if(Traversal.groundedWalk(mob,here,start))return true;
            if(!brain.context.reservePath(now()))return false;
            approach=mob.getNavigation().createPath(BlockPos.containing(start),0);
            if(approach!=null&&approach.canReach())return true;
        }
        return false;
    }
    @Override public void start(){
        active=true;crossing=false;exiting=false;progress=mob.position();stalled=0;
        deadline=now()+(ladder?200:100);
        mob.getNavigation().stop();
        if(approach!=null&&!mob.getNavigation().moveTo(approach,1.0))active=false;
    }
    @Override public boolean canContinueToUse(){
        Vec3 aim=SiegeGoal.intent(brain,now());
        return active&&valid()&&now()<deadline&&aim!=null&&(!ladder||aim.distanceToSqr(known)<16&&aim.y>=landing.y-.75);
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void tick(){
        if(last==now())return;last=now();Vec3 p=mob.position();
        if(ladder){
            if(progress.distanceToSqr(p)<.0016)stalled++;else{stalled=0;progress=p;}
            if(stalled>18){active=false;return;}
        }
        if(!crossing){
            if(p.subtract(stage).horizontalDistance()>.12){
                if(approach!=null&&!mob.getNavigation().isDone())return;
                mob.getNavigation().stop();
                Vec3 d=stage.subtract(p).multiply(1,0,1);Vec3 step=d.normalize().scale(Math.min(.19,d.length()));
                if(!Traversal.clear(mob,p,p.add(step))||!Traversal.support(mob,p.add(step))){active=false;return;}
                mob.setDeltaMovement(step.x,mob.getDeltaMovement().y,step.z);mob.hasImpulse=true;return;
            }
            mob.getNavigation().stop();crossing=true;
        }
        Vec3 step;
        if(ladder){
            // Stay attached until the actual exit elevation, then step across
            // onto the roof/window sill. Finishing in mid-air is never success.
            if(!exiting&&p.y>=top.y-.055)exiting=true;
            if(!exiting){
                if(!contact(p)&&!contact(p.add(0,.12,0))){active=false;return;}
                Vec3 d=stage.subtract(p).multiply(1,0,1);
                d=d.scale(Math.min(.12/Math.max(.001,d.length()),1));
                step=d.add(0,Math.min(.23,top.y-p.y+.025),0);
            }else{
                Vec3 d=landing.subtract(p).multiply(1,0,1);
                if(d.length()<.13&&Math.abs(p.y-landing.y)<.15&&Traversal.support(mob,p)){
                    active=false;mob.setDeltaMovement(Vec3.ZERO);return;
                }
                // During the hand-off first regain the lip height if the body
                // slipped, then move sideways with a tiny height correction.
                if(p.y<landing.y+.015)step=new Vec3(0,Math.min(.23,top.y-p.y+.025),0);
                else step=d.normalize().scale(Math.min(.17,d.length())).add(0,Math.clamp(top.y-p.y,-.08,.085),0);
                if(!contact(p)&&!Traversal.support(mob,p)
                        &&(p.y<landing.y-.12||p.subtract(stage).horizontalDistance()>1.55)){active=false;return;}
                if(!Traversal.support(mob,landing)||!Traversal.clear(mob,landing,landing)){active=false;return;}
            }
        }else if(p.y<top.y-.045){
            step=new Vec3(0,Math.min(.31,top.y-p.y+.035),0);
        }else{
            Vec3 d=landing.subtract(p).multiply(1,0,1);
            if(d.length()<.10){active=false;mob.setDeltaMovement(Vec3.ZERO);return;}
            step=d.normalize().scale(Math.min(.24,d.length())).add(0,Math.clamp(top.y-p.y+.035,-.08,.12),0);
        }
        if(!Traversal.clear(mob,p,p.add(step))){active=false;return;}
        mob.getLookControl().setLookAt(landing.x,landing.y+.8,landing.z,55,35);
        mob.fallDistance=0;mob.setDeltaMovement(step);mob.hasImpulse=true;
    }
    @Override public void stop(){
        if(ladder&&stage!=null&&known!=null){
            // Prevent an immediate up/down cycle even if the exit was reached
            // but pursuit later returned to the foot of the same façade.
            recent.addLast(new Recent(stage,known,now()+160));
            while(recent.size()>6)recent.removeFirst();
        }
        active=false;retry=now()+20;mob.getNavigation().stop();
    }
}
