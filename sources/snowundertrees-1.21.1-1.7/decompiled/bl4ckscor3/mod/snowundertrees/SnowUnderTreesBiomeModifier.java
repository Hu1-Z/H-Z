package bl4ckscor3.mod.snowundertrees;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ClimateSettingsBuilder;
import net.neoforged.neoforge.common.world.BiomeModifier.Phase;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo.Builder;

public record SnowUnderTreesBiomeModifier(Holder<PlacedFeature> snowUnderTreesFeature) implements BiomeModifier {
   public void modify(Holder<Biome> biome, Phase phase, Builder builder) {
      if (phase == Phase.ADD && (Boolean)Configuration.CONFIG.enableBiomeFeature.get()) {
         boolean isSnowyActive = SnowUnderTrees.isSnowyLoaded() && SnowyHandler.isActive(biome);
         if (isSnowyActive || this.shouldAddToBiome(biome, builder.getClimateSettings())) {
            builder.getGenerationSettings().addFeature(Decoration.TOP_LAYER_MODIFICATION.ordinal(), this.snowUnderTreesFeature);
         }
      }
   }

   public boolean shouldAddToBiome(Holder<Biome> biome, ClimateSettingsBuilder climate) {
      return this.isFiltered(biome) ? false : this.isPrecipitationSnow(climate) || this.isManuallyAdded(biome);
   }

   public boolean isPrecipitationSnow(ClimateSettingsBuilder climate) {
      return climate.hasPrecipitation() && climate.getTemperature() < 0.15F;
   }

   public boolean isManuallyAdded(Holder<Biome> biome) {
      return SnowUnderTrees.biomesToAddTo().stream().anyMatch(biome::is);
   }

   public boolean isFiltered(Holder<Biome> biome) {
      return ((List)Configuration.CONFIG.filteredBiomes.get()).stream().map(ResourceLocation::parse).anyMatch(biome::is);
   }

   public MapCodec<? extends BiomeModifier> codec() {
      return (MapCodec<? extends BiomeModifier>)SnowUnderTrees.SNOW_UNDER_TREES_BIOME_MODIFIER_CODEC.get();
   }
}
