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
    private final Map<Long,Set<BlockPos>> chunks=new HashMap<>();
    static HearthData get(ServerLevel l){return l.getDataStorage().computeIfAbsent(FACTORY,"hzundead_hearths");}
    private static long chunkKey(BlockPos p){return PopulationData.grid(Math.floorDiv(p.getX(),16),Math.floorDiv(p.getZ(),16));}
    UUID owner(BlockPos pos){return owners.get(pos);}
    private void index(BlockPos p,UUID id){
        BlockPos key=p.immutable();
        owners.put(key,id);byOwner.put(id,key);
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
        index(pos,id);setDirty();return true;
    }
    boolean canTransfer(BlockPos pos,UUID id){
        return owners.containsKey(pos) && !byOwner.containsKey(id);
    }
    boolean transfer(BlockPos pos,UUID id){
        if(!canTransfer(pos,id))return false;
        UUID old=owners.put(pos.immutable(),id);
        byOwner.remove(old,pos);byOwner.put(id,pos.immutable());setDirty();return true;
    }
    void remove(BlockPos pos){
        UUID old=owners.remove(pos);if(old==null)return;
        byOwner.remove(old,pos);long key=chunkKey(pos);Set<BlockPos> set=chunks.get(key);
        if(set!=null){set.remove(pos);if(set.isEmpty())chunks.remove(key);}
        setDirty();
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
    private static HearthData load(CompoundTag tag,HolderLookup.Provider lookup){
        HearthData data=new HearthData();ListTag list=tag.getList("hearths",Tag.TAG_COMPOUND);
        for(int i=0;i<list.size();i++){
            CompoundTag entry=list.getCompound(i);if(!entry.hasUUID("owner"))continue;
            BlockPos pos=BlockPos.of(entry.getLong("pos"));UUID id=entry.getUUID("owner");
            if(!data.owners.containsKey(pos) && !data.byOwner.containsKey(id))data.index(pos,id);
        }
        return data;
    }
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider lookup){
        ListTag list=new ListTag();
        for(var e:owners.entrySet()){
            CompoundTag item=new CompoundTag();item.putLong("pos",e.getKey().asLong());item.putUUID("owner",e.getValue());list.add(item);
        }
        tag.putInt("schema",1);tag.put("hearths",list);return tag;
    }
}
