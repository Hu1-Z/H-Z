package net.mcreator.createstuffadditions.procedures;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class FlyingOnKeyReleasedProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         if ((entity instanceof LivingEntity _entGetArmor ? _entGetArmor.getItemBySlot(EquipmentSlot.CHEST) : ItemStack.EMPTY)
            .is(ItemTags.create(ResourceLocation.parse("create_sa:jetpack")))) {
            entity.getPersistentData().putBoolean("CsaFlying", false);
         }
      }
   }
}
