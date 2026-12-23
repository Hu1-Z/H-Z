package fi.dy.masa.litematica.gui;

import com.mojang.blaze3d.platform.NativeImage;
import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.gui.widgets.WidgetSchematicBrowser;
import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import fi.dy.masa.litematica.util.FileType;
import fi.dy.masa.malilib.config.IConfigOptionList;
import fi.dy.masa.malilib.config.IConfigOptionListEntry;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiConfirmAction;
import fi.dy.masa.malilib.gui.GuiTextInputFeedback;
import fi.dy.masa.malilib.gui.Message.MessageType;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.ConfigButtonOptionList;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.interfaces.IDirectoryNavigator;
import fi.dy.masa.malilib.gui.interfaces.ISelectionListener;
import fi.dy.masa.malilib.gui.widgets.WidgetFileBrowserBase.DirectoryEntry;
import fi.dy.masa.malilib.interfaces.IStringConsumerFeedback;
import fi.dy.masa.malilib.util.FileCopier;
import fi.dy.masa.malilib.util.FileDeleter;
import fi.dy.masa.malilib.util.FileRenamer;
import fi.dy.masa.malilib.util.InfoUtils;
import fi.dy.masa.malilib.util.StringUtils;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;

public class GuiSchematicManager extends GuiSchematicBrowserBase implements ISelectionListener<DirectoryEntry> {
   private static GuiSchematicManager.PreviewGenerator previewGenerator;
   private GuiSchematicManager.ExportType exportType = GuiSchematicManager.ExportType.V6_LITEMATIC;
   private GuiSchematicManager.EditType editType = GuiSchematicManager.EditType.RENAME_SCHEMATIC;
   private GuiSchematicManager.FileOpType fileOpType = GuiSchematicManager.FileOpType.RENAME_FILE;

   public GuiSchematicManager() {
      super(10, 24);
      this.title = StringUtils.translate("litematica.gui.title.schematic_manager", new Object[0]);
   }

   @Override
   public String getBrowserContext() {
      return "schematic_manager";
   }

   @Override
   public File getDefaultDirectory() {
      return DataManager.getSchematicsBaseDirectory();
   }

   @Override
   protected int getBrowserHeight() {
      return this.height - 60;
   }

   public void initGui() {
      super.initGui();
      this.createButtons();
   }

   private void createButtons() {
      int x = 10;
      int y = this.height - 26;
      if (this.getListWidget() != null) {
         DirectoryEntry selected = (DirectoryEntry)((WidgetSchematicBrowser)this.getListWidget()).getLastSelectedEntry();
         if (selected != null) {
            FileType type = FileType.fromFile(selected.getFullPath());
            if (type == FileType.LITEMATICA_SCHEMATIC) {
               x = this.createButton(x, y, GuiSchematicManager.ButtonListener.Type.EDIT_SCHEMATIC);
               x = this.createButton(x, y, GuiSchematicManager.ButtonListener.Type.EDIT_TYPE);
               x = this.createButton(x, y, GuiSchematicManager.ButtonListener.Type.IMPORT_SCHEMATIC);
               x = this.createButton(x, y, GuiSchematicManager.ButtonListener.Type.EXPORT_SCHEMATIC);
               x = this.createButton(x, y, GuiSchematicManager.ButtonListener.Type.EXPORT_TYPE);
               x = this.createButton(x, y, GuiSchematicManager.ButtonListener.Type.FILE_OPS);
               x = this.createButton(x, y, GuiSchematicManager.ButtonListener.Type.FILE_OPS_TYPE);
            } else if (type == FileType.SPONGE_SCHEMATIC || type == FileType.SCHEMATICA_SCHEMATIC || type == FileType.VANILLA_STRUCTURE) {
               x = this.createButton(x, y, GuiSchematicManager.ButtonListener.Type.IMPORT_SCHEMATIC);
               x = this.createButton(x, y, GuiSchematicManager.ButtonListener.Type.FILE_OPS);
               x = this.createButton(x, y, GuiSchematicManager.ButtonListener.Type.FILE_OPS_TYPE);
            }
         }

         GuiMainMenu.ButtonListenerChangeMenu.ButtonType type = GuiMainMenu.ButtonListenerChangeMenu.ButtonType.MAIN_MENU;
         String label = StringUtils.translate(type.getLabelKey(), new Object[0]);
         int buttonWidth = this.getStringWidth(label) + 20;
         this.addButton(
            new ButtonGeneric(this.width - buttonWidth - 10, y, buttonWidth, 20, label, new String[0]), new GuiMainMenu.ButtonListenerChangeMenu(type, null)
         );
      }
   }

