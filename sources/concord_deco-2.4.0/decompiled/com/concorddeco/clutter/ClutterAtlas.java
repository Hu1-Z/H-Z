package com.concorddeco.clutter;

import com.concorddeco.platform.Ids;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

public final class ClutterAtlas {
   public static final ResourceLocation TEXTURE = Ids.of("concord_deco", "textures/block/decor/clutter_atlas.png");
   public static final ClutterAtlas.Range CORNER_WEB = new ClutterAtlas.Range(0, 64);
   public static final ClutterAtlas.Range EDGE_WEB = new ClutterAtlas.Range(64, 32);
   public static final ClutterAtlas.Range STRAND = new ClutterAtlas.Range(96, 16);
   public static final ClutterAtlas.Range STREAK = new ClutterAtlas.Range(112, 64);
   public static final ClutterAtlas.Range PATCH = new ClutterAtlas.Range(176, 48);
   public static final ClutterAtlas.Range DUST = new ClutterAtlas.Range(224, 32);
   public static final int STREAK_KINDS = 4;
   public static final int PATCH_KINDS = 4;
   private static final int TILES = 16;
   private static final float INSET = 0.015625F;

   private ClutterAtlas() {
   }

   public static float u(int tile, float u) {
      return (tile % 16 + 0.015625F + u * 0.96875F) / 16.0F;
   }

   public static float v(int tile, float v) {
      return (tile / 16 + 0.015625F + v * 0.96875F) / 16.0F;
   }

   public record Range(int first, int count) {
      public int pick(RandomSource random) {
         return this.first + random.nextInt(this.count);
      }

      public int pick(RandomSource random, int kind, int kinds) {
         int each = this.count / kinds;
         return this.first + kind * each + random.nextInt(each);
      }
   }
}
