package fi.dy.masa.litematica.gui;

import fi.dy.masa.litematica.gui.widgets.WidgetSchematicBrowser;
import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import fi.dy.masa.malilib.gui.GuiTextFieldGeneric;
import fi.dy.masa.malilib.gui.Message.MessageType;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.interfaces.ISelectionListener;
import fi.dy.masa.malilib.gui.widgets.WidgetCheckBox;
import fi.dy.masa.malilib.gui.widgets.WidgetFileBrowserBase.DirectoryEntry;
import fi.dy.masa.malilib.gui.widgets.WidgetFileBrowserBase.DirectoryEntryType;
import fi.dy.masa.malilib.util.FileNameUtils;
import fi.dy.masa.malilib.util.StringUtils;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;

public abstract class GuiSchematicSaveBase extends GuiSchematicBrowserBase implements ISelectionListener<DirectoryEntry> {
   protected GuiTextFieldGeneric textField;
   protected WidgetCheckBox checkboxIgnoreEntities;
   protected WidgetCheckBox checkboxVisibleOnly;
   protected WidgetCheckBox checkboxIncludeSupportBlocks;
   protected final WidgetCheckBox checkboxSaveFromSchematicWorld;
   protected String lastText = "";
   protected String defaultText = "";
   @Nullable
   protected final LitematicaSchematic schematic;

   public GuiSchematicSaveBase(@Nullable LitematicaSchematic schematic) {
      super(10, 80);
      this.schematic = schematic;
      this.textField = new GuiTextFieldGeneric(10, 32, 160, 20, this.textRenderer);
      this.textField.setMaxLength(256);
      this.textField.setFocused(true);
      this.checkboxSaveFromSchematicWorld = new WidgetCheckBox(
         0,
         0,
         Icons.CHECKBOX_UNSELECTED,
         Icons.CHECKBOX_SELECTED,
         StringUtils.translate("litematica.gui.label.schematic_save.checkbox.save_from_schematic_world", new Object[0]),
         StringUtils.translate("litematica.gui.label.schematic_save.hover_info.save_from_schematic_world", new Object[0])
      );
   }

   @Override
   public int getBrowserHeight() {
      return this.height - 80;
   }

   public void initGui() {
      super.initGui();
      boolean focused = this.textField.isFocused();
      String text = this.textField.getValue();
      this.textField = new GuiTextFieldGeneric(10, 32, this.width - 260, 18, this.textRenderer);
      this.textField.setValue(text);
      this.textField.setFocused(focused);
      DirectoryEntry entry = (DirectoryEntry)((WidgetSchematicBrowser)this.getListWidget()).getLastSelectedEntry();
      if (this.lastText.isEmpty()) {
         if (entry != null && entry.getType() != DirectoryEntryType.DIRECTORY && entry.getType() != DirectoryEntryType.INVALID) {
            this.setTextFieldText(FileNameUtils.getFileNameWithoutExtension(entry.getName()));
         } else if (this.schematic != null) {
            this.setTextFieldText(this.schematic.getMetadata().getName());
         } else {
            this.setTextFieldText(this.defaultText);
         }
      }

      int x = this.textField.getX() + this.textField.getWidth() + 4;
      int y = 28;
      String str = StringUtils.translate("litematica.gui.label.schematic_save.checkbox.ignore_entities", new Object[0]);
      this.checkboxIgnoreEntities = new WidgetCheckBox(x, y, Icons.CHECKBOX_UNSELECTED, Icons.CHECKBOX_SELECTED, str);
      this.addWidget(this.checkboxIgnoreEntities);
      this.checkboxSaveFromSchematicWorld.setPosition(x, y + 12);
      this.addWidget(this.checkboxSaveFromSchematicWorld);
      this.checkboxVisibleOnly = new WidgetCheckBox(
         x,
         y + 24,
         Icons.CHECKBOX_UNSELECTED,
         Icons.CHECKBOX_SELECTED,
         StringUtils.translate("litematica.gui.label.schematic_save.checkbox.visible_blocks_only", new Object[0])
      );
      this.addWidget(this.checkboxVisibleOnly);
      this.checkboxIncludeSupportBlocks = new WidgetCheckBox(
         x,
         y + 36,
         Icons.CHECKBOX_UNSELECTED,
         Icons.CHECKBOX_SELECTED,
         StringUtils.translate("litematica.gui.label.schematic_save.checkbox.support_blocks", new Object[0]),
         StringUtils.translate("litematica.gui.label.schematic_save.hover_info.support_blocks", new Object[0])
      );
      this.addWidget(this.checkboxIncludeSupportBlocks);
      this.createButton(10, 54, GuiSchematicSaveBase.ButtonType.SAVE);
   }