   public void onSelectionChange(@Nullable DirectoryEntry entry) {
      this.clearButtons();
      this.createButtons();
   }

   private int createButton(int x, int y, GuiSchematicManager.ButtonListener.Type type) {
      String label = type.getLabel();
      String hover = type.getHoverText();
      int buttonWidth = this.getStringWidth(label) + 10;
      ButtonGeneric button;
      if (type == GuiSchematicManager.ButtonListener.Type.EDIT_TYPE) {
         buttonWidth = this.getStringWidth(this.editType.getDisplayName()) + 10;
         button = new ConfigButtonOptionList(x, y, buttonWidth, 20, new GuiSchematicManager.EditSchematicWrapper());
         if (this.editType.getHoverText() != null) {
            button.setHoverStrings(new String[]{this.editType.getHoverText()});
         }
      } else if (type == GuiSchematicManager.ButtonListener.Type.EXPORT_TYPE) {
         buttonWidth = this.getStringWidth(this.exportType.getDisplayName()) + 10;
         button = new ConfigButtonOptionList(x, y, buttonWidth, 20, new GuiSchematicManager.ExportTypeWrapper());
         if (this.exportType.getHoverText() != null) {
            button.setHoverStrings(new String[]{this.exportType.getHoverText()});
         }
      } else if (type == GuiSchematicManager.ButtonListener.Type.FILE_OPS_TYPE) {
         buttonWidth = this.getStringWidth(this.fileOpType.getDisplayName()) + 10;
         button = new ConfigButtonOptionList(x, y, buttonWidth, 20, new GuiSchematicManager.FileOpsWrapper());
         if (this.fileOpType.getHoverText() != null) {
            button.setHoverStrings(new String[]{this.fileOpType.getHoverText()});
         }
      } else if (hover != null) {
         button = new ButtonGeneric(x, y, buttonWidth, 20, label, new String[]{hover});
      } else {
         button = new ButtonGeneric(x, y, buttonWidth, 20, label, new String[0]);
      }

      this.addButton(button, new GuiSchematicManager.ButtonListener(type, this));
      return x + buttonWidth + 4;
   }

   @Override
   protected ISelectionListener<DirectoryEntry> getSelectionListener() {
      return this;
   }

   public static boolean setPreviewImage() {
      if (previewGenerator != null) {
         previewGenerator.createAndSetPreviewImage();
         previewGenerator = null;
         return true;
      } else {
         return false;
      }
   }

   public static boolean hasPendingPreviewTask() {
      return previewGenerator != null;
   }

