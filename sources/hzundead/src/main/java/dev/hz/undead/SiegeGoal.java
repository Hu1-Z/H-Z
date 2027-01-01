package dev.hz.undead;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

final class SiegeGoal extends Goal {
    private final NightThreat.Brain brain;
    private final Mob mob;
    private BlockPos block;
    private Vec3 contact,aim;
    private Path approach;
    private long retry,deadline,ready,last=Long.MIN_VALUE,detourRetry;
    private int failed;
    private Vec3 progressAt;
    private long progressSince;
    private boolean detour,running;
    private String status="idle";
    String diagnostic(){return status+(block==null?"":" @ "+block);}
    SiegeGoal(NightThreat.Brain b){brain=b;mob=b.mob;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));}
    private long now(){return mob.level().getGameTime();}
    static Vec3 intent(NightThreat.Brain b,long now){
        var m=b.mob;var t=m.getTarget();
        if(t!=null && t.isAlive() && m.canAttack(t) && !Sanctuary.inside(t)
                && NightVision.loaded(m.level(),m.position(),t.position()) && m.getSensing().hasLineOfSight(t))
            return t.position();
        // A door may block the first visual contact. A real recent sound or
        // group alarm is a confirmed location, not the hidden player's live position.
        if(b.active(now)&&b.kind!=null&&b.kind!=NightThreat.Kind.SCENT
                &&now-(b.kind==NightThreat.Kind.SIGHT?b.lastSight:b.rememberedAt)<=
                    (b.kind==NightThreat.Kind.SIGHT||b.kind==NightThreat.Kind.GROUP?400:160))
            return b.memory;
        return b.lastVisual!=null&&now-b.lastSight<=400?b.lastVisual:null;
    }
    private boolean eligible(ServerLevel l){
        return NightVision.applicable(mob) && now()>=brain.siegeRetry && !mob.isPassenger()
                && !mob.isInWaterOrBubble() && !Clinch.busy(mob) && !Sanctuary.inside(mob)
                && !(mob instanceof NightStalker s && (!s.hunting() || s.indoors() || s.low()));
    }
    private BlockHitResult ray(ServerLevel l,Vec3 from,Vec3 to){
        return l.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,mob));
    }
    private BlockPos hitBlock(ServerLevel l,BlockHitResult hit){
        if(hit.getType()!=HitResult.Type.BLOCK)return null;
        BlockPos p=Siege.canonical(l,hit.getBlockPos());
        String denied=Siege.denial(l,p);
        if(denied==null)return p;
        var state=l.getBlockState(p);
        if(state.getBlock() instanceof net.minecraft.world.level.block.DoorBlock)status=denied+" @ "+p;
        return null;
    }
    private boolean reach(ServerLevel l){
        if(contact==null)return false;
        for(Vec3 from:new Vec3[]{mob.getEyePosition(),mob.position().add(0,Math.min(.9,mob.getBbHeight()*.65),0)}){
            Vec3 delta=contact.subtract(from);
            if(delta.lengthSqr()>3.2*3.2||delta.lengthSqr()<.001)continue;
            if(block.equals(hitBlock(l,ray(l,from,contact.add(delta.normalize().scale(.12))))))return true;
        }return false;
    }
    @Override public boolean canUse(){
        if(!(mob.level() instanceof ServerLevel l) || now()<retry || !eligible(l) || !mob.onGround())return false;
        retry=now()+8;detour=false;status="probing";
        var target=mob.getTarget();
        if(target!=null && mob.isWithinMeleeAttackRange(target) && mob.getSensing().hasLineOfSight(target))return false;
        Vec3 known=intent(brain,now());
        if(known==null || known.distanceToSqr(mob.position())>24*24 || !Sanctuary.clear(l,mob.position(),known)){status="no recent accessible intent";return false;}
        var current=mob.getNavigation().getPath();
        Vec3 here=mob.position();
        if(progressAt==null||progressAt.distanceToSqr(here)>.20){progressAt=here;progressSince=now();}
        boolean stalled=now()-progressSince>=20;
        if(current!=null && current.canReach() && !mob.getNavigation().isDone() && !mob.horizontalCollision&&!stalled){status="reachable moving path";return false;}
        if(!brain.context.siege.probe(now()))return false;
        // Do not endlessly restart the same apparently reachable path into a
        // closed leaf. Inspect a real obstruction before the alternate-path probe.
        boolean grief=EventHooks.canEntityGrief(l,mob);
        if(!grief){status="mobGriefing / NeoForge grief hook denied";brain.context.siege.deniedGrief++;}
        Vec3 from=mob.position().add(0,Math.min(1.2,mob.getBbHeight()*.75),0);
        Vec3 horizontal=known.subtract(mob.position()).multiply(1,0,1);
        if(horizontal.lengthSqr()<.25)return false;
        Vec3 d=horizontal.normalize(),side=new Vec3(-d.z,0,d.x);
        double length=Math.min(5.3,horizontal.length());
        if(!NightVision.loaded(l,from.add(-6,0,-6),from.add(6,0,6)))return false;
        BlockHitResult best=null;BlockPos selected=null;double score=Double.MAX_VALUE;
        // Look along the last known approach and beside it, including panes and door tops.
        if(grief)for(double offset:new double[]{0,-1,1,-2.5,2.5})for(double y:new double[]{.55,1.35}){
            Vec3 end=mob.position().add(d.scale(length)).add(side.scale(offset)).add(0,y,0);
            var hit=ray(l,from,end);
            BlockPos pos=hitBlock(l,hit);
            if(pos==null)continue;
            double value=from.distanceToSqr(hit.getLocation())+Math.abs(offset)*2;
            if(value<score){score=value;best=hit;selected=pos;}
        }
        if(grief&&selected==null){
            // Door cells contain a thin off-center collision plane. A ray to
            // the block CENTER may stop before the actual door. Aim at actual
            // collision boxes of each closed leaf/half and extend past the face.
            BlockPos origin=BlockPos.containing(here);
            for(BlockPos b:BlockPos.betweenClosed(origin.offset(-3,-1,-3),origin.offset(3,2,3))){
                if(!l.hasChunkAt(b))continue;
                var state=l.getBlockState(b);
                if(!(state.getBlock() instanceof net.minecraft.world.level.block.DoorBlock))continue;
                BlockPos leaf=Siege.canonical(l,b);
                String denial=Siege.denial(l,leaf);
                if(denial!=null){if(!state.getValue(net.minecraft.world.level.block.DoorBlock.OPEN))status=denial+" @ "+leaf;continue;}
                for(var box:state.getCollisionShape(l,b,net.minecraft.world.phys.shapes.CollisionContext.of(mob)).toAabbs()){
                    Vec3 dest=box.getCenter().add(b.getX(),b.getY(),b.getZ());
                    if(dest.subtract(here).dot(d)<.08||dest.distanceToSqr(from)>5.6*5.6)continue;
                    Vec3 delta=dest.subtract(from);
                    BlockHitResult hit=ray(l,from,dest.add(delta.normalize().scale(.18)));
                    if(!leaf.equals(hitBlock(l,hit)))continue;
                    double value=from.distanceToSqr(hit.getLocation());
                    if(value<score){score=value;best=hit;selected=leaf.immutable();}
                }
            }
        }
        if(selected==null){
            // Bounded lateral detour probes for an unbreakable wall. Do not select
            // arbitrary terrain or chase a hidden player's current location.
            if(now()<detourRetry)return false;
            detourRetry=now()+45;
            if(brain.context.reservePath(now())){
                Path alternative=mob.getNavigation().createPath(BlockPos.containing(known),0);
                if(alternative!=null&&alternative.canReach()&&alternative.getNodeCount()>1){
                    block=BlockPos.containing(known);contact=known;aim=known;approach=alternative;detour=true;status="alternate path";return true;
                }
            }
            for(int sign:new int[]{-1,1}){
                if(!brain.context.reservePath(now()))break;
                Vec3 flank=here.add(side.scale(3.0*sign)).add(d.scale(1.0));
                if(!NightVision.loaded(l,here,flank)||!Sanctuary.clear(l,here,flank))continue;
                Path path=mob.getNavigation().createPath(BlockPos.containing(flank),0);
                if(path!=null&&path.canReach()&&path.getNodeCount()>1){
                    block=BlockPos.containing(flank);contact=flank;aim=known;approach=path;detour=true;
                    return true;
                }
            }
            return false;
        }
        block=selected;contact=best.getLocation();aim=known;approach=null;status="closed wooden door/glass selected";
        if(reach(l)){status="contact reachable";return true;}
        if(!brain.context.reservePath(now()))return false;
        var facing=best.getDirection();
        BlockPos stand=block.relative(facing);
        // For upper panes, stand at the nearest walkable foot height.
        BlockPos feet=BlockPos.containing(new Vec3(stand.getX()+.5,mob.getY(),stand.getZ()+.5));
        if(Sanctuary.inside(l,feet)||!Sanctuary.clear(l,mob.position(),Vec3.atCenterOf(feet)))return false;
        approach=mob.getNavigation().createPath(feet,0);
        return approach!=null && approach.canReach();
    }
    @Override public void start(){
        running=true;deadline=now()+140;failed=0;ready=now();progressAt=mob.position();progressSince=now();
        if(approach!=null)mob.getNavigation().moveTo(approach,1.12);else mob.getNavigation().stop();
    }
    @Override public boolean canContinueToUse(){
        if(!(mob.level() instanceof ServerLevel l) || now()>=deadline || failed>=3 || block==null || !eligible(l)
                || !detour && (!Siege.permitted(l,block) || !EventHooks.canEntityGrief(l,mob)))return false;
        if(detour && mob.getNavigation().isDone())return false;
        Vec3 known=intent(brain,now());
        return known!=null && known.distanceToSqr(aim)<=36 && Sanctuary.clear(l,mob.position(),known);
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void tick(){
        if(last==now() || !(mob.level() instanceof ServerLevel l))return;
        last=now();
        if(!canContinueToUse()){deadline=now();return;}
        if(detour){
            if(progressAt.distanceToSqr(mob.position())>.20){progressAt=mob.position();progressSince=now();}
            else if(now()-progressSince>=22){detourRetry=now()+50;deadline=now();}
            return;
        }
        if(!reach(l)){
            if(approach==null || mob.getNavigation().isDone())deadline=now();
            return;
        }
        mob.getNavigation().stop();approach=null;
        mob.getLookControl().setLookAt(contact.x,contact.y,contact.z,70,45);
        if(now()<ready)return;
        ready=now()+(ZombieVariant.is(mob)?8:brain.role==EliteRules.Mutant.SPLIT?7:brain.role==EliteRules.Mutant.BRUTE?13:12);
        if(brain.context.siege.hit(l,mob,block,ZombieVariant.is(mob)&&l.getBlockState(block).is(net.minecraft.tags.BlockTags.WOODEN_DOORS)?2:SiegeRules.strength(brain.role,mob instanceof NightStalker),now())){
            failed=0;status="striking";mob.swing(InteractionHand.MAIN_HAND);
            if(mob instanceof NightStalker s)s.strike();
            else if(brain.role!=null)l.broadcastEntityEvent(mob,brain.role==EliteRules.Mutant.BRUTE?CombatMath.RAM:
                    brain.role==EliteRules.Mutant.MUTANT_BRUTE?CombatMath.SWEEP:CombatMath.LEFT);
        }else {failed++;status="strike denied: "+Siege.denial(l,block);}
    }
    @Override public void stop(){running=false;mob.getNavigation().stop();retry=now()+10;block=null;contact=aim=null;approach=null;detour=false;}
    boolean active(){return running && block!=null && now()<deadline;}
}
