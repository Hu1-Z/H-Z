package fi.dy.masa.litematica.gui;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.gui.widgets.WidgetSchematicProjectBrowser;
import fi.dy.masa.litematica.schematic.projects.SchematicProject;
import fi.dy.masa.litematica.util.FileType;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiListBase;
import fi.dy.masa.malilib.gui.GuiTextInput;
import fi.dy.masa.malilib.gui.Message.MessageType;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.interfaces.ISelectionListener;
import fi.dy.masa.malilib.gui.widgets.WidgetDirectoryEntry;
import fi.dy.masa.malilib.gui.widgets.WidgetFileBrowserBase.DirectoryEntry;
import fi.dy.masa.malilib.gui.widgets.WidgetFileBrowserBase.DirectoryEntryType;
import fi.dy.masa.malilib.interfaces.IStringConsumerFeedback;
import fi.dy.masa.malilib.util.GuiUtils;
import fi.dy.masa.malilib.util.InfoUtils;
import fi.dy.masa.malilib.util.StringUtils;
import java.io.File;
import javax.annotation.Nullable;

public class GuiSchematicProjectsBrowser
   extends GuiListBase<DirectoryEntry, WidgetDirectoryEntry, WidgetSchematicProjectBrowser>
   implements ISelectionListener<DirectoryEntry> {
   public GuiSchematicProjectsBrowser() {
      super(10, 30);
      this.title = StringUtils.translate("litematica.gui.title.schematic_projects_browser", new Object[0]);
   }

   protected int getBrowserWidth() {
      return this.width - 20;
   }

   protected int getBrowserHeight() {
      return this.height - 58;
   }

   public void initGui() {
      super.initGui();
      this.createElements();
   }

   private void createElements() {
      int x = 10;
      int y = this.height - 24;
      SchematicProject project = DataManager.getSchematicProjectsManager().getCurrentProject();
      if (project != null) {
         x += this.createButton(x, y, false, GuiSchematicProjectsBrowser.ButtonListener.Type.OPEN_MANAGER_GUI);
      }

      x += this.createButton(x, y, false, GuiSchematicProjectsBrowser.ButtonListener.Type.CREATE_PROJECT);
      DirectoryEntry selected = (DirectoryEntry)((WidgetSchematicProjectBrowser)this.getListWidget()).getLastSelectedEntry();
      if (selected != null && FileType.fromFile(selected.getFullPath()) == FileType.JSON) {
         x += this.createButton(x, y, false, GuiSchematicProjectsBrowser.ButtonListener.Type.LOAD_PROJECT);
      }

      if (project != null) {
         x += this.createButton(x, y, false, GuiSchematicProjectsBrowser.ButtonListener.Type.CLOSE_PROJECT);
      }

      GuiMainMenu.ButtonListenerChangeMenu.ButtonType type = GuiMainMenu.ButtonListenerChangeMenu.ButtonType.MAIN_MENU;
      String label = StringUtils.translate(type.getLabelKey(), new Object[0]);
      int buttonWidth = this.getStringWidth(label) + 20;
      this.addButton(
         new ButtonGeneric(this.width - buttonWidth - 10, y, buttonWidth, 20, label, new String[0]), new GuiMainMenu.ButtonListenerChangeMenu(type, null)
      );
   }

   private int createButton(int x, int y, boolean rightAlign, GuiSchematicProjectsBrowser.ButtonListener.Type type) {
      ButtonGeneric button = new ButtonGeneric(x, y, -1, rightAlign, type.getTranslationKey(), new Object[0]);
      String hover = type.getHoverText();
      if (hover != null) {
         button.setHoverStrings(new String[]{hover});
      }

      this.addButton(button, new GuiSchematicProjectsBrowser.ButtonListener(type, this));
      return button.getWidth() + 2;
   }

   private void reCreateGuiElements() {
      this.clearButtons();
      this.clearWidgets();
      this.createElements();
   }

   @Nullable
   protected ISelectionListener<DirectoryEntry> getSelectionListener() {
      return this;
   }

   public void onSelectionChange(@Nullable DirectoryEntry entry) {
      this.reCreateGuiElements();
   }

   protected WidgetSchematicProjectBrowser createListWidget(int listX, int listY) {
      return new WidgetSchematicProjectBrowser(listX, listY, 100, 100, this.getSelectionListener());
   }

   private static class ButtonListener implements IButtonActionListener {
      private final GuiSchematicProjectsBrowser.ButtonListener.Type type;
      private final GuiSchematicProjectsBrowser gui;

      public ButtonListener(GuiSchematicProjectsBrowser.ButtonListener.Type type, GuiSchematicProjectsBrowser gui) {
         this.type = type;
         this.gui = gui;
      }

      public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
         if (this.type == GuiSchematicProjectsBrowser.ButtonListener.Type.LOAD_PROJECT) {
            DirectoryEntry entry = (DirectoryEntry)((WidgetSchematicProjectBrowser)this.gui.getListWidget()).getLastSelectedEntry();
            if (entry != null && entry.getType() == DirectoryEntryType.FILE && DataManager.getSchematicProjectsManager().openProject(entry.getFullPath())) {
               SchematicProject project = DataManager.getSchematicProjectsManager().getCurrentProject();
               if (project != null) {
                  GuiSchematicProjectManager gui = new GuiSchematicProjectManager(project);
                  GuiBase.openGui(gui);
                  String name = project.getName();
                  InfoUtils.showGuiOrInGameMessage(MessageType.SUCCESS, "litematica.message.schematic_projects.project_loaded", new Object[]{name});
               } else {
                  InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, "litematica.error.schematic_projects.failed_to_load_project", new Object[0]);
               }
            }
         } else if (this.type == GuiSchematicProjectsBrowser.ButtonListener.Type.CREATE_PROJECT) {
            GuiSchematicProjectsBrowser.ProjectCreator creator = new GuiSchematicProjectsBrowser.ProjectCreator(
               ((WidgetSchematicProjectBrowser)this.gui.getListWidget()).getCurrentDirectory(), this.gui
            );
            GuiTextInput gui = new GuiTextInput(256, "litematica.gui.title.create_schematic_project", "", GuiUtils.getCurrentScreen(), creator);
            GuiBase.openGui(gui);
         } else if (this.type == GuiSchematicProjectsBrowser.ButtonListener.Type.CLOSE_PROJECT) {
            DataManager.getSchematicProjectsManager().closeCurrentProject();
            this.gui.reCreateGuiElements();
         } else if (this.type == GuiSchematicProjectsBrowser.ButtonListener.Type.OPEN_MANAGER_GUI) {
            SchematicProject project = DataManager.getSchematicProjectsManager().getCurrentProject();
            if (project != null) {
               GuiSchematicProjectManager gui = new GuiSchematicProjectManager(project);
               GuiBase.openGui(gui);
            }
         }
      }

      public enum Type {
         OPEN_MANAGER_GUI("litematica.gui.button.schematic_projects.open_manager_gui"),
         LOAD_PROJECT("litematica.gui.button.schematic_projects.load_project"),
         CREATE_PROJECT("litematica.gui.button.schematic_projects.create_project"),
         CLOSE_PROJECT("litematica.gui.button.schematic_projects.close_project");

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

   private static class ProjectCreator implements IStringConsumerFeedback {
      private final File dir;
      private final GuiSchematicProjectsBrowser gui;

      private ProjectCreator(File dir, GuiSchematicProjectsBrowser gui) {
         this.dir = dir;
         this.gui = gui;
      }

      public boolean setString(String projectName) {
         File file = new File(this.dir, projectName + ".json");
         if (!file.exists()) {
            DataManager.getSchematicProjectsManager().createNewProject(this.dir, projectName);
            ((WidgetSchematicProjectBrowser)this.gui.getListWidget()).refreshEntries();
            this.gui.addMessage(MessageType.SUCCESS, "litematica.message.schematic_projects.project_created", new Object[]{projectName});
            return true;
         } else {
            InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, "litematica.error.schematic_projects.project_already_exists", new Object[]{projectName});
            return false;
         }
      }
   }
}
