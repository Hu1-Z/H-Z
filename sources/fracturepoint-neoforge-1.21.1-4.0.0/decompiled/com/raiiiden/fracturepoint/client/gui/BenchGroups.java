package com.raiiiden.fracturepoint.client.gui;

import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.init.FPRecipes;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.Gear;
import com.raiiiden.fracturepoint.workstation.WorkstationRecipe;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

final class BenchGroups {
   private static final List<String> KITS = List.of(
      "beta7", "fsb", "ghillie", "insurgency", "iz", "killa", "nato", "ratnik", "soviet", "sso", "tagilla", "balaclava"
   );
   private static final List<String> RUSSIAN = List.of("mashinegunner_ru", "razvetchik", "ru_", "shturmovik_ru", "shturmovikv2", "squad_lider_ru");
   private static final Map<WorkstationRecipe, ResourceLocation> IDS = new IdentityHashMap<>();

   private BenchGroups() {
   }

   static String key(BenchGroups.Mode mode, WorkstationRecipe recipe, Item item) {
      String path = BuiltInRegistries.ITEM.getKey(item).getPath();
      if (path.startsWith("fracturepoint_")) {
         path = path.substring("fracturepoint_".length());
      }

      ArmorDefinition gear = Gear.of(item);
      if (mode == BenchGroups.Mode.TYPE) {
         if (gear != null) {
            String type = gear.category().name().toLowerCase(Locale.ROOT);
            return type.equals("accessory") ? "accessories" : type;
         } else {
            return folder(recipe, path);
         }
      } else {
         for (String kit : KITS) {
            if (path.equals(kit) || path.startsWith(kit + "_")) {
               return kit;
            }
         }

         for (String piece : RUSSIAN) {
            if (path.startsWith(piece)) {
               return "russian";
            }
         }

         return gear != null ? "other_gear" : folder(recipe, path);
      }
   }

   static List<WorkstationRecipe> load(Level level) {
      IDS.clear();
      List<WorkstationRecipe> out = new ArrayList<>();

      for (RecipeHolder<WorkstationRecipe> holder : level.getRecipeManager().getAllRecipesFor((RecipeType)FPRecipes.BALLISTICS_BENCH_TYPE.get())) {
         IDS.put((WorkstationRecipe)holder.value(), holder.id());
         out.add((WorkstationRecipe)holder.value());
      }

      return out;
   }

   static ResourceLocation id(WorkstationRecipe recipe) {
      ResourceLocation id = IDS.get(recipe);
      return id != null ? id : FracturePoint.id("unknown");
   }

   private static String folder(WorkstationRecipe recipe, String path) {
      if (path.contains("goggles")) {
         return "goggles";
      }

      String[] parts = id(recipe).getPath().split("/");
      return parts.length >= 3 ? parts[1] : "other";
   }

   static Component name(BenchGroups.Mode mode, String key) {
      String lang = "gui.fracturepoint.bench." + (mode == BenchGroups.Mode.SET ? "set." : "type.") + key;
      StringBuilder fallback = new StringBuilder();

      for (String word : key.split("_")) {
         if (!word.isEmpty()) {
            if (!fallback.isEmpty()) {
               fallback.append(' ');
            }

            fallback.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
         }
      }

      return Component.translatableWithFallback(lang, fallback.toString());
   }

   enum Mode {
      SET,
      TYPE;
   }
}
