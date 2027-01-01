package dev.hz.undead;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

final class PopulationData extends SavedData {
    static final int SIZE=128, DAY=24000, SCALE=100, MAX_CELLS=100000;
    private static final Factory<PopulationData> FACTORY=new Factory<>(PopulationData::new,PopulationData::load,null);
    record Key(int x,int z,String region) {}
    record Profile(Key key,Preset preset,int cap) {}
    record Resident(Key key,int weight,boolean natural,int kind) {}
    enum Removal { KILLED, NATURAL_DESPAWN, DIMENSION_CHANGE, OTHER_DISCARD }
    static final class Cell {
        final Key key;
        int credits,population;
        int naturalSpawns,externalSpawns,externalAdopted,kills,externalKills,naturalDespawns,externalDespawns;
        int recoveredCycles,reconciled,migrationIn,migrationOut,despawnPrevented;
        long lastSeen,lastRecovery,blockedUntil,nextSpawn;
        Cell(Key key,int cap,long now){this.key=key;credits=cap*SCALE;lastSeen=now;lastRecovery=now;}
    }
    private final Map<Key,Cell> cells=new HashMap<>();
    private final Map<Long,Set<Key>> index=new HashMap<>();
    private final Map<UUID,Resident> residents=new HashMap<>();
    // Named regions share a body-count target across cells; the unmarked world
    // uses its own cell. Counts include unloaded tracked residents and manual eggs.
    private final Map<Key,int[]> zombieCounts=new HashMap<>();
    private static Key mixKey(Key k){return k.region.isEmpty()?k:new Key(0,0,k.region);}
    private void count(Key key,int kind,int delta){
        if(kind==ZombieMix.OTHER)return;
        Key k=mixKey(key);int[] counts=zombieCounts.computeIfAbsent(k,unused->new int[3]);
        counts[kind]=Math.max(0,counts[kind]+delta);
        if(counts[1]==0&&counts[2]==0)zombieCounts.remove(k);
    }
    int zombieCount(Profile p,int kind){int[] a=zombieCounts.get(mixKey(p.key));return a==null?0:a[kind];}
    boolean chooseInfected(Profile p){return ZombieMix.next(zombieCount(p,ZombieMix.NORMAL),zombieCount(p,ZombieMix.INFECTED));}
    void classify(UUID id,int kind){
        Resident old=residents.get(id);kind=ZombieMix.kind(kind);
        if(old==null||old.kind==kind)return;
        count(old.key,old.kind,-1);count(old.key,kind,1);
        residents.put(id,new Resident(old.key,old.weight,old.natural,kind));setDirty();
    }
    static PopulationData get(ServerLevel level){return level.getDataStorage().computeIfAbsent(FACTORY,"hzundead_population");}
    static long grid(int x,int z){return ((long)x<<32)^(z&0xffffffffL);}
    static Profile profile(ServerLevel level,BlockPos pos){
        var r=RegionData.get(level).at(pos);
        return new Profile(new Key(Math.floorDiv(pos.getX(),SIZE),Math.floorDiv(pos.getZ(),SIZE),r==null?"":r.id()),
            r==null?Preset.FOREST:r.preset(),r==null?Preset.FOREST.density:r.density());
    }
    private void index(Key k){index.computeIfAbsent(grid(k.x,k.z),unused->new HashSet<>()).add(k);}
    Cell getCell(Profile p,long now){
        Cell c=cells.get(p.key);
        if(c==null){if(cells.size()>=MAX_CELLS)return null;c=new Cell(p.key,p.cap,now);cells.put(p.key,c);index(p.key);setDirty();}
        return c;
    }
    private Profile current(ServerLevel level,Key k){
        if(k.region.isEmpty())return new Profile(k,Preset.FOREST,Preset.FOREST.density);
        var r=RegionData.get(level).byId(k.region);
        return r==null?new Profile(k,Preset.SAFE,0):new Profile(k,r.preset(),r.density());
    }
    void advance(Cell c,Profile p,long now){
        int max=Math.max(0,p.cap-c.population)*SCALE,before=c.credits;
        c.credits=Math.clamp(c.credits,0,max);
        if(p.preset.recoveryPercent>0 && max>c.credits){
            long first=Math.max(c.lastSeen+p.preset.unseenHours*1000L,c.lastRecovery+DAY);
            if(now>=first){
                long cycles=1+(now-first)/DAY;
                int count=(int)Math.min(128,cycles);
                for(int i=0;i<count && c.credits<max;i++){
                    int missing=max-c.credits;
                    int grant=Math.max(1,(missing*p.preset.recoveryPercent+99)/100);
                    c.credits+=Math.min(missing,grant);
                }
                c.recoveredCycles=(int)Math.min(Integer.MAX_VALUE,(long)c.recoveredCycles+cycles);
                c.lastRecovery=first+(cycles-1)*DAY;
                setDirty();
            }
        }
        if(c.credits!=before)setDirty();
    }
    boolean canSpawn(Profile p,long now,int weight){
        Cell c=getCell(p,now);if(c==null)return false;advance(c,p,now);
        return now>=c.blockedUntil && now>=c.nextSpawn && c.population+weight<=p.cap && c.credits>=weight*SCALE;
    }
    boolean admit(UUID id,Profile p,long now,int weight){return admit(id,p,now,weight,ZombieMix.OTHER);}
    boolean admit(UUID id,Profile p,long now,int weight,int kind){
        if(residents.containsKey(id))return true;if(!canSpawn(p,now,weight))return false;
        Cell c=cells.get(p.key);c.credits-=weight*SCALE;c.population+=weight;c.nextSpawn=now+100;c.naturalSpawns++;
        kind=ZombieMix.kind(kind);residents.put(id,new Resident(p.key,weight,true,kind));count(p.key,kind,1);setDirty();return true;
    }
    void adoptExternal(UUID id,Profile p,long now,int weight,boolean newlySpawned){adoptExternal(id,p,now,weight,newlySpawned,ZombieMix.OTHER);}
    void adoptExternal(UUID id,Profile p,long now,int weight,boolean newlySpawned,int kind){
        if(residents.containsKey(id))return;
        Cell c=getCell(p,now);if(c==null)return;
        c.population+=weight;if(newlySpawned)c.externalSpawns++;else c.externalAdopted++;
        kind=ZombieMix.kind(kind);residents.put(id,new Resident(p.key,weight,false,kind));count(p.key,kind,1);setDirty();
    }
    void reconcile(ServerLevel level,UUID id,Profile p,long now,int weight,boolean natural){reconcile(level,id,p,now,weight,natural,ZombieMix.OTHER);}
    void reconcile(ServerLevel level,UUID id,Profile p,long now,int weight,boolean natural,int kind){
        Resident old=residents.get(id);
        if(old!=null){move(level,id,p,now);reweight(id,p,weight);classify(id,kind);return;}
        Cell c=getCell(p,now);if(c==null)return;
        c.population+=weight;
        if(natural)c.credits=Math.max(0,c.credits-weight*SCALE);
        else c.credits=Math.min(c.credits,Math.max(0,p.cap-c.population)*SCALE);
        c.reconciled++;
        kind=ZombieMix.kind(kind);residents.put(id,new Resident(p.key,weight,natural,kind));count(p.key,kind,1);setDirty();
    }
    // Existing schema-4 records store only cost and UUID, not entity type. Reprice
    // once the actual entity loads; unloaded records remain conservatively counted.
    void reweight(UUID id,Profile p,int weight){
        Resident old=residents.get(id);
        if(old==null||!old.key.equals(p.key)||old.weight==weight||!EliteRules.validWeight(weight))return;
        Cell cell=cells.get(old.key);if(cell==null)return;
        cell.population=Math.max(0,cell.population+weight-old.weight);
        int delta=old.natural?(old.weight-weight)*SCALE:0;
        cell.credits=Math.clamp(cell.credits+delta,0,Math.max(0,p.cap-cell.population)*SCALE);
        residents.put(id,new Resident(old.key,weight,old.natural,old.kind));setDirty();
    }
    void move(ServerLevel level,UUID id,Profile p,long now){
        Resident old=residents.get(id);if(old==null || old.key.equals(p.key))return;
        Cell src=cells.get(old.key),dest=getCell(p,now);if(dest==null)return;
        if(src!=null){
            src.population=Math.max(0,src.population-old.weight);
            if(old.natural){
                int oldCap=current(level,old.key).cap;
                src.credits=Math.min(Math.max(0,oldCap-src.population)*SCALE,src.credits+old.weight*SCALE);
            }
            src.migrationOut++;
        }
        dest.population+=old.weight;
        dest.credits=old.natural?Math.min(Math.max(0,p.cap-dest.population)*SCALE,Math.max(0,dest.credits-old.weight*SCALE)):Math.min(dest.credits,Math.max(0,p.cap-dest.population)*SCALE);
        dest.migrationIn++;
        count(old.key,old.kind,-1);count(p.key,old.kind,1);residents.put(id,new Resident(p.key,old.weight,old.natural,old.kind));setDirty();
    }
    boolean shouldRetain(UUID id,ServerLevel level){
        Resident resident=residents.get(id);if(resident==null)return false;
        Cell c=cells.get(resident.key);if(c==null)return false;
        Profile p=current(level,resident.key);
        return p.cap>0; // over-budget stops new admissions; it does not delete a living resident
    }
    void noteDespawnPrevented(UUID id){
        Resident r=residents.get(id);if(r==null)return;
        Cell c=cells.get(r.key);if(c!=null){c.despawnPrevented++;setDirty();}
    }
    void remove(ServerLevel level,UUID id,long now,Removal removal){
        Resident r=residents.remove(id);if(r==null)return;count(r.key,r.kind,-1);
        Cell c=cells.get(r.key);if(c!=null){
            c.population=Math.max(0,c.population-r.weight);
            switch(removal){
                case KILLED -> {
                    if(r.natural)c.kills++;else c.externalKills++;
                    c.blockedUntil=Math.max(c.blockedUntil,now+1200);
                }
                case NATURAL_DESPAWN -> {
                    if(r.natural){
                        c.naturalDespawns++;int cap=current(level,r.key).cap;
                        c.credits=Math.min(Math.max(0,cap-c.population)*SCALE,c.credits+r.weight*SCALE);
                    }else c.externalDespawns++;
                }
                case DIMENSION_CHANGE -> {
                    if(r.natural){
                        int cap=current(level,r.key).cap;
                        c.credits=Math.min(Math.max(0,cap-c.population)*SCALE,c.credits+r.weight*SCALE);
                    }
                }
                case OTHER_DISCARD -> {}
            }
        }
        setDirty();
    }
    void rejectJoin(ServerLevel level,UUID id,long now){
        Resident r=residents.remove(id);if(r==null)return;count(r.key,r.kind,-1);
        Cell c=cells.get(r.key);if(c!=null){
            c.population=Math.max(0,c.population-r.weight);
            if(r.natural)c.credits=Math.min(Math.max(0,current(level,r.key).cap-c.population)*SCALE,c.credits+r.weight*SCALE);
        }
        setDirty();
    }
    private static double distanceToCellSqr(double x,double z,int cx,int cz){
        double minX=(double)cx*SIZE,minZ=(double)cz*SIZE;
        double dx=Math.max(0,Math.max(minX-x,x-(minX+SIZE)));
        double dz=Math.max(0,Math.max(minZ-z,z-(minZ+SIZE)));
        return dx*dx+dz*dz;
    }
    void observe(ServerLevel level,double x,double z,long now){
        int minX=Math.floorDiv((int)Math.floor(x-96),SIZE),maxX=Math.floorDiv((int)Math.floor(x+96),SIZE);
        int minZ=Math.floorDiv((int)Math.floor(z-96),SIZE),maxZ=Math.floorDiv((int)Math.floor(z+96),SIZE);
        for(int a=minX;a<=maxX;a++)for(int b=minZ;b<=maxZ;b++){
            if(distanceToCellSqr(x,z,a,b)>96*96)continue;
            for(Key k:index.getOrDefault(grid(a,b),Collections.emptySet())){
                Cell c=cells.get(k);advance(c,current(level,k),now);
                if(c.lastSeen!=now){c.lastSeen=now;setDirty();}
            }
        }
    }
    void observeCandidate(ServerLevel level,Profile p,long now){
        Cell c=getCell(p,now);if(c==null)return;
        for(var player:level.players()){
            if(!player.isAlive() || player.isSpectator() || player.isCreative())continue;
            if(distanceToCellSqr(player.getX(),player.getZ(),p.key.x,p.key.z)<=96*96){
                advance(c,p,now);if(c.lastSeen!=now){c.lastSeen=now;setDirty();}return;
            }
        }
    }
    String info(ServerLevel level,BlockPos pos,ServerPlayer viewer){
        Profile p=profile(level,pos);long now=level.getGameTime();Cell c=getCell(p,now);
        if(c==null)return "Не удалось создать запись ячейки: достигнут лимит "+MAX_CELLS+".";
        advance(c,p,now);
        boolean observes=viewer!=null && viewer.level()==level && viewer.isAlive() && !viewer.isSpectator() && !viewer.isCreative() && distanceToCellSqr(viewer.getX(),viewer.getZ(),p.key.x,p.key.z)<=96*96;
        if(observes && c.lastSeen!=now){c.lastSeen=now;setDirty();}
        long unseen=Math.max(0,now-c.lastSeen);
        int max=Math.max(0,p.cap-c.population)*SCALE;
        long first=Math.max(c.lastSeen+p.preset.unseenHours*1000L,c.lastRecovery+DAY);
        long nextRecovery=(p.preset.recoveryPercent<=0 || c.credits>=max)?-1:Math.max(0,first-now);
        long nextSpawn=Math.max(0,Math.max(c.blockedUntil,c.nextSpawn)-now);
        long entities=residents.values().stream().filter(r->r.key.equals(p.key)).count();
        double actual=HearthMath.percent(c.population,0,p.cap),infection=HearthMath.percent(c.population,c.credits,p.cap);
        String infectionText=p.cap==0?(p.preset==Preset.SAFE?"Безопасная зона":"Спавн отключён"):String.format(Locale.ROOT,"Заполненность %.2f%% | Заражение %.2f%% (%s) | Истощение %.2f%%",actual,infection,HearthMath.infectionLabel(infection),100.0-infection);
        return String.format(Locale.ROOT,
            "Ячейка %d,%d | Регион: %s | Пресет: %s%nУчтено существ: %d (вес %d / цель %d)%nРезерв: %.2f / %.2f | Дефицит: %.2f%n%s%nНе наблюдалась: %.1f игровых ч. | Следующее восстановление: %s%nЗадержка спавна: %d сек.%nЗа время работы: появилось %d (естеств.), %d (внешн.), найдено при загрузке %d, убито %d, естественно исчезло %d, внешне удалено %d, циклов %d, миграций +%d/-%d, предотвращено despawn %d, рассинхронизаций %d",
            p.key.x,p.key.z,p.key.region.isEmpty()?"по умолчанию":p.key.region,p.preset.name(),
            entities,c.population,p.cap,c.credits/100.0,max/100.0,Math.max(0,max-c.credits)/100.0,infectionText,
            unseen/1000.0,nextRecovery<0?"не требуется":String.format(Locale.ROOT,"через %.1f игровых ч.",nextRecovery/1000.0),
            nextSpawn/20,c.naturalSpawns,c.externalSpawns,c.externalAdopted,c.kills+c.externalKills,c.naturalDespawns,c.externalDespawns,
            c.recoveredCycles,c.migrationIn,c.migrationOut,c.despawnPrevented,c.reconciled)+"\nНемутантская популяция региона: зомби "+zombieCount(p,ZombieMix.NORMAL)+", Заражённые "+zombieCount(p,ZombieMix.INFECTED);
    }
    private static Key readKey(CompoundTag t){return new Key(t.getInt("x"),t.getInt("z"),t.getString("region"));}
    private static void writeKey(CompoundTag t,Key k){t.putInt("x",k.x);t.putInt("z",k.z);t.putString("region",k.region);}
    static PopulationData load(CompoundTag tag,HolderLookup.Provider lookup){
        PopulationData d=new PopulationData();ListTag list=tag.getList("cells",Tag.TAG_COMPOUND);
        for(int i=0;i<list.size() && d.cells.size()<MAX_CELLS;i++){
            CompoundTag t=list.getCompound(i);Key k=readKey(t);Cell c=new Cell(k,0,t.getLong("seen"));
            c.credits=Math.clamp(t.getInt("credits"),0,3200);c.lastRecovery=t.getLong("recovery");
            c.blockedUntil=t.getLong("blocked");c.nextSpawn=t.getLong("next");
            c.naturalSpawns=t.getInt("spawned");c.externalSpawns=t.getInt("externalSpawned");
            c.externalAdopted=t.getInt("externalAdopted");c.kills=t.getInt("kills");c.externalKills=t.getInt("externalKills");
            c.naturalDespawns=t.getInt("despawned");c.externalDespawns=t.getInt("externalDespawned");
            c.recoveredCycles=t.getInt("cycles");c.reconciled=t.getInt("reconciled");
            c.migrationIn=t.getInt("migrationIn");c.migrationOut=t.getInt("migrationOut");c.despawnPrevented=t.getInt("despawnPrevented");
            d.cells.put(k,c);d.index(k);
        }
        int schema=tag.getInt("schema");
        ListTag rs=tag.getList("residents",Tag.TAG_COMPOUND);
        for(int i=0;i<rs.size();i++){
            CompoundTag t=rs.getCompound(i);if(!t.hasUUID("id"))continue;
            Key k=readKey(t);Cell c=d.cells.get(k);int w=t.getInt("weight");UUID id=t.getUUID("id");
            boolean natural=!t.contains("natural") || t.getBoolean("natural");
            int cost=EliteRules.savedWeight(schema,w);
            int kind=schema>=5?ZombieMix.kind(t.getInt("kind")):ZombieMix.OTHER;
            if(c==null || cost==0 || d.residents.putIfAbsent(id,new Resident(k,cost,natural,kind))!=null)continue;
            d.count(k,kind,1);
            c.population+=cost;
            // Each natural spawn paid the old price. Refund the difference only once.
            // advance() applies the current region cap before any new admission.
            if(natural && cost<w)c.credits=Math.min(3200,c.credits+(w-cost)*SCALE);
        }
        if(schema<5)d.setDirty();
        return d;
    }
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider lookup){
        ListTag list=new ListTag(),rs=new ListTag();
        for(Cell c:cells.values()){
            CompoundTag t=new CompoundTag();writeKey(t,c.key);t.putInt("credits",c.credits);t.putLong("seen",c.lastSeen);
            t.putLong("recovery",c.lastRecovery);t.putLong("blocked",c.blockedUntil);t.putLong("next",c.nextSpawn);
            t.putInt("spawned",c.naturalSpawns);t.putInt("externalSpawned",c.externalSpawns);t.putInt("externalAdopted",c.externalAdopted);
            t.putInt("kills",c.kills);t.putInt("externalKills",c.externalKills);
            t.putInt("despawned",c.naturalDespawns);t.putInt("externalDespawned",c.externalDespawns);
            t.putInt("cycles",c.recoveredCycles);t.putInt("reconciled",c.reconciled);
            t.putInt("migrationIn",c.migrationIn);t.putInt("migrationOut",c.migrationOut);t.putInt("despawnPrevented",c.despawnPrevented);list.add(t);
        }
        for(var e:residents.entrySet()){
            CompoundTag t=new CompoundTag();writeKey(t,e.getValue().key);t.putUUID("id",e.getKey());
            t.putInt("weight",e.getValue().weight);t.putBoolean("natural",e.getValue().natural);t.putInt("kind",e.getValue().kind);rs.add(t);
        }
        tag.putInt("schema",5);tag.put("cells",list);tag.put("residents",rs);return tag;
    }
}
