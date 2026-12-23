package com.railwayteam.railways.content.palettes.painting;

import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.registry.CRItems;
import com.tterrag.registrate.util.entry.ItemEntry;
import org.jetbrains.annotations.Nullable;

public record PitcherColor(@Nullable PalettesColor color) {
   public static final PitcherColor SANDY_WATER = new PitcherColor(null);

   public boolean isSandyWater() {
      return this.color == null;
   }

   public ItemEntry<? extends PaintPitcherItem> getItemEntry() {
      return this.isSandyWater() ? CRItems.SANDY_PITCHER : CRItems.FILLED_PITCHERS.get(this.color.ordinal());
   }
}
