package net.mcreator.createstuffadditions.item;

import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;

public class IncompleteBookItem extends SequencedAssemblyItem {
   public IncompleteBookItem() {
      super(new Properties().stacksTo(64).rarity(Rarity.COMMON));
   }
}
