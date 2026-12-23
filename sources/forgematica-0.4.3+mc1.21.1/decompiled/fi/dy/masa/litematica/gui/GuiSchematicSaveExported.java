package fi.dy.masa.litematica.gui;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.gui.widgets.WidgetSchematicBrowser;
import fi.dy.masa.litematica.util.FileType;
import fi.dy.masa.litematica.util.WorldUtils;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.Message.MessageType;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.widgets.WidgetFileBrowserBase.DirectoryEntryType;
import fi.dy.masa.malilib.util.FileNameUtils;
import fi.dy.masa.malilib.util.StringUtils;
import java.io.File;

public class GuiSchematicSaveExported extends GuiSchematicSaveBase {
   private final GuiSchematicManager.ExportType exportType;
   private final DirectoryEntryType type;
   private final File dirSource;
   private final String inputFileName;

   public GuiSchematicSaveExported(DirectoryEntryType type, File dirSource, String inputFileName, GuiSchematicManager.ExportType exportType) {
      super(null);
      this.exportType = exportType;
      this.type = type;
      this.dirSource = dirSource;
      this.inputFileName = inputFileName;
      this.defaultText = FileNameUtils.getFileNameWithoutExtension(inputFileName);
      this.title = StringUtils.translate("litematica.gui.title.save_exported_schematic", new Object[]{exportType.getDisplayName(), inputFileName});
      this.useTitleHierarchy = false;
   }

   @Override
   public String getBrowserContext() {
      return "schematic_save_exported";
   }

   @Override
   public File getDefaultDirectory() {
      return DataManager.getSchematicsBaseDirectory();
   }

   @Override
   protected IButtonActionListener createButtonListener(GuiSchematicSaveBase.ButtonType type) {
      return new GuiSchematicSaveExported.ButtonListener(type, this);
   }

   private static class ButtonListener implements IButtonActionListener {
      private final GuiSchematicSaveExported gui;
      private final GuiSchematicSaveBase.ButtonType type;

      public ButtonListener(GuiSchematicSaveBase.ButtonType type, GuiSchematicSaveExported gui) {
         this.type = type;
         this.gui = gui;
      }

      public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
         if (this.type == GuiSchematicSaveBase.ButtonType.SAVE) {
            File dir = ((WidgetSchematicBrowser)this.gui.getListWidget()).getCurrentDirectory();
            String fileName = this.gui.getTextFieldText();
            if (!dir.isDirectory()) {
               this.gui.addMessage(MessageType.ERROR, "litematica.error.schematic_save.invalid_directory", new Object[]{dir.getAbsolutePath()});
               return;
            }

            if (fileName.isEmpty()) {
               this.gui.addMessage(MessageType.ERROR, "litematica.error.schematic_save.invalid_schematic_name", new Object[]{fileName});
               return;
            }

            if (this.gui.type == DirectoryEntryType.FILE) {
               File inDir = this.gui.dirSource;
               String inFile = this.gui.inputFileName;
               boolean override = GuiBase.isShiftDown();
               boolean ignoreEntities = this.gui.checkboxIgnoreEntities.isChecked();
               FileType fileType = FileType.fromFile(new File(inDir, inFile));
               if (fileType == FileType.LITEMATICA_SCHEMATIC) {
                  if (this.gui.exportType == GuiSchematicManager.ExportType.V6_LITEMATIC) {
                     if (WorldUtils.convertLitematicaSchematicToV6LitematicaSchematic(inDir, inFile, dir, fileName, ignoreEntities, override, this.gui)) {
                        this.gui.addMessage(MessageType.SUCCESS, "litematica.message.litematic_downgrade_exported_as", new Object[]{fileName});
                        ((WidgetSchematicBrowser)this.gui.getListWidget()).refreshEntries();
                     }
                  } else if (this.gui.exportType == GuiSchematicManager.ExportType.SCHEMATIC) {
                     if (WorldUtils.convertLitematicaSchematicToSchematicaSchematic(inDir, inFile, dir, fileName, ignoreEntities, override, this.gui)) {
                        this.gui.addMessage(MessageType.SUCCESS, "litematica.message.schematic_exported_as", new Object[]{fileName});
                        ((WidgetSchematicBrowser)this.gui.getListWidget()).refreshEntries();
                     }
                  } else if (this.gui.exportType == GuiSchematicManager.ExportType.VANILLA
                     && WorldUtils.convertLitematicaSchematicToVanillaStructure(inDir, inFile, dir, fileName, ignoreEntities, override, this.gui)) {
                     this.gui.addMessage(MessageType.SUCCESS, "litematica.message.schematic_exported_as", new Object[]{fileName});
                     ((WidgetSchematicBrowser)this.gui.getListWidget()).refreshEntries();
                  }

                  return;
               }
            }

            this.gui.addMessage(MessageType.ERROR, "litematica.error.schematic_export.unsupported_type", new Object[]{this.gui.inputFileName});
         }
      }
   }
}
