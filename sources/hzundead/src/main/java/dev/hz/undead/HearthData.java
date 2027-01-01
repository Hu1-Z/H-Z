package dev.hz.undead;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Persist placed hearths, including unloaded ones, without loading their chunks. */
final class HearthData extends SavedData {
    private static final Factory<HearthData> FACTORY=new Factory<>(HearthData::new,HearthData::load,null);
    private final Map<BlockPos,UUID> owners=new HashMap<>();
    private final Map<BlockPos,UUID> identities=new HashMap<>();
    private final Map<UUID,Long> captureEpoch=new HashMap<>();
    private final Map<UUID,UUID> captors=new HashMap<>();
    boolean ownsAny(UUID player){return owners.containsValue(player);}
    long epoch(BlockPos pos){return captureEpoch.getOrDefault(identity(pos),0L);}
    boolean registered(BlockPos pos){return identities.containsKey(pos);}
    boolean availableTarget(BlockPos pos,UUID player){
        if(!registered(pos)||owner(pos)!=null)return false;
        UUID captor=captors.get(identity(pos));
        return captor==null||captor.equals(player);
    }
    List<BlockPos> targets(UUID player){
        return owners.keySet().stream().filter(p->availableTarget(p,player))
            .sorted(Comparator.comparingLong(BlockPos::asLong)).toList();
    }
    boolean relocate(BlockPos from,BlockPos to,UUID player,long now){
        if(!player.equals(owner(from))||!availableTarget(to,player)||raidActive(from,now)||raidActive(to,now))return false;
        release(from,null);owners.put(to.immutable(),player);captors.remove(identity(to));setDirty();return true;
    }
    private void release(BlockPos pos,UUID captor){
        owners.put(pos.immutable(),null);
        UUID id=identity(pos);captureEpoch.merge(id,1L,Long::sum);
        if(captor==null)captors.remove(id);else captors.put(id,captor);
        raids.remove(id);raidMembers.remove(id);raidAttackers.remove(id);building.remove(id);buildCooldown.remove(id);setDirty();
    }
    long raidRemaining(UUID player,long now){
        long left=0;for(var e:raids.entrySet())if(raidMembers.getOrDefault(e.getKey(),Set.of()).contains(player))left=Math.max(left,e.getValue()-now);
        return left;
    }
    private final Map<UUID,Set<UUID>> raidMembers=new HashMap<>();
    private final Map<UUID,Set<UUID>> raidAttackers=new HashMap<>();
    private final Map<UUID,Long> respawnLocks=new HashMap<>();
    private final Set<UUID> building=new HashSet<>();
    private final Map<UUID,Long> buildCooldown=new HashMap<>();
    private final Map<UUID,Set<BlockPos>> safes=new HashMap<>();
    private final Map<UUID,Long> raids=new HashMap<>();
    private final Map<Long,Set<BlockPos>> chunks=new HashMap<>();
    static HearthData get(ServerLevel l){return l.getDataStorage().computeIfAbsent(FACTORY,"hzundead_hearths");}
    private static long chunkKey(BlockPos p){return PopulationData.grid(Math.floorDiv(p.getX(),16),Math.floorDiv(p.getZ(),16));}
    UUID owner(BlockPos pos){return owners.get(pos);}
    private void index(BlockPos p,UUID id,UUID identity){
        BlockPos key=p.immutable();
        owners.put(key,id);identities.put(key,identity);
        chunks.computeIfAbsent(chunkKey(key),k->new HashSet<>()).add(key);
    }
    private Iterable<BlockPos> nearby(BlockPos pos,int radius){
        List<BlockPos> result=new ArrayList<>();
        int minX=Math.floorDiv(pos.getX()-radius,16),maxX=Math.floorDiv(pos.getX()+radius,16);
        int minZ=Math.floorDiv(pos.getZ()-radius,16),maxZ=Math.floorDiv(pos.getZ()+radius,16);
        for(int x=minX;x<=maxX;x++)for(int z=minZ;z<=maxZ;z++){
            Set<BlockPos> set=chunks.get(PopulationData.grid(x,z));
            if(set!=null)result.addAll(set);
        }
        return result;
    }
    String placementError(BlockPos pos,UUID id){
        if(ownsAny(id))return "У вас уже есть Очаг. Перенос базы доступен через его меню.";
        if(owners.containsKey(pos))return "Здесь уже зарегистрирован Очаг.";
        for(BlockPos other:nearby(pos,64)){
            if(HearthMath.overlaps(pos.getX()-other.getX(),pos.getY()-other.getY(),pos.getZ()-other.getZ()))
                return "Зоны Очагов не могут пересекаться.";
        }
        return null;
    }
    boolean claim(BlockPos pos,UUID id){
        if(ownsAny(id))return false;
        if(registered(pos)&&owner(pos)==null){if(!availableTarget(pos,id))return false;owners.put(pos.immutable(),id);captors.remove(identity(pos));setDirty();return true;}
        if(placementError(pos,id)!=null)return false;
        index(pos,id,UUID.randomUUID());setDirty();return true;
    }
    boolean canTransfer(BlockPos pos,UUID id){
        return owner(pos)!=null && !Objects.equals(owner(pos),id);
    }
    boolean transfer(BlockPos pos,UUID id){
        if(!canTransfer(pos,id))return false;
        release(pos,id);return true;
    }
    void remove(BlockPos pos){
        if(!registered(pos))return;owners.remove(pos);
        UUID identity=identities.remove(pos);captureEpoch.remove(identity);captors.remove(identity);safes.remove(identity);raids.remove(identity);raidMembers.remove(identity);raidAttackers.remove(identity);building.remove(identity);buildCooldown.remove(identity);
        long key=chunkKey(pos);Set<BlockPos> set=chunks.get(key);
        if(set!=null){set.remove(pos);if(set.isEmpty())chunks.remove(key);}
        setDirty();
    }
    private void endRaid(UUID id){
        boolean changed=raids.remove(id)!=null;
        changed|=raidMembers.remove(id)!=null;
        changed|=raidAttackers.remove(id)!=null;
        if(changed)setDirty();
    }
    void expireRaids(long now){
        for(UUID id:List.copyOf(raids.keySet()))if(raids.get(id)<=now)endRaid(id);
    }
    long raidRemainingAt(BlockPos pos,long now){
        UUID id=identity(pos);
        if(id==null)return 0;
        long left=raids.getOrDefault(id,0L)-now;
        return owner(pos)==null?0:Math.max(0,left);
    }
    long ownedRaidRemaining(UUID player,long now){
        long left=0;
        for(var e:owners.entrySet())if(player.equals(e.getValue()))left=Math.max(left,raidRemainingAt(e.getKey(),now));
        return left;
    }
    boolean raidActive(BlockPos pos,long now){return raidRemainingAt(pos,now)>0;}
    void touchRaid(BlockPos pos,long now){
        UUID id=identities.get(pos);if(id!=null&&owner(pos)!=null){
            if(!raidActive(pos,now))endRaid(id); // clear previous session before starting a new one
            raids.put(id,now+RaidRules.WINDOW);setDirty();
        }
    }
    void registerRaid(BlockPos pos,long now,Collection<UUID> members){
        touchRaid(pos,now);UUID id=identities.get(pos);
        if(id!=null&&raidActive(pos,now)&&raidMembers.computeIfAbsent(id,k->new HashSet<>()).addAll(members))setDirty();
    }
    void registerOffensiveRaid(BlockPos pos,long now,Collection<UUID> defenders,Collection<UUID> attackers){
        Set<UUID> members=new HashSet<>(defenders);members.addAll(attackers);
        registerRaid(pos,now,members);
        UUID id=identities.get(pos);
        if(id!=null&&raidActive(pos,now)&&raidAttackers.computeIfAbsent(id,k->new HashSet<>()).addAll(attackers))setDirty();
    }
    boolean attacking(UUID player,long now){
        for(var e:raids.entrySet())if(e.getValue()>now&&raidAttackers.getOrDefault(e.getKey(),Set.of()).contains(player))return true;
        return false;
    }
    boolean participating(UUID player,long now){
        for(var e:raids.entrySet())if(e.getValue()>now&&raidMembers.getOrDefault(e.getKey(),Set.of()).contains(player))return true;
        return false;
    }
    long respawnUntil(UUID player){return respawnLocks.getOrDefault(player,0L);}
    void lockRespawn(UUID player,long now){respawnLocks.put(player,now+RaidRules.RESPAWN);setDirty();}
    void clearRespawn(UUID player){if(respawnLocks.remove(player)!=null)setDirty();}
    boolean building(BlockPos pos){return building.contains(identities.get(pos));}
    int buildCooldown(BlockPos pos,long now){return (int)Math.clamp((buildCooldown.getOrDefault(identities.get(pos),0L)-now+19)/20,0L,300L);}
    boolean toggleBuilding(BlockPos pos,long now){
        UUID id=identities.get(pos);
        if(id==null||raidActive(pos,now)||buildCooldown(pos,now)>0)return false;
        if(!building.remove(id))building.add(id);
        buildCooldown.put(id,now+RaidRules.WINDOW);setDirty();return true;
    }
    UUID identity(BlockPos pos){return identities.get(pos);}
    BlockPos claimAt(BlockPos pos){
        if(owners.isEmpty())return null;
        for(BlockPos hearth:nearby(pos,HearthMath.HORIZONTAL)){
            if(HearthMath.covers(pos.getX()-hearth.getX(),pos.getY()-hearth.getY(),pos.getZ()-hearth.getZ()))return hearth;
        }
        return null;
    }
    int safeCount(BlockPos hearth){
        UUID id=identities.get(hearth);return id==null?0:safes.getOrDefault(id,Set.of()).size();
    }
    boolean observeSafe(BlockPos hearth,UUID identity,BlockPos safe){
        if(identity==null||!identity.equals(identities.get(hearth))||
            !HearthMath.covers(safe.getX()-hearth.getX(),safe.getY()-hearth.getY(),safe.getZ()-hearth.getZ()))return false;
        if(safes.computeIfAbsent(identity,k->new HashSet<>()).add(safe.immutable()))setDirty();
        return true;
    }
    void removeSafe(BlockPos hearth,UUID identity,BlockPos safe){
        if(identity==null||!identity.equals(identities.get(hearth)))return;
        Set<BlockPos> set=safes.get(identity);
        if(set!=null&&set.remove(safe)){if(set.isEmpty())safes.remove(identity);setDirty();}
    }
    boolean activeAt(ServerLevel level,BlockPos pos){
        if(owners.isEmpty())return false;
        // A bounded 5x5 chunk-key lookup. Do not fetch/load a chunk unless already present.
        for(BlockPos hearth:nearby(pos,32)){
            if(!HearthMath.covers(pos.getX()-hearth.getX(),pos.getY()-hearth.getY(),pos.getZ()-hearth.getZ()))continue;
            var chunk=level.getChunkSource().getChunkNow(Math.floorDiv(hearth.getX(),16),Math.floorDiv(hearth.getZ(),16));
            if(owner(hearth)!=null && chunk!=null && chunk.getBlockEntity(hearth) instanceof HearthEntity entity && entity.burning())return true;
        }
        return false;
    }
    static HearthData load(CompoundTag tag,HolderLookup.Provider lookup){
        HearthData data=new HearthData();ListTag list=tag.getList("hearths",Tag.TAG_COMPOUND);
        for(int i=0;i<list.size();i++){
            CompoundTag entry=list.getCompound(i);if(!entry.hasUUID("owner")&&!entry.hasUUID("identity"))continue;
            BlockPos pos=BlockPos.of(entry.getLong("pos"));UUID id=entry.hasUUID("owner")?entry.getUUID("owner"):null;
            if(!data.owners.containsKey(pos)){
                UUID identity=entry.hasUUID("identity")?entry.getUUID("identity"):UUID.randomUUID();
                data.index(pos,id,identity);
                if(entry.getLong("epoch")>0)data.captureEpoch.put(identity,entry.getLong("epoch"));
                if(entry.hasUUID("captor"))data.captors.put(identity,entry.getUUID("captor"));
                if(entry.getLong("raidUntil")>0)data.raids.put(identity,entry.getLong("raidUntil"));
                if(!entry.hasUUID("identity"))data.setDirty();
                for(long value:entry.getLongArray("safes")){
                    BlockPos safe=BlockPos.of(value);
                    if(HearthMath.covers(safe.getX()-pos.getX(),safe.getY()-pos.getY(),safe.getZ()-pos.getZ()))
                        data.safes.computeIfAbsent(identity,k->new HashSet<>()).add(safe);
                }
                if(entry.getBoolean("building"))data.building.add(identity);
                if(entry.getLong("buildCooldown")>0)data.buildCooldown.put(identity,entry.getLong("buildCooldown"));
                ListTag members=entry.getList("raiders",Tag.TAG_INT_ARRAY);
                for(int j=0;j<members.size();j++)try{data.raidMembers.computeIfAbsent(identity,k->new HashSet<>()).add(NbtUtils.loadUUID(members.get(j)));}catch(IllegalArgumentException ignored){}
                ListTag attackers=entry.getList("attackers",Tag.TAG_INT_ARRAY);
                for(int j=0;j<attackers.size();j++)try{data.raidAttackers.computeIfAbsent(identity,k->new HashSet<>()).add(NbtUtils.loadUUID(attackers.get(j)));}catch(IllegalArgumentException ignored){}

            }
        }
        ListTag respawns=tag.getList("respawnLocks",Tag.TAG_COMPOUND);
        for(int i=0;i<respawns.size();i++){CompoundTag n=respawns.getCompound(i);if(n.hasUUID("player"))data.respawnLocks.put(n.getUUID("player"),n.getLong("until"));}
        return data;
    }
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider lookup){
        ListTag list=new ListTag();
        for(var e:owners.entrySet()){
            CompoundTag item=new CompoundTag();item.putLong("pos",e.getKey().asLong());if(e.getValue()!=null)item.putUUID("owner",e.getValue());
            UUID id=identities.get(e.getKey());item.putUUID("identity",id);item.putLong("epoch",captureEpoch.getOrDefault(id,0L));if(captors.containsKey(id))item.putUUID("captor",captors.get(id));item.putLong("raidUntil",raids.getOrDefault(id,0L));
            item.putBoolean("building",building.contains(id));item.putLong("buildCooldown",buildCooldown.getOrDefault(id,0L));
            ListTag members=new ListTag();for(UUID member:raidMembers.getOrDefault(id,Set.of()))members.add(NbtUtils.createUUID(member));item.put("raiders",members);
            ListTag attackers=new ListTag();for(UUID attacker:raidAttackers.getOrDefault(id,Set.of()))attackers.add(NbtUtils.createUUID(attacker));item.put("attackers",attackers);
            item.putLongArray("safes",safes.getOrDefault(id,Set.of()).stream().mapToLong(BlockPos::asLong).toArray());
            list.add(item);
        }
        ListTag respawns=new ListTag();for(var e:respawnLocks.entrySet()){CompoundTag n=new CompoundTag();n.putUUID("player",e.getKey());n.putLong("until",e.getValue());respawns.add(n);}tag.put("respawnLocks",respawns);
        tag.putInt("schema",7);tag.put("hearths",list);return tag;
    }
}