   private record ButtonListener(GuiSchematicManager.ButtonListener.Type type, GuiSchematicManager gui) implements IButtonActionListener {
      public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
         if (this.type == GuiSchematicManager.ButtonListener.Type.EDIT_SCHEMATIC
            && this.gui.editType == GuiSchematicManager.EditType.SET_PREVIEW
            && mouseButton == 1) {
            if (GuiSchematicManager.previewGenerator != null) {
               GuiSchematicManager.previewGenerator = null;
               this.gui.addMessage(MessageType.SUCCESS, "litematica.message.schematic_preview_cancelled", new Object[0]);
            }
         } else {
            DirectoryEntry entry = (DirectoryEntry)((WidgetSchematicBrowser)this.gui.getListWidget()).getLastSelectedEntry();
            if (entry == null) {
               this.gui.addMessage(MessageType.ERROR, "litematica.error.schematic_load.no_schematic_selected", new Object[0]);
            } else {
               Path file = entry.getFullPath().toPath();
               if (Files.exists(file) && Files.isRegularFile(file) && Files.isReadable(file)) {
                  FileType fileType = FileType.fromFile(entry.getFullPath());
                  if (this.type == GuiSchematicManager.ButtonListener.Type.EDIT_SCHEMATIC) {
                     if (fileType == FileType.LITEMATICA_SCHEMATIC) {
                        if (this.gui.editType == GuiSchematicManager.EditType.RENAME_SCHEMATIC) {
                           LitematicaSchematic schematic = LitematicaSchematic.createFromFile(entry.getDirectory(), entry.getName());
                           String oldName = schematic != null ? schematic.getMetadata().getName() : "";
                           GuiBase.openGui(
                              new GuiTextInputFeedback(
                                 256,
                                 "litematica.gui.title.rename_schematic",
                                 oldName,
                                 this.gui,
                                 new GuiSchematicManager.SchematicRenamer(entry.getDirectory().toPath(), entry.getName(), this.gui)
                              )
                           );
                        } else if (this.gui.editType == GuiSchematicManager.EditType.CHANGE_AUTHOR) {
                           LitematicaSchematic schematic = LitematicaSchematic.createFromFile(entry.getDirectory(), entry.getName());
                           String oldName = schematic != null ? schematic.getMetadata().getAuthor() : "";
                           GuiBase.openGui(
                              new GuiTextInputFeedback(
                                 128,
                                 "litematica.gui.title.schematic_change_author",
                                 oldName,
                                 this.gui,
                                 new GuiSchematicManager.SchematicChangeAuthor(entry.getDirectory().toPath(), entry.getName(), this.gui)
                              )
                           );
                        } else if (this.gui.editType == GuiSchematicManager.EditType.SET_PREVIEW) {
                           if (GuiBase.isShiftDown() && GuiBase.isCtrlDown() && GuiBase.isAltDown()) {
                              Path imageFile = entry.getDirectory().toPath().resolve("thumb.png");
                              if (Files.exists(imageFile) && Files.isReadable(imageFile)) {
                                 LitematicaSchematic schematic = LitematicaSchematic.createFromFile(entry.getDirectory(), entry.getName());
                                 if (schematic != null) {
                                    try {
                                       InputStream inputStream = Files.newInputStream(imageFile);
                                       NativeImage image = NativeImage.read(inputStream);
                                       int x = image.getWidth() >= image.getHeight() ? (image.getWidth() - image.getHeight()) / 2 : 0;
                                       int y = image.getHeight() >= image.getWidth() ? (image.getHeight() - image.getWidth()) / 2 : 0;
                                       int longerSide = Math.min(image.getWidth(), image.getHeight());
                                       int previewDimensions = 120;
                                       NativeImage scaled = new NativeImage(previewDimensions, previewDimensions, false);
                                       image.resizeSubRectTo(x, y, longerSide, longerSide, scaled);
                                       int[] pixels = scaled.makePixelArray();
                                       schematic.getMetadata().setPreviewImagePixelData(pixels);
                                       schematic.getMetadata().setTimeModifiedToNow();
                                       if (schematic.writeToFile(entry.getDirectory(), entry.getName(), true)) {
                                          InfoUtils.showGuiAndInGameMessage(MessageType.SUCCESS, "Custom preview image set", new Object[0]);
                                       }

                                       return;
                                    } catch (Exception var16) {
                                    }
                                 }

                                 InfoUtils.showGuiAndInGameMessage(MessageType.ERROR, "Failed to set custom preview image", new Object[0]);
                                 return;
                              }

                              InfoUtils.showGuiAndInGameMessage(MessageType.ERROR, "Image 'thumb.png' not found", new Object[0]);
                              return;
                           }

                           GuiSchematicManager.previewGenerator = new GuiSchematicManager.PreviewGenerator(entry.getDirectory().toPath(), entry.getName());
                           GuiBase.openGui(null);
                           InfoUtils.showGuiAndInGameMessage(
                              MessageType.INFO, "litematica.info.schematic_manager.preview.set_preview_by_taking_a_screenshot", new Object[0]
                           );
                        }
                     } else {
                        this.gui
                           .addMessage(
                              MessageType.ERROR, "litematica.error.schematic_manager.schematic_edit.unsupported_type", new Object[]{file.getFileName()}
                           );
                     }
                  }

                  if (this.type == GuiSchematicManager.ButtonListener.Type.EXPORT_SCHEMATIC) {
                     if (fileType == FileType.LITEMATICA_SCHEMATIC) {
                        GuiSchematicSaveExported gui = new GuiSchematicSaveExported(entry.getType(), entry.getDirectory(), entry.getName(), this.gui.exportType);
                        gui.setParent(this.gui);
                        GuiBase.openGui(gui);
                     } else {
                        this.gui
                           .addMessage(
                              MessageType.ERROR, "litematica.error.schematic_manager.schematic_export.unsupported_type", new Object[]{file.getFileName()}
                           );
                     }
                  } else if (this.type == GuiSchematicManager.ButtonListener.Type.IMPORT_SCHEMATIC) {
                     if (fileType != FileType.LITEMATICA_SCHEMATIC
                        && fileType != FileType.SPONGE_SCHEMATIC
                        && fileType != FileType.SCHEMATICA_SCHEMATIC
                        && fileType != FileType.VANILLA_STRUCTURE) {
                        this.gui
                           .addMessage(
                              MessageType.ERROR, "litematica.error.schematic_manager.schematic_import.unsupported_type", new Object[]{file.getFileName()}
                           );
                     } else {
                        GuiSchematicSaveImported gui = new GuiSchematicSaveImported(entry.getType(), entry.getDirectory(), entry.getName());
                        gui.setParent(this.gui);
                        GuiBase.openGui(gui);
                     }
                  } else if (this.type == GuiSchematicManager.ButtonListener.Type.FILE_OPS) {
                     if (this.gui.fileOpType == GuiSchematicManager.FileOpType.RENAME_FILE) {
                        FileRenamer renamer = new FileRenamer(
                           file, (IDirectoryNavigator)this.gui.getListWidget(), Configs.Generic.DISPLAY_FILE_OPS_FEEDBACK.getBooleanValue()
                        );
                        GuiBase.openGui(new GuiTextInputFeedback(256, "litematica.gui.title.rename_file", entry.getName(), this.gui, renamer));
                     } else if (this.gui.fileOpType == GuiSchematicManager.FileOpType.COPY_FILE) {
                        FileCopier copier = new FileCopier(
                           file, (IDirectoryNavigator)this.gui.getListWidget(), Configs.Generic.DISPLAY_FILE_OPS_FEEDBACK.getBooleanValue()
                        );
                        GuiBase.openGui(new GuiTextInputFeedback(256, "litematica.gui.title.copy_file", entry.getName(), this.gui, copier));
                     } else if (this.gui.fileOpType == GuiSchematicManager.FileOpType.DELETE_FILE) {
                        FileDeleter deleter = new FileDeleter(
                           entry.getFullPath().toPath(),
                           (IDirectoryNavigator)this.gui.getListWidget(),
                           Configs.Generic.DISPLAY_FILE_OPS_FEEDBACK.getBooleanValue()
                        );
                        GuiBase.openGui(
                           new GuiConfirmAction(
                              400,
                              "litematica.gui.title.confirm_file_deletion",
                              deleter,
                              this.gui,
                              "litematica.gui.message.confirm_file_deletion",
                              new Object[]{entry.getName()}
                           )
                        );
                     }
                  }
               } else {
                  this.gui.addMessage(MessageType.ERROR, "litematica.error.schematic_load.cant_read_file", new Object[]{file.getFileName()});
               }
            }
         }
      }

