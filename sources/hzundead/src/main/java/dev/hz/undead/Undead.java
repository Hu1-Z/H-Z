package dev.hz.undead;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.MobDespawnEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@Mod("hzundead")
public final class Undead {
    static final TagKey<EntityType<?>> INFECTED=TagKey.create(Registries.ENTITY_TYPE,ResourceLocation.fromNamespaceAndPath("hzundead","infected"));
    static final TagKey<EntityType<?>> ELITE=TagKey.create(Registries.ENTITY_TYPE,ResourceLocation.fromNamespaceAndPath("hzundead","elite"));
    private static final String MANAGED="hzundead_managed";
    private static final String CANDIDATE="hzundead_candidate";
    private record Pending(Mob mob,long tick) {}
    private static final class Runtime {
        final Map<UUID,Mob> loaded=new HashMap<>();
        final Map<UUID,Pending> pending=new HashMap<>();
        final Map<UUID,Long> despawnAttempts=new HashMap<>();
        final Map<Long,Long> combat=new HashMap<>();
    }
    private final Map<ServerLevel,Runtime> runtime=new IdentityHashMap<>();
    private Runtime rt(ServerLevel l){return runtime.computeIfAbsent(l,k->new Runtime());}
    private static boolean managedLevel(ServerLevel l){return l.dimension().equals(Level.OVERWORLD);}
    private static int weight(Mob mob){return mob.getType().is(ELITE)?3:1;}
    public Undead() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,this::spawn);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,this::join);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,this::despawnAttempt);
        NeoForge.EVENT_BUS.addListener(this::leave);
        NeoForge.EVENT_BUS.addListener(this::tick);
        NeoForge.EVENT_BUS.addListener(this::damage);
        NeoForge.EVENT_BUS.addListener(RegionCommands::register);
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e)->{RegionCommands.clear();runtime.clear();});
    }
    private static void deny(MobSpawnEvent.PositionCheck e) { e.setResult(MobSpawnEvent.PositionCheck.Result.FAIL); }
    private void spawn(MobSpawnEvent.PositionCheck e) {
        if(e.getResult()==MobSpawnEvent.PositionCheck.Result.FAIL || e.getSpawnType()!=MobSpawnType.NATURAL) return;
        ServerLevel level=e.getLevel().getLevel();
        if(!managedLevel(level))return;
        Mob mob=e.getEntity();
        if(mob.getType().getCategory()!=MobCategory.MONSTER)return;
        if(!mob.getType().is(INFECTED)){deny(e);return;}
        BlockPos pos=mob.blockPosition();
        var profile=PopulationData.profile(level,pos);Preset preset=profile.preset();int cap=profile.cap();
        if(cap<=0){deny(e);return;}
        boolean elite=mob.getType().is(ELITE);
        if(elite && (preset.eliteChance==0 || level.random.nextInt(100)>=preset.eliteChance)){deny(e);return;}
        long time=Math.floorMod(level.getDayTime(),24000L),now=level.getGameTime();
        if((time<12000 || time>=23000) && level.random.nextInt(5)!=0){deny(e);return;}
        if(blocked(level,pos,now)){deny(e);return;}
        PopulationData d=PopulationData.get(level);
        d.observeCandidate(level,profile,now);
        if(!d.canSpawn(profile,now,weight(mob))){deny(e);return;}
        for(ServerPlayer p:level.players()){
            if(!p.isAlive() || p.isSpectator() || p.isCreative())continue;
            if(p.distanceToSqr(mob)<32.0*32.0 || visible(level,p,mob)){deny(e);return;}
        }
        AABB bounds=new AABB(pos).inflate(64,64,64);
        int weighted=0, elites=0;
        for(Mob other:level.getEntitiesOfClass(Mob.class,bounds,m->m.isAlive() && m.getType().is(INFECTED))){
            if(other.getType().is(ELITE)){weighted+=3;elites++;}else weighted++;
            if(weighted+weight(mob)>cap || (elite && elites>=1)){deny(e);return;}
        }
        if(weighted+weight(mob)>cap){deny(e);return;}
        mob.getPersistentData().putBoolean(CANDIDATE,true);
    }
    private static boolean visible(ServerLevel l,ServerPlayer p,Mob mob){
        Vec3 eye=p.getEyePosition(),to=mob.getEyePosition(),delta=to.subtract(eye);
        if(delta.lengthSqr()>128*128 || delta.lengthSqr()<0.01)return false;
        if(p.getViewVector(1.0F).dot(delta.normalize())<0.25)return false;
        int minX=Math.floorDiv((int)Math.floor(Math.min(eye.x,to.x)),16),maxX=Math.floorDiv((int)Math.floor(Math.max(eye.x,to.x)),16);
        int minZ=Math.floorDiv((int)Math.floor(Math.min(eye.z,to.z)),16),maxZ=Math.floorDiv((int)Math.floor(Math.max(eye.z,to.z)),16);
        for(int x=minX;x<=maxX;x++)for(int z=minZ;z<=maxZ;z++)if(!l.hasChunk(x,z))return true;
        return l.clip(new ClipContext(eye,to,ClipContext.Block.VISUAL,ClipContext.Fluid.NONE,p)).getType()==HitResult.Type.MISS;
    }
    private boolean blocked(ServerLevel l,BlockPos p,long now){
        return rt(l).combat.getOrDefault(PopulationData.grid(Math.floorDiv(p.getX(),128),Math.floorDiv(p.getZ(),128)),0L)>now;
    }
    private void pause(ServerLevel l,BlockPos p,long now){
        var map=rt(l).combat;int x=Math.floorDiv(p.getX(),128),z=Math.floorDiv(p.getZ(),128);
        for(int a=x-1;a<=x+1;a++)for(int b=z-1;b<=z+1;b++)map.merge(PopulationData.grid(a,b),now+1200,Math::max);
    }
    private void damage(LivingDamageEvent.Post e){
        if(e.getNewDamage()<=0 || !(e.getEntity() instanceof ServerPlayer p) || !(p.level() instanceof ServerLevel l) || !managedLevel(l))return;
        if(e.getSource().getEntity() instanceof ServerPlayer attacker && attacker!=p){
            pause(l,p.blockPosition(),l.getGameTime());if(attacker.level()==l)pause(l,attacker.blockPosition(),l.getGameTime());
        }
    }
    private void join(EntityJoinLevelEvent e){
        if(e.isCanceled() || !(e.getLevel() instanceof ServerLevel l) || !managedLevel(l) || !(e.getEntity() instanceof Mob mob))return;
        var nbt=mob.getPersistentData();boolean candidate=nbt.getBoolean(CANDIDATE);nbt.remove(CANDIDATE);
        if(!candidate && !nbt.getBoolean(MANAGED))return;
        if(!mob.getType().is(INFECTED))return;
        var d=PopulationData.get(l);var p=PopulationData.profile(l,mob.blockPosition());long now=l.getGameTime();
        if(candidate && !e.loadedFromDisk() && !nbt.getBoolean(MANAGED)){
            if(blocked(l,mob.blockPosition(),now)||!d.admit(mob.getUUID(),p,now,weight(mob))){e.setCanceled(true);return;}
            nbt.putBoolean(MANAGED,true);rt(l).pending.put(mob.getUUID(),new Pending(mob,now));
        }else d.reconcile(mob.getUUID(),p,now,weight(mob));
        rt(l).loaded.put(mob.getUUID(),mob);
    }
    private void despawnAttempt(MobDespawnEvent e){
        if(!(e.getEntity() instanceof Mob mob) || !(e.getLevel().getLevel() instanceof ServerLevel l) || !managedLevel(l))return;
        if(!mob.getPersistentData().getBoolean(MANAGED) || e.getResult()==MobDespawnEvent.Result.DENY)return;
        rt(l).despawnAttempts.put(mob.getUUID(),l.getGameTime());
    }
    private void leave(EntityLeaveLevelEvent e){
        if(!(e.getLevel() instanceof ServerLevel l) || !managedLevel(l) || !(e.getEntity() instanceof Mob mob))return;
        Runtime r=runtime.get(l);Long despawnTick=null;
        if(r!=null){r.loaded.remove(mob.getUUID());r.pending.remove(mob.getUUID());despawnTick=r.despawnAttempts.remove(mob.getUUID());}
        if(!mob.getPersistentData().getBoolean(MANAGED))return;
        var reason=mob.getRemovalReason();if(reason==null)return;
        var d=PopulationData.get(l);long now=l.getGameTime();
        if(reason==Entity.RemovalReason.KILLED){
            d.remove(l,mob.getUUID(),now,PopulationData.Removal.KILLED);pause(l,mob.blockPosition(),now);
        }else if(reason==Entity.RemovalReason.DISCARDED){
            boolean natural=despawnTick!=null && despawnTick==now;
            d.remove(l,mob.getUUID(),now,natural?PopulationData.Removal.NATURAL_DESPAWN:PopulationData.Removal.OTHER_DISCARD);
        }else if(reason==Entity.RemovalReason.CHANGED_DIMENSION){
            d.remove(l,mob.getUUID(),now,PopulationData.Removal.DIMENSION_CHANGE);
        }else{
            d.move(mob.getUUID(),PopulationData.profile(l,mob.blockPosition()),now);
        }
    }
    private void tick(LevelTickEvent.Post e){
        if(!(e.getLevel() instanceof ServerLevel l) || !managedLevel(l))return;
        long now=l.getGameTime();Runtime r=rt(l);PopulationData d=PopulationData.get(l);
        for(var it=r.pending.entrySet().iterator();it.hasNext();){
            var entry=it.next();if(now<=entry.getValue().tick())continue;
            if(l.getEntity(entry.getKey())!=entry.getValue().mob()){d.refundRejected(entry.getKey(),now);r.loaded.remove(entry.getKey());}
            it.remove();
        }
        r.despawnAttempts.entrySet().removeIf(entry->entry.getValue()<now);
        if(now%20!=0)return;
        r.combat.values().removeIf(t->t<=now);
        for(ServerPlayer p:l.players())if(p.isAlive() && !p.isCreative() && !p.isSpectator())d.observe(l,p.getX(),p.getZ(),now);
        for(var it=r.loaded.entrySet().iterator();it.hasNext();){
            var entry=it.next();Mob m=entry.getValue();
            if(m.isRemoved()){it.remove();continue;}
            if(m.isAlive())d.move(m.getUUID(),PopulationData.profile(l,m.blockPosition()),now);
        }
    }
}
