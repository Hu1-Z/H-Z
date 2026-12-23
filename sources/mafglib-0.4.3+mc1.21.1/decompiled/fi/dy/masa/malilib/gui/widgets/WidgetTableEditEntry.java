package fi.dy.masa.malilib.gui.widgets;

import fi.dy.masa.malilib.config.IConfigTable;
import fi.dy.masa.malilib.config.options.table.ConfigTable;
import fi.dy.masa.malilib.config.options.table.Label;
import fi.dy.masa.malilib.config.options.table.TableRow;
import fi.dy.masa.malilib.config.options.table.type.BooleanEntry;
import fi.dy.masa.malilib.config.options.table.type.DoubleEntry;
import fi.dy.masa.malilib.config.options.table.type.Entry;
import fi.dy.masa.malilib.config.options.table.type.EntryTypes;
import fi.dy.masa.malilib.config.options.table.type.IntegerEntry;
import fi.dy.masa.malilib.config.options.table.type.LabelEntry;
import fi.dy.masa.malilib.config.options.table.type.StringEntry;
import fi.dy.masa.malilib.gui.GuiTextFieldDouble;
import fi.dy.masa.malilib.gui.GuiTextFieldGeneric;
import fi.dy.masa.malilib.gui.GuiTextFieldInteger;
import fi.dy.masa.malilib.gui.MaLiLibIcons;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.ConfigButtonBoolean;
import fi.dy.masa.malilib.gui.button.ConfigButtonKeybind;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.interfaces.IGuiIcon;
import fi.dy.masa.malilib.gui.wrappers.TextFieldWrapper;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.StringUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Tuple;
import org.jetbrains.annotations.ApiStatus.Experimental;

@Experimental
public class WidgetTableEditEntry extends WidgetConfigOptionBase<TableRow> {
   protected final WidgetListTableEdit parent;
   protected final TableRow defaultValue;
   protected final int listIndex;
   protected final boolean isOdd;
   private final List<EntryTypes> types;
   private final List<Entry> entries;
   private ButtonGeneric buttonReset;
   private final List<TextFieldWrapper<? extends GuiTextFieldGeneric>> textFields = new ArrayList<>();
   private final List<Tuple<ConfigButtonKeybind, WidgetKeybindSettings>> keybindWidgets = new ArrayList<>();
   private final List<ConfigButtonBoolean> booleanWidgets = new ArrayList<>();
   private final Map<WidgetLabel, Label> labels = new HashMap<>();
   protected TableRow initialValue;
   private final List<String> lastAppliedValues = new ArrayList<>();

   public WidgetTableEditEntry(
      int x,
      int y,
      int width,
      int height,
      int listIndex,
      boolean isOdd,
      TableRow initialValue,
      TableRow defaultValue,
      WidgetListTableEdit parent,
      List<EntryTypes> types
   ) {
      super(x, y, width, height, parent, initialValue, listIndex);
      this.listIndex = listIndex;
      this.isOdd = isOdd;
      this.defaultValue = defaultValue;
      this.initialValue = initialValue;
      this.entries = initialValue.list();
      this.parent = parent;
      this.types = types;
      int textFieldX = x + 5;
      int by = y + 4;
      int bOff = 18;
      if (!this.isDummy()) {
         int offset = 0;
         int bx = x + width - 30;
         if (this.parent.config.showEntryNumbers()) {
            this.addLabel(x + 2, y + 6, 20, 12, -1061109568, String.format("%3d:", listIndex + 1));
            textFieldX += 15;
         }

         if (this.parent.getConfig().allowNewEntry()) {
            this.addListActionButton(bx - offset, by, WidgetTableEditEntry.ButtonType.ADD);
            offset += bOff;
            this.addListActionButton(bx - offset, by, WidgetTableEditEntry.ButtonType.REMOVE);
            offset += bOff;
         }

         if (this.canBeMoved(true)) {
            this.addListActionButton(bx - offset, by, WidgetTableEditEntry.ButtonType.MOVE_DOWN);
         }

         offset += bOff;
         if (this.canBeMoved(false)) {
            this.addListActionButton(bx - offset, by, WidgetTableEditEntry.ButtonType.MOVE_UP);
         }

         offset += bOff;
         int totalTextFieldWidth = bx - offset + 9 - textFieldX;
         bx = this.addWidgets(textFieldX, y + 2, bx - offset + 10, totalTextFieldWidth, 22, initialValue, types);
      } else {
         this.addListActionButton(textFieldX, by, WidgetTableEditEntry.ButtonType.ADD);
      }
   }

