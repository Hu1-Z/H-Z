package fi.dy.masa.litematica.gui;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.gui.widgets.WidgetListSchematicVersions;
import fi.dy.masa.litematica.gui.widgets.WidgetSchematicVersion;
import fi.dy.masa.litematica.schematic.projects.SchematicProject;
import fi.dy.masa.litematica.schematic.projects.SchematicVersion;
import fi.dy.masa.litematica.selection.SelectionManager;
import fi.dy.masa.litematica.util.SchematicUtils;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiConfirmAction;
import fi.dy.masa.malilib.gui.GuiListBase;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.interfaces.ISelectionListener;
import fi.dy.masa.malilib.interfaces.ICompletionListener;
import fi.dy.masa.malilib.interfaces.IConfirmationListener;
import fi.dy.masa.malilib.util.GuiUtils;
import fi.dy.masa.malilib.util.PositionUtils;
import fi.dy.masa.malilib.util.StringUtils;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;

public class GuiSchematicProjectManager
   extends GuiListBase<SchematicVersion, WidgetSchematicVersion, WidgetListSchematicVersions>
   implements ISelectionListener<SchematicVersion>,
   ICompletionListener {
   private final SchematicProject project;

   public GuiSchematicProjectManager(SchematicProject project) {
      super(10, 24);
      this.project = project;
      this.title = StringUtils.translate("litematica.gui.title.schematic_project_manager", new Object[0]);
   }

   protected int getBrowserWidth() {
      return this.width - 20;
   }

   protected int getBrowserHeight() {
      return this.height - 74;
   }

   public void initGui() {
      super.initGui();
      this.createElements();
   }

   private void createElements() {
      int x = 10;
      int y = this.height - 46;
      x += this.createButton(x, y, false, GuiSchematicProjectManager.ButtonListener.Type.SAVE_VERSION);
      x += this.createButton(x, y, false, GuiSchematicProjectManager.ButtonListener.Type.OPEN_AREA_EDITOR);
      x += this.createButton(x, y, false, GuiSchematicProjectManager.ButtonListener.Type.MOVE_ORIGIN);
      x += this.createButton(x, y, false, GuiSchematicProjectManager.ButtonListener.Type.PLACE_TO_WORLD);
      x += this.createButton(x, y, false, GuiSchematicProjectManager.ButtonListener.Type.DELETE_AREA);
      y += 22;
      int var8 = 10;
      var8 += this.createButton(var8, y, false, GuiSchematicProjectManager.ButtonListener.Type.OPEN_PROJECT_BROWSER);
      var8 += this.createButton(var8, y, false, GuiSchematicProjectManager.ButtonListener.Type.CLOSE_PROJECT);
   }

   private int createButton(int x, int y, boolean rightAlign, GuiSchematicProjectManager.ButtonListener.Type type) {
      ButtonGeneric button = new ButtonGeneric(x, y, -1, rightAlign, type.getTranslationKey(), new Object[0]);
      String hover = type.getHoverText();
      if (hover != null) {
         button.setHoverStrings(new String[]{hover});
      }

      this.addButton(button, new GuiSchematicProjectManager.ButtonListener(type, this));
      return button.getWidth() + 2;
   }

   private void reCreateGuiElements() {
      this.clearButtons();
      this.clearWidgets();
      this.createElements();
   }

   protected ISelectionListener<SchematicVersion> getSelectionListener() {
      return this;
   }

   public void onSelectionChange(@Nullable SchematicVersion entry) {
      if (entry != null) {
         this.project.switchVersion(entry, true);
         ((WidgetListSchematicVersions)this.getListWidget()).refreshEntries();
      }

      this.reCreateGuiElements();
   }

   public void onTaskCompleted() {
      ((WidgetListSchematicVersions)this.getListWidget()).refreshEntries();
   }

   protected WidgetListSchematicVersions createListWidget(int listX, int listY) {
      return new WidgetListSchematicVersions(listX, listY, this.getBrowserWidth() - 186, this.getBrowserHeight(), this.project, this);
   }

   private static class ButtonListener implements IButtonActionListener {
      private final GuiSchematicProjectManager.ButtonListener.Type type;
      private final GuiSchematicProjectManager gui;

      public ButtonListener(GuiSchematicProjectManager.ButtonListener.Type type, GuiSchematicProjectManager gui) {
         this.type = type;
         this.gui = gui;
      }

      public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
         if (this.type == GuiSchematicProjectManager.ButtonListener.Type.OPEN_PROJECT_BROWSER) {
            GuiSchematicProjectsBrowser gui = new GuiSchematicProjectsBrowser();
            GuiBase.openGui(gui);
         } else if (this.type == GuiSchematicProjectManager.ButtonListener.Type.SAVE_VERSION) {
            SchematicUtils.saveSchematic(false);
         } else if (this.type == GuiSchematicProjectManager.ButtonListener.Type.OPEN_AREA_EDITOR) {
            SelectionManager manager = DataManager.getSelectionManager();
            if (manager.getCurrentSelection() != null) {
               manager.openEditGui(GuiUtils.getCurrentScreen());
            }
         } else if (this.type == GuiSchematicProjectManager.ButtonListener.Type.PLACE_TO_WORLD) {
            GuiSchematicProjectManager.PlaceToWorldExecutor executor = new GuiSchematicProjectManager.PlaceToWorldExecutor();
            String title = "litematica.gui.title.schematic_projects.confirm_place_to_world";
            String msg = "litematica.gui.message.schematic_projects.confirm_place_to_world";
            GuiConfirmAction gui = new GuiConfirmAction(320, title, executor, this.gui, msg, new Object[0]);
            GuiBase.openGui(gui);
         } else if (this.type == GuiSchematicProjectManager.ButtonListener.Type.DELETE_AREA) {
            GuiSchematicProjectManager.DeleteAreaExecutor executor = new GuiSchematicProjectManager.DeleteAreaExecutor();
            String title = "litematica.gui.title.schematic_projects.confirm_delete_area";
            String msg = "litematica.gui.message.schematic_projects.confirm_delete_area";
            GuiConfirmAction gui = new GuiConfirmAction(320, title, executor, this.gui, msg, new Object[0]);
            GuiBase.openGui(gui);
         } else if (this.type == GuiSchematicProjectManager.ButtonListener.Type.MOVE_ORIGIN) {
            SchematicProject project = DataManager.getSchematicProjectsManager().getCurrentProject();
            if (project != null) {
               project.setOrigin(PositionUtils.getEntityBlockPos(this.gui.mc.player));
               this.gui.reCreateGuiElements();
            }
         } else if (this.type == GuiSchematicProjectManager.ButtonListener.Type.CLOSE_PROJECT) {
            DataManager.getSchematicProjectsManager().closeCurrentProject();
            GuiSchematicProjectsBrowser gui = new GuiSchematicProjectsBrowser();
            GuiBase.openGui(gui);
         }
      }

      public enum Type {
         CLOSE_PROJECT("litematica.gui.button.schematic_projects.close_project"),
         DELETE_AREA("litematica.gui.button.schematic_projects.delete_area", "litematica.gui.button.hover.schematic_projects.delete_area"),
         MOVE_ORIGIN("litematica.gui.button.schematic_projects.move_origin_to_player", "litematica.gui.button.hover.schematic_projects.move_origin_to_player"),
         OPEN_AREA_EDITOR("litematica.gui.button.schematic_projects.open_area_editor"),
         OPEN_PROJECT_BROWSER("litematica.gui.button.schematic_projects.open_project_browser"),
         PLACE_TO_WORLD("litematica.gui.button.schematic_projects.place_to_world", "litematica.gui.button.hover.schematic_projects.place_to_world_warning"),
         SAVE_VERSION("litematica.gui.button.schematic_projects.save_version", "litematica.gui.button.hover.schematic_projects.save_new_version");

         private final String translationKey;
         @Nullable
         private final String hoverText;

         Type(String label) {
            this(label, null);
         }

         Type(String translationKey, String hoverText) {
            this.translationKey = translationKey;
            this.hoverText = hoverText;
         }

         public String getTranslationKey() {
            return this.translationKey;
         }

         @Nullable
         public String getHoverText() {
            return this.hoverText != null ? StringUtils.translate(this.hoverText, new Object[0]) : null;
         }
      }
   }

   public static class DeleteAreaExecutor implements IConfirmationListener {
      public boolean onActionConfirmed() {
         DataManager.getSchematicProjectsManager().deleteLastSeenArea(Minecraft.getInstance());
         return true;
      }

      public boolean onActionCancelled() {
         return false;
      }
   }

   public static class PlaceToWorldExecutor implements IConfirmationListener {
      public boolean onActionConfirmed() {
         DataManager.getSchematicProjectsManager().pasteCurrentVersionToWorld();
         return true;
      }

      public boolean onActionCancelled() {
         return false;
      }
   }
}
