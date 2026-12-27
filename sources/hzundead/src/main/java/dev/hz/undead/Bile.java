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
        private Vec3 direction;
        private long ready, end, next;
        Spray(PathfinderMob mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }
        private long now() { return mob.level().getGameTime(); }
        private boolean visible(ServerPlayer p) {
            return NightVision.eligible(p) && p.level() == mob.level() && mob.canAttack(p)
                    && NightVision.loaded(mob.level(),mob.position(),p.position()) && mob.getSensing().hasLineOfSight(p);
        }
        @Override public boolean canUse() {
            if (now()<ready || !(mob.getTarget() instanceof ServerPlayer p)
                    || mob.distanceToSqr(p)>CombatMath.REACH*CombatMath.REACH || !visible(p)) return false;
            direction = aim(p);
            return true;
        }
        private Vec3 aim(ServerPlayer p) {
            return p.getBoundingBox().getCenter().subtract(mob.getEyePosition()).normalize();
        }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public boolean canContinueToUse() { return mob.isAlive() && now()<end; }
        @Override public void start() {
            end=now()+CombatMath.BILE_DURATION;
            ready=now()+CombatMath.BILE_REUSE;
            next=now();
            mob.level().broadcastEntityEvent(mob,CombatMath.VOMIT);
            mob.getNavigation().stop();
            mob.playSound(net.minecraft.sounds.SoundEvents.SLIME_SQUISH,1.45f,.56f);
            mob.playSound(net.minecraft.sounds.SoundEvents.HONEY_BLOCK_SLIDE,1.15f,.78f);
            tick();
        }
        @Override public void tick() {
            if (now()<next || now()>=end || !(mob.level() instanceof ServerLevel level)) return;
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
        var floor=clip(level,source,point,point.add(0,-.08,0));
        return floor.getType()==HitResult.Type.BLOCK && floor.getDirection()==Direction.UP
                && Math.abs(floor.getLocation().y-point.y+.045)<.01;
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
        return pool.patch.opacity(0)>.05 && Math.abs(feet.y-pool.center.y)<.48
                && feet.subtract(pool.center).horizontalDistanceSqr()<=r*r
                && !pool.patch.isRemoved() && pool.patch.covers(feet) && clear(level,p,pool.center,feet);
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
