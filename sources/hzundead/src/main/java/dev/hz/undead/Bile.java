package dev.hz.undead;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import org.joml.Vector3f;

final class Bile {
    private static final DustParticleOptions FOAM = new DustParticleOptions(new Vector3f(.67f,.72f,.1f),1.25f);
    private static final Map<ServerLevel, ArrayDeque<Pool>> pools = new IdentityHashMap<>();
    private record Pool(Vec3 center, long expires, AcidPatch patch) {}

    static final class Spray extends Goal {
        private final PathfinderMob mob;
        private final NightThreat.Brain brain;
        private Vec3 direction;
        private BileArc.Attack attack=BileArc.Attack.NONE;
        private List<Vec3> trajectory=List.of();
        private int index;
        private long ready, end, next, probe, last=Long.MIN_VALUE;
        private boolean retreat;
        private net.minecraft.world.level.pathfinder.Path retreatPath;
        Spray(PathfinderMob mob,NightThreat.Brain brain) {
            this.mob=mob;this.brain=brain;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }
        private long now() { return mob.level().getGameTime(); }
        private boolean visible(ServerPlayer p) {
            return NightVision.eligible(p) && p.level() == mob.level() && mob.canAttack(p)
                    && NightVision.loaded(mob.level(),mob.position(),p.position()) && mob.getSensing().hasLineOfSight(p);
        }
        private boolean eligible(){return mob.isAlive()&&!mob.isNoAi()&&!Clinch.busy(mob)&&!Sanctuary.inside(mob);}
        private Vec3 aim(ServerPlayer p) {
            return p.getBoundingBox().getCenter().subtract(mob.getEyePosition()).normalize();
        }
        private List<Vec3> path(ServerLevel level,Vec3 from,Vec3 target,double lift){
            int steps=BileArc.steps(from.distanceTo(target),lift);
            var points=new ArrayList<Vec3>(steps+1);points.add(from);
            for(int i=1;i<=steps;i++){
                double t=i/(double)steps;
                Vec3 point=from.lerp(target,t).add(0,BileArc.lift(t,lift),0);
                if(!clear(level,mob,points.getLast(),point))return List.of();
                points.add(point);
            }
            return points;
        }
        private boolean retreat(ServerLevel level,ServerPlayer p){
            if(p==null||!visible(p)||mob.distanceToSqr(p)>36||!brain.context.reservePath(now()))return false;
            Vec3 here=mob.position(),away=here.subtract(p.position()).multiply(1,0,1).normalize();
            for(Vec3 v:new Vec3[]{away,new Vec3(-away.z,0,away.x),new Vec3(away.z,0,-away.x)}){
                Vec3 target=here.add(v.scale(4));
                if(!NightVision.loaded(level,here,target)||!Sanctuary.clear(level,here,target))continue;
                retreatPath=mob.getNavigation().createPath(BlockPos.containing(target),0);
                if(retreatPath!=null&&retreatPath.canReach()){retreat=true;return true;}
            }
            return false;
        }
        private boolean reposition(ServerLevel level,Vec3 target){
            Vec3 here=mob.position(),d=target.subtract(here).multiply(1,0,1).normalize();
            if(d.lengthSqr()<.01)d=new Vec3(1,0,0);
            Vec3 side=new Vec3(-d.z,0,d.x);
            for(Vec3 offset:new Vec3[]{side.scale(3),side.scale(-3),d.scale(-3.5)}){
                Vec3 pos=here.add(offset);
                if(!NightVision.loaded(level,here,pos)||!Traversal.support(mob,pos)||!Traversal.clear(mob,pos,pos)
                        ||!Sanctuary.clear(level,here,pos))continue;
                Vec3 mouth=mob.getEyePosition().add(offset),delta=target.subtract(mouth);
                if(!BileArc.lobAllowed(delta.horizontalDistance(),delta.y))continue;
                if(path(level,mouth,target,3.8).isEmpty()&&path(level,mouth,target,7.2).isEmpty())continue;
                if(!brain.context.reservePath(now()))return false;
                retreatPath=mob.getNavigation().createPath(BlockPos.containing(pos),0);
                if(retreatPath!=null&&retreatPath.canReach()){retreat=true;return true;}
            }
            return false;
        }
        @Override public boolean canUse() {
            if(now()<probe||!eligible()||!(mob.level() instanceof ServerLevel level))return false;
            probe=now()+8;retreat=false;trajectory=List.of();attack=BileArc.Attack.NONE;
            ServerPlayer p=mob.getTarget() instanceof ServerPlayer player?player:null;
            boolean seen=p!=null&&visible(p);
            if(now()<ready)return retreat(level,p);
            // Use a current visual lock or a fresh remembered/cooperative sighting.
            // Never use the live position of a player hidden behind opaque blocks.
            Vec3 target=seen?p.getBoundingBox().getCenter():null;
            if(target==null&&brain.active(now())&&now()-(brain.kind==NightThreat.Kind.SIGHT?brain.lastSight:brain.rememberedAt)<=120
                    &&(brain.kind==NightThreat.Kind.SIGHT||brain.kind==NightThreat.Kind.GROUP))
                target=brain.memory.add(0,.8,0);
            if(target==null)return false;
            Vec3 mouth=mob.getEyePosition(),delta=target.subtract(mouth);
            double horizontal=delta.horizontalDistance(),rise=delta.y;
            attack=BileArc.choose(horizontal,rise,seen);
            if(attack==BileArc.Attack.NONE)return false;
            if(attack==BileArc.Attack.SPRAY){direction=aim(p);return true;}
            if(!brain.context.reserveAccess(now()))return false;
            boolean lob=BileArc.lobAllowed(horizontal,rise)
                    &&(attack==BileArc.Attack.LOB||Math.abs(rise)>=2.5||players(level,target,2.4).size()>1);
            // A lob raises the path relative to the direct line, not relative to
            // the spitter's feet: elevated roofs and downhill targets both work.
            if(lob){
                for(double h:new double[]{2,3.8,5.6,7.2}){
                    trajectory=path(level,mouth,target,h);
                    if(!trajectory.isEmpty()){attack=BileArc.Attack.LOB;return true;}
                }
            }
            if(seen&&horizontal*horizontal+rise*rise<=18*18){
                trajectory=path(level,mouth,target,0);
                if(!trajectory.isEmpty()){attack=BileArc.Attack.DIRECT;return true;}
            }
            if(!lob&&BileArc.lobAllowed(horizontal,rise)){
                for(double h:new double[]{2,3.8,5.6,7.2}){
                    trajectory=path(level,mouth,target,h);
                    if(!trajectory.isEmpty()){attack=BileArc.Attack.LOB;return true;}
                }
            }
            return reposition(level,target)||retreat(level,p);
        }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public boolean canContinueToUse() {
            return eligible()&&now()<end&&(retreat?!mob.getNavigation().isDone():attack==BileArc.Attack.SPRAY||index<trajectory.size());
        }
        @Override public void start() {
            mob.getNavigation().stop();
            if(retreat){end=now()+32;if(!mob.getNavigation().moveTo(retreatPath,1.10))end=now();return;}
            ready=now()+CombatMath.BILE_REUSE;next=now();last=Long.MIN_VALUE;index=1;
            end=now()+(attack==BileArc.Attack.SPRAY?CombatMath.BILE_DURATION:trajectory.size()+6);
            byte event=attack==BileArc.Attack.SPRAY?CombatMath.VOMIT:
                    attack==BileArc.Attack.LOB?CombatMath.LOB_SPIT:CombatMath.DIRECT_SPIT;
            mob.level().broadcastEntityEvent(mob,event);
            mob.playSound(net.minecraft.sounds.SoundEvents.SLIME_SQUISH,1.45f,
                    attack==BileArc.Attack.LOB?.69f:.86f);
            if(attack==BileArc.Attack.SPRAY)mob.playSound(net.minecraft.sounds.SoundEvents.HONEY_BLOCK_SLIDE,1.15f,.78f);
            else mob.playSound(net.minecraft.sounds.SoundEvents.GENERIC_SPLASH,1.25f,attack==BileArc.Attack.LOB?.62f:1.04f);
        }
        @Override public void stop(){if(retreat)mob.getNavigation().stop();retreat=false;trajectory=List.of();}
        @Override public void tick() {
            if(last==now()||retreat||now()>=end||!(mob.level() instanceof ServerLevel level))return;
            last=now();
            if(attack!=BileArc.Attack.SPRAY){flight(level);return;}
            if(now()<next)return;
            int elapsed=(int)(now()-(end-CombatMath.BILE_DURATION));
            if(elapsed==3 || elapsed==15)mob.playSound(net.minecraft.sounds.SoundEvents.GENERIC_SPLASH,1.26f,elapsed==3?.74f:.91f);
            if(elapsed==24)mob.playSound(net.minecraft.sounds.SoundEvents.SLIME_BLOCK_BREAK,.9f,.63f);
            next=now()+3;
            // Keep the last heading if sight breaks. Do not follow a hidden player around a corner.
            if (mob.getTarget() instanceof ServerPlayer p && visible(p))
                direction=direction.lerp(aim(p),.23).normalize();
            Vec3 mouth=mob.getEyePosition(), tip=mouth.add(direction.scale(CombatMath.REACH));
            if (!NightVision.loaded(level,mouth,tip) || Sanctuary.inside(mob)) return;
            mob.getLookControl().setLookAt(tip.x,tip.y,tip.z,45,45);
            Vec3 hit=clip(level,mob,mouth,tip).getLocation();
            double length=mouth.distanceTo(hit);
            // Zero-count packets carry a velocity, giving the narrow core a forward spray.
            for (int i=0;i<3 && length>.4;i++) {
                Vec3 at=mouth.add(direction.scale(.14*i));
                level.sendParticles(ParticleTypes.SNEEZE,at.x,at.y,at.z,0,
                        direction.x,direction.y,direction.z,Math.min(.64+.08*i,length*.14));
            }
            for (double t=.25;t<length;t+=.63) {
                Vec3 at=mouth.add(direction.scale(t));
                double width=.04+t*.063;
                level.sendParticles(FOAM,at.x,at.y,at.z,4,width,width,width,.015);
                if (t>1) level.sendParticles(ParticleTypes.SNEEZE,at.x,at.y,at.z,1,width,width,width,.02);
            }
            for (ServerPlayer p : players(level,mouth,8)) {
                Vec3 target=p.getBoundingBox().getCenter(), delta=target.subtract(mouth);
                double along=delta.dot(direction);
                if (along<=length+.22 && CombatMath.inJet(along,delta.lengthSqr()-along*along)
                        && clear(level,mob,mouth,target)) Afflictions.splash(p,true);
            }
            // Sample the floor along the stream, never beyond its first solid impact.
            double dist=Math.max(0,length-.15);
            puddle(level,mob,mouth,mouth.add(direction.scale(dist)));
            if (length>2) puddle(level,mob,mouth,mouth.add(direction.scale(dist*.52)));

        }
        private void flight(ServerLevel level){
            if(index>=trajectory.size()){end=now();return;}
            Vec3 look=trajectory.get(Math.min(index+1,trajectory.size()-1));
            mob.getLookControl().setLookAt(look.x,look.y,look.z,55,50);
            for(int step=0;step<2&&index<trajectory.size();step++){
                Vec3 a=trajectory.get(index-1),b=trajectory.get(index++);
                if(!NightVision.loaded(level,a,b)||!Sanctuary.clear(level,a,b)){end=now();return;}
                var hit=clip(level,mob,a,b);
                Vec3 stop=hit.getLocation();
                level.sendParticles(FOAM,stop.x,stop.y,stop.z,attack==BileArc.Attack.LOB?5:3,.12,.12,.12,.025);
                level.sendParticles(ParticleTypes.SNEEZE,stop.x,stop.y,stop.z,2,.10,.10,.10,.03);
                // Sweep the actual visible leg before checking contact, not the old target position.
                for(ServerPlayer p:players(level,a,2.3)){
                    if(p.getBoundingBox().inflate(.18).clip(a,stop).isPresent()
                            &&clear(level,mob,a,p.getBoundingBox().getCenter())){
                        impact(level,p.getBoundingBox().getCenter());end=now();return;
                    }
                }
                if(hit.getType()==HitResult.Type.BLOCK){
                    Vec3 at=stop.add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(.07));
                    impact(level,at);end=now();return;
                }
                if(index>=trajectory.size()){impact(level,stop);end=now();return;}
            }
        }
        private void impact(ServerLevel level,Vec3 point){
            if(Sanctuary.inside(level,BlockPos.containing(point)))return;
            boolean lob=attack==BileArc.Attack.LOB;double radius=lob?2.45:1.05;
            level.sendParticles(FOAM,point.x,point.y,point.z,lob?22:9,.3,.2,.3,.06);
            level.sendParticles(ParticleTypes.SNEEZE,point.x,point.y,point.z,lob?10:4,.22,.15,.22,.04);
            for(ServerPlayer p:players(level,point,radius+1)){
                Vec3 center=p.getBoundingBox().getCenter();
                if(center.distanceToSqr(point)<=radius*radius&&clear(level,mob,point,center))Afflictions.splash(p,true);
            }
            // Existing puddle factory, lifetime, snow surface and global pool cap.
            puddle(level,mob,point,point);
            if(lob)for(int i=0;i<5;i++){
                double angle=i*Math.PI*2/5;
                puddle(level,mob,point,point.add(Math.cos(angle)*1.8,0,Math.sin(angle)*1.8));
            }
        }
    }

    private static List<ServerPlayer> players(ServerLevel level, Vec3 point, double radius) {
        return level.getEntitiesOfClass(ServerPlayer.class,new AABB(point,point).inflate(radius),NightVision::eligible);
    }
    private static BlockHitResult clip(ServerLevel level, Entity source, Vec3 a, Vec3 b) {
        return level.clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,source));
    }
    static boolean clear(ServerLevel level, Entity source, Vec3 a, Vec3 b) {
        return Sanctuary.clear(level,a,b) && NightVision.loaded(level,a,b) && clip(level,source,a,b).getType()==HitResult.Type.MISS;
    }

    static void burst(LivingDeathEvent event) {
        var mob=event.getEntity();
        if (!(mob.level() instanceof ServerLevel level) || !level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)
                || !BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString().equals("mutantszombies:spitter")) return;
        Vec3 origin=mob.getBoundingBox().getCenter();
        level.sendParticles(FOAM,origin.x,origin.y,origin.z,90,.95,.6,.95,.16);
        level.sendParticles(ParticleTypes.SNEEZE,origin.x,origin.y,origin.z,36,1,.65,1,.16);
        // A sound-only burst. The actual splash, knockback and pools are handled below.
        mob.playSound(StalkerTypes.SPITTER_BURST.get(),2.25f,.88f);
        mob.playSound(net.minecraft.sounds.SoundEvents.SLIME_BLOCK_BREAK,1.8f,.55f);
        for (ServerPlayer p : players(level,origin,4.5)) {
            Vec3 center=p.getBoundingBox().getCenter();
            if (center.distanceToSqr(origin)>4.5*4.5 || !clear(level,mob,origin,center)) continue;
            Afflictions.splash(p,true);
            var push=center.subtract(origin).multiply(1,0,1).normalize().scale(.46);
            p.push(push.x,.21,push.z);
            p.hurtMarked=true;
        }
        puddle(level,mob,origin,origin);
        for (int i=0;i<10;i++) {
            double angle=2.399963*i, d=1.5+i*.27;
            puddle(level,mob,origin,origin.add(d*Math.cos(angle),0,d*Math.sin(angle)));
        }
    }

    static boolean support(ServerLevel level, Entity source, Vec3 point) {
        if (!level.getFluidState(BlockPos.containing(point)).isEmpty()) return false;
        return Double.isFinite(AcidSurface.top(level,point.x,point.y-.045,point.z));
    }

    private static void puddle(ServerLevel level, Entity source, Vec3 origin, Vec3 top) {
        if (!clear(level,source,origin,top)) return;
        var hit=clip(level,source,top,top.add(0,-4,0));
        if (hit.getType()!=HitResult.Type.BLOCK || hit.getDirection()!=Direction.UP) return;
        Vec3 floor=hit.getLocation().add(0,.045,0);
        if (!level.getFluidState(BlockPos.containing(floor)).isEmpty()) return;
        var set=pools.computeIfAbsent(level,unused -> new ArrayDeque<>());
        for (var pool:set) if (pool.center.distanceToSqr(floor)<1.12) return;
        var patch=new AcidPatch(StalkerTypes.ACID.get(),level);
        patch.setPos(floor.x,floor.y,floor.z);
        long expires=level.getGameTime()+CombatMath.poolDuration(level.random.nextInt(101));
        patch.lifetime(level.getGameTime(),expires);
        if (!patch.project(level) || !level.addFreshEntity(patch)) return;
        if (set.size()>=CombatMath.MAX_POOLS) set.removeFirst().patch.discard();
        set.addLast(new Pool(floor,expires,patch));
    }

    private static boolean inside(ServerLevel level, Pool pool, ServerPlayer p) {
        Vec3 feet=p.position().add(0,.14,0);
        double r=CombatMath.POOL_RADIUS*pool.patch.factor(0);
        if(pool.patch.opacity(0)<=.05 || feet.subtract(pool.center).horizontalDistanceSqr()>r*r
                ||pool.patch.isRemoved()||!pool.patch.covers(feet))return false;
        double y=AcidSurface.top(level,feet.x,pool.center.y-.045,feet.z);
        double cy=AcidSurface.top(level,pool.center.x,pool.center.y-.045,pool.center.z);
        if(!Double.isFinite(y)||!Double.isFinite(cy)||Math.abs(feet.y-y)>.48)return false;
        double rayY=Math.max(y,cy)+.06;
        return clear(level,p,new Vec3(pool.center.x,rayY,pool.center.z),new Vec3(feet.x,rayY,feet.z));
    }
    static boolean inPool(ServerPlayer p) {
        var level=p.serverLevel();
        var set=pools.get(level);
        if (set!=null) for (var pool:set)
            if (pool.expires>level.getGameTime() && inside(level,pool,p)) return true;
        return false;
    }
    static void tick(ServerLevel level,long now) {
        var set=pools.get(level);
        if (set==null || now%5!=0) return;
        set.removeIf(p -> {
            boolean gone=p.expires<=now || p.patch.isRemoved() || !level.hasChunkAt(BlockPos.containing(p.center))
                    || Sanctuary.inside(level,BlockPos.containing(p.center)) || !support(level,p.patch,p.center);
            if(gone && !p.patch.isRemoved())p.patch.discard();
            return gone;
        });
        for (var pool:set) {
            Vec3 v=pool.center;
            for (var p : players(level,v,1.6))
                if (inside(level,pool,p)) Afflictions.splash(p,false);
        }
        if (set.isEmpty()) pools.remove(level);
    }
    static void clear() { pools.clear(); }
}
