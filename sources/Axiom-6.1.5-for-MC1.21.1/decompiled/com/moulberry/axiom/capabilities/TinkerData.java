package com.moulberry.axiom.capabilities;

import com.google.common.collect.UnmodifiableIterator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_2248;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_5455;
import net.minecraft.class_5547;
import net.minecraft.class_7923;
import net.minecraft.class_7924;

public class TinkerData {
   public final List<TinkerData.TinkerBlockTransformer> blockTransformers;
   public final Map<class_2680, class_2680> cyclicChangeOverTimeMap;

   public TinkerData(class_5455 registryAccess) {
      boolean debug = FabricLoader.getInstance().isDevelopmentEnvironment();
      this.blockTransformers = createBlockTransformerMap(registryAccess, debug);
      this.cyclicChangeOverTimeMap = createCyclicChangeOverTimeMap(registryAccess);
   }

   private static List<TinkerData.TinkerBlockTransformer> createBlockTransformerMap(class_5455 registryAccess, boolean debug) {
      return new ArrayList<>();
   }

   private static Map<class_2680, class_2680> createCyclicChangeOverTimeMap(class_5455 registryAccess) {
      Map<class_2680, class_2680> cyclicChangeOverTimeMap = new HashMap<>();
      Map<class_2680, class_2680> reverse = new HashMap<>();
      LinkedHashSet<class_2680> ends = new LinkedHashSet<>();

      for (class_2248 block : registryAccess.method_30530(class_7924.field_41254)) {
         if (block instanceof class_5547<?> changeOverTimeBlock) {
            UnmodifiableIterator original = block.method_9595().method_11662().iterator();

            while (original.hasNext()) {
               class_2680 from = (class_2680)original.next();

               try {
                  Optional<class_2680> next = changeOverTimeBlock.method_31639(from);
                  if (next.isPresent()) {
                     cyclicChangeOverTimeMap.put(from, next.get());
                     reverse.put(next.get(), from);
                  } else {
                     ends.add(from);
                  }
               } catch (Exception var10) {
               }
            }
         }
      }

      for (class_2680 end : ends) {
         HashSet<class_2680> visited = new HashSet<>();
         class_2680 original = end;

         while (true) {
            class_2680 back = reverse.get(original);
            if (back == null || !visited.add(back)) {
               if (original != end) {
                  cyclicChangeOverTimeMap.put(end, original);
               }
               break;
            }

            original = back;
         }
      }

      forceAddCopperOxidation(cyclicChangeOverTimeMap, "copper");
      forceAddCopperOxidation(cyclicChangeOverTimeMap, "cut_copper");
      forceAddCopperOxidation(cyclicChangeOverTimeMap, "chiseled_copper");
      forceAddCopperOxidation(cyclicChangeOverTimeMap, "cut_copper_slab");
      forceAddCopperOxidation(cyclicChangeOverTimeMap, "cut_copper_stairs");
      forceAddCopperOxidation(cyclicChangeOverTimeMap, "copper_door");
      forceAddCopperOxidation(cyclicChangeOverTimeMap, "copper_trapdoor");
      forceAddCopperOxidation(cyclicChangeOverTimeMap, "copper_bars");
      forceAddCopperOxidation(cyclicChangeOverTimeMap, "copper_grate");
      forceAddCopperOxidation(cyclicChangeOverTimeMap, "copper_bulb");
      forceAddCopperOxidation(cyclicChangeOverTimeMap, "copper_lantern");
      forceAddCopperOxidation(cyclicChangeOverTimeMap, "copper_chest");
      forceAddCopperOxidation(cyclicChangeOverTimeMap, "copper_golem_statue");
      forceAddCopperOxidation(cyclicChangeOverTimeMap, "lightning_rod");
      forceAddCopperOxidation(cyclicChangeOverTimeMap, "copper_chain");
      return cyclicChangeOverTimeMap;
   }

   private static void forceAddCopperOxidation(Map<class_2680, class_2680> cyclicChangeOverTimeMap, String block) {
      forceAddCopperOxidation(cyclicChangeOverTimeMap, block, "");
      forceAddCopperOxidation(cyclicChangeOverTimeMap, block, "waxed_");
   }

   private static void forceAddCopperOxidation(Map<class_2680, class_2680> cyclicChangeOverTimeMap, String block, String prefix) {
      class_2960 unaffectedId = class_2960.method_60656(prefix + block);
      if (block.equals("copper")) {
         unaffectedId = class_2960.method_60656(prefix + "copper_block");
      }

      class_2960 exposedId = class_2960.method_60656(prefix + "exposed_" + block);
      class_2960 weatheredId = class_2960.method_60656(prefix + "weathered_" + block);
      class_2960 oxidizedId = class_2960.method_60656(prefix + "oxidized_" + block);
      class_2248 unaffected = (class_2248)class_7923.field_41175.method_17966(unaffectedId).orElse(null);
      class_2248 exposed = (class_2248)class_7923.field_41175.method_17966(exposedId).orElse(null);
      class_2248 weathered = (class_2248)class_7923.field_41175.method_17966(weatheredId).orElse(null);
      class_2248 oxidized = (class_2248)class_7923.field_41175.method_17966(oxidizedId).orElse(null);
      if (unaffected != null && exposed != null && weathered != null && oxidized != null) {
         UnmodifiableIterator var11 = unaffected.method_9595().method_11662().iterator();

         while (var11.hasNext()) {
            class_2680 state = (class_2680)var11.next();
            cyclicChangeOverTimeMap.put(state, exposed.method_34725(state));
         }

         var11 = exposed.method_9595().method_11662().iterator();

         while (var11.hasNext()) {
            class_2680 state = (class_2680)var11.next();
            cyclicChangeOverTimeMap.put(state, weathered.method_34725(state));
         }

         var11 = weathered.method_9595().method_11662().iterator();

         while (var11.hasNext()) {
            class_2680 state = (class_2680)var11.next();
            cyclicChangeOverTimeMap.put(state, oxidized.method_34725(state));
         }

         var11 = oxidized.method_9595().method_11662().iterator();

         while (var11.hasNext()) {
            class_2680 state = (class_2680)var11.next();
            cyclicChangeOverTimeMap.put(state, unaffected.method_34725(state));
         }
      }
   }

   public static class TinkerBlockTransformer {
   }
}
