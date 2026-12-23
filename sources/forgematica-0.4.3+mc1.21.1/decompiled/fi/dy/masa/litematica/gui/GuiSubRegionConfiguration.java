package fi.dy.masa.litematica.gui;

import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.schematic.placement.SubRegionPlacement;
import fi.dy.masa.litematica.util.PositionUtils;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiTextFieldInteger;
import fi.dy.masa.malilib.gui.Message.MessageType;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.ButtonOnOff;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.interfaces.ISelectionListener;
import fi.dy.masa.malilib.gui.interfaces.ITextFieldListener;
import fi.dy.masa.malilib.gui.widgets.WidgetCheckBox;
import fi.dy.masa.malilib.util.GuiUtils;
import fi.dy.masa.malilib.util.StringUtils;
import fi.dy.masa.malilib.util.PositionUtils.CoordinateType;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;

public class GuiSubRegionConfiguration extends GuiBase {
   private final SchematicPlacement schematicPlacement;
   private final SubRegionPlacement placement;
   private ButtonGeneric buttonResetPlacement;

   public GuiSubRegionConfiguration(SchematicPlacement schematicPlacement, SubRegionPlacement placement) {
      this.schematicPlacement = schematicPlacement;
      this.placement = placement;
      this.title = StringUtils.translate("litematica.gui.title.configure_schematic_sub_region", new Object[0]);
   }

   public void initGui() {
      super.initGui();
      int width = 120;
      int x = this.width - width - 10;
      int y = 26;
      String label = StringUtils.translate("litematica.gui.label.placement_sub.region_name", new Object[]{this.placement.getName()});
      this.addLabel(20, y, -1, 16, -1, new String[]{label});
      int var13 = 10;
      this.createButtonOnOff(x, var13, width - 22, this.placement.isEnabled(), GuiSubRegionConfiguration.ButtonListener.Type.TOGGLE_ENABLED);
      this.createButton(x + width - 20, var13, 20, GuiSubRegionConfiguration.ButtonListener.Type.TOGGLE_RENDERING);
      var13 += 21;
      this.createButtonOnOff(x, var13, width, this.placement.ignoreEntities(), GuiSubRegionConfiguration.ButtonListener.Type.TOGGLE_ENTITIES);
      var13 += 18;
      label = StringUtils.translate("litematica.gui.label.placement_sub.region_position", new Object[0]);
      this.addLabel(x, var13, width, 20, -1, new String[]{label});
      var13 += 14;
      x += 2;
      this.createCoordinateInput(x, var13, 70, CoordinateType.X);
      this.createButton(x + 85, var13 + 1, -1, GuiSubRegionConfiguration.ButtonListener.Type.NUDGE_COORD_X);
      var13 += 18;
      this.createCoordinateInput(x, var13, 70, CoordinateType.Y);
      this.createButton(x + 85, var13 + 1, -1, GuiSubRegionConfiguration.ButtonListener.Type.NUDGE_COORD_Y);
      var13 += 18;
      this.createCoordinateInput(x, var13, 70, CoordinateType.Z);
      this.createButton(x + 85, var13 + 1, -1, GuiSubRegionConfiguration.ButtonListener.Type.NUDGE_COORD_Z);
      var13 += 21;
      x -= 2;
      this.createButton(x, var13, width, GuiSubRegionConfiguration.ButtonListener.Type.MOVE_TO_PLAYER);
      var13 += 21;
      this.createButton(x, var13, width, GuiSubRegionConfiguration.ButtonListener.Type.ROTATE);
      var13 += 21;
      this.createButton(x, var13, width, GuiSubRegionConfiguration.ButtonListener.Type.MIRROR);
      var13 += 21;
      this.createButton(x, var13, width, GuiSubRegionConfiguration.ButtonListener.Type.RESET_PLACEMENT);
      var13 += 21;
      this.createButton(x, var13, width, GuiSubRegionConfiguration.ButtonListener.Type.SLICE_TYPE);
      var13 = this.height - 36;
      label = StringUtils.translate("litematica.gui.button.placement_sub.placement_configuration", new Object[0]);
      int buttonWidth = this.getStringWidth(label) + 10;
      int var11 = 10;
      ButtonGeneric button = new ButtonGeneric(var11, var13, buttonWidth, 20, label, new String[0]);
      this.addButton(
         button,
         new GuiSubRegionConfiguration.ButtonListener(
            GuiSubRegionConfiguration.ButtonListener.Type.PLACEMENT_CONFIGURATION, this.schematicPlacement, this.placement, this
         )
      );
      GuiMainMenu.ButtonListenerChangeMenu.ButtonType type = GuiMainMenu.ButtonListenerChangeMenu.ButtonType.MAIN_MENU;
      label = StringUtils.translate(type.getLabelKey(), new Object[0]);
      int menuButtonWidth = this.getStringWidth(label) + 20;
      var11 = GuiUtils.getScaledWindowWidth() >= 270 ? this.width - menuButtonWidth - 10 : var11 + buttonWidth + 4;
      button = new ButtonGeneric(var11, var13, menuButtonWidth, 20, label, new String[0]);
      this.addButton(button, new GuiMainMenu.ButtonListenerChangeMenu(type, this.getParent()));
      this.updateElements();
   }

