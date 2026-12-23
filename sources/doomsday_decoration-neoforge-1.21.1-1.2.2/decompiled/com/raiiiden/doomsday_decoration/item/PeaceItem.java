package com.raiiiden.doomsday_decoration.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;

public class PeaceItem extends Item {
   public PeaceItem() {
      super(new Properties().stacksTo(64).rarity(Rarity.EPIC));
   }
}
