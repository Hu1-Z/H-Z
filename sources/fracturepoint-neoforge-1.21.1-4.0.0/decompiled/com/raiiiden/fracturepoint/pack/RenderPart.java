package com.raiiiden.fracturepoint.pack;

import net.minecraft.world.entity.EquipmentSlot;

public enum RenderPart {
   HEAD(EquipmentSlot.HEAD),
   CHEST(EquipmentSlot.CHEST),
   LEGS(EquipmentSlot.LEGS),
   FEET(EquipmentSlot.FEET),
   BODY(EquipmentSlot.CHEST);

   public final EquipmentSlot slot;

   RenderPart(EquipmentSlot slot) {
      this.slot = slot;
   }
}
