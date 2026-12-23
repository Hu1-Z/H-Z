package noppes.npcs.entity;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import noppes.npcs.CustomEntities;

public class EntityFakeLiving extends LivingEntity {
   public EntityFakeLiving(Level par1Level) {
      super(CustomEntities.entityCustomNpc, par1Level);
   }

   public Iterable<ItemStack> getArmorSlots() {
      return null;
   }

   public ItemStack getItemBySlot(EquipmentSlot slotIn) {
      return null;
   }

   public void setItemSlot(EquipmentSlot slotIn, ItemStack stack) {
   }

   public HumanoidArm getMainArm() {
      return null;
   }
}
