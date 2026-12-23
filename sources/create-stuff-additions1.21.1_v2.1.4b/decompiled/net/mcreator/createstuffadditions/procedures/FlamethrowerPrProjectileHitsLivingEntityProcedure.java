package net.mcreator.createstuffadditions.procedures;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class FlamethrowerPrProjectileHitsLivingEntityProcedure {
   public static void execute(LevelAccessor world, Entity entity, Entity immediatesourceentity) {
      if (entity != null && immediatesourceentity != null) {
         if (!immediatesourceentity.level().isClientSide()) {
            immediatesourceentity.discard();
         }

         entity.igniteForSeconds((int)Mth.nextDouble(RandomSource.create(), 1.0, 20.0));
         entity.hurt(new DamageSource(world.holderOrThrow(DamageTypes.LAVA)), 4.0F);
      }
   }
}
