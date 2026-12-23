package fi.dy.masa.litematica.gui;

import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.data.SchematicHolder;
import fi.dy.masa.litematica.gui.widgets.WidgetSchematicBrowser;
import fi.dy.masa.litematica.materials.MaterialListSchematic;
import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacementManager;
import fi.dy.masa.litematica.util.FileType;
import fi.dy.masa.litematica.util.WorldUtils;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiStringListSelection;
import fi.dy.masa.malilib.gui.GuiTextInputFeedback;
import fi.dy.masa.malilib.gui.Message.MessageType;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.interfaces.IDirectoryNavigator;
import fi.dy.masa.malilib.gui.interfaces.ISelectionListener;
import fi.dy.masa.malilib.gui.interfaces.IStringListConsumer;
import fi.dy.masa.malilib.gui.widgets.WidgetCheckBox;
import fi.dy.masa.malilib.gui.widgets.WidgetFileBrowserBase.DirectoryEntry;
import fi.dy.masa.malilib.interfaces.IStringConsumerFeedback;
import fi.dy.masa.malilib.util.FileRenamer;
import fi.dy.masa.malilib.util.GuiUtils;
import fi.dy.masa.malilib.util.InfoUtils;
import fi.dy.masa.malilib.util.StringUtils;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import net.minecraft.core.BlockPos;

public class GuiSchematicLoad extends GuiSchematicBrowserBase {
   public GuiSchematicLoad() {
      super(12, 24);
      this.title = StringUtils.translate("litematica.gui.title.load_schematic", new Object[0]);
   }

   @Override
   public String getBrowserContext() {
      return "schematic_load";
   }

   @Override
   public File getDefaultDirectory() {
      return DataManager.getSchematicsBaseDirectory();
   }

   @Override
   public int getMaxInfoHeight() {
      return this.getBrowserHeight() + 10;
   }

