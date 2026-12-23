package dev.hz.undead;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

final class RegionData extends SavedData {
    static final int MAX_REGIONS=256;
    private static final Factory<RegionData> FACTORY=new Factory<>(RegionData::new,RegionData::load,null);
    record Region(String id,int minX,int minZ,int maxX,int maxZ,Preset preset,int density) {
        boolean contains(int x,int z) { return x>=minX && x<=maxX && z>=minZ && z<=maxZ; }
        boolean overlaps(Region r) { return minX<=r.maxX && maxX>=r.minX && minZ<=r.maxZ && maxZ>=r.minZ; }
    }
    private final Map<String,Region> regions=new LinkedHashMap<>();
    static RegionData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY,"hzundead_regions");
    }
    Region at(BlockPos p) {
        for (Region r:regions.values()) if(r.contains(p.getX(),p.getZ())) return r;
        return null;
    }
    Collection<Region> all() { return Collections.unmodifiableCollection(regions.values()); }
    Region byId(String id) { return regions.get(id); }
    boolean add(String id,BlockPos a,BlockPos b,Preset preset) {
        if(!id.matches("[a-z0-9_-]{1,48}") || regions.size()>=MAX_REGIONS || regions.containsKey(id)) return false;
        Region r=new Region(id,Math.min(a.getX(),b.getX()),Math.min(a.getZ(),b.getZ()),Math.max(a.getX(),b.getX()),Math.max(a.getZ(),b.getZ()),preset,preset.density);
        if(regions.values().stream().anyMatch(r::overlaps)) return false;
        regions.put(id,r); setDirty(); return true;
    }
    boolean remove(String id) { if(regions.remove(id)==null) return false; setDirty(); return true; }
    boolean setPreset(String id,Preset preset) {
        Region r=regions.get(id); if(r==null)return false;
        regions.put(id,new Region(id,r.minX,r.minZ,r.maxX,r.maxZ,preset,preset.density)); setDirty();return true;
    }
    boolean setDensity(String id,int density) {
        Region r=regions.get(id); if(r==null || density<0 || density>32 || (r.preset==Preset.SAFE && density!=0))return false;
        regions.put(id,new Region(id,r.minX,r.minZ,r.maxX,r.maxZ,r.preset,density));setDirty();return true;
    }
    static RegionData load(CompoundTag tag,HolderLookup.Provider lookup) {
        RegionData data=new RegionData();
        ListTag list=tag.getList("regions",Tag.TAG_COMPOUND);
        for(int i=0;i<list.size() && data.regions.size()<MAX_REGIONS;i++){
            CompoundTag t=list.getCompound(i);
            try {
                Preset p=Preset.parse(t.getString("preset")); String id=t.getString("id");
                if(data.add(id,new BlockPos(t.getInt("minX"),0,t.getInt("minZ")),new BlockPos(t.getInt("maxX"),0,t.getInt("maxZ")),p)){
                    data.setDensity(id,t.getInt("density"));
                }
            } catch(IllegalArgumentException ignored) {}
        }
        return data;
    }
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider lookup) {
        ListTag list=new ListTag();
        for(Region r:regions.values()){
            CompoundTag t=new CompoundTag();t.putString("id",r.id);t.putString("preset",r.preset.name());
            t.putInt("minX",r.minX);t.putInt("minZ",r.minZ);t.putInt("maxX",r.maxX);t.putInt("maxZ",r.maxZ);t.putInt("density",r.density);
            list.add(t);
        }
        tag.putInt("schema",1);tag.put("regions",list);return tag;
    }
}