   protected boolean isDummy() {
      return this.listIndex < 0;
   }

   protected void addListActionButton(int x, int y, WidgetTableEditEntry.ButtonType type) {
      ButtonGeneric button = new ButtonGeneric(x, y, type.getIcon(), type.getDisplayName());
      WidgetTableEditEntry.ListenerListActions listener = new WidgetTableEditEntry.ListenerListActions(type, this);
      this.addButton(button, listener);
   }

   protected int addWidgets(int x, int y, int resetX, int configWidth, int configHeight, TableRow initialValue, List<EntryTypes> types) {
      this.buttonReset = this.createResetButton(resetX, y);
      boolean resetEnabled = false;
      configWidth -= this.buttonReset.getWidth();

      for (int i = 0; i < types.size(); i++) {
         EntryTypes type = types.get(i);
         Entry value = initialValue.list().get(i);
         if (type == EntryTypes.STRING || type == EntryTypes.INTEGER || type == EntryTypes.DOUBLE) {
            GuiTextFieldGeneric tf = switch (value) {
               case StringEntry ignored when type == EntryTypes.STRING -> new GuiTextFieldGeneric(
                  x + i * (configWidth / types.size()) + 2, y, configWidth / types.size() - 4, configHeight - 3, this.textRenderer
               );
               case IntegerEntry ignored when type == EntryTypes.INTEGER -> new GuiTextFieldInteger(
                  x + i * (configWidth / types.size()) + 2, y, configWidth / types.size() - 4, configHeight - 3, this.textRenderer
               );
               case DoubleEntry ignored when type == EntryTypes.DOUBLE -> new GuiTextFieldDouble(
                  x + i * (configWidth / types.size()) + 2, y, configWidth / types.size() - 4, configHeight - 3, this.textRenderer
               );
               default -> throw new IllegalStateException("Unsupported type: " + type.name() + " with value: " + value.getType().name());
            };
            tf.setMaxLength(this.maxTextfieldTextLength);
            tf.setValue(Entry.getString(value));
            TextFieldWrapper<? extends GuiTextFieldGeneric> wrapper = new TextFieldWrapper<>(tf, textField -> {
               this.checkResetButtonState();
               return false;
            });
            this.parent.addTextField(wrapper);
            this.textFields.add(wrapper);
            this.keybindWidgets.add(null);
            this.booleanWidgets.add(null);
         } else if (type == EntryTypes.BOOLEAN) {
            ConfigButtonBoolean booleanButton = new ConfigButtonBoolean(
               x + i * (configWidth / types.size()) + 2, y, configWidth / types.size() - 4, configHeight - 3, ((BooleanEntry)value).getBooleanValue()
            );
            booleanButton.setActionListener((button, mouseButton) -> this.checkResetButtonState());
            this.subWidgets.add(booleanButton);
            this.booleanWidgets.add(booleanButton);
            this.textFields.add(null);
            this.keybindWidgets.add(null);
         } else {
            if (type != EntryTypes.LABEL) {
               throw new IllegalStateException("Unsupported type: " + type.name());
            }

            WidgetLabel widgetLabel = new WidgetLabel(
               x + i * (configWidth / types.size()) + 2, y, configWidth / types.size() - 4, configHeight - 3, -1, ((LabelEntry)value).getValue().label()
            );
            this.subWidgets.add(widgetLabel);
            this.labels.put(widgetLabel, ((LabelEntry)value).getValue());
            this.booleanWidgets.add(null);
            this.textFields.add(null);
            this.keybindWidgets.add(null);
         }

         resetEnabled |= value.wasConfigModified(this.defaultValue.get(i));
      }

      this.addButton(this.buttonReset, (button, mouseButton) -> this.reset());
      this.buttonReset.setEnabled(resetEnabled);
      return this.buttonReset.getX() + this.buttonReset.getWidth() + 4;
   }

   protected ButtonGeneric createResetButton(int x, int y) {
      String labelReset = StringUtils.translate("malilib.gui.button.reset.caps");
      ButtonGeneric resetButton = new ButtonGeneric(x, y, -1, 20, labelReset);
      resetButton.setX(x - resetButton.getWidth());
      return resetButton;
   }

