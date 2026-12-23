package com.ordana.immersive_weathering.data.block_growths;

import com.google.common.base.Suppliers;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.ordana.immersive_weathering.ImmersiveWeathering;
import com.ordana.immersive_weathering.configs.CommonConfigs;
import com.ordana.immersive_weathering.data.block_growths.growths.ConfigurableBlockGrowth;
import com.ordana.immersive_weathering.data.block_growths.growths.IBlockGrowth;
import com.ordana.immersive_weathering.data.block_growths.growths.builtin.BuiltinBlockGrowth;
import com.ordana.immersive_weathering.data.block_growths.growths.builtin.NoOpBlockGrowth;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.Map.Entry;
import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.misc.RegistryAccessJsonReloadListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public class BlockGrowthHandler extends RegistryAccessJsonReloadListener {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
   public static final BlockGrowthHandler RELOAD_INSTANCE = new BlockGrowthHandler();
   private static final Map<TickSource, Map<Block, Set<IBlockGrowth>>> GROWTH_FOR_BLOCK = new EnumMap<>(TickSource.class);
   private static final Map<TickSource, Set<IBlockGrowth>> UNIVERSAL_GROWTHS = new EnumMap<>(TickSource.class);

   public BlockGrowthHandler() {
      super(GSON, "block_growths");
   }

   public static Optional<Set<IBlockGrowth>> getBlockGrowths(TickSource source, Block block) {
      return Optional.ofNullable(GROWTH_FOR_BLOCK.get(source)).map(m -> m.get(block));
   }

   public static void tickBlock(TickSource source, BlockState state, ServerLevel level, BlockPos pos) {
      if (CommonConfigs.BLOCK_GROWTHS.get()) {
         if (!(state.getBlock() instanceof IConditionalGrowingBlock cb && !cb.canGrow(state))) {
            Supplier<Holder<Biome>> biome = Suppliers.memoize(() -> level.getBiome(pos));
            Set<IBlockGrowth> universalGroup = UNIVERSAL_GROWTHS.get(source);
            if (universalGroup != null) {
               for (IBlockGrowth config : universalGroup) {
                  config.tryGrowing(pos, state, level, biome);
               }
            }

            Optional<Set<IBlockGrowth>> growth = getBlockGrowths(source, state.getBlock());
            if (growth.isPresent()) {
               for (IBlockGrowth config : growth.get()) {
                  config.tryGrowing(pos, state, level, biome);
               }
            }
         }
      }
   }

   public static void performSkyAccessTick(ServerLevel level, LevelChunk levelChunk, int randomTickSpeed) {
      ChunkPos chunkpos = levelChunk.getPos();
      float chance = randomTickSpeed / 48.0F;
      int minX = chunkpos.getMinBlockX();
      int minZ = chunkpos.getMinBlockZ();
      boolean isRaining = level.isRaining();

      do {
         if (chance > level.getRandom().nextFloat()) {
            BlockPos firstAirPos = level.getHeightmapPos(Types.MOTION_BLOCKING, level.getBlockRandomPos(minX, 0, minZ, 15));
            BlockPos targetPos = firstAirPos.below();
            BlockState state = level.getBlockState(targetPos);
            TickSource source = TickSource.CLEAR_SKY;
            if (isRaining) {
               Biome biome = (Biome)level.getBiome(targetPos).value();
               Precipitation precipitation = biome.getPrecipitationAt(targetPos);
               source = precipitation == Precipitation.SNOW ? TickSource.SNOW : TickSource.RAIN;
            }

            tickBlock(source, state, level, new BlockPos(targetPos));
         }
      } while (--chance > 0.0F);
   }

   public void parse(Map<ResourceLocation, JsonElement> jsonMap, RegistryAccess registryAccess) {
      Map<ResourceLocation, JsonElement> map = new HashMap<>();

      for (Entry<ResourceLocation, JsonElement> e : jsonMap.entrySet()) {
         map.put(e.getKey(), e.getValue().deepCopy());
      }

      List<IBlockGrowth> growths = new ArrayList<>();

      for (Entry<ResourceLocation, JsonElement> e : map.entrySet()) {
         String name = e.getKey().getPath();
         if (!CommonConfigs.DISABLED_GROWTHS.get().contains(name.toLowerCase(Locale.ROOT))) {
            JsonElement json = e.getValue();
            DataResult<? extends IBlockGrowth> result;
            if (json instanceof JsonObject jo && jo.has("builtin")) {
               result = BuiltinBlockGrowth.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, registryAccess), json);
            } else {
               result = ConfigurableBlockGrowth.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, registryAccess), json);
            }

            Optional<? extends IBlockGrowth> o = result.resultOrPartial(
               error -> ImmersiveWeathering.LOGGER.error("Failed to read block growth JSON object for {} : {}", e.getKey(), error)
            );
            if (o.isPresent()) {
               IBlockGrowth g = o.get();
               if (!(g instanceof NoOpBlockGrowth)) {
                  growths.add(g);
               }
            }

            o.ifPresent(growths::add);
         }
      }

      ImmersiveWeathering.LOGGER.info("Loaded {} block growths configurations", map.size());
      GROWTH_FOR_BLOCK.clear();
      UNIVERSAL_GROWTHS.clear();

      for (IBlockGrowth config : growths) {
         for (TickSource s : config.getTickSources()) {
            Iterable<? extends Block> owners = config.getOwners();
            if (owners == null) {
               Set<IBlockGrowth> group = UNIVERSAL_GROWTHS.computeIfAbsent(s, ex -> new HashSet<>());
               group.add(config);
            } else {
               Map<Block, Set<IBlockGrowth>> group = GROWTH_FOR_BLOCK.computeIfAbsent(s, ex -> Maps.newIdentityHashMap());
               config.getOwners().forEach(b -> group.computeIfAbsent(b, k -> new HashSet<>()).add(config));
            }
         }
      }
   }

   private void writeToFile(ConfigurableBlockGrowth obj, FileWriter writer) {
      DataResult<JsonElement> r = ConfigurableBlockGrowth.CODEC.encodeStart(JsonOps.INSTANCE, obj);
      r.result().ifPresent(a -> GSON.toJson(this.sortJson(a.getAsJsonObject()), writer));
   }

   private JsonObject sortJson(JsonObject jsonObject) {
      try {
         Map<String, JsonElement> joToMap = new TreeMap<>();
         jsonObject.entrySet().forEach(e -> {
            JsonElement j = (JsonElement)e.getValue();
            if (j instanceof JsonObject jo) {
               j = this.sortJson(jo);
            }

            joToMap.put((String)e.getKey(), j);
         });
         JsonObject sortedJSON = new JsonObject();
         joToMap.forEach(sortedJSON::add);
         return sortedJSON;
      } catch (Exception var4) {
         return jsonObject;
      }
   }
}
