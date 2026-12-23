package chovysapocalypsemod.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;

public class ExplosivearrowItem extends Item {
   public ExplosivearrowItem() {
      super(new Properties().stacksTo(64).rarity(Rarity.COMMON));
   }
}
