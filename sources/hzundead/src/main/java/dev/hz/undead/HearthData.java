package dev.hz.undead;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Persist placed hearths, including unloaded ones, without loading their chunks. */
final class HearthData extends SavedData {
    private static final Factory<HearthData> FACTORY=new Factory<>(HearthData::new,HearthData::load,null);
    private final Map<BlockPos,UUID> owners=new HashMap<>();
    private final Map<UUID,BlockPos> byOwner=new HashMap<>();
    private final Map<BlockPos,UUID> identities=new HashMap<>();
    private final Map<UUID,Set<BlockPos>> controlDoors=new HashMap<>();
    private final Map<UUID,Set<BlockPos>> safes=new HashMap<>();
    private final Map<UUID,Long> raids=new HashMap<>();
    private final Map<Long,Set<BlockPos>> chunks=new HashMap<>();
    static HearthData get(ServerLevel l){return l.getDataStorage().computeIfAbsent(FACTORY,"hzundead_hearths");}
    private static long chunkKey(BlockPos p){return PopulationData.grid(Math.floorDiv(p.getX(),16),Math.floorDiv(p.getZ(),16));}
    UUID owner(BlockPos pos){return owners.get(pos);}
    private void index(BlockPos p,UUID id,UUID identity){
        BlockPos key=p.immutable();
        owners.put(key,id);byOwner.put(id,key);identities.put(key,identity);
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
        if(byOwner.containsKey(id))return "У вас уже есть Очаг. Сначала уничтожьте или передайте прежний.";
        if(owners.containsKey(pos))return "Здесь уже зарегистрирован Очаг.";
        for(BlockPos other:nearby(pos,64)){
            if(HearthMath.overlaps(pos.getX()-other.getX(),pos.getY()-other.getY(),pos.getZ()-other.getZ()))
                return "Зоны Очагов не могут пересекаться.";
        }
        return null;
    }
    boolean claim(BlockPos pos,UUID id){
        if(placementError(pos,id)!=null)return false;
        index(pos,id,UUID.randomUUID());setDirty();return true;
    }
    boolean canTransfer(BlockPos pos,UUID id){
        return owners.containsKey(pos) && !byOwner.containsKey(id);
    }
    boolean transfer(BlockPos pos,UUID id){
        if(!canTransfer(pos,id))return false;
        UUID old=owners.put(pos.immutable(),id);
        byOwner.remove(old,pos);byOwner.put(id,pos.immutable());raids.remove(identities.get(pos));setDirty();return true;
    }
    void remove(BlockPos pos){
        UUID old=owners.remove(pos);if(old==null)return;
        UUID identity=identities.remove(pos);controlDoors.remove(identity);safes.remove(identity);raids.remove(identity);
        byOwner.remove(old,pos);long key=chunkKey(pos);Set<BlockPos> set=chunks.get(key);
        if(set!=null){set.remove(pos);if(set.isEmpty())chunks.remove(key);}
        setDirty();
    }
    boolean raidActive(BlockPos pos,long now){return raids.getOrDefault(identities.get(pos),0L)>now;}
    void touchRaid(BlockPos pos,long now){
        UUID id=identities.get(pos);if(id!=null){raids.put(id,now+RaidRules.WINDOW);setDirty();}
    }
    UUID identity(BlockPos pos){return identities.get(pos);}
    BlockPos claimAt(BlockPos pos){
        if(owners.isEmpty())return null;
        for(BlockPos hearth:nearby(pos,HearthMath.HORIZONTAL)){
            if(HearthMath.covers(pos.getX()-hearth.getX(),pos.getY()-hearth.getY(),pos.getZ()-hearth.getZ()))return hearth;
        }
        return null;
    }
    boolean isControl(BlockPos hearth,UUID identity,BlockPos door){
        return identity!=null&&identity.equals(identities.get(hearth))&&controlDoors.getOrDefault(identity,Set.of()).contains(door);
    }
    Set<BlockPos> controlDoors(BlockPos hearth){
        UUID id=identities.get(hearth);return id==null?Set.of():Set.copyOf(controlDoors.getOrDefault(id,Set.of()));
    }
    int controlCount(BlockPos hearth){
        UUID id=identities.get(hearth);return id==null?0:controlDoors.getOrDefault(id,Set.of()).size();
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
    boolean setControl(BlockPos hearth,UUID identity,BlockPos door,boolean enabled,int radius,int limit){
        if(identity==null||!identity.equals(identities.get(hearth)))return false;
        if(!enabled){
            Set<BlockPos> set=controlDoors.get(identity);
            if(set!=null&&set.remove(door)){if(set.isEmpty())controlDoors.remove(identity);setDirty();}
            return true;
        }
        if(!LockRules.controlDistance(door.getX()-hearth.getX(),door.getY()-hearth.getY(),door.getZ()-hearth.getZ(),radius))return false;
        Set<BlockPos> set=controlDoors.computeIfAbsent(identity,k->new HashSet<>());
        if(set.contains(door))return true;
        if(set.size()>=limit)return false;
        set.add(door.immutable());setDirty();return true;
    }
    boolean activeAt(ServerLevel level,BlockPos pos){
        if(owners.isEmpty())return false;
        // A bounded 5x5 chunk-key lookup. Do not fetch/load a chunk unless already present.
        for(BlockPos hearth:nearby(pos,32)){
            if(!HearthMath.covers(pos.getX()-hearth.getX(),pos.getY()-hearth.getY(),pos.getZ()-hearth.getZ()))continue;
            var chunk=level.getChunkSource().getChunkNow(Math.floorDiv(hearth.getX(),16),Math.floorDiv(hearth.getZ(),16));
            if(chunk!=null && chunk.getBlockEntity(hearth) instanceof HearthEntity entity && entity.burning())return true;
        }
        return false;
    }
    static HearthData load(CompoundTag tag,HolderLookup.Provider lookup){
        HearthData data=new HearthData();ListTag list=tag.getList("hearths",Tag.TAG_COMPOUND);
        for(int i=0;i<list.size();i++){
            CompoundTag entry=list.getCompound(i);if(!entry.hasUUID("owner"))continue;
            BlockPos pos=BlockPos.of(entry.getLong("pos"));UUID id=entry.getUUID("owner");
            if(!data.owners.containsKey(pos) && !data.byOwner.containsKey(id)){
                UUID identity=entry.hasUUID("identity")?entry.getUUID("identity"):UUID.randomUUID();
                data.index(pos,id,identity);
                if(entry.getLong("raidUntil")>0)data.raids.put(identity,entry.getLong("raidUntil"));
                if(!entry.hasUUID("identity"))data.setDirty();
                for(long value:entry.getLongArray("safes")){
                    BlockPos safe=BlockPos.of(value);
                    if(HearthMath.covers(safe.getX()-pos.getX(),safe.getY()-pos.getY(),safe.getZ()-pos.getZ()))
                        data.safes.computeIfAbsent(identity,k->new HashSet<>()).add(safe);
                }
                for(long value:entry.getLongArray("controlDoors")){
                    BlockPos door=BlockPos.of(value);
                    if(LockRules.controlDistance(door.getX()-pos.getX(),door.getY()-pos.getY(),door.getZ()-pos.getZ(),16)){
                        var set=data.controlDoors.computeIfAbsent(identity,k->new HashSet<>());
                        if(set.size()<16)set.add(door);
                    }
                }
            }
        }
        return data;
    }
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider lookup){
        ListTag list=new ListTag();
        for(var e:owners.entrySet()){
            CompoundTag item=new CompoundTag();item.putLong("pos",e.getKey().asLong());item.putUUID("owner",e.getValue());
            UUID id=identities.get(e.getKey());item.putUUID("identity",id);item.putLong("raidUntil",raids.getOrDefault(id,0L));
            item.putLongArray("controlDoors",controlDoors.getOrDefault(id,Set.of()).stream().mapToLong(BlockPos::asLong).toArray());
            item.putLongArray("safes",safes.getOrDefault(id,Set.of()).stream().mapToLong(BlockPos::asLong).toArray());
            list.add(item);
        }
        tag.putInt("schema",4);tag.put("hearths",list);return tag;
    }
}

