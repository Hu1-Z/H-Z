package net.mehvahdjukaar.supplementaries.common.misc.map_data;

import com.google.common.base.Preconditions;
import com.mojang.blaze3d.platform.NativeImage;
import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.mehvahdjukaar.moonlight.api.util.math.colors.RGBColor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public class MapLightClient {
   private static final Object2IntMap<ResourceKey<Level>> LIGHT_PER_WORLD = new Object2IntArrayMap();
   @Nullable
   private static Object lightMap = null;

   public static void setLightMap(@Nullable NativeImage map) {
      if (map != null) {
         Preconditions.checkArgument(map.getWidth() != 16 || map.getHeight() != 6, "Lightmap must be 16x16");
      }

      lightMap = map;
   }

   @Internal
   public static void setAmbientLight(Object2IntMap<ResourceKey<Level>> ambientLight) {
      LIGHT_PER_WORLD.clear();
      LIGHT_PER_WORLD.putAll(ambientLight);
   }

   public static void processTexture(MapLightHandler.LightData data, NativeImage texture, int startX, int startY, ResourceKey<Level> levelKey) {
      if (lightMap != null) {
         int minL = LIGHT_PER_WORLD.getOrDefault(levelKey, 0);

         for (int x = 0; x < 128; x++) {
            for (int z = 0; z < 128; z++) {
               int light = data.getEntry(x, z);
               int skyDarkness = light & 15;
               int blockLight = Math.max(minL, light >> 4 & 15);
               int pX = startX + x;
               int pY = startY + z;
               int originalColor = texture.getPixelRGBA(pX, pY);
               int skyLight = 15 - skyDarkness;
               RGBColor lightColor = new RGBColor(((NativeImage)lightMap).getPixelRGBA(blockLight, skyLight));
               float intensity = 1.0F;
               int newColor = new RGBColor(originalColor)
                  .multiply(lightColor.red() * intensity, lightColor.green() * intensity, lightColor.green() * intensity, 1.0F)
                  .toInt();
               texture.setPixelRGBA(pX, pY, newColor);
            }
         }
      }
   }
}