   private void createCoordinateInput(int x, int y, int width, CoordinateType type) {
      String label = type.name() + ":";
      this.addLabel(x, y, width, 20, -1, new String[]{label});
      int offset = this.getStringWidth(label) + 4;
      BlockPos pos = this.placement.getPos();
      pos = PositionUtils.getTransformedBlockPos(pos, this.schematicPlacement.getMirror(), this.schematicPlacement.getRotation());
      pos = pos.offset(this.schematicPlacement.getOrigin());
      String text = "";
      switch (type) {
         case X:
            text = String.valueOf(pos.getX());
            break;
         case Y:
            text = String.valueOf(pos.getY());
            break;
         case Z:
            text = String.valueOf(pos.getZ());
      }

      GuiTextFieldInteger textField = new GuiTextFieldInteger(x + offset, y + 2, width, 14, this.textRenderer);
      textField.setValue(text);
      GuiSubRegionConfiguration.TextFieldListener listener = new GuiSubRegionConfiguration.TextFieldListener(
         type, this.schematicPlacement, this.placement, this
      );
      this.addTextField(textField, listener);
      String hover = StringUtils.translate("litematica.hud.schematic_placement.hover_info.lock_coordinate", new Object[0]);
      x = x + offset + width + 20;
      WidgetCheckBox cb = new WidgetCheckBox(x, y + 3, Icons.CHECKBOX_UNSELECTED, Icons.CHECKBOX_SELECTED, "", hover);
      cb.setChecked(this.placement.isCoordinateLocked(type), false);
      cb.setListener(new GuiSubRegionConfiguration.CoordinateLockListener(type, this.placement));
      this.addWidget(cb);
   }

   private int createButtonOnOff(int x, int y, int width, boolean isCurrentlyOn, GuiSubRegionConfiguration.ButtonListener.Type type) {
      ButtonOnOff button = new ButtonOnOff(x, y, width, false, type.getTranslationKey(), isCurrentlyOn, new String[0]);
      this.addButton(button, new GuiSubRegionConfiguration.ButtonListener(type, this.schematicPlacement, this.placement, this));
      return button.getWidth();
   }

