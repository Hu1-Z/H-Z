package net.mehvahdjukaar.moonlight.api.resources.textures;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.JsonOps;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.IntUnaryOperator;
import net.mehvahdjukaar.moonlight.core.Moonlight;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSources;
import net.minecraft.client.renderer.texture.atlas.sources.PalettedPermutations;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import org.jetbrains.annotations.Nullable;

public final class PalettedPermutationsHelper {
   private static volatile ResourceManager managerThatBuiltThisCache;
   private static volatile Map<ResourceLocation, PalettedPermutationsHelper.PalettedSprite> palettedSpritesByName;

   @Nullable
   public static TextureImage tryResolveImage(ResourceManager manager, ResourceLocation spriteId) {
      PalettedPermutationsHelper.PalettedSprite sprite = getPalettedSprite(manager, spriteId);
      if (sprite == null) {
         return null;
      }

      try {
         return applyPalette(manager, sprite);
      } catch (Exception e) {
         Moonlight.LOGGER.warn("Failed to reconstruct paletted-permutation texture {}: {}", spriteId, e.getMessage());
         return null;
      }
   }

   private static TextureImage applyPalette(ResourceManager manager, PalettedPermutationsHelper.PalettedSprite sprite) throws IOException {
      int[] key = PalettedPermutations.loadPaletteEntryFromImage(manager, sprite.paletteKey());
      int[] perm = PalettedPermutations.loadPaletteEntryFromImage(manager, sprite.permutationPalette());
      IntUnaryOperator mapping = PalettedPermutations.createPaletteMapping(key, perm);

      try (TextureImage base = TextureImage.open(manager, sprite.base())) {
         NativeImage mapped = base.getImage().mappedCopy(mapping);
         return TextureImage.of(mapped, base.getMcMeta());
      }
   }

   public static void invalidate() {
      managerThatBuiltThisCache = null;
      palettedSpritesByName = null;
   }

   @Nullable
   private static PalettedPermutationsHelper.PalettedSprite getPalettedSprite(ResourceManager manager, ResourceLocation spriteId) {
      return getAllPalettedSprites(manager).get(spriteId);
   }

   private static Map<ResourceLocation, PalettedPermutationsHelper.PalettedSprite> getAllPalettedSprites(ResourceManager manager) {
      Map<ResourceLocation, PalettedPermutationsHelper.PalettedSprite> index = palettedSpritesByName;
      if (managerThatBuiltThisCache == manager && index != null) {
         return index;
      }

      synchronized (PalettedPermutationsHelper.class) {
         if (managerThatBuiltThisCache != manager || palettedSpritesByName == null) {
            palettedSpritesByName = scanPalettedSprites(manager);
            managerThatBuiltThisCache = manager;
         }

         return palettedSpritesByName;
      }
   }

   private static Map<ResourceLocation, PalettedPermutationsHelper.PalettedSprite> scanPalettedSprites(ResourceManager manager) {
      Map<ResourceLocation, PalettedPermutationsHelper.PalettedSprite> map = new HashMap<>();
      Map<ResourceLocation, Resource> atlases = manager.listResources("atlases", rl -> rl.getPath().endsWith(".json"));

      for (Entry<ResourceLocation, Resource> entry : atlases.entrySet()) {
         try (BufferedReader reader = entry.getValue().openAsReader()) {
            JsonObject json = GsonHelper.parse(reader);
            JsonArray sources = GsonHelper.getAsJsonArray(json, "sources", null);
            if (sources != null) {
               for (JsonElement el : sources) {
                  SpriteSource source = (SpriteSource)SpriteSources.CODEC.parse(JsonOps.INSTANCE, el).result().orElse(null);
                  if (source instanceof PalettedPermutations pp) {
                     addPermutations(pp, map);
                  }
               }
            }
         } catch (Exception e) {
            Moonlight.LOGGER.warn("Failed to scan atlas {} for paletted permutations: {}", entry.getKey(), e.getMessage());
         }
      }

      if (!map.isEmpty()) {
         Moonlight.LOGGER.debug("Indexed {} virtual paletted-permutation sprites for recoloring", map.size());
      }

      return map;
   }

   private static void addPermutations(PalettedPermutations source, Map<ResourceLocation, PalettedPermutationsHelper.PalettedSprite> map) {
      for (Entry<String, ResourceLocation> perm : source.permutations.entrySet()) {
         String suffix = "_" + perm.getKey();

         for (ResourceLocation base : source.textures) {
            map.put(base.withSuffix(suffix), new PalettedPermutationsHelper.PalettedSprite(base, source.paletteKey, perm.getValue()));
         }
      }
   }

   private record PalettedSprite(ResourceLocation base, ResourceLocation paletteKey, ResourceLocation permutationPalette) {
   }
}
