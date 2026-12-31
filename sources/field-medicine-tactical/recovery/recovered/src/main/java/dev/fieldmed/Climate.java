package dev.fieldmed;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

public enum Climate {
   SNOWY(-75),
   COLD(-25),
   MILD(0),
   HOT(25),
   DESERT(75);

   public final int rate;
   private static final TagKey<Biome> SNOW = common("is_snowy");
   private static final TagKey<Biome> COOL = common("is_cold/overworld");
   private static final TagKey<Biome> ARID = common("is_desert");
   private static final TagKey<Biome> WASTE = common("is_wasteland");
   private static final TagKey<Biome> WARM = common("is_hot/overworld");

   private Climate(int var3) {
      this.rate = var3;
   }

   private static TagKey<Biome> common(String var0) {
      return TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("c", var0));
   }

   static Climate classify(Holder<Biome> var0) {
      float var1 = ((Biome)var0.value()).getBaseTemperature();
      if (!var0.is(SNOW) && (!(var1 < 0.15F) || !((Biome)var0.value()).hasPrecipitation())) {
         if (var0.is(COOL) || var1 < 0.5F) {
            return COLD;
         } else if (var0.is(Biomes.DESERT) || var0.is(ARID)) {
            return DESERT;
         } else {
            return !var0.is(BiomeTags.IS_SAVANNA) && !var0.is(BiomeTags.IS_BADLANDS) && !var0.is(WASTE) && !var0.is(WARM) && !(var1 >= 1.0F) ? MILD : HOT;
         }
      } else {
         return SNOWY;
      }
   }
}
