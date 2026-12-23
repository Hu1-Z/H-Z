package fi.dy.masa.litematica.gui;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.gui.widgets.WidgetListSchematicPlacements;
import fi.dy.masa.litematica.gui.widgets.WidgetSchematicPlacement;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacementManager;
import fi.dy.masa.malilib.gui.GuiListBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.interfaces.ISelectionListener;
import fi.dy.masa.malilib.util.StringUtils;
import javax.annotation.Nullable;

public class GuiSchematicPlacementsList
   extends GuiListBase<SchematicPlacement, WidgetSchematicPlacement, WidgetListSchematicPlacements>
   implements ISelectionListener<SchematicPlacement> {
   public final SchematicPlacementManager manager;

   public GuiSchematicPlacementsList() {
      super(12, 30);
      this.title = StringUtils.translate("litematica.gui.title.manage_schematic_placements", new Object[0]);
      this.manager = DataManager.getSchematicPlacementManager();
   }

   protected int getBrowserWidth() {
      return this.width - 20;
   }

   protected int getBrowserHeight() {
      return this.height - 64;
   }

   public void initGui() {
      super.initGui();
      int x = 12;
      int y = this.height - 26;
      GuiMainMenu.ButtonListenerChangeMenu.ButtonType type = GuiMainMenu.ButtonListenerChangeMenu.ButtonType.LOADED_SCHEMATICS;
      String label = StringUtils.translate(type.getLabelKey(), new Object[0]);
      int buttonWidth = this.getStringWidth(label) + 30;
      ButtonGeneric button = new ButtonGeneric(x, y, buttonWidth, 20, label, type.getIcon(), new String[0]);
      this.addButton(button, new GuiMainMenu.ButtonListenerChangeMenu(type, this.getParent()));
      type = GuiMainMenu.ButtonListenerChangeMenu.ButtonType.MAIN_MENU;
      label = StringUtils.translate(type.getLabelKey(), new Object[0]);
      buttonWidth = this.getStringWidth(label) + 20;
      x = this.width - buttonWidth - 10;
      button = new ButtonGeneric(x, y, buttonWidth, 20, label, new String[0]);
      this.addButton(button, new GuiMainMenu.ButtonListenerChangeMenu(type, this.getParent()));
   }

   public void onSelectionChange(@Nullable SchematicPlacement entry) {
      this.manager.setSelectedSchematicPlacement(entry != this.manager.getSelectedSchematicPlacement() ? entry : null);
   }

   protected ISelectionListener<SchematicPlacement> getSelectionListener() {
      return this;
   }

   protected WidgetListSchematicPlacements createListWidget(int listX, int listY) {
      return new WidgetListSchematicPlacements(listX, listY, this.getBrowserWidth(), this.getBrowserHeight(), this);
   }
}