   protected void setTextFieldText(String text) {
      this.lastText = text;
      this.textField.setValue(text);
   }

   protected String getTextFieldText() {
      return this.textField.getValue();
   }

   protected abstract IButtonActionListener createButtonListener(GuiSchematicSaveBase.ButtonType var1);

   private int createButton(int x, int y, GuiSchematicSaveBase.ButtonType type) {
      String label = StringUtils.translate(type.getLabelKey(), new Object[0]);
      int width = this.getStringWidth(label) + 10;
      ButtonGeneric button;
      if (type == GuiSchematicSaveBase.ButtonType.SAVE) {
         button = new ButtonGeneric(x, y, width, 20, label, new String[]{"litematica.gui.label.schematic_save.hover_info.hold_shift_to_overwrite"});
      } else {
         button = new ButtonGeneric(x, y, width, 20, label, new String[0]);
      }

      this.addButton(button, this.createButtonListener(type));
      return x + width + 4;
   }

   public void setString(String string) {
      this.setNextMessageType(MessageType.ERROR);
      super.setString(string);
   }

   public void drawContents(GuiGraphics drawContext, int mouseX, int mouseY, float partialTicks) {
      super.drawContents(drawContext, mouseX, mouseY, partialTicks);
      this.textField.render(drawContext, mouseX, mouseY, partialTicks);
   }

   public void onSelectionChange(@Nullable DirectoryEntry entry) {
      if (entry != null && entry.getType() != DirectoryEntryType.DIRECTORY && entry.getType() != DirectoryEntryType.INVALID) {
         this.setTextFieldText(FileNameUtils.getFileNameWithoutExtension(entry.getName()));
      }
   }

   @Override
   protected ISelectionListener<DirectoryEntry> getSelectionListener() {
      return this;
   }

   public boolean onMouseClicked(int mouseX, int mouseY, int mouseButton) {
      return this.textField.mouseClicked(mouseX, mouseY, mouseButton) ? true : super.onMouseClicked(mouseX, mouseY, mouseButton);
   }

   public boolean onKeyTyped(int keyCode, int scanCode, int modifiers) {
      if (this.textField.keyPressed(keyCode, scanCode, modifiers)) {
         ((WidgetSchematicBrowser)this.getListWidget()).clearSelection();
         return true;
      } else if (keyCode == 258) {
         this.textField.setFocused(!this.textField.isFocused());
         return true;
      } else {
         return super.onKeyTyped(keyCode, scanCode, modifiers);
      }
   }

   public boolean onCharTyped(char charIn, int modifiers) {
      if (this.textField.charTyped(charIn, modifiers)) {
         ((WidgetSchematicBrowser)this.getListWidget()).clearSelection();
         return true;
      } else {
         return super.onCharTyped(charIn, modifiers);
      }
   }

   public enum ButtonType {
      SAVE("litematica.gui.button.save_schematic");

      private final String labelKey;

      ButtonType(String labelKey) {
         this.labelKey = labelKey;
      }

      public String getLabelKey() {
         return this.labelKey;
      }
   }
}
