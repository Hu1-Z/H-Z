package com.macatmovie.livingwind.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class WindFoliageColorCache {
   private static final int MAX_STATES = 512;
   private static final int MAX_QUADS = 36;
   private static final int MAX_SPRITES = 7;
   private static final int MAX_SAMPLES_AXIS = 12;
   private static final WindFoliageColorCache.Sample[] EMPTY = new WindFoliageColorCache.Sample[0];
   private static final int WEIGHTED_SAMPLE_SLOTS = 8;
   private static final LinkedHashMap<WindFoliageColorCache.StateKey, WindFoliageColorCache.Sample[]> PALETTES = new LinkedHashMap<WindFoliageColorCache.StateKey, WindFoliageColorCache.Sample[]>(
      64, 0.75F, true
   ) {
      @Override
      protected boolean removeEldestEntry(Entry<WindFoliageColorCache.StateKey, WindFoliageColorCache.Sample[]> eldest) {
         return this.size() > 512;
      }
   };

   private WindFoliageColorCache() {
   }

   public static synchronized void clear() {
      PALETTES.clear();
   }

   public static int colorFor(BlockState state, ClientLevel level, BlockPos pos, RandomSource random, boolean preferPetals) {
      WindFoliageColorCache.Sample[] samples = palette(state, preferPetals);
      if (samples.length == 0) {
         return -1;
      }

      WindFoliageColorCache.Sample sample = samples[random.nextInt(samples.length)];
      if (sample.tintIndex() < 0) {
         return sample.rgb();
      }

      int tint = Minecraft.getInstance().getBlockColors().getColor(state, level, pos, sample.tintIndex());
      if (tint == -1) {
         tint = state.is(Blocks.BIRCH_LEAVES) ? FoliageColor.getBirchColor() : state.getMapColor(level, pos).col;
         if (tint == -1 || state.is(WindBlockTags.LEAF_EMITTERS) && isNearlyGray(tint)) {
            tint = FoliageColor.getDefaultColor();
         }
      }

      return !preferPetals && shouldPreserveRawLeafColor(sample.rgb(), tint) ? sample.rgb() : multiply(sample.rgb(), tint);
   }

   public static int leafColor(BlockState state, ClientLevel level, BlockPos pos, RandomSource random, boolean textureColors) {
      if (textureColors) {
         int color = colorFor(state, level, pos, random, false);
         if (color != -1) {
            if (state.is(Blocks.BIRCH_LEAVES) && isNearlyGray(color)) {
               return FoliageColor.getBirchColor() & 16777215;
            }

            return color;
         }
      }

      int tint = Minecraft.getInstance().getBlockColors().getColor(state, level, pos, 0);
      if (tint != -1) {
         return tint & 16777215;
      } else {
         return state.is(Blocks.BIRCH_LEAVES) ? FoliageColor.getBirchColor() & 16777215 : state.getMapColor(level, pos).col & 16777215;
      }
   }

   private static boolean shouldPreserveRawLeafColor(int raw, int tint) {
      if (isNearlyGray(raw)) {
         return false;
      }

      float[] rawHsv = hsv(raw);
      if (isBlueGreyFoliageMask(rawHsv)) {
         return false;
      }

      float[] tintHsv = hsv(tint);
      boolean rawSaturated = rawHsv[1] >= 0.18F && rawHsv[2] >= 0.22F;
      if (!rawSaturated) {
         return false;
      }

      boolean rawIsGreenish = isGreenHue(rawHsv[0]);
      boolean tintIsGreenish = isGreenHue(tintHsv[0]) && tintHsv[1] >= 0.14F;
      if (!rawIsGreenish && tintIsGreenish) {
         return true;
      }

      float hueDiff = Math.abs(rawHsv[0] - tintHsv[0]);
      hueDiff = Math.min(hueDiff, 360.0F - hueDiff);
      return !rawIsGreenish && tintHsv[1] >= 0.18F && hueDiff >= 40.0F;
   }

   private static boolean isBlueGreyFoliageMask(float[] hsv) {
      return hsv[0] >= 180.0F && hsv[0] <= 255.0F && hsv[1] <= 0.42F && hsv[2] >= 0.2F;
   }

   private static boolean isGreenHue(float hue) {
      return hue >= 55.0F && hue <= 170.0F;
   }

   private static float[] hsv(int color) {
      float r = (color >>> 16 & 0xFF) / 255.0F;
      float g = (color >>> 8 & 0xFF) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      float max = Math.max(r, Math.max(g, b));
      float min = Math.min(r, Math.min(g, b));
      float delta = max - min;
      float h;
      if (delta < 1.0E-5F) {
         h = 0.0F;
      } else if (max == r) {
         h = 60.0F * ((g - b) / delta % 6.0F);
      } else if (max == g) {
         h = 60.0F * ((b - r) / delta + 2.0F);
      } else {
         h = 60.0F * ((r - g) / delta + 4.0F);
      }

      if (h < 0.0F) {
         h += 360.0F;
      }

      float s = max <= 0.0F ? 0.0F : delta / max;
      return new float[]{h, s, max};
   }

   private static boolean isNearlyGray(int color) {
      int r = color >>> 16 & 0xFF;
      int g = color >>> 8 & 0xFF;
      int b = color & 0xFF;
      return Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)) < 12;
   }

   private static int multiply(int rgb, int tint) {
      int r = ((rgb >>> 16 & 0xFF) * (tint >>> 16 & 0xFF) + 127) / 255;
      int g = ((rgb >>> 8 & 0xFF) * (tint >>> 8 & 0xFF) + 127) / 255;
      int b = ((rgb & 0xFF) * (tint & 0xFF) + 127) / 255;
      return r << 16 | g << 8 | b;
   }

   private static synchronized WindFoliageColorCache.Sample[] palette(BlockState state, boolean preferPetals) {
      WindFoliageColorCache.StateKey key = new WindFoliageColorCache.StateKey(state, preferPetals);
      WindFoliageColorCache.Sample[] samples = PALETTES.get(key);
      if (samples == null) {
         samples = extract(state, preferPetals);
         PALETTES.put(key, samples);
      }

      return samples;
   }

   private static WindFoliageColorCache.Sample[] extract(BlockState state, boolean preferPetals) {
      try {
         BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
         if (model == null) {
            return EMPTY;
         }

         Set<WindFoliageColorCache.SpriteKey> seen = new HashSet<>();
         Set<String> seenTextureNames = new HashSet<>();
         Map<Long, WindFoliageColorCache.Bucket> buckets = new HashMap<>();
         int[] visited = new int[]{0};
         sampleQuads(model.getQuads(state, null, RandomSource.create(0L)), seen, seenTextureNames, buckets, preferPetals, visited);

         for (Direction direction : Direction.values()) {
            if (seen.size() >= 7 || visited[0] >= 36) {
               break;
            }

            sampleQuads(model.getQuads(state, direction, RandomSource.create(0L)), seen, seenTextureNames, buckets, preferPetals, visited);
         }

         TextureAtlasSprite icon = model.getParticleIcon();
         if (seen.size() < 7 && icon != null && icon.contents() != null && !seenTextureNames.contains(icon.contents().name().toString())) {
            sample(icon, -1, seen, seenTextureNames, buckets, preferPetals);
         }

         if (buckets.isEmpty()) {
            return EMPTY;
         }

         List<WindFoliageColorCache.Bucket> sorted = new ArrayList<>(buckets.values());
         sorted.sort(Comparator.<WindFoliageColorCache.Bucket>comparingInt(b -> b.count).reversed());
         boolean hasTinted = !preferPetals && sorted.stream().anyMatch(b -> b.tintIndex >= 0);
         List<WindFoliageColorCache.Bucket> chosen = new ArrayList<>(Math.min(4, sorted.size()));

         for (WindFoliageColorCache.Bucket bucket : sorted) {
            if ((!hasTinted || bucket.tintIndex >= 0) && (bucket.count >= 2 || chosen.isEmpty())) {
               chosen.add(bucket);
               if (chosen.size() >= 4) {
                  break;
               }
            }
         }

         if (chosen.isEmpty()) {
            return EMPTY;
         }

         int total = 0;

         for (WindFoliageColorCache.Bucket bucket : chosen) {
            total += Math.max(1, bucket.count);
         }

         ArrayList<WindFoliageColorCache.Sample> weighted = new ArrayList<>(8);

         for (WindFoliageColorCache.Bucket bucket : chosen) {
            int copies = Math.max(1, Math.round((float)Math.max(1, bucket.count) / total * 8.0F));

            for (int i = 0; i < copies && weighted.size() < 8; i++) {
               weighted.add(new WindFoliageColorCache.Sample(bucket.rgb(), bucket.tintIndex));
            }
         }

         while (weighted.size() < Math.min(8, chosen.size() * 2)) {
            WindFoliageColorCache.Bucket bucket = chosen.get(weighted.size() % chosen.size());
            weighted.add(new WindFoliageColorCache.Sample(bucket.rgb(), bucket.tintIndex));
         }

         return weighted.toArray(WindFoliageColorCache.Sample[]::new);
      } catch (RuntimeException ex) {
         return EMPTY;
      }
   }

   private static void sampleQuads(
      Iterable<BakedQuad> quads,
      Set<WindFoliageColorCache.SpriteKey> seen,
      Set<String> seenTextureNames,
      Map<Long, WindFoliageColorCache.Bucket> buckets,
      boolean preferPetals,
      int[] visited
   ) {
      for (BakedQuad quad : quads) {
         if (++visited[0] > 36 || seen.size() >= 7) {
            break;
         }

         sample(quad.getSprite(), quad.isTinted() ? quad.getTintIndex() : -1, seen, seenTextureNames, buckets, preferPetals);
      }
   }

   private static void sample(
      TextureAtlasSprite sprite,
      int tintIndex,
      Set<WindFoliageColorCache.SpriteKey> seen,
      Set<String> seenTextureNames,
      Map<Long, WindFoliageColorCache.Bucket> buckets,
      boolean preferPetals
   ) {
      if (sprite != null && sprite.contents() != null) {
         String id = sprite.contents().name().toString();
         if (!id.equals("minecraft:missingno") && seen.add(new WindFoliageColorCache.SpriteKey(id, tintIndex))) {
            seenTextureNames.add(id);
            int width = sprite.contents().width();
            int height = sprite.contents().height();
            if (width > 0 && height > 0) {
               int sx = Math.min(12, width);
               int sy = Math.min(12, height);

               for (int iy = 0; iy < sy; iy++) {
                  int y = (iy * height + height / 2) / sy;

                  for (int ix = 0; ix < sx; ix++) {
                     int x = (ix * width + width / 2) / sx;
                     int rgba = SpritePixelReader.getPixelRGBA(sprite, 0, x, y);
                     if (rgba >>> 24 >= 120) {
                        int r = rgba & 0xFF;
                        int g = rgba >>> 8 & 0xFF;
                        int b = rgba >>> 16 & 0xFF;
                        if (Math.max(r, Math.max(g, b)) >= 72 && (!preferPetals || !(g > r * 1.15) || !(g > b * 1.1) || g - r <= 15)) {
                           int rgbGroup = r >>> 5 << 6 | g >>> 5 << 3 | b >>> 5;
                           long key = (long)(tintIndex + 1) << 9 | rgbGroup;
                           WindFoliageColorCache.Bucket bucket = buckets.computeIfAbsent(key, ignored -> new WindFoliageColorCache.Bucket(tintIndex));
                           bucket.add(r, g, b);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static final class Bucket {
      final int tintIndex;
      int count;
      int red;
      int green;
      int blue;

      Bucket(int tintIndex) {
         this.tintIndex = tintIndex;
      }

      void add(int r, int g, int b) {
         this.count++;
         this.red += r;
         this.green += g;
         this.blue += b;
      }

      int rgb() {
         return this.red / this.count << 16 | this.green / this.count << 8 | this.blue / this.count;
      }
   }

   private record Sample(int rgb, int tintIndex) {
   }

   private record SpriteKey(String name, int tintIndex) {
   }

   private record StateKey(BlockState state, boolean preferPetals) {
   }
}
