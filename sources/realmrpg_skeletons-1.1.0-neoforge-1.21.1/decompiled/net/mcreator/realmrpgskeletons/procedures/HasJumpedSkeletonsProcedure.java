package net.mcreator.realmrpgskeletons.procedures;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.LevelAccessor;

public class HasJumpedSkeletonsProcedure {
   public static boolean execute(LevelAccessor world, double x, double y, double z) {
      return world.getBiome(BlockPos.containing(x, y, z))
            .is(TagKey.create(Registries.BIOME, ResourceLocation.parse("realmrpg_skeletons:has_jumped_skeletons")))
         && !world.getBiome(BlockPos.containing(x, y, z)).is(TagKey.create(Registries.BIOME, ResourceLocation.parse("realmrpg_skeletons:has_burnt_skeletons")))
         && !world.getBiome(BlockPos.containing(x, y, z)).is(TagKey.create(Registries.BIOME, ResourceLocation.parse("realmrpg_skeletons:has_snow_skeletons")))
         && !world.getBiome(BlockPos.containing(x, y, z)).is(TagKey.create(Registries.BIOME, ResourceLocation.parse("realmrpg_skeletons:has_no_skeletons")));
   }
}
