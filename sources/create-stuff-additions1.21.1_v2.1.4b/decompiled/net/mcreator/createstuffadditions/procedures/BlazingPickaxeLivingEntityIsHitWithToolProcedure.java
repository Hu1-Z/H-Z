package net.mcreator.createstuffadditions.procedures;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class BlazingPickaxeLivingEntityIsHitWithToolProcedure {
   public static void execute(Entity entity, ItemStack itemstack) {
      if (entity != null) {
         entity.igniteForSeconds(15.0F);
         if (entity.level().dimension() == Level.NETHER) {
            itemstack.setDamageValue(itemstack.getDamageValue() - 1);
         }
      }
   }
}
