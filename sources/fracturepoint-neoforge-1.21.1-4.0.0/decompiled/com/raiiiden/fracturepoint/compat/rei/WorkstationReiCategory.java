package com.raiiiden.fracturepoint.compat.rei;

import com.raiiiden.fracturepoint.workstation.BatteryChargeRecipe;
import com.raiiiden.fracturepoint.workstation.WorkstationBlock;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.entry.EntryStack;
import net.minecraft.network.chat.Component;

public class WorkstationReiCategory implements DisplayCategory<WorkstationReiDisplay> {
   private static final int COLUMNS = 3;
   private static final int SLOT = 18;
   private static final int GRID_X = 1;
   private static final int GRID_Y = 3;
   private static final int ARROW_X = 62;
   private static final int OUTPUT_X = 96;
   private static final int WIDTH = 124;
   private final WorkstationBlock.WorkstationKind kind;
   private final CategoryIdentifier<WorkstationReiDisplay> category;
   private final EntryStack<?> icon;
   private final int rows;

   public WorkstationReiCategory(WorkstationBlock.WorkstationKind kind, CategoryIdentifier<WorkstationReiDisplay> category, EntryStack<?> icon) {
      this.kind = kind;
      this.category = category;
      this.icon = icon;
      this.rows = kind == WorkstationBlock.WorkstationKind.INDUSTRIAL_PRESS ? 1 : 3;
   }

   public CategoryIdentifier<? extends WorkstationReiDisplay> getCategoryIdentifier() {
      return this.category;
   }

   public Component getTitle() {
      return this.kind.title();
   }

   public Renderer getIcon() {
      return this.icon;
   }

   public int getDisplayWidth(WorkstationReiDisplay display) {
      return 124;
   }

   public int getDisplayHeight() {
      return 3 + this.rows * 18 + (this.kind.hasFuel() ? 18 : 3);
   }

   public List<Widget> setupDisplay(WorkstationReiDisplay display, Rectangle bounds) {
      List<Widget> widgets = new ArrayList<>();
      widgets.add(Widgets.createRecipeBase(bounds));
      int originX = bounds.x + (bounds.width - 124) / 2;
      int originY = bounds.y;

      for (int i = 0; i < display.getInputEntries().size(); i++) {
         int x = originX + 1 + i % 3 * 18;
         int y = originY + 3 + i / 3 * 18;
         widgets.add(Widgets.createSlot(new Point(x, y)).entries((Collection)display.getInputEntries().get(i)).markInput());
      }

      Point output = new Point(originX + 96, originY + this.centreY());
      widgets.add(Widgets.createResultSlotBackground(output));
      widgets.add(Widgets.createSlot(output).entries((Collection)display.getOutputEntries().get(0)).disableBackground().markOutput());
      List<Component> tooltip = new ArrayList<>();
      tooltip.add(Component.translatable("gui.fracturepoint.jei.time", new Object[]{display.recipe().processTime() / 20.0F}));
      if (display.recipe() instanceof BatteryChargeRecipe charge) {
         tooltip.add(Component.translatable("gui.fracturepoint.jei.charge", new Object[]{charge.energyPerCatalyst()}));
      }

      widgets.add(
         Widgets.withTooltip(
            Widgets.createArrow(new Point(originX + 62, originY + this.centreY())).animationDurationTicks(display.recipe().processTime()), tooltip
         )
      );
      if (this.kind.hasFuel()) {
         widgets.add(Widgets.createBurningFire(new Point(originX + 62 + 5, originY + this.centreY() + 18 + 4)).animationDurationTicks(300.0));
      }

      return widgets;
   }

   private int centreY() {
      return 3 + this.rows * 18 / 2 - 8;
   }
}
