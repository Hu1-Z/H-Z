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
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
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
    private static final String TRACKED="hzundead_tracked";
    private static final String CANDIDATE="hzundead_candidate";
    private record Pending(Mob mob,long tick) {}
    private static final class Runtime {
        final Map<UUID,Mob> loaded=new HashMap<>();
        final Map<UUID,Pending> pending=new HashMap<>();
        final Map<UUID,Long> despawnAttempts=new HashMap<>();
        final Map<Long,Long> combat=new HashMap<>();
        final Map<PopulationData.Key,Long> nextCandidateCheck=new HashMap<>();
        final Set<UUID> retainedDespawnRecorded=new HashSet<>();
    }
    private final Map<ServerLevel,Runtime> runtime=new IdentityHashMap<>();
    private final NightThreat threat=new NightThreat();
    private Runtime rt(ServerLevel l){return runtime.computeIfAbsent(l,k->new Runtime());}
    private static boolean managedLevel(ServerLevel l){return l.dimension().equals(Level.OVERWORLD);}
    private static int weight(Mob mob){return mob instanceof NightStalker ? EliteRules.STALKER_WEIGHT : mob.getType().is(ELITE) && !EliteRules.common(EliteCombat.role(mob))?EliteRules.MUTANT_WEIGHT:1;}
    public Undead(IEventBus modBus,ModContainer container) {
        TeamConfig.register(container);
        HZTeams.register();
        Hearths.register(modBus);
        SecurityConfig.register(container);
        SecurityBlocks.register(modBus);
        ProtectionBlocks.register(modBus);
        RaidBags.register(modBus);
        RaidGrenade.register(modBus);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST,BuildTool::right);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST,RaidInteraction::right);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST,BuildTool::left);
        StalkerTypes.register(modBus);
        UndeadItems.register(modBus);
        HZCreativeTab.register(modBus);
        NeoForge.EVENT_BUS.addListener(TrophyDrops::drop);
        modBus.addListener(RegionNetwork::register);
        modBus.addListener(CrowdNetwork::register);
        modBus.addListener(RaidVisualNetwork::register);
        modBus.addListener(RaidPropNetwork::register);
        modBus.addListener(BuildVisualNetwork::register);
        modBus.addListener(RaidRespawn::register);
        RaidRespawn.events();
        CommonSpawns.register(modBus);
        Afflictions.register(modBus);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,Bile::burst);
        NeoForge.EVENT_BUS.addListener(Clinch::death);
        NeoForge.EVENT_BUS.addListener(Clinch::logout);
        NeoForge.EVENT_BUS.addListener(NightStalker::exposed);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST,Sanctuary::damage);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH,CrowdCombat::incoming);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST,threat::incoming);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,threat::turn);
        if(net.neoforged.fml.ModList.get().isLoaded("tacz"))BruteHead.Tacz.connect();
        NeoForge.EVENT_BUS.addListener(HearthCommands::register);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,this::spawn);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,this::join);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,this::despawnAttempt);
        NeoForge.EVENT_BUS.addListener(this::leave);
        NeoForge.EVENT_BUS.addListener(this::tick);
        NeoForge.EVENT_BUS.addListener(this::damage);
        NeoForge.EVENT_BUS.addListener(RegionCommands::register);
        NeoForge.EVENT_BUS.addListener(CrowdCombat::commands);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST,RegionTool::clickBlock);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,threat::target);
        NeoForge.EVENT_BUS.addListener(threat::explosion);
        NeoForge.EVENT_BUS.addListener(threat::commands);
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e)->{RegionCommands.clear();runtime.clear();Hearths.clear();Raids.clear();RaidCharges.clear();BuildTool.clear();threat.clear();Clinch.clear();CrowdCombat.clear();Bile.clear();});
    }
    private static void deny(MobSpawnEvent.PositionCheck e){e.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);}
    private boolean throttleCandidate(ServerLevel level,PopulationData.Profile profile,long now){
        Map<PopulationData.Key,Long> checks=rt(level).nextCandidateCheck;
        Long next=checks.get(profile.key());
        if(next!=null && now<next)return true;
        checks.put(profile.key(),now+10);
        return false;
    }
    private void spawn(MobSpawnEvent.PositionCheck e){
        if(e.getResult()==MobSpawnEvent.PositionCheck.Result.FAIL || e.getSpawnType()!=MobSpawnType.NATURAL)return;
        ServerLevel level=e.getLevel().getLevel();
        if(!managedLevel(level))return;
        Mob mob=e.getEntity();
        if(mob.getType().getCategory()!=MobCategory.MONSTER)return;
        if(!mob.getType().is(INFECTED)){deny(e);return;}
        BlockPos pos=mob.blockPosition();
        PopulationData.Profile profile=PopulationData.profile(level,pos);
        Preset preset=profile.preset();int cap=profile.cap();
        if(cap<=0){deny(e);return;}
        if(Hearths.activeAt(level,pos)){deny(e);return;}
        if(mob instanceof NightStalker && (!EliteRules.stalkerRegion(preset) || !EliteRules.darkHours(level.getDayTime()))){
            deny(e);return;
        }
        var role=EliteCombat.role(mob);
        if(EliteRules.common(role)){
            int denominator=EliteRules.commonRegion(preset,role);
            if(denominator==0 || denominator>1 && !EliteRules.regionRoll(denominator,level.random.nextInt(denominator))){
                deny(e);return;
            }
        }else if(mob instanceof NightStalker || mob.getType().is(ELITE) || role!=null){
            // The rare variants keep the old elite roll, but never spawn in a village/forest.
            if(!EliteRules.stalkerRegion(preset) || level.random.nextInt(100)>=preset.eliteChance){deny(e);return;}
        }
        long time=Math.floorMod(level.getDayTime(),24000L),now=level.getGameTime();
        if((time<12000 || time>=23000) && level.random.nextInt(5)!=0){deny(e);return;}
        if(blocked(level,pos,now)){deny(e);return;}
        PopulationData data=PopulationData.get(level);
        if(throttleCandidate(level,profile,now)){deny(e);return;}
        data.observeCandidate(level,profile,now);
        if(!data.canSpawn(profile,now,weight(mob))){deny(e);return;}
        for(ServerPlayer p:level.players()){
            if(!p.isAlive() || p.isSpectator() || p.isCreative())continue;
            if(p.distanceToSqr(mob)<32.0*32.0 || visible(level,p,mob)){deny(e);return;}
        }
        // The SavedData ledger now counts every loaded infected entity, so no
        // per-attempt 128x128x128 AABB scan is necessary here.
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
        Hearths.damage(e);
        threat.damage(e);
        Clinch.damage(e);
        CrowdCombat.damage(e);
        if(e.getNewDamage()<=0 || !(e.getEntity() instanceof ServerPlayer p) || !(p.level() instanceof ServerLevel l) || !managedLevel(l))return;
        RaidCharges.cancel(p);
        if(e.getSource().getEntity() instanceof ServerPlayer attacker && attacker!=p){
            pause(l,p.blockPosition(),l.getGameTime());if(attacker.level()==l)pause(l,attacker.blockPosition(),l.getGameTime());
        }
    }
    private void join(EntityJoinLevelEvent e){
        if(e.isCanceled() || !(e.getLevel() instanceof ServerLevel l) || !managedLevel(l))return;
        if(!e.loadedFromDisk())threat.projectile(l,e.getEntity());
        if(!(e.getEntity() instanceof Mob mob) || !mob.getType().is(INFECTED))return;
        if(!e.loadedFromDisk() && Sanctuary.inside(mob)){e.setCanceled(true);return;}
        var nbt=mob.getPersistentData();
        boolean candidate=nbt.getBoolean(CANDIDATE);nbt.remove(CANDIDATE);
        boolean natural=nbt.getBoolean(MANAGED);
        boolean wasTracked=nbt.getBoolean(TRACKED);
        var data=PopulationData.get(l);var profile=PopulationData.profile(l,mob.blockPosition());long now=l.getGameTime();
        if(candidate && !e.loadedFromDisk() && !wasTracked){
            if(mob.getType()==EntityType.ZOMBIE && data.chooseInfected(profile))ZombieVariant.mark(mob);
            if(Hearths.activeAt(l,mob.blockPosition()) || blocked(l,mob.blockPosition(),now) || !data.admit(mob.getUUID(),profile,now,weight(mob),ZombieVariant.kind(mob))){e.setCanceled(true);return;}
            natural=true;nbt.putBoolean(MANAGED,true);nbt.putBoolean(TRACKED,true);
        }else if(wasTracked || natural){
            data.reconcile(l,mob.getUUID(),profile,now,weight(mob),natural,ZombieVariant.kind(mob));
            nbt.putBoolean(TRACKED,true);
        }else{
            // Spawner, egg, command and mod-created infected entities count toward
            // the local budget, but do not consume natural-spawn credits.
            data.adoptExternal(mob.getUUID(),profile,now,weight(mob),!e.loadedFromDisk(),ZombieVariant.kind(mob));
            nbt.putBoolean(TRACKED,true);
        }
        rt(l).loaded.put(mob.getUUID(),mob);
        ZombieVariant.apply(mob);
        EliteCombat.apply(mob);
        CrowdCombat.install(mob);
        threat.join(l,mob);
        if(!e.loadedFromDisk())rt(l).pending.put(mob.getUUID(),new Pending(mob,now));
    }
    private void despawnAttempt(MobDespawnEvent e){
        if(e.getResult()!=MobDespawnEvent.Result.DEFAULT || !(e.getEntity() instanceof Mob mob) ||
            !(e.getLevel().getLevel() instanceof ServerLevel l) || !managedLevel(l))return;
        if(!mob.getPersistentData().getBoolean(TRACKED))return;
        PopulationData data=PopulationData.get(l);long now=l.getGameTime();
        if(l.getDifficulty()!=net.minecraft.world.Difficulty.PEACEFUL
                && data.shouldRetain(mob.getUUID(),l) && PopulationData.profile(l,mob.blockPosition()).cap()>0){
            // Deny only natural despawn; ordinary chunk unloading still serializes the mob.
            // Movement across regional borders must never delete existing residents.
            e.setResult(MobDespawnEvent.Result.DENY);
            if(rt(l).retainedDespawnRecorded.add(mob.getUUID()))data.noteDespawnPrevented(mob.getUUID());
            return;
        }
        rt(l).despawnAttempts.put(mob.getUUID(),now);
    }
    private void leave(EntityLeaveLevelEvent e){
        Clinch.leave(e);
        if(!(e.getLevel() instanceof ServerLevel l) || !managedLevel(l) || !(e.getEntity() instanceof Mob mob))return;
        threat.leave(l,mob);
        Runtime r=runtime.get(l);Long despawnTick=null;
        if(r!=null){
            r.loaded.remove(mob.getUUID());r.pending.remove(mob.getUUID());r.retainedDespawnRecorded.remove(mob.getUUID());
            despawnTick=r.despawnAttempts.remove(mob.getUUID());
        }
        if(!mob.getPersistentData().getBoolean(TRACKED))return;
        var reason=mob.getRemovalReason();if(reason==null)return;
        var data=PopulationData.get(l);long now=l.getGameTime();
        if(reason==Entity.RemovalReason.KILLED){
            data.remove(l,mob.getUUID(),now,PopulationData.Removal.KILLED);pause(l,mob.blockPosition(),now);
        }else if(reason==Entity.RemovalReason.DISCARDED){
            boolean naturalDespawn=despawnTick!=null && despawnTick==now;
            data.remove(l,mob.getUUID(),now,naturalDespawn?PopulationData.Removal.NATURAL_DESPAWN:PopulationData.Removal.OTHER_DISCARD);
        }else if(reason==Entity.RemovalReason.CHANGED_DIMENSION){
            data.remove(l,mob.getUUID(),now,PopulationData.Removal.DIMENSION_CHANGE);
        }else{
            data.move(l,mob.getUUID(),PopulationData.profile(l,mob.blockPosition()),now);
        }
    }
    private void tick(LevelTickEvent.Post e){
        if(!(e.getLevel() instanceof ServerLevel l) || !managedLevel(l))return;
        long now=l.getGameTime();Runtime r=rt(l);PopulationData data=PopulationData.get(l);
        for(var it=r.pending.entrySet().iterator();it.hasNext();){
            var entry=it.next();if(now<=entry.getValue().tick())continue;
            if(l.getEntity(entry.getKey())!=entry.getValue().mob()){
                data.rejectJoin(l,entry.getKey(),now);r.loaded.remove(entry.getKey());
                threat.leave(l,entry.getValue().mob());
            }
            it.remove();
        }
        r.despawnAttempts.entrySet().removeIf(entry->entry.getValue()<now);
        threat.tick(l,now);
        Clinch.tick(l,now);
        CrowdCombat.tick(l,now);
        Bile.tick(l,now);
        Raids.tick(l,now);
        RaidCharges.tick(l,now);
        RaidBags.tick(l,now);
        BuildTool.tick(l,now);
        BuildVisualNetwork.tick(l,now);
        RaidRespawn.tick(l,now);
        if(now%20!=0)return;
        r.combat.values().removeIf(t->t<=now);
        r.nextCandidateCheck.values().removeIf(t->t<=now);
        for(ServerPlayer p:l.players())if(p.isAlive() && !p.isCreative() && !p.isSpectator())data.observe(l,p.getX(),p.getZ(),now);
        for(var it=r.loaded.entrySet().iterator();it.hasNext();){
            var entry=it.next();Mob m=entry.getValue();
            if(m.isRemoved()){it.remove();continue;}
            if(m.isAlive())data.move(l,m.getUUID(),PopulationData.profile(l,m.blockPosition()),now);
        }
    }
}



