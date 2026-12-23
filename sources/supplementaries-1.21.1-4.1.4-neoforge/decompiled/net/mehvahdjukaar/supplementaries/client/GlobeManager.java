package net.mehvahdjukaar.supplementaries.client;

import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.moonlight.api.resources.textures.SpriteUtils;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.misc.globe.GlobeData;
import net.mehvahdjukaar.supplementaries.common.utils.Credits;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModData;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class GlobeManager {
   public static final List<ResourceLocation> TEXTURES = new ArrayList<>();
   private static final Map<String, GlobeManager.TextureInstance> TEXTURE_CACHE = Maps.newHashMap();
   private static final Map<String, GlobeManager.TextureInstance> SEED_TEXTURE_CACHE = Maps.newHashMap();
   private static final ResourceLocation OVERWORLD_PALETTE = ResourceLocation.withDefaultNamespace("overworld");
   private static final HashMap<ResourceLocation, IntList> DIMENSION_COLORS = new HashMap<>();
   private static final IntList SEPIA_COLORS = new IntArrayList();
   private static final Map<String, GlobeRenderData> NAME_CACHE = new HashMap<>();
   private static final Map<String, Float> MODEL_ID_MAP = new HashMap<>();
   private static int creditsGeneration = -1;
   public static final GlobeRenderData DEFAULT_DATA = new GlobeRenderData() {
      @Override
      public GlobeManager.Model getModel(boolean sepia) {
         return GlobeManager.Model.GLOBE;
      }

      @NotNull
      @Override
      public ResourceLocation getTexture(boolean sepia) {
         if (!ClientConfigs.Blocks.GLOBE_RANDOM.get()) {
            return GlobeManager.SpecialGlobe.EARTH.getTexture(sepia);
         }

         Level level = Minecraft.getInstance().level;
         return level == null ? ModTextures.GLOBE_EARTH_TEXTURE : GlobeManager.getTextureInstance(level, sepia).textureLocation;
      }
   };

   public static void refreshTextures() {
      TEXTURE_CACHE.clear();
      SEED_TEXTURE_CACHE.clear();
   }

   public static GlobeRenderData seededRenderData(long seed) {
      return new GlobeManager.SeededData(seed);
   }

   private static GlobeManager.TextureInstance getTextureInstance(Level world, boolean sepia) {
      return TEXTURE_CACHE.computeIfAbsent(getTextureIdPerDimension(world, sepia), i -> new GlobeManager.TextureInstance(world, sepia));
   }

   private static String getTextureIdPerDimension(Level level, boolean sepia) {
      String id = level.dimension().location().getPath();
      if (sepia) {
         id = id + "_sepia";
      }

      return id;
   }

   public static GlobeRenderData computeRenderData(boolean sheared, @Nullable Component customName) {
      if (creditsGeneration != Credits.generation()) {
         recomputeCache();
      }

      if (sheared) {
         return GlobeManager.SpecialGlobe.SHEARED;
      }

      if (customName != null) {
         GlobeRenderData specialGlobe = NAME_CACHE.get(customName.getString().toLowerCase(Locale.ROOT));
         if (specialGlobe != null) {
            return specialGlobe;
         }
      }

      return DEFAULT_DATA;
   }

   @Nullable
   public static GlobeRenderData supporterRenderData(String playerName) {
      if (creditsGeneration != Credits.generation()) {
         recomputeCache();
      }

      String name = playerName.toLowerCase(Locale.ROOT);
      return !Credits.INSTANCE.globes().containsKey(name) ? null : NAME_CACHE.get(name);
   }

   public static Float getNamedGlobeTextureID(String text) {
      return Float.NEGATIVE_INFINITY;
   }

   public static void refreshColorsAndTextures(ResourceManager manager) {
      DIMENSION_COLORS.clear();
      int targetColors = 13;

      for (ResourceLocation res : manager.listResources("textures/entity/globes/palettes", r -> r.getPath().endsWith(".png")).keySet()) {
         List<Integer> l;
         try {
            l = SpriteUtils.parsePaletteStrip(manager, res, targetColors);
         } catch (Exception e) {
            Supplementaries.LOGGER.error("Failed to read globe palette {}", res, e);
            continue;
         }

         String name = res.getPath();
         name = name.substring(name.lastIndexOf("/") + 1).replace(".png", "");
         if (name.equals("sepia")) {
            SEPIA_COLORS.clear();
            SEPIA_COLORS.addAll(l);
         } else {
            DIMENSION_COLORS.put(ResourceLocation.tryParse(name.replace(".", ":")), new IntArrayList(l));
         }
      }

      if (DIMENSION_COLORS.isEmpty()) {
         Supplementaries.LOGGER.error("Could not find any globe palette in textures/entity/globes/palettes");
      }

      if (SEPIA_COLORS.isEmpty()) {
         Supplementaries.LOGGER.error("Could not find sepia globe palette in textures/entity/globes/palettes");
      }

      recomputeCache();
      refreshTextures();
   }

   private static void recomputeCache() {
      creditsGeneration = Credits.generation();
      NAME_CACHE.clear();

      for (GlobeManager.SpecialGlobe type : GlobeManager.SpecialGlobe.values()) {
         if (type.keyWords.length != 0) {
            if (type.transKeyWord != null && !type.transKeyWord.getString().isEmpty()) {
               NAME_CACHE.put(type.transKeyWord.getString().toLowerCase(Locale.ROOT), type);
            }

            for (String s : type.keyWords) {
               if (!s.isEmpty()) {
                  NAME_CACHE.put(s, type);
               }
            }
         }
      }

      for (Entry<String, ResourceLocation> g : Credits.INSTANCE.globes().entrySet()) {
         ResourceLocation path = g.getValue();
         GlobeManager.Model model = GlobeManager.Model.GLOBE;
         if (path.getPath().contains("globe_wais")) {
            model = GlobeManager.Model.SNOW;
         }

         NAME_CACHE.put(g.getKey(), GlobeManager.SimpleData.of(model, path));
      }

      TEXTURES.clear();
      Set<ResourceLocation> allTextures = new HashSet<>();
      NAME_CACHE.values().forEach(o -> {
         if (o != DEFAULT_DATA && o != GlobeManager.SpecialGlobe.ROUND) {
            ResourceLocation t1 = o.getTexture(false);
            allTextures.add(t1);
            ResourceLocation t2 = o.getTexture(true);
            if (t1 != t2) {
               allTextures.add(t2);
            }
         }
      });
      TEXTURES.addAll(allTextures);
   }

   public enum Model {
      GLOBE,
      FLAT,
      SNOW,
      SHEARED,
      ROUND;
   }

   private record SeededData(long seed) implements GlobeRenderData {
      @Override
      public GlobeManager.Model getModel(boolean sepia) {
         return GlobeManager.Model.GLOBE;
      }

      @NotNull
      @Override
      public ResourceLocation getTexture(boolean sepia) {
         String id = (sepia ? "sepia_" : "") + Long.toHexString(this.seed);
         return GlobeManager.SEED_TEXTURE_CACHE
               .computeIfAbsent(
                  id, i -> new GlobeManager.TextureInstance(GlobeManager.OVERWORLD_PALETTE, GlobeData.createFromSeed(this.seed), sepia, "globe/seed_" + i)
               )
            .textureLocation;
      }
   }

   private record SimpleData(GlobeManager.Model model, @NotNull ResourceLocation texture) implements GlobeRenderData {
      public static GlobeManager.SimpleData of(GlobeManager.Model model, @NotNull ResourceLocation texture) {
         return new GlobeManager.SimpleData(model, texture);
      }

      @Override
      public GlobeManager.Model getModel(boolean sepia) {
         return this.model;
      }

      @NotNull
      @Override
      public ResourceLocation getTexture(boolean sepia) {
         return this.texture;
      }
   }

   private enum SpecialGlobe implements GlobeRenderData {
      FLAT(
         Component.translatable("globe.supplementaries.flat"),
         ModTextures.GLOBE_FLAT_TEXTURE,
         ModTextures.GLOBE_FLAT_TEXTURE_SEPIA,
         GlobeManager.Model.FLAT,
         "flat",
         "flat earth"
      ),
      MOON(
         Component.translatable("globe.supplementaries.moon"),
         ModTextures.GLOBE_MOON_TEXTURE,
         ModTextures.GLOBE_MOON_TEXTURE,
         "moon",
         "luna",
         "selene",
         "cynthia"
      ),
      EARTH(
         Component.translatable("globe.supplementaries.earth"),
         ModTextures.GLOBE_EARTH_TEXTURE,
         ModTextures.GLOBE_EARTH_TEXTURE_SEPIA,
         "earth",
         "terra",
         "gaia",
         "gaea",
         "tierra",
         "tellus",
         "terre"
      ),
      SUN(Component.translatable("globe.supplementaries.sun"), ModTextures.GLOBE_SUN_TEXTURE, ModTextures.GLOBE_SUN_TEXTURE, "sun", "sol", "helios"),
      SHEARED(Component.literal("sheared"), ModTextures.GLOBE_SHEARED_TEXTURE, ModTextures.GLOBE_SHEARED_SEPIA_TEXTURE, GlobeManager.Model.SHEARED),
      ROUND(
         Component.translatable("globe.supplementaries.round"),
         ModTextures.GLOBE_EARTH_TEXTURE,
         ModTextures.GLOBE_EARTH_TEXTURE_SEPIA,
         GlobeManager.Model.ROUND,
         "round",
         "sphere",
         "spherical"
      );

      private final String[] keyWords;
      private final Component transKeyWord;
      private final ResourceLocation texture;
      private final ResourceLocation textureSepia;
      private final GlobeManager.Model model;

      SpecialGlobe(Component tr, ResourceLocation texture, ResourceLocation textureSepia, String... key) {
         this(tr, texture, textureSepia, GlobeManager.Model.GLOBE, key);
      }

      SpecialGlobe(Component tr, ResourceLocation texture, ResourceLocation textureSepia, GlobeManager.Model model, String... keywords) {
         this.keyWords = keywords;
         this.transKeyWord = tr;
         this.texture = texture;
         this.textureSepia = textureSepia;
         this.model = model;
      }

      @NotNull
      @Override
      public ResourceLocation getTexture(boolean sepia) {
         if (this == ROUND) {
            return GlobeManager.DEFAULT_DATA.getTexture(sepia);
         } else {
            return sepia ? this.textureSepia : this.texture;
         }
      }

      @Override
      public GlobeManager.Model getModel(boolean sepia) {
         return this.model;
      }
   }

   private static class TextureInstance implements AutoCloseable {
      private final ResourceLocation textureLocation;
      private final DynamicTexture texture;
      private final ResourceLocation dimensionId;
      private final boolean sepiaColored;

      private TextureInstance(Level world, boolean sepia) {
         this(
            world.dimension().location(),
            (GlobeData)ModData.GLOBE_DATA.getData(world),
            sepia,
            "globe/" + world.dimension().location().toString().replace(":", "_")
         );
      }

      private TextureInstance(ResourceLocation palette, @Nullable GlobeData data, boolean sepia, String name) {
         this.sepiaColored = sepia;
         this.dimensionId = palette;
         RenderUtil.setDynamicTexturesToUseMipmap(true);
         this.texture = new DynamicTexture(32, 16, false);
         RenderUtil.setDynamicTexturesToUseMipmap(false);
         this.updateTexture(data);
         this.textureLocation = Minecraft.getInstance().getTextureManager().register(name, this.texture);
      }

      private static int getRGBA(byte b, ResourceLocation dimension, boolean sepia) {
         if (sepia) {
            return GlobeManager.SEPIA_COLORS.getInt(b);
         }

         IntList l = GlobeManager.DIMENSION_COLORS
            .getOrDefault(dimension, GlobeManager.DIMENSION_COLORS.get(ResourceLocation.withDefaultNamespace("overworld")));
         return l != null ? l.getInt(b) : 1;
      }

      private void updateTexture(@Nullable GlobeData data) {
         if (data != null) {
            for (int i = 0; i < 16; i++) {
               for (int j = 0; j < 32; j++) {
                  this.texture.getPixels().setPixelRGBA(j, i, -13061505);
               }
            }

            int width = data.getTextureWidth();
            int height = data.getTextureHeight();

            for (int y = 0; y < height; y++) {
               for (int x = 0; x < width; x++) {
                  this.texture.getPixels().setPixelRGBA(x, y, getRGBA(data.getPixel(x, y), this.dimensionId, this.sepiaColored));
               }
            }

            RenderUtil.setDynamicTexturesToUseMipmap(true);
            this.texture.upload();
            RenderUtil.setDynamicTexturesToUseMipmap(false);
         }
      }

      @Override
      public void close() {
         this.texture.close();
         Minecraft.getInstance().getTextureManager().release(this.textureLocation);
      }
   }
}
