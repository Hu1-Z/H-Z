package chovysapocalypsemod.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;

public class BrokenwatchItem extends Item {
   public BrokenwatchItem() {
      super(new Properties().stacksTo(64).rarity(Rarity.COMMON));
   }
}