      public enum Type {
         EDIT_SCHEMATIC("litematica.gui.button.schematic_manager.edit_schematic", "litematica.gui.button.schematic_manager.edit_schematic.hover"),
         EDIT_TYPE(""),
         IMPORT_SCHEMATIC("litematica.gui.button.import", "litematica.gui.button.import.hover"),
         EXPORT_SCHEMATIC("litematica.gui.button.schematic_manager.export_as", "litematica.gui.button.schematic_manager.export_as.hover"),
         EXPORT_TYPE(""),
         FILE_OPS("litematica.gui.button.schematic_manager.file_ops", "litematica.gui.button.schematic_manager.file_ops.hover"),
         FILE_OPS_TYPE("");

         private final String label;
         @Nullable
         private final String hoverText;

         Type(String label) {
            this(label, null);
         }

         Type(String label, @Nullable String hoverText) {
            this.label = label;
            this.hoverText = hoverText;
         }

         public String getLabel() {
            return StringUtils.translate(this.label, new Object[0]);
         }

         @Nullable
         public String getHoverText() {
            return this.hoverText != null ? StringUtils.translate(this.hoverText, new Object[0]) : null;
         }
      }
   }

   private class EditSchematicWrapper implements IConfigOptionList {
      public IConfigOptionListEntry getOptionListValue() {
         return GuiSchematicManager.this.editType;
      }

      public IConfigOptionListEntry getDefaultOptionListValue() {
         return GuiSchematicManager.EditType.RENAME_SCHEMATIC;
      }

      public void setOptionListValue(IConfigOptionListEntry value) {
         GuiSchematicManager.this.editType = (GuiSchematicManager.EditType)value;
         GuiSchematicManager.this.clearButtons();
         GuiSchematicManager.this.createButtons();
      }
   }

   public enum EditType implements IConfigOptionListEntry {
      RENAME_SCHEMATIC(
         "litematica.gui.label.schematic_manager.edit_type.rename_schematic", "litematica.gui.label.schematic_manager.edit_type.rename_schematic.hover"
      ),
      CHANGE_AUTHOR("litematica.gui.label.schematic_manager.edit_type.change_author", "litematica.gui.label.schematic_manager.edit_type.change_author.hover"),
      SET_PREVIEW("litematica.gui.label.schematic_manager.edit_type.set_preview", "litematica.gui.label.schematic_manager.edit_type.set_preview.hover");

      private final String label;
      private final String hoverText;

      EditType(String label) {
         this(label, null);
      }

      EditType(String label, @Nullable String hoverText) {
         this.label = label;
         this.hoverText = hoverText;
      }

      public String getStringValue() {
         return this.name().toLowerCase();
      }

      public String getDisplayName() {
         return StringUtils.translate(this.label, new Object[0]);
      }

      @Nullable
      public String getHoverText() {
         return this.hoverText != null ? StringUtils.translate(this.hoverText, new Object[0]) : null;
      }

      public IConfigOptionListEntry cycle(boolean forward) {
         int id = this.ordinal();
         if (forward) {
            if (++id >= values().length) {
               id = 0;
            }
         } else if (--id < 0) {
            id = values().length - 1;
         }

         return values()[id % values().length];
      }

      public GuiSchematicManager.EditType fromString(String name) {
         return fromStringStatic(name);
      }

      public static GuiSchematicManager.EditType fromStringStatic(String name) {
         for (GuiSchematicManager.EditType al : values()) {
            if (al.name().equalsIgnoreCase(name)) {
               return al;
            }
         }

         return RENAME_SCHEMATIC;
      }
   }

   public enum ExportType implements IConfigOptionListEntry {
      SCHEMATIC("litematica.gui.label.schematic_manager.export_type.schematic", "litematica.gui.label.schematic_manager.export_type.schematic.hover"),
      V6_LITEMATIC("litematica.gui.label.schematic_manager.export_type.v6_litematic", "litematica.gui.label.schematic_manager.export_type.v6_litematic.hover"),
      VANILLA("litematica.gui.label.schematic_manager.export_type.vanilla", "litematica.gui.label.schematic_manager.export_type.vanilla.hover");

      private final String label;
      private final String hoverText;

      ExportType(String label) {
         this(label, null);
      }

      ExportType(String label, @Nullable String hoverText) {
         this.label = label;
         this.hoverText = hoverText;
      }

      public String getStringValue() {
         return this.name().toLowerCase();
      }

      public String getDisplayName() {
         return StringUtils.translate(this.label, new Object[0]);
      }

      @Nullable
      public String getHoverText() {
         return this.hoverText != null ? StringUtils.translate(this.hoverText, new Object[0]) : null;
      }

      public IConfigOptionListEntry cycle(boolean forward) {
         int id = this.ordinal();
         if (forward) {
            if (++id >= values().length) {
               id = 0;
            }
         } else if (--id < 0) {
            id = values().length - 1;
         }

         return values()[id % values().length];
      }

      public GuiSchematicManager.ExportType fromString(String name) {
         return fromStringStatic(name);
      }

      public static GuiSchematicManager.ExportType fromStringStatic(String name) {
         for (GuiSchematicManager.ExportType al : values()) {
            if (al.name().equalsIgnoreCase(name)) {
               return al;
            }
         }

         return V6_LITEMATIC;
      }
   }

   private class ExportTypeWrapper implements IConfigOptionList {
      public IConfigOptionListEntry getOptionListValue() {
         return GuiSchematicManager.this.exportType;
      }

      public IConfigOptionListEntry getDefaultOptionListValue() {
         return GuiSchematicManager.ExportType.V6_LITEMATIC;
      }

      public void setOptionListValue(IConfigOptionListEntry value) {
         GuiSchematicManager.this.exportType = (GuiSchematicManager.ExportType)value;
         GuiSchematicManager.this.clearButtons();
         GuiSchematicManager.this.createButtons();
      }
   }

   public enum FileOpType implements IConfigOptionListEntry {
      RENAME_FILE("litematica.gui.label.schematic_manager.file_op_type.rename", "litematica.gui.label.schematic_manager.file_op_type.rename.hover"),
      COPY_FILE("litematica.gui.label.schematic_manager.file_op_type.copy", "litematica.gui.label.schematic_manager.file_op_type.copy.hover"),
      DELETE_FILE("litematica.gui.label.schematic_manager.file_op_type.delete", "litematica.gui.label.schematic_manager.file_op_type.delete.hover");

      private final String label;
      private final String hoverText;

      FileOpType(String label) {
         this(label, null);
      }

      FileOpType(String label, @Nullable String hoverText) {
         this.label = label;
         this.hoverText = hoverText;
      }

      public String getStringValue() {
         return this.name().toLowerCase();
      }

      public String getDisplayName() {
         return StringUtils.translate(this.label, new Object[0]);
      }

      @Nullable
      public String getHoverText() {
         return this.hoverText != null ? StringUtils.translate(this.hoverText, new Object[0]) : null;
      }

      public IConfigOptionListEntry cycle(boolean forward) {
         int id = this.ordinal();
         if (forward) {
            if (++id >= values().length) {
               id = 0;
            }
         } else if (--id < 0) {
            id = values().length - 1;
         }

         return values()[id % values().length];
      }

      public GuiSchematicManager.FileOpType fromString(String name) {
         return fromStringStatic(name);
      }

      public static GuiSchematicManager.FileOpType fromStringStatic(String name) {
         for (GuiSchematicManager.FileOpType al : values()) {
            if (al.name().equalsIgnoreCase(name)) {
               return al;
            }
         }

         return RENAME_FILE;
      }
   }

   private class FileOpsWrapper implements IConfigOptionList {
      public IConfigOptionListEntry getOptionListValue() {
         return GuiSchematicManager.this.fileOpType;
      }

      public IConfigOptionListEntry getDefaultOptionListValue() {
         return GuiSchematicManager.FileOpType.RENAME_FILE;
      }

      public void setOptionListValue(IConfigOptionListEntry value) {
         GuiSchematicManager.this.fileOpType = (GuiSchematicManager.FileOpType)value;
         GuiSchematicManager.this.clearButtons();
         GuiSchematicManager.this.createButtons();
      }
   }

   public record PreviewGenerator(Path dir, String fileName) {
      public void createAndSetPreviewImage() {
         LitematicaSchematic schematic = LitematicaSchematic.createFromFile(this.dir.toFile(), this.fileName);
         if (schematic != null) {
            try {
               Minecraft mc = Minecraft.getInstance();
               NativeImage screenshot = Screenshot.takeScreenshot(mc.getMainRenderTarget());
               int x = screenshot.getWidth() >= screenshot.getHeight() ? (screenshot.getWidth() - screenshot.getHeight()) / 2 : 0;
               int y = screenshot.getHeight() >= screenshot.getWidth() ? (screenshot.getHeight() - screenshot.getWidth()) / 2 : 0;
               int longerSide = Math.min(screenshot.getWidth(), screenshot.getHeight());
               int previewDimensions = 120;
               NativeImage scaled = new NativeImage(previewDimensions, previewDimensions, false);
               screenshot.resizeSubRectTo(x, y, longerSide, longerSide, scaled);
               int[] pixels = scaled.makePixelArray();
               schematic.getMetadata().setPreviewImagePixelData(pixels);
               schematic.getMetadata().setTimeModifiedToNow();
               schematic.writeToFile(this.dir.toFile(), this.fileName, true);
               InfoUtils.showGuiOrInGameMessage(MessageType.SUCCESS, "litematica.info.schematic_manager.preview.success", new Object[0]);
            } catch (Exception e) {
               Litematica.LOGGER.warn("Exception while creating preview image", e);
            }
         } else {
            InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, "litematica.error.schematic_rename.read_failed", new Object[0]);
         }
      }
   }

   private record SchematicChangeAuthor(Path dir, String fileName, GuiSchematicManager gui) implements IStringConsumerFeedback {
      public boolean setString(String string) {
         LitematicaSchematic schematic = LitematicaSchematic.createFromFile(this.dir.toFile(), this.fileName);
         if (schematic != null) {
            schematic.getMetadata().setAuthor(string);
            schematic.getMetadata().setTimeModifiedToNow();
            if (schematic.writeToFile(this.dir.toFile(), this.fileName, true)) {
               ((WidgetSchematicBrowser)this.gui.getListWidget()).clearSchematicMetadataCache();
               return true;
            }
         } else {
            this.gui.setString(StringUtils.translate("litematica.error.schematic_load.cant_read_file", new Object[0]));
         }

         return false;
      }
   }

   private record SchematicRenamer(Path dir, String fileName, GuiSchematicManager gui) implements IStringConsumerFeedback {
      public boolean setString(String string) {
         LitematicaSchematic schematic = LitematicaSchematic.createFromFile(this.dir.toFile(), this.fileName);
         if (schematic != null) {
            schematic.getMetadata().setName(string);
            schematic.getMetadata().setTimeModifiedToNow();
            if (schematic.writeToFile(this.dir.toFile(), this.fileName, true)) {
               ((WidgetSchematicBrowser)this.gui.getListWidget()).clearSchematicMetadataCache();
               return true;
            }
         } else {
            this.gui.setString(StringUtils.translate("litematica.error.schematic_load.cant_read_file", new Object[0]));
         }

         return false;
      }
   }
}
