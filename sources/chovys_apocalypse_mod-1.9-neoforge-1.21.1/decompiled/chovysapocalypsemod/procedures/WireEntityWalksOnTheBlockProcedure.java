package chovysapocalypsemod.procedures;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class WireEntityWalksOnTheBlockProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         entity.hurt(new DamageSource(world.holderOrThrow(DamageTypes.GENERIC)), 2.0F);
      }
   }
}