   @Override
   public boolean wasConfigModified() {
      if (this.isDummy()) {
         return false;
      }

      for (int i = 0; i < this.entries.size(); i++) {
         Entry entry = this.entries.get(i);
         if (entry.wasConfigModified(this.initialValue.list().get(i))) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void applyNewValueToConfig() {
      if (!this.isDummy()) {
         IConfigTable config = this.parent.getConfig();
         List<TableRow> list = config.getTable();
         if (list.size() > this.listIndex) {
            TableRow temp = new TableRow();
            this.lastAppliedValues.clear();

            for (int i = 0; i < this.entries.size(); i++) {
               Entry entry = this.entries.get(i);
               EntryTypes type = entry.getType();
               if (type == EntryTypes.STRING || type == EntryTypes.INTEGER || type == EntryTypes.DOUBLE) {
                  TextFieldWrapper<? extends GuiTextFieldGeneric> tfw = this.textFields.get(i);
                  String text = tfw.getTextField().getValue();
                  this.lastAppliedValues.add(text);
                  if (type == EntryTypes.STRING) {
                     temp.list().add(StringEntry.of(text));
                  } else if (type == EntryTypes.INTEGER) {
                     if (text.isEmpty()) {
                        tfw.getTextField().setValue("0");
                        temp.list().add(IntegerEntry.of(0));
                        this.checkResetButtonState();
                     } else {
                        temp.list().add(IntegerEntry.of(Integer.parseInt(text)));
                     }
                  } else if (type == EntryTypes.DOUBLE) {
                     if (text.isEmpty()) {
                        tfw.getTextField().setValue("0.0");
                        temp.list().add(DoubleEntry.of(0.0));
                        this.checkResetButtonState();
                     } else {
                        try {
                           temp.list().add(DoubleEntry.of(Double.parseDouble(text)));
                        } catch (NumberFormatException ignored) {
                           temp.list().add(DoubleEntry.of(0.0));
                        }
                     }
                  }
               } else if (type == EntryTypes.BOOLEAN) {
                  assert this.entries.get(i) instanceof BooleanEntry;
                  BooleanEntry booleanEntry = (BooleanEntry)this.entries.get(i);
                  temp.list().add(booleanEntry);
                  this.lastAppliedValues.add(Boolean.toString(booleanEntry.getValue()));
               } else if (type == EntryTypes.LABEL) {
                  LabelEntry labelEntry = (LabelEntry)this.entries.get(i);
                  temp.list().add(labelEntry);
                  this.lastAppliedValues.add(labelEntry.getValue().label() + ";" + labelEntry.getValue().comment());
               }
            }

            list.set(this.listIndex, temp);
            config.setModified();
         }
      }
   }

   private void insertEntryBefore() {
      List<TableRow> list = this.parent.getConfig().getTable();
      int size = list.size();
      int index = this.listIndex < 0 ? size : Math.min(this.listIndex, size);
      list.add(index, ConfigTable.getDummy(this.types));
      this.parent.getConfig().setModified();
      this.parent.refreshEntries();
      this.parent.markConfigsModified();
   }

   private void removeEntry() {
      List<TableRow> list = this.parent.getConfig().getTable();
      int size = list.size();
      if (this.listIndex >= 0 && this.listIndex < size) {
         list.remove(this.listIndex);
         this.parent.getConfig().setModified();
         this.parent.refreshEntries();
         this.parent.markConfigsModified();
      }
   }

   private void moveEntry(boolean down) {
      List<TableRow> list = this.parent.getConfig().getTable();
      int size = list.size();
      if (this.listIndex >= 0 && this.listIndex < size) {
         int index1 = this.listIndex;
         int index2 = -1;
         if (down && this.listIndex < size - 1) {
            index2 = index1 + 1;
         } else if (!down && this.listIndex > 0) {
            index2 = index1 - 1;
         }

         if (index2 >= 0) {
            this.parent.getConfig().setModified();
            this.parent.markConfigsModified();
            this.parent.applyPendingModifications();
            TableRow tmp = list.get(index1);
            list.set(index1, list.get(index2));
            list.set(index2, tmp);
            this.parent.refreshEntries();
         }
      }
   }

   private boolean canBeMoved(boolean down) {
      int size = this.parent.getConfig().getTable().size();
      return this.listIndex >= 0 && this.listIndex < size && (down && this.listIndex < size - 1 || !down && this.listIndex > 0);
   }

   @Override
   public void render(int mouseX, int mouseY, boolean selected, GuiGraphics ctx) {
      super.render(mouseX, mouseY, selected, ctx);
      if (this.isOdd) {
         RenderUtils.drawRect(this.x, this.y, this.width, this.height, 553648127);
      } else {
         RenderUtils.drawRect(this.x, this.y, this.width, this.height, 822083583);
      }

      this.drawSubWidgets(mouseX, mouseY, ctx);

      for (TextFieldWrapper<? extends GuiTextFieldGeneric> wrapper : this.textFields) {
         if (wrapper != null) {
            wrapper.getTextField().render(ctx, mouseX, mouseY, 0.0F);
         }
      }

      for (Tuple<ConfigButtonKeybind, WidgetKeybindSettings> pair : this.keybindWidgets) {
         if (pair != null) {
            ConfigButtonKeybind button = (ConfigButtonKeybind)pair.getA();
            WidgetKeybindSettings settings = (WidgetKeybindSettings)pair.getB();
            if (button != null) {
               button.render(mouseX, mouseY, selected, ctx);
            }

            if (settings != null) {
               settings.render(mouseX, mouseY, selected, ctx);
            }
         }
      }

      super.render(mouseX, mouseY, selected, ctx);
      if (this.hoveredSubWidget instanceof WidgetLabel widgetLabel) {
         Label correspondingLabel = this.labels.get(widgetLabel);
         if (correspondingLabel != null && !correspondingLabel.comment().isEmpty()) {
            RenderUtils.drawHoverText(mouseX, mouseY, Collections.singletonList(correspondingLabel.comment()), ctx);
         }
      }
   }

   @Override
   public boolean onMouseClicked(int mouseX, int mouseY, int mouseButton) {
      for (Tuple<ConfigButtonKeybind, WidgetKeybindSettings> pair : this.keybindWidgets) {
         if (pair != null) {
            ConfigButtonKeybind button = (ConfigButtonKeybind)pair.getA();
            if (button != null) {
               if (button.isMouseOver(mouseX, mouseY)) {
                  boolean selectedPre = button.isSelected();
                  button.onMouseClicked(mouseX, mouseY, mouseButton);
                  if (!selectedPre) {
                     button.onSelected();
                  }

                  this.checkResetButtonState();
                  return true;
               }

               if (button.isSelected()) {
                  button.onClearSelection();
                  this.checkResetButtonState();
                  return true;
               }
            }
         }
      }

      return super.onMouseClicked(mouseX, mouseY, mouseButton);
   }

   @Override
   public boolean onKeyTyped(int keyCode, int scanCode, int modifiers) {
      for (Tuple<ConfigButtonKeybind, WidgetKeybindSettings> pair : this.keybindWidgets) {
         if (pair != null) {
            ConfigButtonKeybind button = (ConfigButtonKeybind)pair.getA();
            if (button != null && button.isSelected()) {
               button.onKeyPressed(keyCode);
               if (keyCode == 256) {
                  button.onClearSelection();
               }

               this.parent.getConfig().setModified();
               this.parent.markConfigsModified();
               this.checkResetButtonState();
               return true;
            }
         }
      }

      return super.onKeyTyped(keyCode, scanCode, modifiers);
   }

   private boolean checkResetButtonState() {
      for (int i = 0; i < this.types.size(); i++) {
         EntryTypes type = this.types.get(i);
         if (type == EntryTypes.STRING || type == EntryTypes.INTEGER || type == EntryTypes.DOUBLE) {
            TextFieldWrapper<? extends GuiTextFieldGeneric> wrapper = this.textFields.get(i);
            if (wrapper != null) {
               String defaultText = Entry.getString(this.defaultValue.list().get(i));
               if (!wrapper.getTextField().getValue().equals(defaultText)) {
                  this.buttonReset.setEnabled(true);
                  return true;
               }
            }
         } else if (type == EntryTypes.BOOLEAN) {
            assert this.entries.get(i) instanceof BooleanEntry;
            BooleanEntry entry = (BooleanEntry)this.entries.get(i);
            if (entry.getBooleanValue().isModified()) {
               this.buttonReset.setEnabled(true);
               return true;
            }
         }
      }

      this.buttonReset.setEnabled(false);
      return false;
   }

   private void reset() {
      for (int i = 0; i < this.types.size(); i++) {
         EntryTypes type = this.types.get(i);
         if (type == EntryTypes.STRING || type == EntryTypes.INTEGER || type == EntryTypes.DOUBLE) {
            TextFieldWrapper<? extends GuiTextFieldGeneric> wrapper = this.textFields.get(i);
            if (wrapper != null) {
               String defaultText = Entry.getString(this.defaultValue.list().get(i));
               wrapper.getTextField().setValue(defaultText);
            }
         } else if (type == EntryTypes.BOOLEAN) {
            assert this.entries.get(i) instanceof BooleanEntry;
            BooleanEntry entry = (BooleanEntry)this.entries.get(i);
            entry.getBooleanValue().resetToDefault();
            this.booleanWidgets.get(i).updateDisplayString();
         }
      }

      this.checkResetButtonState();
   }

   @Override
   public boolean hasPendingModifications() {
      if (this.textFields.isEmpty()) {
         assert this.isDummy();
         return false;
      }

      for (int i = 0; i < this.entries.size(); i++) {
         Entry entry = this.entries.get(i);
         String lastApplied = i < this.lastAppliedValues.size() ? this.lastAppliedValues.get(i) : null;
         if (entry.getType() == EntryTypes.BOOLEAN) {
            assert this.entries.get(i) instanceof BooleanEntry;
            BooleanEntry entry1 = (BooleanEntry)this.entries.get(i);
            String boolStr = Boolean.toString(entry1.getValue());
            if (!boolStr.equals(lastApplied)) {
               return true;
            }
         } else if (entry.getType() == EntryTypes.DOUBLE || entry.getType() == EntryTypes.INTEGER || entry.getType() == EntryTypes.STRING) {
            TextFieldWrapper<? extends GuiTextFieldGeneric> tfw = this.textFields.get(i);
            String text = tfw.getTextField().getValue();
            if (!text.equals(lastApplied)) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   protected boolean onMouseClickedImpl(int mouseX, int mouseY, int mouseButton) {
      if (super.onMouseClickedImpl(mouseX, mouseY, mouseButton)) {
         return true;
      }

      boolean ret = false;

      for (TextFieldWrapper<? extends GuiTextFieldGeneric> tfw : this.textFields) {
         if (tfw != null) {
            ret |= tfw.getTextField().mouseClicked(mouseX, mouseY, mouseButton);
         }
      }

      return ret;
   }

   @Override
   public boolean onKeyTypedImpl(int keyCode, int scanCode, int modifiers) {
      for (TextFieldWrapper<? extends GuiTextFieldGeneric> tfw : this.textFields) {
         if (tfw != null && tfw.getTextField().isFocused()) {
            if (keyCode == 257) {
               this.applyNewValueToConfig();
               return true;
            }

            return tfw.onKeyTyped(keyCode, scanCode, modifiers);
         }
      }

      return false;
   }

   @Override
   protected boolean onCharTypedImpl(char charIn, int modifiers) {
      for (TextFieldWrapper<? extends GuiTextFieldGeneric> tfw : this.textFields) {
         if (tfw != null && tfw.onCharTyped(charIn, modifiers)) {
            return true;
         }
      }

      return super.onCharTypedImpl(charIn, modifiers);
   }

   protected enum ButtonType {
      ADD(MaLiLibIcons.PLUS, "malilib.gui.button.hovertext.add"),
      REMOVE(MaLiLibIcons.MINUS, "malilib.gui.button.hovertext.remove"),
      MOVE_UP(MaLiLibIcons.ARROW_UP, "malilib.gui.button.hovertext.move_up"),
      MOVE_DOWN(MaLiLibIcons.ARROW_DOWN, "malilib.gui.button.hovertext.move_down");

      private final MaLiLibIcons icon;
      private final String hoverTextKey;

      ButtonType(MaLiLibIcons icon, String hoverTextKey) {
         this.icon = icon;
         this.hoverTextKey = hoverTextKey;
      }

      public IGuiIcon getIcon() {
         return this.icon;
      }

      public String getDisplayName() {
         return StringUtils.translate(this.hoverTextKey);
      }
   }

   private record ListenerListActions(WidgetTableEditEntry.ButtonType type, WidgetTableEditEntry parent) implements IButtonActionListener {
      @Override
      public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
         if (this.type == WidgetTableEditEntry.ButtonType.ADD) {
            this.parent.insertEntryBefore();
         } else if (this.type == WidgetTableEditEntry.ButtonType.REMOVE) {
            this.parent.removeEntry();
         } else {
            this.parent.moveEntry(this.type == WidgetTableEditEntry.ButtonType.MOVE_DOWN);
         }
      }
   }
}
