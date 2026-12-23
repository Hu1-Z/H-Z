package chovysapocalypsemod.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;

public class TapeItem extends Item {
   public TapeItem() {
      super(new Properties().stacksTo(64).rarity(Rarity.COMMON));
   }
}
