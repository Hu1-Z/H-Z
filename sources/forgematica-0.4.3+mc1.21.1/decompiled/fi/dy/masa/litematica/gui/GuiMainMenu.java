package fi.dy.masa.litematica.gui;

import fi.dy.masa.litematica.Reference;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.selection.SelectionMode;
import fi.dy.masa.litematica.tool.ToolMode;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.util.StringUtils;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public class GuiMainMenu extends GuiBase {
   public GuiMainMenu() {
      String version = String.format("v%s", Reference.MOD_VERSION);
      this.title = StringUtils.translate("litematica.gui.title.litematica_main_menu", new Object[]{version});
   }

   public void initGui() {
      super.initGui();
      int x = 12;
      int y = 30;
      int width = this.getButtonWidth();
      this.createChangeMenuButton(x, y, width, GuiMainMenu.ButtonListenerChangeMenu.ButtonType.SCHEMATIC_PLACEMENTS);
      y += 22;
      this.createChangeMenuButton(x, y, width, GuiMainMenu.ButtonListenerChangeMenu.ButtonType.LOADED_SCHEMATICS);
      y += 22;
      this.createChangeMenuButton(x, y, width, GuiMainMenu.ButtonListenerChangeMenu.ButtonType.LOAD_SCHEMATICS);
      y += 44;
      this.createChangeMenuButton(x, y, width, GuiMainMenu.ButtonListenerChangeMenu.ButtonType.AREA_EDITOR);
      y += 22;
      this.createChangeMenuButton(x, y, width, GuiMainMenu.ButtonListenerChangeMenu.ButtonType.AREA_SELECTION_BROWSER);
      y += 22;
      SelectionMode mode = DataManager.getSelectionManager().getSelectionMode();
      String label = StringUtils.translate("litematica.gui.button.area_selection_mode", new Object[]{mode.getDisplayName()});
      ButtonGeneric button = new ButtonGeneric(x, y, width, 20, label, new String[0]);
      this.addButton(button, new GuiMainMenu.ButtonListenerCycleAreaMode(this));
      label = StringUtils.translate("litematica.gui.button.tool_mode", new Object[]{DataManager.getToolMode().getName()});
      int width2 = this.getStringWidth(label) + 10;
      y = this.height - 26;
      button = new ButtonGeneric(x, y, width2, 20, label, new String[0]);
      this.addButton(button, new GuiMainMenu.ButtonListenerCycleToolMode(this));
      x += width + 20;
      int var15 = 30;
      this.createChangeMenuButton(x, var15, width, GuiMainMenu.ButtonListenerChangeMenu.ButtonType.CONFIGURATION);
      var15 += 88;
      this.createChangeMenuButton(x, var15, width, GuiMainMenu.ButtonListenerChangeMenu.ButtonType.SCHEMATIC_MANAGER);
      var15 += 22;
      this.createChangeMenuButton(x, var15, width, GuiMainMenu.ButtonListenerChangeMenu.ButtonType.TASK_MANAGER);
      if (Configs.Generic.UNHIDE_SCHEMATIC_PROJECTS.getBooleanValue()) {
         var15 += 22;
         this.createChangeMenuButton(x, var15, width, GuiMainMenu.ButtonListenerChangeMenu.ButtonType.SCHEMATIC_PROJECTS_MANAGER);
      }
   }

   private void createChangeMenuButton(int x, int y, int width, GuiMainMenu.ButtonListenerChangeMenu.ButtonType type) {
      ButtonGeneric button = new ButtonGeneric(x, y, width, 20, type.getDisplayName(), type.getIcon(), new String[0]);
      if (type == GuiMainMenu.ButtonListenerChangeMenu.ButtonType.AREA_SELECTION_BROWSER && DataManager.getSchematicProjectsManager().hasProjectOpen()) {
         button.setEnabled(false);
         button.setHoverStrings(new String[]{"litematica.gui.button.hover.schematic_projects.area_browser_disabled_currently_in_projects_mode"});
      } else if (type == GuiMainMenu.ButtonListenerChangeMenu.ButtonType.SCHEMATIC_PROJECTS_MANAGER) {
         button.setHoverStrings(new String[]{"litematica.gui.button.hover.schematic_projects.menu_warning"});
      }

      this.addButton(button, new GuiMainMenu.ButtonListenerChangeMenu(type, this));
   }

   private int getButtonWidth() {
      int width = 0;

      for (GuiMainMenu.ButtonListenerChangeMenu.ButtonType type : GuiMainMenu.ButtonListenerChangeMenu.ButtonType.values()) {
         width = Math.max(width, this.getStringWidth(type.getDisplayName()) + 30);
      }

      for (SelectionMode mode : SelectionMode.values()) {
         String label = StringUtils.translate("litematica.gui.button.area_selection_mode", new Object[]{mode.getDisplayName()});
         width = Math.max(width, this.getStringWidth(label) + 10);
      }

      return width;
   }

   public static class ButtonListenerChangeMenu implements IButtonActionListener {
      private final GuiMainMenu.ButtonListenerChangeMenu.ButtonType type;
      @Nullable
      private final Screen parent;

      public ButtonListenerChangeMenu(GuiMainMenu.ButtonListenerChangeMenu.ButtonType type, @Nullable Screen parent) {
         this.type = type;
         this.parent = parent;
      }

      public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
         GuiBase gui = null;
         switch (this.type) {
            case LOADED_SCHEMATICS:
               gui = new GuiSchematicLoadedList();
               break;
            case SCHEMATIC_PLACEMENTS:
               gui = new GuiSchematicPlacementsList();
               break;
            case AREA_SELECTION_BROWSER:
               gui = new GuiAreaSelectionManager();
               break;
            case AREA_EDITOR:
               gui = DataManager.getSelectionManager().getEditGui();
               break;
            case LOAD_SCHEMATICS:
               gui = new GuiSchematicLoad();
               break;
            case SCHEMATIC_MANAGER:
               gui = new GuiSchematicManager();
               break;
            case TASK_MANAGER:
               gui = new GuiTaskManager();
               break;
            case SCHEMATIC_PROJECTS_MANAGER:
               DataManager.getSchematicProjectsManager().openSchematicProjectsGui();
               return;
            case CONFIGURATION:
               GuiBase.openGui(new GuiConfigs());
               return;
            case MAIN_MENU:
               gui = new GuiMainMenu();
         }

         if (gui != null) {
            gui.setParent(this.parent);
            GuiBase.openGui(gui);
         }
      }

      public enum ButtonType {
         LOADED_SCHEMATICS("litematica.gui.button.change_menu.show_loaded_schematics", ButtonIcons.LOADED_SCHEMATICS),
         SCHEMATIC_PLACEMENTS("litematica.gui.button.change_menu.show_schematic_placements", ButtonIcons.SCHEMATIC_PLACEMENTS),
         AREA_SELECTION_BROWSER("litematica.gui.button.change_menu.show_area_selections", ButtonIcons.AREA_SELECTION),
         AREA_EDITOR("litematica.gui.button.change_menu.area_editor", ButtonIcons.AREA_EDITOR),
         LOAD_SCHEMATICS("litematica.gui.button.change_menu.load_schematics_to_memory", ButtonIcons.SCHEMATIC_BROWSER),
         SCHEMATIC_MANAGER("litematica.gui.button.change_menu.schematic_manager", ButtonIcons.SCHEMATIC_MANAGER),
         TASK_MANAGER("litematica.gui.button.change_menu.task_manager", ButtonIcons.TASK_MANAGER),
         SCHEMATIC_PROJECTS_MANAGER("litematica.gui.button.change_menu.schematic_projects_manager", ButtonIcons.SCHEMATIC_PROJECTS),
         CONFIGURATION("litematica.gui.button.change_menu.configuration_menu", ButtonIcons.CONFIGURATION),
         MAIN_MENU("litematica.gui.button.change_menu.to_main_menu", null);

         private final String labelKey;
         private final ButtonIcons icon;

         ButtonType(String labelKey, ButtonIcons icon) {
            this.labelKey = labelKey;
            this.icon = icon;
         }

         public String getLabelKey() {
            return this.labelKey;
         }

         public String getDisplayName() {
            return StringUtils.translate(this.getLabelKey(), new Object[0]);
         }

         public ButtonIcons getIcon() {
            return this.icon;
         }
      }
   }

   private static class ButtonListenerCycleAreaMode implements IButtonActionListener {
      private final GuiMainMenu gui;

      private ButtonListenerCycleAreaMode(GuiMainMenu gui) {
         this.gui = gui;
      }

      public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
         DataManager.getSelectionManager().switchSelectionMode();
         this.gui.initGui();
      }
   }

   private static class ButtonListenerCycleToolMode implements IButtonActionListener {
      private final GuiMainMenu gui;

      private ButtonListenerCycleToolMode(GuiMainMenu gui) {
         this.gui = gui;
      }

      public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
         ToolMode mode = DataManager.getToolMode().cycle(Minecraft.getInstance().player, mouseButton == 0);
         DataManager.setToolMode(mode);
         this.gui.initGui();
      }
   }
}
