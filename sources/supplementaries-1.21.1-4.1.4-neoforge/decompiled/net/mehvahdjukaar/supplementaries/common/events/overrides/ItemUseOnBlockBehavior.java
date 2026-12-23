package net.mehvahdjukaar.supplementaries.common.events.overrides;

import net.minecraft.world.item.Item;

interface ItemUseOnBlockBehavior extends ItemUseBehavior {
   default boolean altersWorld() {
      return false;
   }

   default boolean shouldBlockMapToItem(Item item) {
      return this.appliesToItem(item);
   }

   default boolean placesBlock() {
      return false;
   }
}
