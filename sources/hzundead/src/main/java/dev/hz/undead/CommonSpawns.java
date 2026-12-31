package dev.hz.undead;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Redistribute only the existing common-infected weight, after biome additions/removals. */
record CommonSpawns() implements BiomeModifier {
    private static final DeferredRegister<MapCodec<? extends BiomeModifier>> REGISTRY=
            DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS,"hzundead");
    private static final Supplier<MapCodec<CommonSpawns>> CODEC=REGISTRY.register("common_infected",()->MapCodec.unit(new CommonSpawns()));
    private static final String[] IDS={"minecraft:zombie","mutantszombies:crawler","mutantszombies:blister_zombie",
            "mutantszombies:rotten_mutant","mutantszombies:split_head_zombie",
            "mutantszombies:spitter","mutantszombies:zombie_brute"};
    static void register(IEventBus bus){REGISTRY.register(bus);}
    private static int index(EntityType<?> type){
        String id=BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
        for(int i=0;i<IDS.length;i++)if(IDS[i].equals(id))return i;
        return -1;
    }
    @Override public MapCodec<? extends BiomeModifier> codec(){return CODEC.get();}
    @Override public void modify(Holder<Biome> biome,Phase phase,ModifiableBiomeInfo.BiomeInfo.Builder builder){
        if(phase!=Phase.MODIFY||!biome.is(BiomeTags.IS_OVERWORLD))return;
        var entries=builder.getMobSpawnSettings().getSpawner(MobCategory.MONSTER);
        int total=0;SpawnerData zombie=null;boolean[] present=new boolean[IDS.length];
        EntityType<?>[] types=new EntityType<?>[IDS.length];
        for(int i=0;i<IDS.length;i++){
            var key=ResourceLocation.parse(IDS[i]);
            if(BuiltInRegistries.ENTITY_TYPE.containsKey(key))types[i]=BuiltInRegistries.ENTITY_TYPE.get(key);
        }
        // Keep optional dependency behavior. Respect biomes deliberately lacking a vanilla zombie.
        for(var e:entries){
            int slot=index(e.type);if(slot<0)continue;
            total+=e.getWeight().asInt();
            if(slot==0)zombie=e;
            present[slot]=true;
        }
        if(zombie==null||total<15||types[1]==null)return;
        // The six forms belong to the same zombie pool even in biomes where
        // their original add-spawn modifier omitted them. Their native rules/config still apply.
        for(int i=0;i<IDS.length;i++)present[i]=types[i]!=null;
        int[] weights=EliteRules.commonWeights(total,present);
        List<SpawnerData> replacements=new ArrayList<>(IDS.length);
        for(int i=0;i<IDS.length;i++)if(weights[i]>0)replacements.add(new SpawnerData(types[i],weights[i],zombie.minCount,zombie.maxCount));
        entries.removeIf(e->index(e.type)>=0);
        entries.addAll(replacements);
    }
}
