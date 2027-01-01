package dev.hz.undead;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;

final class RegionData extends SavedData {
    static final int MAX_REGIONS=256;
    private static final Factory<RegionData> FACTORY=new Factory<>(RegionData::new,RegionData::load,null);
    record Region(String id,int minX,int minZ,int maxX,int maxZ,Preset preset,int density) {
        boolean contains(int x,int z) { return x>=minX && x<=maxX && z>=minZ && z<=maxZ; }
        boolean overlaps(Region r) { return minX<=r.maxX && maxX>=r.minX && minZ<=r.maxZ && maxZ>=r.minZ; }
    }
    private final Map<String,Region> regions=new LinkedHashMap<>();
    private final Set<String> siegeEnabled=new HashSet<>();
    private List<Region> safe=List.of();
    // Bounded, non-persistent spatial cache. A chunk may straddle multiple
    // regions: retain every intersecting region and always check exact coordinates.
    static final int CHUNK_CACHE_LIMIT=4096;
    private final Map<Long,List<Region>> chunks=new LinkedHashMap<>(128,.75f,true){
        @Override protected boolean removeEldestEntry(Map.Entry<Long,List<Region>> eldest){return size()>CHUNK_CACHE_LIMIT;}
    };
    private void rebuildSafe(){
        safe=regions.values().stream().filter(r->r.preset==Preset.SAFE).toList();
        chunks.clear();
    }
    int cachedChunks(){return chunks.size();}
    boolean safeAt(BlockPos p){
        if(safe.isEmpty())return false;
        Region r=at(p);return r!=null&&r.preset==Preset.SAFE;
    }
    boolean safeCrossing(Vec3 a,Vec3 b){
        for(Region r:safe)if(SiegeRules.crosses(a.x,a.z,b.x,b.z,r.minX,r.minZ,r.maxX+1.0-1e-7,r.maxZ+1.0-1e-7))return true;
        return false;
    }
    boolean siegeAt(BlockPos p){
        Region r=at(p);
        return r==null || SiegeRules.allowedRegion(r.preset==Preset.SAFE,true,siegeEnabled.contains(r.id));
    }
    boolean siegeEnabled(String id){return siegeEnabled.contains(id);}
    boolean setSiege(String id,boolean value){
        Region r=regions.get(id);
        if(r==null || value && r.preset==Preset.SAFE)return false;
        if(value)siegeEnabled.add(id);else siegeEnabled.remove(id);
        setDirty();return true;
    }
    int setAllSiege(boolean value){
        int changed=0;
        for(var r:regions.values())if(r.preset!=Preset.SAFE&&siegeEnabled.contains(r.id)!=value){
            if(value)siegeEnabled.add(r.id);else siegeEnabled.remove(r.id);changed++;
        }
        if(changed>0)setDirty();return changed;
    }
    static RegionData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY,"hzundead_regions");
    }
    Region at(BlockPos p) {
        int cx=Math.floorDiv(p.getX(),16),cz=Math.floorDiv(p.getZ(),16);
        long key=((long)cx<<32)|(cz&0xffffffffL);
        List<Region> possible=chunks.get(key);
        if(possible==null){
            int x=cx*16,z=cz*16;
            possible=regions.values().stream()
                    .filter(r->r.minX<=x+15&&r.maxX>=x&&r.minZ<=z+15&&r.maxZ>=z).toList();
            chunks.put(key,possible);
        }
        for(Region r:possible)if(r.contains(p.getX(),p.getZ()))return r;
        return null;
    }
    Collection<Region> all() { return Collections.unmodifiableCollection(regions.values()); }
    Region byId(String id) { return regions.get(id); }
    boolean add(String id,BlockPos a,BlockPos b,Preset preset) {
        if(!id.matches("[a-z0-9_-]{1,48}") || regions.size()>=MAX_REGIONS || regions.containsKey(id)) return false;
        Region r=new Region(id,Math.min(a.getX(),b.getX()),Math.min(a.getZ(),b.getZ()),Math.max(a.getX(),b.getX()),Math.max(a.getZ(),b.getZ()),preset,preset.density);
        if(regions.values().stream().anyMatch(r::overlaps)) return false;
        regions.put(id,r);
        if(preset!=Preset.SAFE)siegeEnabled.add(id);
        rebuildSafe(); setDirty(); return true;
    }
    boolean remove(String id) { if(regions.remove(id)==null) return false; siegeEnabled.remove(id);rebuildSafe();setDirty(); return true; }
    boolean setPreset(String id,Preset preset) {
        Region r=regions.get(id); if(r==null)return false;
        regions.put(id,new Region(id,r.minX,r.minZ,r.maxX,r.maxZ,preset,preset.density)); if(preset==Preset.SAFE)siegeEnabled.remove(id);else if(r.preset==Preset.SAFE)siegeEnabled.add(id);rebuildSafe();setDirty();return true;
    }
    boolean setDensity(String id,int density) {
        Region r=regions.get(id); if(r==null || density<0 || density>32 || (r.preset==Preset.SAFE && density!=0))return false;
        regions.put(id,new Region(id,r.minX,r.minZ,r.maxX,r.maxZ,r.preset,density));rebuildSafe();setDirty();return true;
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
                    data.setSiege(id,t.getBoolean("siege"));
                }
            } catch(IllegalArgumentException ignored) {}
        }
        return data;
    }
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider lookup) {
        ListTag list=new ListTag();
        for(Region r:regions.values()){
            CompoundTag t=new CompoundTag();t.putString("id",r.id);t.putString("preset",r.preset.name());
            t.putInt("minX",r.minX);t.putInt("minZ",r.minZ);t.putInt("maxX",r.maxX);t.putInt("maxZ",r.maxZ);t.putInt("density",r.density);t.putBoolean("siege",siegeEnabled(r.id));
            list.add(t);
        }
        tag.putInt("schema",2);tag.put("regions",list);return tag;
    }
}
