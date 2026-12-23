package com.ordana.immersive_weathering.data.fluid_generators;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.ordana.immersive_weathering.ImmersiveWeathering;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.mehvahdjukaar.moonlight.api.misc.RegistryAccessJsonReloadListener;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

public class FluidGeneratorsHandler extends RegistryAccessJsonReloadListener {
   public static final ImmutableList<Direction> POSSIBLE_FLOW_DIRECTIONS = ImmutableList.of(
      Direction.DOWN, Direction.SOUTH, Direction.NORTH, Direction.EAST, Direction.WEST
   );
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
   public static final FluidGeneratorsHandler RELOAD_INSTANCE = new FluidGeneratorsHandler();
   private static final Map<Fluid, ImmutableList<IFluidGenerator>> STILL_GENERATORS = new Object2ObjectOpenHashMap();
   private static final Map<Fluid, ImmutableList<IFluidGenerator>> FLOWING_GENERATORS = new Object2ObjectOpenHashMap();
   private static final Set<Fluid> HAS_GENERATOR = new HashSet<>();

   public FluidGeneratorsHandler() {
      super(GSON, "fluid_generators");
   }

   public void parse(Map<ResourceLocation, JsonElement> jsonMap, RegistryAccess registryAccess) {
      Map<ResourceLocation, JsonElement> map = new HashMap<>();

      for (Entry<ResourceLocation, JsonElement> e : jsonMap.entrySet()) {
         map.put(e.getKey(), e.getValue().deepCopy());
      }

      List<IFluidGenerator> generators = new ArrayList<>();

      for (Entry<ResourceLocation, JsonElement> e : map.entrySet()) {
         JsonElement json = e.getValue();
         DataResult<IFluidGenerator> result = IFluidGenerator.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, registryAccess), json);
         Optional<IFluidGenerator> o = result.resultOrPartial(
            error -> ImmersiveWeathering.LOGGER.error("Failed to read liquid generator JSON object for {} : {}", e.getKey(), error)
         );
         o.ifPresent(generators::add);
      }

      ImmersiveWeathering.LOGGER.info("Loaded {} liquid generators configurations", map.size());
      STILL_GENERATORS.clear();
      FLOWING_GENERATORS.clear();
      HAS_GENERATOR.clear();
      Map<Fluid, List<IFluidGenerator>> flowingMap = new HashMap<>();
      Map<Fluid, List<IFluidGenerator>> stillMap = new HashMap<>();

      for (IFluidGenerator g : generators) {
         HAS_GENERATOR.add(g.getFluid());
         if (g.getFluidType().isFlowing()) {
            List<IFluidGenerator> list = flowingMap.computeIfAbsent(g.getFluid(), e -> new ArrayList<>());
            list.add(g);
            Collections.sort(list);
         }

         if (g.getFluidType().isStill()) {
            List<IFluidGenerator> list = stillMap.computeIfAbsent(g.getFluid(), e -> new ArrayList<>());
            list.add(g);
            Collections.sort(list);
         }
      }

      flowingMap.forEach((key, value) -> FLOWING_GENERATORS.put(key, ImmutableList.copyOf(value)));
      stillMap.forEach((key, value) -> STILL_GENERATORS.put(key, ImmutableList.copyOf(value)));
   }

   public static Optional<Pair<BlockPos, @Nullable SoundEvent>> applyGenerators(FlowingFluid fluid, List<Direction> possibleFlowDir, BlockPos pos, Level level) {
      Fluid source = fluid.getSource();
      if (HAS_GENERATOR.contains(source)) {
         ImmutableList<IFluidGenerator> list = level.getFluidState(pos).isSource() ? STILL_GENERATORS.get(source) : FLOWING_GENERATORS.get(source);
         return generate(possibleFlowDir, pos, level, list);
      } else {
         return Optional.empty();
      }
   }

   private static Optional<Pair<BlockPos, @Nullable SoundEvent>> generate(
      List<Direction> possibleFlowDir, BlockPos pos, Level level, ImmutableList<IFluidGenerator> list
   ) {
      if (list != null && !list.isEmpty() && PlatHelper.isAreaLoaded(level, pos, 3)) {
         Map<Direction, BlockState> neighborCache = new EnumMap<>(Direction.class);
         UnmodifiableIterator var5 = list.iterator();

         while (var5.hasNext()) {
            IFluidGenerator generator = (IFluidGenerator)var5.next();
            Optional<BlockPos> res = generator.tryGenerating(possibleFlowDir, pos, level, neighborCache);
            if (res.isPresent()) {
               return res.map(a -> Pair.of(a, generator.getSound()));
            }
         }
      }

      return Optional.empty();
   }

   public void saveGeneartor(IFluidGenerator song) {
      File folder = PlatHelper.getGamePath().resolve("test").toFile();
      if (!folder.exists()) {
         folder.mkdir();
      }

      File exportPath = new File(folder, "template.json");

      try (FileWriter writer = new FileWriter(exportPath)) {
         this.writeToFile(song, writer);
      } catch (IOException e) {
         e.printStackTrace();
      }
   }

   private void writeToFile(IFluidGenerator obj, FileWriter writer) {
      DataResult<JsonElement> r = IFluidGenerator.CODEC.encodeStart(JsonOps.INSTANCE, obj);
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