   public void initGui() {
      super.initGui();
      int x = 12;
      int y = this.height - 40;
      String label = StringUtils.translate("litematica.gui.label.schematic_load.checkbox.create_placement", new Object[0]);
      String hover = StringUtils.translate("litematica.gui.label.schematic_load.hoverinfo.create_placement", new Object[0]);
      WidgetCheckBox checkbox = new WidgetCheckBox(x, y, Icons.CHECKBOX_UNSELECTED, Icons.CHECKBOX_SELECTED, label, hover);
      checkbox.setListener(new GuiSchematicLoad.CheckboxListener());
      checkbox.setChecked(DataManager.getCreatePlacementOnLoad(), false);
      this.addWidget(checkbox);
      y = this.height - 26;
      x += this.createButton(x, y, -1, GuiSchematicLoad.ButtonListener.Type.LOAD_SCHEMATIC) + 4;
      x += this.createButton(x, y, -1, GuiSchematicLoad.ButtonListener.Type.MATERIAL_LIST) + 4;
      x += this.createButton(x, y, -1, GuiSchematicLoad.ButtonListener.Type.RENAME_SCHEMATIC) + 4;
      x += this.createButton(x, y, -1, GuiSchematicLoad.ButtonListener.Type.RENAME_FILE) + 4;
      GuiMainMenu.ButtonListenerChangeMenu.ButtonType type = GuiMainMenu.ButtonListenerChangeMenu.ButtonType.LOADED_SCHEMATICS;
      label = StringUtils.translate(type.getLabelKey(), new Object[0]);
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

   private int createButton(int x, int y, int width, GuiSchematicLoad.ButtonListener.Type type) {
      GuiSchematicLoad.ButtonListener listener = new GuiSchematicLoad.ButtonListener(type, this);
      String label = StringUtils.translate(type.getTranslationKey(), new Object[0]);
      if (width == -1) {
         width = this.getStringWidth(label) + 10;
      }

      ButtonGeneric button = new ButtonGeneric(x, y, width, 20, label, new String[0]);
      if (type == GuiSchematicLoad.ButtonListener.Type.MATERIAL_LIST) {
         button.setHoverStrings(new String[]{StringUtils.translate("litematica.gui.button.hover.material_list_shift_to_select_sub_regions", new Object[0])});
      }

      this.addButton(button, listener);
      return width;
   }

   private static class ButtonListener implements IButtonActionListener {
      private final GuiSchematicLoad.ButtonListener.Type type;
      private final GuiSchematicLoad gui;

      public ButtonListener(GuiSchematicLoad.ButtonListener.Type type, GuiSchematicLoad gui) {
         this.type = type;
         this.gui = gui;
      }

      public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
         if (this.gui.getListWidget() != null) {
            DirectoryEntry entry = (DirectoryEntry)((WidgetSchematicBrowser)this.gui.getListWidget()).getLastSelectedEntry();
            if (entry == null) {
               this.gui.addMessage(MessageType.ERROR, "litematica.error.schematic_load.no_schematic_selected", new Object[0]);
            } else {
               Path file = entry.getFullPath().toPath();
               if (!Files.exists(file) || !Files.isReadable(file)) {
                  this.gui.addMessage(MessageType.ERROR, "litematica.error.schematic_load.cant_read_file", new Object[]{file.getFileName()});
                  return;
               }

               this.gui.setNextMessageType(MessageType.ERROR);
               LitematicaSchematic schematic = null;
               FileType fileType = FileType.fromFile(entry.getFullPath());
               boolean warnType = false;
               if (fileType == FileType.LITEMATICA_SCHEMATIC) {
                  schematic = LitematicaSchematic.createFromFile(entry.getDirectory(), entry.getName());
               } else if (fileType == FileType.SCHEMATICA_SCHEMATIC) {
                  schematic = WorldUtils.convertSchematicaSchematicToLitematicaSchematic(entry.getDirectory(), entry.getName(), false, this.gui);
                  warnType = true;
               } else if (fileType == FileType.VANILLA_STRUCTURE) {
                  schematic = WorldUtils.convertStructureToLitematicaSchematic(entry.getDirectory(), entry.getName());
                  warnType = true;
               } else if (fileType == FileType.SPONGE_SCHEMATIC) {
                  schematic = WorldUtils.convertSpongeSchematicToLitematicaSchematic(entry.getDirectory(), entry.getName());
                  warnType = true;
               } else {
                  this.gui.addMessage(MessageType.ERROR, "litematica.error.schematic_load.unsupported_type", new Object[]{file.getFileName()});
               }

               if (schematic != null) {
                  if (this.type == GuiSchematicLoad.ButtonListener.Type.LOAD_SCHEMATIC) {
                     SchematicHolder.getInstance().addSchematic(schematic, true);
                     this.gui.addMessage(MessageType.SUCCESS, "litematica.info.schematic_load.schematic_loaded", new Object[]{file.getFileName()});
                     if (DataManager.getCreatePlacementOnLoad() && this.gui.mc.player != null) {
                        BlockPos pos = BlockPos.containing(this.gui.mc.player.position());
                        String name = schematic.getMetadata().getName();
                        boolean enabled = !GuiBase.isShiftDown();
                        SchematicPlacementManager manager = DataManager.getSchematicPlacementManager();
                        SchematicPlacement placement = SchematicPlacement.createFor(schematic, pos, name, enabled, enabled);
                        manager.addSchematicPlacement(placement, true);
                        manager.setSelectedSchematicPlacement(placement);
                     }
                  } else if (this.type == GuiSchematicLoad.ButtonListener.Type.MATERIAL_LIST) {
                     if (GuiBase.isShiftDown()) {
                        GuiSchematicLoad.MaterialListCreator creator = new GuiSchematicLoad.MaterialListCreator(schematic);
                        GuiStringListSelection gui = new GuiStringListSelection(schematic.getAreas().keySet(), creator);
                        gui.setTitle(
                           StringUtils.translate("litematica.gui.title.material_list.select_schematic_regions", new Object[]{schematic.getMetadata().getName()})
                        );
                        gui.setParent(GuiUtils.getCurrentScreen());
                        GuiBase.openGui(gui);
                     } else {
                        MaterialListSchematic materialList = new MaterialListSchematic(schematic, true);
                        DataManager.setMaterialList(materialList);
                        GuiBase.openGui(new GuiMaterialList(materialList));
                     }
                  } else if (this.type == GuiSchematicLoad.ButtonListener.Type.RENAME_SCHEMATIC) {
                     String oldName = schematic.getMetadata().getName();
                     GuiBase.openGui(
                        new GuiTextInputFeedback(
                           256,
                           "litematica.gui.title.rename_schematic",
                           oldName,
                           this.gui,
                           new GuiSchematicLoad.ButtonListener.SchematicRenamer(entry.getDirectory().toPath(), entry.getName(), this.gui)
                        )
                     );
                  } else if (this.type == GuiSchematicLoad.ButtonListener.Type.RENAME_FILE) {
                     FileRenamer renamer = new FileRenamer(
                        file, (IDirectoryNavigator)this.gui.getListWidget(), Configs.Generic.DISPLAY_FILE_OPS_FEEDBACK.getBooleanValue()
                     );
                     GuiBase.openGui(new GuiTextInputFeedback(256, "litematica.gui.title.rename_file", entry.getName(), this.gui, renamer));
                  }

                  if (warnType) {
                     InfoUtils.showGuiOrInGameMessage(MessageType.WARNING, 15000, "litematica.message.warn.schematic_load_non_litematica", new Object[0]);
                  }
               }
            }
         }
      }

      private record SchematicRenamer(Path dir, String fileName, GuiSchematicLoad gui) implements IStringConsumerFeedback {
         public boolean setString(String string) {
            LitematicaSchematic schematic = LitematicaSchematic.createFromFile(this.dir.toFile(), this.fileName);
            if (schematic != null) {
               schematic.getMetadata().setName(string);
               schematic.getMetadata().setTimeModifiedToNow();
               if (schematic.writeToFile(this.dir.toFile(), this.fileName, true)) {
                  if (this.gui.getListWidget() != null) {
                     ((WidgetSchematicBrowser)this.gui.getListWidget()).clearSchematicMetadataCache();
                  }

                  return true;
               }
            } else {
               this.gui.setString(StringUtils.translate("litematica.error.schematic_rename.read_failed", new Object[0]));
            }

            return false;
         }
      }

      public enum Type {
         LOAD_SCHEMATIC("litematica.gui.button.load_schematic_to_memory"),
         MATERIAL_LIST("litematica.gui.button.material_list"),
         RENAME_SCHEMATIC("litematica.gui.button.rename_schematic"),
         RENAME_FILE("litematica.gui.button.rename_file");

         private final String translationKey;

         Type(String translationKey) {
            this.translationKey = translationKey;
         }

         public String getTranslationKey() {
            return this.translationKey;
         }
      }
   }

   private static class CheckboxListener implements ISelectionListener<WidgetCheckBox> {
      public void onSelectionChange(WidgetCheckBox entry) {
         DataManager.setCreatePlacementOnLoad(entry.isChecked());
      }
   }

   private record MaterialListCreator(LitematicaSchematic schematic) implements IStringListConsumer {
      public boolean consume(Collection<String> strings) {
         MaterialListSchematic materialList = new MaterialListSchematic(this.schematic, strings, true);
         DataManager.setMaterialList(materialList);
         GuiBase.openGui(new GuiMaterialList(materialList));
         return true;
      }
   }
}