   private void createButton(int x, int y, int width, GuiSubRegionConfiguration.ButtonListener.Type type) {
      GuiSubRegionConfiguration.ButtonListener listener = new GuiSubRegionConfiguration.ButtonListener(type, this.schematicPlacement, this.placement, this);
      String label;
      switch (type) {
         case TOGGLE_RENDERING: {
            boolean enabled = this.placement.isRenderingEnabled();
            String pre = enabled ? TXT_GREEN : TXT_RED;
            label = pre + type.getDisplayName() + TXT_RST;
            String str = pre + StringUtils.translate("litematica.message.value." + (enabled ? "on" : "off"), new Object[0]) + TXT_RST;
            String hover = StringUtils.translate("litematica.gui.button.schematic_placement.hover.rendering", new Object[]{str});
            this.addButton(new ButtonGeneric(x, y, width, 20, label, new String[]{hover}), listener);
            break;
         }
         case TOGGLE_ENTITIES:
         case MOVE_TO_PLAYER:
         case RESET_PLACEMENT:
         default:
            label = type.getDisplayName();
            break;
         case NUDGE_COORD_X:
         case NUDGE_COORD_Y:
         case NUDGE_COORD_Z: {
            String hover = StringUtils.translate("litematica.gui.button.hover.plus_minus_tip", new Object[0]);
            ButtonGeneric button = new ButtonGeneric(x, y, Icons.BUTTON_PLUS_MINUS_16, new String[]{hover});
            this.addButton(button, listener);
            return;
         }
         case ROTATE:
            label = type.getDisplayName(PositionUtils.getRotationNameShort(this.placement.getRotation()));
            break;
         case MIRROR:
            label = type.getDisplayName(PositionUtils.getMirrorName(this.placement.getMirror()));
            break;
         case SLICE_TYPE:
            label = type.getDisplayName("todo");
      }

      ButtonGeneric button = new ButtonGeneric(x, y, width, 20, label, new String[0]);
      this.addButton(button, listener);
      if (type == GuiSubRegionConfiguration.ButtonListener.Type.RESET_PLACEMENT) {
         this.buttonResetPlacement = button;
      }
   }

   private void updateElements() {
      String label = StringUtils.translate("litematica.gui.button.placement_sub.reset_sub_region_placement", new Object[0]);
      boolean enabled = this.placement.isRegionPlacementModifiedFromDefault();
      if (enabled) {
         label = TXT_GOLD + label + TXT_RST;
      }

      this.buttonResetPlacement.setDisplayString(label);
      this.buttonResetPlacement.setEnabled(enabled);
   }

   private static class ButtonListener implements IButtonActionListener {
      private final GuiBase parent;
      private final SchematicPlacement schematicPlacement;
      private final SubRegionPlacement placement;
      private final GuiSubRegionConfiguration.ButtonListener.Type type;
      private final String subRegionName;

      public ButtonListener(
         GuiSubRegionConfiguration.ButtonListener.Type type, SchematicPlacement schematicPlacement, SubRegionPlacement placement, GuiBase parent
      ) {
         this.type = type;
         this.schematicPlacement = schematicPlacement;
         this.placement = placement;
         this.parent = parent;
         this.subRegionName = placement.getName();
      }

      public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
         int amount = mouseButton == 1 ? -1 : 1;
         if (GuiBase.isShiftDown()) {
            amount *= 8;
         }

         if (GuiBase.isAltDown()) {
            amount *= 4;
         }

         BlockPos posOld = this.placement.getPos();
         posOld = PositionUtils.getTransformedBlockPos(posOld, this.schematicPlacement.getMirror(), this.schematicPlacement.getRotation());
         posOld = posOld.offset(this.schematicPlacement.getOrigin());
         this.parent.setNextMessageType(MessageType.ERROR);
         switch (this.type) {
            case PLACEMENT_CONFIGURATION:
               GuiBase.openGui(new GuiPlacementConfiguration(this.schematicPlacement));
               break;
            case TOGGLE_ENABLED:
               this.schematicPlacement.toggleSubRegionEnabled(this.subRegionName, this.parent);
               break;
            case TOGGLE_RENDERING:
               this.schematicPlacement.toggleSubRegionRenderingEnabled(this.subRegionName);
               break;
            case TOGGLE_ENTITIES:
               this.schematicPlacement.toggleSubRegionIgnoreEntities(this.subRegionName, this.parent);
               break;
            case MOVE_TO_PLAYER:
               this.schematicPlacement.moveSubRegionTo(this.subRegionName, BlockPos.containing(this.parent.mc.player.position()), this.parent);
               break;
            case NUDGE_COORD_X:
               this.schematicPlacement.moveSubRegionTo(this.subRegionName, posOld.offset(amount, 0, 0), this.parent);
               break;
            case NUDGE_COORD_Y:
               this.schematicPlacement.moveSubRegionTo(this.subRegionName, posOld.offset(0, amount, 0), this.parent);
               break;
            case NUDGE_COORD_Z:
               this.schematicPlacement.moveSubRegionTo(this.subRegionName, posOld.offset(0, 0, amount), this.parent);
               break;
            case ROTATE: {
               boolean reverse = mouseButton == 1;
               Rotation rotation = PositionUtils.cycleRotation(this.placement.getRotation(), reverse);
               this.schematicPlacement.setSubRegionRotation(this.subRegionName, rotation, this.parent);
               break;
            }
            case MIRROR: {
               boolean reverse = mouseButton == 1;
               Mirror mirror = PositionUtils.cycleMirror(this.placement.getMirror(), reverse);
               this.schematicPlacement.setSubRegionMirror(this.subRegionName, mirror, this.parent);
               break;
            }
            case RESET_PLACEMENT:
               this.schematicPlacement.resetSubRegionToSchematicValues(this.subRegionName, this.parent);
            case SLICE_TYPE:
         }

