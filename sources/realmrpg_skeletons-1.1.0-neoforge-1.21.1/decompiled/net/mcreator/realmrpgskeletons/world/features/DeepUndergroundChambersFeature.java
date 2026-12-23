package net.mcreator.realmrpgskeletons.world.features;

import net.mcreator.realmrpgskeletons.procedures.HasDeepUndergroundChambersProcedure;
import net.mcreator.realmrpgskeletons.world.features.configurations.StructureFeatureConfiguration;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

public class DeepUndergroundChambersFeature extends StructureFeature {
   public DeepUndergroundChambersFeature() {
      super(StructureFeatureConfiguration.CODEC);
   }

   @Override
   public boolean place(FeaturePlaceContext<StructureFeatureConfiguration> context) {
      WorldGenLevel world = context.level();
      int x = context.origin().getX();
      int y = context.origin().getY();
      int z = context.origin().getZ();
      return !HasDeepUndergroundChambersProcedure.execute(world, x, y, z) ? false : super.place(context);
   }
}
