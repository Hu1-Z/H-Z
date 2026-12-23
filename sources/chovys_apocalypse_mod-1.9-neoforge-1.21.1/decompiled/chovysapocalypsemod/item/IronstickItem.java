package chovysapocalypsemod.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;

public class IronstickItem extends Item {
   public IronstickItem() {
      super(new Properties().stacksTo(64).rarity(Rarity.COMMON));
   }
}
