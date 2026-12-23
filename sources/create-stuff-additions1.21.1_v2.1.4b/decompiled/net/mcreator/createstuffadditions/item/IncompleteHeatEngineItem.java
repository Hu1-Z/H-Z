package net.mcreator.createstuffadditions.item;

import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;

public class IncompleteHeatEngineItem extends SequencedAssemblyItem {
   public IncompleteHeatEngineItem() {
      super(new Properties().stacksTo(1).rarity(Rarity.COMMON));
   }
}
