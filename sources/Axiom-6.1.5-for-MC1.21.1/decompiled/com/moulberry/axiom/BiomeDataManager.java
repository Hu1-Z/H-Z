package com.moulberry.axiom;

import com.moulberry.axiom.utils.ARGB32;
import com.moulberry.axiom.utils.StringUtils;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import net.minecraft.class_1959;
import net.minecraft.class_1972;
import net.minecraft.class_2378;
import net.minecraft.class_2477;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5321;
import net.minecraft.class_634;
import net.minecraft.class_7924;
import net.minecraft.class_6880.class_6883;

public class BiomeDataManager {
   private static final BiomeDataManager INSTANCE = new BiomeDataManager();
   private WeakReference<class_2378<class_1959>> biomeRegistryReference = null;
   private List<BiomeDataManager.BiomeDataEntry> biomes = new ArrayList<>();
   private Map<class_5321<class_1959>, BiomeDataManager.BiomeDataEntry> biomeMap = new HashMap<>();
   private boolean justRefreshed = false;

   public static BiomeDataManager get() {
      class_634 connection = class_310.method_1551().method_1562();
      Optional<class_2378<class_1959>> registry = connection == null ? Optional.empty() : connection.method_29091().method_33310(class_7924.field_41236);
      if (registry.isEmpty()) {
         return null;
      }

      INSTANCE.justRefreshed = false;
      class_2378<class_1959> currentRegistry = registry.get();
      if (INSTANCE.biomeRegistryReference == null || !INSTANCE.biomeRegistryReference.refersTo(currentRegistry)) {
         INSTANCE.refresh(currentRegistry);
      }

      return INSTANCE;
   }

   private static int getFogColor(class_1959 biome) {
      return biome.method_24376();
   }

   private void refresh(class_2378<class_1959> registry) {
      this.biomes.clear();
      this.biomeMap.clear();
      this.biomeRegistryReference = new WeakReference<>(registry);
      int plainsFog = getFogColor((class_1959)((class_6883)registry.method_40264(class_1972.field_9451).orElseThrow()).comp_349());
      int plainsFogRed = ARGB32.red(plainsFog);
      int plainsFogGreen = ARGB32.green(plainsFog);
      int plainsFogBlue = ARGB32.blue(plainsFog);

      for (Entry<class_5321<class_1959>, class_1959> entry : registry.method_29722()) {
         class_5321<class_1959> biomeKey = entry.getKey();
         String biomeKeyPath = biomeKey.method_29177().method_12832();
         class_2960 location = biomeKey.method_29177();
         String biomeTranslationKey = "biome." + location.method_12836() + "." + location.method_12832();
         String biomeString = class_2477.method_10517().method_4679(biomeTranslationKey, StringUtils.convertResourceToPretty(location));
         class_1959 biome = entry.getValue();
         int biomeFog = getFogColor(biome);
         int biomeFogRed = ARGB32.red(biomeFog);
         int biomeFogGreen = ARGB32.green(biomeFog);
         int biomeFogBlue = ARGB32.blue(biomeFog);
         int redDistance = plainsFogRed - biomeFogRed;
         int greenDistance = plainsFogGreen - biomeFogGreen;
         int blueDistance = plainsFogBlue - biomeFogBlue;
         double biomeFogDistance = Math.sqrt(redDistance * redDistance + greenDistance * greenDistance + blueDistance * blueDistance);
         int biomeColour;
         if (biomeFogDistance > 200.0) {
            biomeColour = biomeFog;
         } else if (!biomeKeyPath.contains("ocean") && !biomeKeyPath.contains("river")) {
            biomeColour = biome.method_8698();
         } else {
            biomeColour = biome.method_8687();
         }

         if (biomeKey == class_1972.field_9473) {
            biomeColour = 0;
         } else if (biomeKey == class_1972.field_9434) {
            biomeColour = 16177072;
         } else if (biomeKey == class_1972.field_28107) {
            biomeColour = 8743515;
         } else if (biomeKey == class_1972.field_29218) {
            biomeColour = 3800852;
         } else if (biomeKey == class_1972.field_37543) {
            biomeColour = 1052688;
         } else if (biomeKey == class_1972.field_9462) {
            biomeColour = 8676244;
         } else if (biomeKey == class_1972.field_42720) {
            biomeColour = 16764128;
         } else if (biomeKey == class_1972.field_9424) {
            biomeColour = 16772039;
         } else if (biomeKey == class_1972.field_9414) {
            biomeColour = 12641781;
         } else if (biomeKey == class_1972.field_9440) {
            biomeColour = 8388352;
         } else if (biomeKey == class_1972.field_9471) {
            biomeColour = 5664066;
         } else if (biomeKey == class_1972.field_38748) {
            biomeColour = 5217576;
         } else if (biomeKey == class_1972.field_9415) {
            biomeColour = 16753920;
         } else if (biomeKey == class_1972.field_9461) {
            biomeColour = 6949386;
         } else if (biomeKey == class_1972.field_22076) {
            biomeColour = 14666;
         } else if (biomeKey == class_1972.field_22077) {
            biomeColour = 9109504;
         } else if (biomeKey == class_1972.field_22075) {
            biomeColour = 4251856;
         } else if (biomeKey == class_1972.field_23859) {
            biomeColour = 6908265;
         } else if (biomeKey == class_1972.field_9411
            || biomeKey == class_1972.field_9465
            || biomeKey == class_1972.field_9442
            || biomeKey == class_1972.field_9447
            || biomeKey == class_1972.field_9457) {
            biomeColour = 13148872;
         } else if (biomeKey == class_1972.field_34472) {
            biomeColour = 13428479;
         } else if (biomeKey == class_1972.field_34471) {
            biomeColour = 11788543;
         } else if (biomeKey == class_1972.field_35115) {
            biomeColour = 10079487;
         } else if (biomeKey == class_1972.field_34474) {
            biomeColour = 8437759;
         } else if (biomeKey == class_1972.field_9454) {
            biomeColour = 6730495;
         } else if (biomeKey == class_1972.field_9478) {
            biomeColour = 5089023;
         } else if (biomeKey == class_1972.field_9453) {
            biomeColour = 1674751;
         }

         BiomeDataManager.BiomeDataEntry biomeDataEntry = new BiomeDataManager.BiomeDataEntry(biomeKey, biomeString, biomeColour);
         this.biomes.add(biomeDataEntry);
         this.biomeMap.put(biomeKey, biomeDataEntry);
      }

      this.biomes.sort(Comparator.comparing(k -> {
         class_5321<class_1959> key = k.key();
         return key.method_29177().toString();
      }));
      this.justRefreshed = true;
   }

   public BiomeDataManager.BiomeDataEntry getData(class_5321<class_1959> key) {
      return this.biomeMap.get(key);
   }

   public List<BiomeDataManager.BiomeDataEntry> biomes() {
      return this.biomes;
   }

   public boolean justRefreshed() {
      return this.justRefreshed;
   }

   public record BiomeDataEntry(class_5321<class_1959> key, String prettyName, int colour) {
   }
}
