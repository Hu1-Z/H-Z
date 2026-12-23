package fi.dy.masa.litematica.gui;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.gui.widgets.WidgetListPlacementSubRegions;
import fi.dy.masa.litematica.gui.widgets.WidgetPlacementSubRegion;
import fi.dy.masa.litematica.materials.MaterialListBase;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.schematic.placement.SubRegionPlacement;
import fi.dy.masa.litematica.util.PositionUtils;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiListBase;
import fi.dy.masa.malilib.gui.GuiTextFieldGeneric;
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
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;

public class GuiPlacementConfiguration
   extends GuiListBase<SubRegionPlacement, WidgetPlacementSubRegion, WidgetListPlacementSubRegions>
   implements ISelectionListener<SubRegionPlacement> {
   public final SchematicPlacement placement;
   public ButtonGeneric buttonResetPlacement;
   public GuiTextFieldGeneric textFieldRename;

   public GuiPlacementConfiguration(SchematicPlacement placement) {
      super(10, 62);
      this.placement = placement;
      this.title = StringUtils.translate("litematica.gui.title.configure_schematic_placement", new Object[0]);
   }

   protected int getBrowserWidth() {
      return this.width - 150;
   }

   protected int getBrowserHeight() {
      return this.height - 84;
   }

   public void initGui() {
      super.initGui();
      int scaledWidth = GuiUtils.getScaledWindowWidth();
      int width = Math.min(300, scaledWidth - 200);
      int x = 12;
      int y = 22;
      this.textFieldRename = new GuiTextFieldGeneric(x, y + 2, width, 16, this.textRenderer);
      this.textFieldRename.setMaxLength(256);
      this.textFieldRename.setValue(this.placement.getName());
      this.addTextField(this.textFieldRename, null);
      this.createButton(x + width + 4, y, -1, GuiPlacementConfiguration.ButtonListener.Type.RENAME_PLACEMENT);
      String label = StringUtils.translate("litematica.gui.label.schematic_placement.sub_regions", new Object[]{this.placement.getSubRegionCount()});
      this.addLabel(x + 2, y + 26, -1, 20, -1, new String[]{label});
      x = scaledWidth - 154;
      x -= this.createButton(x, y + 22, -1, GuiPlacementConfiguration.ButtonListener.Type.TOGGLE_ALL_REGIONS_OFF) + 2;
      this.createButton(x, y + 22, -1, GuiPlacementConfiguration.ButtonListener.Type.TOGGLE_ALL_REGIONS_ON);
      int var9 = 120;
      x = this.width - var9 - 10;
      this.createButtonOnOff(x, y, var9 - 22, this.placement.isEnabled(), GuiPlacementConfiguration.ButtonListener.Type.TOGGLE_ENABLED);
      this.createButton(x + var9 - 20, y, 20, GuiPlacementConfiguration.ButtonListener.Type.TOGGLE_RENDERING);
      y += 21;
      this.createButtonOnOff(x, y, var9 - 22, this.placement.isLocked(), GuiPlacementConfiguration.ButtonListener.Type.TOGGLE_LOCKED);
      this.createButton(x + var9 - 20, y + 2, 20, GuiPlacementConfiguration.ButtonListener.Type.TOGGLE_ENCLOSING_BOX);
      y += 21;
      this.createButtonOnOff(x, y, var9, this.placement.ignoreEntities(), GuiPlacementConfiguration.ButtonListener.Type.TOGGLE_ENTITIES);
      y += 21;
      x += 2;
      label = StringUtils.translate("litematica.gui.label.placement_settings.placement_origin", new Object[0]);
      this.addLabel(x, y, var9, 20, -1, new String[]{label});
      y += 14;
      this.createCoordinateInput(x, y, 70, CoordinateType.X);
      this.createButton(x + 85, y + 1, -1, GuiPlacementConfiguration.ButtonListener.Type.NUDGE_COORD_X);
      y += 18;
      this.createCoordinateInput(x, y, 70, CoordinateType.Y);
      this.createButton(x + 85, y + 1, -1, GuiPlacementConfiguration.ButtonListener.Type.NUDGE_COORD_Y);
      y += 18;
      this.createCoordinateInput(x, y, 70, CoordinateType.Z);
      this.createButton(x + 85, y + 1, -1, GuiPlacementConfiguration.ButtonListener.Type.NUDGE_COORD_Z);
      y += 20;
      x -= 2;
      this.createButton(x, y, var9, GuiPlacementConfiguration.ButtonListener.Type.MOVE_TO_PLAYER);
      y += 21;
      this.createButton(x, y, var9, GuiPlacementConfiguration.ButtonListener.Type.ROTATE);
      y += 21;
      this.createButton(x, y, var9, GuiPlacementConfiguration.ButtonListener.Type.MIRROR);
      y += 21;
      this.createButton(x, y, var9, GuiPlacementConfiguration.ButtonListener.Type.RESET_SUB_REGIONS);
      if (GuiUtils.getScaledWindowHeight() < 328) {
         int var15 = 10;
         y = this.height - 22;
         var15 += this.createButton(var15, y, -1, GuiPlacementConfiguration.ButtonListener.Type.OPEN_MATERIAL_LIST_GUI) + 1;
         var15 += this.createButton(var15, y, -1, GuiPlacementConfiguration.ButtonListener.Type.OPEN_VERIFIER_GUI) + 1;
         GuiMainMenu.ButtonListenerChangeMenu.ButtonType type = GuiMainMenu.ButtonListenerChangeMenu.ButtonType.SCHEMATIC_PLACEMENTS;
         label = StringUtils.translate(type.getLabelKey(), new Object[0]);
         int buttonWidth = this.getStringWidth(label) + 10;
         ButtonGeneric button = new ButtonGeneric(var15, y, buttonWidth, 20, label, new String[0]);
         this.addButton(button, new GuiMainMenu.ButtonListenerChangeMenu(type, this.getParent()));
      } else {
         y += 32;
         this.createButton(x, y, var9, GuiPlacementConfiguration.ButtonListener.Type.OPEN_MATERIAL_LIST_GUI);
         y += 21;
         this.createButton(x, y, var9, GuiPlacementConfiguration.ButtonListener.Type.OPEN_VERIFIER_GUI);
         y += 32;
         GuiMainMenu.ButtonListenerChangeMenu.ButtonType type = GuiMainMenu.ButtonListenerChangeMenu.ButtonType.SCHEMATIC_PLACEMENTS;
         label = StringUtils.translate(type.getLabelKey(), new Object[0]);
         int buttonWidth = this.getStringWidth(label) + 10;
         x = this.width - buttonWidth - 9;
         ButtonGeneric button = new ButtonGeneric(x, y, buttonWidth, 20, label, new String[0]);
         this.addButton(button, new GuiMainMenu.ButtonListenerChangeMenu(type, this.getParent()));
      }

      this.updateElements();
   }

   protected void createCoordinateInput(int x, int y, int width, CoordinateType type) {
      String label = type.name() + ":";
      this.addLabel(x, y, width, 20, -1, new String[]{label});
      int offset = this.getStringWidth(label) + 4;
      BlockPos pos = this.placement.getOrigin();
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
      GuiPlacementConfiguration.TextFieldListener listener = new GuiPlacementConfiguration.TextFieldListener(type, this.placement, this);
      this.addTextField(textField, listener);
      String hover = StringUtils.translate("litematica.hud.schematic_placement.hover_info.lock_coordinate", new Object[0]);
      x = x + offset + width + 20;
      WidgetCheckBox cb = new WidgetCheckBox(x, y + 3, Icons.CHECKBOX_UNSELECTED, Icons.CHECKBOX_SELECTED, "", hover);
      cb.setChecked(this.placement.isCoordinateLocked(type), false);
      cb.setListener(new GuiPlacementConfiguration.CoordinateLockListener(type, this.placement));
      this.addWidget(cb);
   }

   public int createButtonOnOff(int x, int y, int width, boolean isCurrentlyOn, GuiPlacementConfiguration.ButtonListener.Type type) {
      ButtonOnOff button = new ButtonOnOff(x, y, width, false, type.getTranslationKey(), isCurrentlyOn, new String[0]);
      String hoverString = type.getHoverText();
      if (hoverString != null) {
         button.setHoverStrings(new String[]{hoverString});
      }

      this.addButton(button, new GuiPlacementConfiguration.ButtonListener(type, this.placement, this));
      return button.getWidth();
   }

   public int createButton(int x, int y, int width, GuiPlacementConfiguration.ButtonListener.Type type) {
      GuiPlacementConfiguration.ButtonListener listener = new GuiPlacementConfiguration.ButtonListener(type, this.placement, this);
      String label = "";
      switch (type) {
         case ROTATE: {
            String value = PositionUtils.getRotationNameShort(this.placement.getRotation());
            label = type.getDisplayName(value);
            break;
         }
         case MIRROR: {
            String value = PositionUtils.getMirrorName(this.placement.getMirror());
            label = type.getDisplayName(value);
            break;
         }
         case MOVE_TO_PLAYER:
         case TOGGLE_ENABLED:
         case TOGGLE_LOCKED:
         case TOGGLE_ENTITIES:
         default:
            label = type.getDisplayName();
            break;
         case NUDGE_COORD_X:
         case NUDGE_COORD_Y:
         case NUDGE_COORD_Z: {
            String hover = StringUtils.translate("litematica.gui.button.hover.plus_minus_tip", new Object[0]);
            ButtonGeneric button = new ButtonGeneric(x, y, Icons.BUTTON_PLUS_MINUS_16, new String[]{hover});
            this.addButton(button, listener);
            return width;
         }
         case TOGGLE_RENDERING: {
            boolean enabled = this.placement.isRenderingEnabled();
            String pre = enabled ? TXT_GREEN : TXT_RED;
            label = pre + type.getDisplayName() + TXT_RST;
            String str = pre + StringUtils.translate("litematica.message.value." + (enabled ? "on" : "off"), new Object[0]) + TXT_RST;
            String hover = StringUtils.translate("litematica.gui.button.schematic_placement.hover.rendering", new Object[]{str});
            this.addButton(new ButtonGeneric(x, y, width, 20, label, new String[]{hover}), listener);
            break;
         }
         case TOGGLE_ENCLOSING_BOX: {
            Icons icon = this.placement.shouldRenderEnclosingBox() ? Icons.ENCLOSING_BOX_ENABLED : Icons.ENCLOSING_BOX_DISABLED;
            boolean enabled = this.placement.shouldRenderEnclosingBox();
            String str = (enabled ? TXT_GREEN : TXT_RED)
               + StringUtils.translate("litematica.message.value." + (enabled ? "on" : "off"), new Object[0])
               + TXT_RST;
            String hover = StringUtils.translate("litematica.gui.button.schematic_placement.hover.enclosing_box", new Object[]{str});
            this.addButton(new ButtonGeneric(x, y, icon, new String[]{hover}), listener);
            return icon.getWidth();
         }
      }

      if (width == -1) {
         width = this.getStringWidth(label) + 10;
      }

      if (type == GuiPlacementConfiguration.ButtonListener.Type.TOGGLE_ALL_REGIONS_OFF
         || type == GuiPlacementConfiguration.ButtonListener.Type.TOGGLE_ALL_REGIONS_ON) {
         x -= width;
      }

      ButtonGeneric button = new ButtonGeneric(x, y, width, 20, label, new String[0]);
      this.addButton(button, listener);
      if (type == GuiPlacementConfiguration.ButtonListener.Type.RESET_SUB_REGIONS) {
         this.buttonResetPlacement = button;
      }

      return width;
   }

   protected void updateElements() {
      String label = StringUtils.translate("litematica.gui.button.schematic_placement.reset_sub_region_placements", new Object[0]);
      boolean enabled = true;
      if (this.placement.isRegionPlacementModified()) {
         label = TXT_GOLD + label + TXT_RST;
      } else {
         enabled = false;
      }

      this.buttonResetPlacement.setDisplayString(label);
      this.buttonResetPlacement.setEnabled(enabled);
   }

   public SchematicPlacement getSchematicPlacement() {
      return this.placement;
   }

   protected ISelectionListener<SubRegionPlacement> getSelectionListener() {
      return this;
   }

   public void onSelectionChange(SubRegionPlacement entry) {
      this.placement.setSelectedSubRegionName(entry != null && !entry.getName().equals(this.placement.getSelectedSubRegionName()) ? entry.getName() : null);
   }

   protected WidgetListPlacementSubRegions createListWidget(int listX, int listY) {
      return new WidgetListPlacementSubRegions(listX, listY, this.getBrowserWidth(), this.getBrowserHeight(), this);
   }

   public static class ButtonListener implements IButtonActionListener {
      public final GuiPlacementConfiguration parent;
      public final SchematicPlacement placement;
      public final GuiPlacementConfiguration.ButtonListener.Type type;

      public ButtonListener(GuiPlacementConfiguration.ButtonListener.Type type, SchematicPlacement placement, GuiPlacementConfiguration parent) {
         this.parent = parent;
         this.placement = placement;
         this.type = type;
      }

      public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
         Minecraft mc = Minecraft.getInstance();
         int amount = mouseButton == 1 ? -1 : 1;
         if (GuiBase.isShiftDown()) {
            amount *= 8;
         }

         if (GuiBase.isAltDown()) {
            amount *= 4;
         }

         BlockPos oldOrigin = this.placement.getOrigin();
         this.parent.setNextMessageType(MessageType.ERROR);
         switch (this.type) {
            case RENAME_PLACEMENT:
               this.placement.setName(this.parent.textFieldRename.getValue());
               break;
            case ROTATE: {
               boolean reverse = mouseButton == 1;
               Rotation rotation = PositionUtils.cycleRotation(this.placement.getRotation(), reverse);
               this.placement.setRotation(rotation, this.parent);
               break;
            }
            case MIRROR: {
               boolean reverse = mouseButton == 1;
               Mirror mirror = PositionUtils.cycleMirror(this.placement.getMirror(), reverse);
               this.placement.setMirror(mirror, this.parent);
               break;
            }
            case MOVE_TO_PLAYER:
               BlockPos pos = BlockPos.containing(mc.player.position());
               this.placement.setOrigin(pos, this.parent);
               break;
            case NUDGE_COORD_X:
               this.placement.setOrigin(oldOrigin.offset(amount, 0, 0), this.parent);
               break;
            case NUDGE_COORD_Y:
               this.placement.setOrigin(oldOrigin.offset(0, amount, 0), this.parent);
               break;
            case NUDGE_COORD_Z:
               this.placement.setOrigin(oldOrigin.offset(0, 0, amount), this.parent);
               break;
            case TOGGLE_ENABLED:
               this.placement.toggleEnabled();
               break;
            case TOGGLE_RENDERING:
               this.placement.setRenderSchematic(!this.placement.isRenderingEnabled());
               break;
            case TOGGLE_LOCKED:
               this.placement.toggleLocked();
               break;
            case TOGGLE_ENTITIES:
               this.placement.toggleIgnoreEntities(this.parent);
               break;
            case TOGGLE_ENCLOSING_BOX:
               this.placement.toggleRenderEnclosingBox();
               break;
            case TOGGLE_ALL_REGIONS_ON:
            case TOGGLE_ALL_REGIONS_OFF:
               boolean state = this.type == GuiPlacementConfiguration.ButtonListener.Type.TOGGLE_ALL_REGIONS_ON;
               this.placement.setSubRegionsEnabledState(state, ((WidgetListPlacementSubRegions)this.parent.getListWidget()).getCurrentEntries(), this.parent);
               break;
            case RESET_SUB_REGIONS:
               this.placement.resetAllSubRegionsToSchematicValues(this.parent);
               break;
            case OPEN_VERIFIER_GUI: {
               GuiSchematicVerifier gui = new GuiSchematicVerifier(this.placement);
               gui.setParent(this.parent);
               GuiBase.openGui(gui);
               break;
            }
            case OPEN_MATERIAL_LIST_GUI: {
               MaterialListBase materialList = this.placement.getMaterialList();
               materialList.reCreateMaterialList();
               GuiMaterialList gui = new GuiMaterialList(materialList);
               DataManager.setMaterialList(materialList);
               gui.setParent(this.parent);
               GuiBase.openGui(gui);
            }
         }

         this.parent.initGui();
      }

      public enum Type {
         RENAME_PLACEMENT("litematica.gui.button.rename"),
         ROTATE("litematica.gui.button.rotation_value"),
         MIRROR("litematica.gui.button.mirror_value"),
         MOVE_TO_PLAYER("litematica.gui.button.move_to_player"),
         NUDGE_COORD_X(""),
         NUDGE_COORD_Y(""),
         NUDGE_COORD_Z(""),
         TOGGLE_ENABLED("litematica.gui.button.schematic_placements.placement_enabled"),
         TOGGLE_RENDERING("litematica.gui.button.schematic_placement.abbr.rendering"),
         TOGGLE_LOCKED("litematica.gui.button.schematic_placements.locked", "litematica.gui.button.schematic_placement.hover.lock"),
         TOGGLE_ENTITIES("litematica.gui.button.schematic_placement.ignore_entities"),
         TOGGLE_ENCLOSING_BOX(""),
         TOGGLE_ALL_REGIONS_ON("litematica.gui.button.schematic_placement.toggle_all_on"),
         TOGGLE_ALL_REGIONS_OFF("litematica.gui.button.schematic_placement.toggle_all_off"),
         RESET_SUB_REGIONS(""),
         OPEN_VERIFIER_GUI("litematica.gui.button.schematic_verifier"),
         OPEN_MATERIAL_LIST_GUI("litematica.gui.button.material_list");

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

         @Nullable
         public String getHoverText() {
            return this.hoverText != null ? StringUtils.translate(this.hoverText, new Object[0]) : null;
         }
      }
   }

   public static class CoordinateLockListener implements ISelectionListener<WidgetCheckBox> {
      public final SchematicPlacement placement;
      public final CoordinateType type;

      public CoordinateLockListener(CoordinateType type, SchematicPlacement placement) {
         this.type = type;
         this.placement = placement;
      }

      public void onSelectionChange(WidgetCheckBox entry) {
         this.placement.setCoordinateLocked(this.type, entry.isChecked());
      }
   }

   public static class TextFieldListener implements ITextFieldListener<GuiTextFieldInteger> {
      public final GuiPlacementConfiguration parent;
      public final SchematicPlacement placement;
      public final CoordinateType type;

      public TextFieldListener(CoordinateType type, SchematicPlacement placement, GuiPlacementConfiguration parent) {
         this.placement = placement;
         this.type = type;
         this.parent = parent;
      }

      public boolean onTextChange(GuiTextFieldInteger textField) {
         try {
            int value = Integer.parseInt(textField.getValue());
            BlockPos posOld = this.placement.getOrigin();
            this.parent.setNextMessageType(MessageType.ERROR);
            switch (this.type) {
               case X:
                  this.placement.setOrigin(new BlockPos(value, posOld.getY(), posOld.getZ()), this.parent);
                  break;
               case Y:
                  this.placement.setOrigin(new BlockPos(posOld.getX(), value, posOld.getZ()), this.parent);
                  break;
               case Z:
                  this.placement.setOrigin(new BlockPos(posOld.getX(), posOld.getY(), value), this.parent);
            }

            this.parent.updateElements();
         } catch (NumberFormatException var4) {
         }

         return false;
      }
   }
}
