package dev.imb11.fog.client.compat.polytone;

import dev.imb11.fog.api.FogColors;
import dev.imb11.fog.config.FogConfig;
import dev.imb11.fog.mixin.compat.BiomeEffectsManagerAccessor;
import dev.imb11.mru.LoaderUtils;
import java.util.HashMap;
import java.util.Map;
import net.mehvahdjukaar.polytone.Polytone;
import net.mehvahdjukaar.polytone.biome.BiomeEffectModifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

public class PolytoneCompat {
   private static final Map<String, Integer> darkenCache = new HashMap<>();

   public static boolean shouldUsePolytone() {
      return LoaderUtils.isModInstalled("polytone") && FogConfig.getInstance().prioritizePolytoneFogDefinitions;
   }

   private static int darkenColor(int colorInt, double factor) {
      if (!(factor < 0.0) && !(factor > 1.0)) {
         String key = colorInt + "-" + factor;
         if (darkenCache.containsKey(key)) {
            return darkenCache.get(key);
         }

         int red = colorInt >> 16 & 0xFF;
         int green = colorInt >> 8 & 0xFF;
         int blue = colorInt & 0xFF;
         red = Math.max(0, (int)(red * (1.0 - factor)));
         green = Math.max(0, (int)(green * (1.0 - factor)));
         blue = Math.max(0, (int)(blue * (1.0 - factor)));
         int darkenedColor = red << 16 | green << 8 | blue;
         darkenCache.put(key, darkenedColor);
         return darkenedColor;
      } else {
         throw new IllegalArgumentException("Darkening factor must be between 0 and 1.");
      }
   }

   private static String intToRgbHex(int colorInt) {
      return String.format("#%06X", colorInt);
   }

   public static FogColors getFogColorsFromPolytone(ResourceKey<Biome> biome, FogColors defaultColors) {
      BiomeEffectModifier effects = ((BiomeEffectsManagerAccessor)Polytone.BIOME_MODIFIERS).getEffectsToApply().get(biome);
      if (effects == null) {
         return defaultColors;
      }

      if (effects.fogColor().isEmpty()) {
         return defaultColors;
      }

      int dayColor = (Integer)effects.fogColor().get();
      int nightColor = darkenColor(dayColor, 0.3);
      return new FogColors(intToRgbHex(dayColor), intToRgbHex(nightColor));
   }
}
