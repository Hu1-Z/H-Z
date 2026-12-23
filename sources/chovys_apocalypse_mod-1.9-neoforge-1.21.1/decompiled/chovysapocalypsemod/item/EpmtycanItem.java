package chovysapocalypsemod.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;

public class EpmtycanItem extends Item {
   public EpmtycanItem() {
      super(new Properties().stacksTo(64).rarity(Rarity.COMMON));
   }
}
