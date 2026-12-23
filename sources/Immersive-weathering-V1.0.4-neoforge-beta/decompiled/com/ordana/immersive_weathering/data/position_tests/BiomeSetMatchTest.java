package com.ordana.immersive_weathering.data.position_tests;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

record BiomeSetMatchTest(HolderSet<Biome> biomes) implements IPositionRuleTest {
   public static final String NAME = "biome_match";
   public static final MapCodec<BiomeSetMatchTest> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(RegistryCodecs.homogeneousList(Registries.BIOME).fieldOf("biomes").forGetter(BiomeSetMatchTest::biomes))
         .apply(instance, BiomeSetMatchTest::new)
   );
   static final IPositionRuleTest.Type<BiomeSetMatchTest> TYPE = new IPositionRuleTest.Type<>(CODEC, "biome_match");

   @Override
   public IPositionRuleTest.Type<BiomeSetMatchTest> getType() {
      return TYPE;
   }

   @Override
   public boolean test(Supplier<Holder<Biome>> biome, BlockPos pos, Level level) {
      return this.biomes.contains(biome.get());
   }
}
