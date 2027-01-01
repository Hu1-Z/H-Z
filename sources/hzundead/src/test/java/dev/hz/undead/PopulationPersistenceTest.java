package dev.hz.undead;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/** Real SavedData NBT round trip without loading a world. No registry-backed fields. */
public final class PopulationPersistenceTest {
    public static void main(String[] args) {
        var city = new PopulationData.Profile(new PopulationData.Key(-1, 2, "city"), Preset.CITY, 14);
        var ledger = new PopulationData();
        var stalker = new UUID(0, 5);
        // Produce an old world with natural weights 5 and 3 and an external weight 1.
        if (!ledger.admit(stalker, city, 100, 5) || !ledger.admit(new UUID(0, 3), city, 200, 3))
            throw new AssertionError("eligible natural residents");
        ledger.adoptExternal(new UUID(0, 1), city, 300, 1, true);
        var old = ledger.save(new CompoundTag(), null);
        old.putInt("schema",3);
        var residents=old.getList("residents", Tag.TAG_COMPOUND);
        residents.add(residents.getCompound(0).copy());
        var migrated=PopulationData.load(old,null);
        var first=migrated.getCell(city,400);
        if(first.population!=7 || first.credits!=800)
            throw new AssertionError("one refund per old natural resident");
        var saved=migrated.save(new CompoundTag(),null);
        if(saved.getInt("schema")!=5 || saved.getList("residents",Tag.TAG_COMPOUND).size()!=3)
            throw new AssertionError("resident migration");
        var restored=PopulationData.load(saved,null);
        var cell = restored.getCell(city, 400);
        if (cell.population != 7 || cell.credits != 800 || cell.externalSpawns != 1
                || cell.naturalSpawns != 2 || !restored.canSpawn(city, 400, 4))
            throw new AssertionError("mixed population after reload");
        if (!restored.admit(stalker, city, 400, 4) || cell.population != 7 || cell.credits != 700)
            throw new AssertionError("duplicate after reload or reserve clamp");
        if (!restored.admit(new UUID(1, 4), city, 400, 4) || !restored.admit(new UUID(1, 2),city,500,2)
                || restored.canSpawn(city,600,2) || !restored.admit(new UUID(1,1),city,600,1)
                || cell.population != 14 || restored.canSpawn(city, 800, 1)) throw new AssertionError("cap exceeded");
        var costs=new PopulationData();
        var common=new UUID(3,1);var rare=new UUID(3,2);var manual=new UUID(3,3);
        if(!costs.admit(common,city,100,2)||!costs.admit(rare,city,200,2))throw new AssertionError("old common/elite");
        costs.adoptExternal(manual,city,200,2,true);
        var before=costs.getCell(city,300);
        // External adoption is clamped by the normal next reconciliation tick.
        // Establish that invariant before asserting an exact natural refund.
        costs.advance(before,city,300);
        int credit=before.credits;
        if(before.population!=6||credit!=800)throw new AssertionError("initial common/elite/external cap");
        costs.reweight(common,city,1);costs.reweight(common,city,1);costs.reweight(manual,city,1);
        if(before.population!=4||before.credits!=credit+100)throw new AssertionError("common cost once, no external refund");
        var reload=PopulationData.load(costs.save(new CompoundTag(),null),null);
        reload.reweight(common,city,1);
        if(reload.getCell(city,400).population!=4||reload.getCell(city,400).credits!=credit+100)
            throw new AssertionError("reprice survives load");
        var regions=new RegionData();var a=new net.minecraft.core.BlockPos(0,0,0);var b=new net.minecraft.core.BlockPos(4,0,4);
        if(!regions.add("city",a,b,Preset.CITY)||!regions.siegeAt(a)||!regions.setSiege("city",false)||regions.siegeAt(a))
            throw new AssertionError("new region default on, manual opt-out");
        var disabled=regions.save(new CompoundTag(),null);
        if(RegionData.load(disabled,null).siegeAt(a))throw new AssertionError("existing explicit false preserved");
        if(regions.setAllSiege(true)!=1||!regions.siegeAt(a))throw new AssertionError("explicit all-region enable");
        var nbt=regions.save(new CompoundTag(),null);
        if(!RegionData.load(nbt,null).siegeAt(a))throw new AssertionError("siege persisted");
        nbt.getList("regions",Tag.TAG_COMPOUND).getCompound(0).remove("siege");
        if(RegionData.load(nbt,null).siegeAt(a))throw new AssertionError("old region defaults to protected");
        if(!regions.setPreset("city",Preset.SAFE)||regions.siegeAt(a)||regions.setSiege("city",true)||!regions.safeAt(b)||regions.setAllSiege(true)!=0||regions.siegeAt(a))
            throw new AssertionError("SAFE always protected");
        // Spatial lookup must be exact at edges, across negative chunk coordinates,
        // under density/preset edits, and when a previously empty chunk is marked.
        var cache=new RegionData();
        var left=new net.minecraft.core.BlockPos(-16,0,-1);
        var leftEnd=new net.minecraft.core.BlockPos(-9,0,0);
        var right=new net.minecraft.core.BlockPos(-8,0,-1);
        var rightEnd=new net.minecraft.core.BlockPos(-1,0,0);
        if(cache.at(left)!=null||!cache.add("left",left,leftEnd,Preset.FOREST)
                ||!cache.add("right",right,rightEnd,Preset.CITY))throw new AssertionError("cache registration");
        if(cache.at(left).preset()!=Preset.FOREST||cache.at(right).preset()!=Preset.CITY
                ||cache.at(new net.minecraft.core.BlockPos(-17,0,-1))!=null)
            throw new AssertionError("exact negative chunk edge");
        if(!cache.setDensity("right",31)||cache.at(right).density()!=31
                ||!cache.setPreset("right",Preset.SAFE)||!cache.safeAt(right)||cache.safeAt(left)
                ||!cache.remove("right")||cache.at(right)!=null||cache.safeAt(right))
            throw new AssertionError("region cache invalidation");
        for(int i=0;i<RegionData.CHUNK_CACHE_LIMIT+200;i++)
            cache.at(new net.minecraft.core.BlockPos(i*16,0,99));
        if(cache.cachedChunks()>RegionData.CHUNK_CACHE_LIMIT||cache.at(left).preset()!=Preset.FOREST)
            throw new AssertionError("bounded cache and eviction");
        System.out.println("Region spatial cache: adjacent regions, negative coordinates, mutation and eviction passed");
        System.out.println("Region siege NBT migration and SAFE protection passed");
        var mix=new PopulationData();
        var adjacent=new PopulationData.Profile(new PopulationData.Key(0,2,"city"),Preset.CITY,32);
        var other=new PopulationData.Profile(new PopulationData.Key(0,2,"military"),Preset.MILITARY,32);
        for(int i=0;i<20;i++){
            var profile=i%2==0?city:adjacent;
            mix.adoptExternal(new UUID(5,i),profile,100,1,true,mix.chooseInfected(profile)?ZombieMix.INFECTED:ZombieMix.NORMAL);
        }
        mix.adoptExternal(new UUID(6,0),city,100,2,true,ZombieMix.OTHER);
        if(mix.zombieCount(city,ZombieMix.INFECTED)!=4||mix.zombieCount(adjacent,ZombieMix.NORMAL)!=16
                ||mix.zombieCount(other,ZombieMix.INFECTED)!=0)throw new AssertionError("regional 80:20 excluding mutants");
        var savedMix=PopulationData.load(mix.save(new CompoundTag(),null),null);
        if(savedMix.zombieCount(adjacent,ZombieMix.INFECTED)!=4)throw new AssertionError("regional kind persistence");
        System.out.println("Population NBT migration, refunds, idempotence, cap and regional zombie mix passed");
    }
}
