package com.railwayteam.railways.content.palettes.painting;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;

public class EmptyPaintPitcherItem extends Item {
   public EmptyPaintPitcherItem(Properties properties) {
      super(properties);
   }

   public static EmptyPaintPitcherItem create(Properties properties) {
      return new EmptyPaintPitcherItem(properties);
   }
}
