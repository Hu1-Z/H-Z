package com.raiiiden.fracturepoint.pack;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem.Type;

public enum GearSlot {
   HEAD(Type.HELMET),
   CHEST(Type.CHESTPLATE),
   LEGS(Type.LEGGINGS),
   FEET(Type.BOOTS),
   NONE(Type.CHESTPLATE);

   public final Type armorType;

   GearSlot(Type armorType) {
      this.armorType = armorType;
   }

   public EquipmentSlot equipmentSlot() {
      return this == NONE ? null : this.armorType.getSlot();
   }
}
