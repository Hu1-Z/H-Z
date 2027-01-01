package dev.hz.undead;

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
    private Vec3 stage,top,landing;
    private Path approach;
    private long retry,deadline,last=Long.MIN_VALUE;
    private boolean active,crossing,ladder;
    private int stageCursor;
    private static final int[][] SIDES={{1,0},{-1,0},{0,1},{0,-1},{1,1},{-1,1},{1,-1},{-1,-1}};
    InfectedClimb(NightThreat.Brain b){brain=b;mob=b.mob;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));}
    private long now(){return mob.level().getGameTime();}
    private boolean valid(){return ZombieVariant.is(mob)&&NightVision.applicable(mob)&&!mob.isPassenger()
            &&!mob.isInWaterOrBubble()&&!Clinch.busy(mob)&&!Sanctuary.inside(mob);}
    private boolean ladderAt(Vec3 p){BlockPos b=BlockPos.containing(p);return mob.level().hasChunkAt(b)&&mob.level().getBlockState(b).is(BlockTags.CLIMBABLE);}
    private boolean route(Vec3 here,Vec3 aim,Vec3 start){
        // Vertical climb is bounded by the initial foot height, not by an arbitrary target roof.
        if(!Traversal.support(mob,start)||!Traversal.clear(mob,start,start))return false;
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
        if(now()<retry||!valid()||!mob.onGround()&&!mob.onClimbable())return false;
        retry=now()+14;active=false;ladder=false;approach=null;
        Vec3 aim=SiegeGoal.intent(brain,now()),here=mob.position();
        if(aim==null||aim.y<here.y+.75||here.distanceToSqr(aim)>28*28)return false;
        if(!brain.context.reserveAccess(now()))return false;
        // Ladders may be taller than a free climb. Approach a real bottom or climb the ladder we're already on.
        for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++){
            var p=BlockPos.containing(here).offset(x,0,z);Vec3 a=Vec3.atBottomCenterOf(p);
            if(!ladderAt(a)||!ladderAt(a.add(0,1,0))||!Traversal.clear(mob,a,a)||!Sanctuary.clear(mob.level(),here,a))continue;
            if(here.distanceToSqr(a)>.30){
                if(!mob.onGround()||!brain.context.reservePath(now()))continue;
                approach=mob.getNavigation().createPath(p,0);
                if(approach==null||!approach.canReach())continue;
            }
            stage=a;top=new Vec3(a.x,Math.min(aim.y,here.y+16),a.z);landing=top;ladder=true;return true;
        }
        if(!mob.onGround()||here.distanceToSqr(aim)>24*24)return false;
        var path=mob.getNavigation().getPath();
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
        active=true;crossing=false;deadline=now()+(ladder?180:100);
        mob.getNavigation().stop();
        if(approach!=null&&!mob.getNavigation().moveTo(approach,1.0))active=false;
    }
    @Override public boolean canContinueToUse(){return active&&valid()&&now()<deadline&&SiegeGoal.intent(brain,now())!=null;}
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void tick(){
        if(last==now())return;last=now();Vec3 p=mob.position();
        if(!crossing){
            if(p.subtract(stage).horizontalDistance()>.12){
                if(approach!=null&&!mob.getNavigation().isDone())return;
                mob.getNavigation().stop();
                Vec3 d=stage.subtract(p).multiply(1,0,1);Vec3 step=d.normalize().scale(Math.min(.19,d.length()));
                if(!Traversal.clear(mob,p,p.add(step))||!ladder&&!Traversal.support(mob,p.add(step))){active=false;return;}
                mob.setDeltaMovement(step.x,mob.getDeltaMovement().y,step.z);mob.hasImpulse=true;return;
            }
            mob.getNavigation().stop();crossing=true;
        }
        Vec3 step;
        if(ladder){
            if(p.y>=top.y-.18||!ladderAt(p)&&!ladderAt(p.add(0,.35,0))){active=false;return;}
            Vec3 d=stage.subtract(p).multiply(1,0,1);d=d.scale(Math.min(.15/Math.max(.001,d.length()),1));
            step=d.add(0,.23,0);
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
    @Override public void stop(){active=false;retry=now()+20;mob.getNavigation().stop();}
}
