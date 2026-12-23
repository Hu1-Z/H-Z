package net.mcreator.realmrpgskeletons.world.features;

import net.mcreator.realmrpgskeletons.procedures.HasDripstoneSkeletonsProcedure;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.RandomPatchFeature;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;

public class DripstoneCaveSkeletonsFeature extends RandomPatchFeature {
   public DripstoneCaveSkeletonsFeature() {
      super(RandomPatchConfiguration.CODEC);
   }

   public boolean place(FeaturePlaceContext<RandomPatchConfiguration> context) {
      WorldGenLevel world = context.level();
      int x = context.origin().getX();
      int y = context.origin().getY();
      int z = context.origin().getZ();
      return !HasDripstoneSkeletonsProcedure.execute(world, x, y, z) ? false : super.place(context);
   }
}
