package net.mcreator.createstuffadditions.procedures;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class FlamethrowerPr2ProjectileHitsLivingEntityProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         entity.igniteForSeconds((int)Mth.nextDouble(RandomSource.create(), 10.0, 40.0));
         entity.hurt(new DamageSource(world.holderOrThrow(DamageTypes.LAVA)), 8.0F);
      }
   }
}
