package com.moulberry.axiom.mask.elements;

import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;
import net.minecraft.class_1959;
import net.minecraft.class_5321;
import net.minecraft.class_6880;

public class BiomeConditionMaskElement implements MaskElement {
   private final class_5321<class_1959> matchBiome;

   public BiomeConditionMaskElement(class_5321<class_1959> matchBiome) {
      this.matchBiome = matchBiome;
   }

   @Override
   public boolean test(MaskContext context) {
      class_6880<class_1959> biome = context.getBiome();
      return biome == null ? false : biome.method_40230().get() == this.matchBiome;
   }

   public class_5321<class_1959> getMatchBiome() {
      return this.matchBiome;
   }
}