         this.parent.initGui();
      }

      public enum Type {
         PLACEMENT_CONFIGURATION(""),
         TOGGLE_ENABLED("litematica.gui.button.schematic_placement.region_enabled"),
         TOGGLE_RENDERING("litematica.gui.button.schematic_placement.abbr.rendering"),
         TOGGLE_ENTITIES("litematica.gui.button.schematic_placement.ignore_entities"),
         MOVE_TO_PLAYER("litematica.gui.button.move_to_player"),
         NUDGE_COORD_X(""),
         NUDGE_COORD_Y(""),
         NUDGE_COORD_Z(""),
         ROTATE("litematica.gui.button.rotation_value"),
         MIRROR("litematica.gui.button.mirror_value"),
         RESET_PLACEMENT(""),
         SLICE_TYPE("litematica.gui.button.placement_sub.slice_type");

         private final String translationKey;
         @Nullable
         private final String hoverText;

         Type(String translationKey) {
            this(translationKey, null);
         }

         Type(String translationKey, @Nullable String hoverText) {
            this.translationKey = translationKey;
            this.hoverText = hoverText;
         }

         public String getTranslationKey() {
            return this.translationKey;
         }

         public String getDisplayName(Object... args) {
            return StringUtils.translate(this.translationKey, args);
         }
      }
   }

   private static class CoordinateLockListener implements ISelectionListener<WidgetCheckBox> {
      private final SubRegionPlacement placement;
      private final CoordinateType type;

      private CoordinateLockListener(CoordinateType type, SubRegionPlacement placement) {
         this.type = type;
         this.placement = placement;
      }

      public void onSelectionChange(WidgetCheckBox entry) {
         this.placement.setCoordinateLocked(this.type, entry.isChecked());
      }
   }

   private static class TextFieldListener implements ITextFieldListener<GuiTextFieldInteger> {
      private final GuiSubRegionConfiguration parent;
      private final SchematicPlacement schematicPlacement;
      private final SubRegionPlacement placement;
      private final CoordinateType type;

      public TextFieldListener(CoordinateType type, SchematicPlacement schematicPlacement, SubRegionPlacement placement, GuiSubRegionConfiguration parent) {
         this.schematicPlacement = schematicPlacement;
         this.placement = placement;
         this.type = type;
         this.parent = parent;
      }

      public boolean onTextChange(GuiTextFieldInteger textField) {
         try {
            int value = Integer.parseInt(textField.getValue());
            BlockPos posOld = this.placement.getPos();
            posOld = PositionUtils.getTransformedBlockPos(posOld, this.schematicPlacement.getMirror(), this.schematicPlacement.getRotation());
            posOld = posOld.offset(this.schematicPlacement.getOrigin());
            BlockPos pos = posOld;
            switch (this.type) {
               case X:
                  pos = new BlockPos(value, posOld.getY(), posOld.getZ());
                  break;
               case Y:
                  pos = new BlockPos(posOld.getX(), value, posOld.getZ());
                  break;
               case Z:
                  pos = new BlockPos(posOld.getX(), posOld.getY(), value);
            }

            this.parent.setNextMessageType(MessageType.ERROR);
            this.schematicPlacement.moveSubRegionTo(this.placement.getName(), pos, this.parent);
            this.parent.updateElements();
         } catch (NumberFormatException var5) {
         }

         return false;
      }
   }
}
