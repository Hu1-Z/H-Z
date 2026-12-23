package fi.dy.masa.litematica.gui;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.gui.widgets.WidgetListSelectionSubRegions;
import fi.dy.masa.litematica.selection.AreaSelection;
import fi.dy.masa.litematica.selection.Box;
import fi.dy.masa.litematica.selection.SelectionManager;
import fi.dy.masa.litematica.util.PositionUtils;
import fi.dy.masa.malilib.gui.GuiTextFieldGeneric;
import fi.dy.masa.malilib.util.StringUtils;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;

public class GuiAreaSelectionEditorSimple extends GuiAreaSelectionEditorNormal {
   protected GuiTextFieldGeneric textFieldBoxName;

   public GuiAreaSelectionEditorSimple(AreaSelection selection) {
      super(selection);
      if (DataManager.getSchematicProjectsManager().hasProjectOpen()) {
         this.title = StringUtils.translate("litematica.gui.title.area_editor_normal_schematic_projects", new Object[0]);
      } else {
         this.title = StringUtils.translate("litematica.gui.title.area_editor_simple", new Object[0]);
      }
   }

   @Override
   protected int addSubRegionFields(int x, int y) {
      int var7 = 12;
      String label = StringUtils.translate("litematica.gui.label.area_editor.box_name", new Object[0]);
      this.addLabel(var7, y, -1, 16, -1, new String[]{label});
      y += 13;
      boolean currentlyOn = this.selection.getExplicitOrigin() != null;
      this.createButtonOnOff(this.xOrigin, 24, -1, currentlyOn, GuiAreaSelectionEditorNormal.ButtonListener.Type.TOGGLE_ORIGIN_ENABLED);
      int width = 202;
      this.textFieldBoxName = new GuiTextFieldGeneric(var7, y + 2, width, 16, this.textRenderer);
      this.textFieldBoxName.setValue(this.getBox().getName());
      this.addTextField(this.textFieldBoxName, new GuiAreaSelectionEditorNormal.TextFieldListenerDummy());
      this.createButton(var7 + width + 4, y, -1, GuiAreaSelectionEditorNormal.ButtonListener.Type.SET_BOX_NAME);
      y += 20;
      var7 = (byte)12;
      int var14 = 68;
      int nextY = 0;
      this.createCoordinateInputs(var7, y, var14, PositionUtils.Corner.CORNER_1);
      var7 += var14 + 42;
      nextY = this.createCoordinateInputs(var7, y, var14, PositionUtils.Corner.CORNER_2);
      this.createButton(var7 + 10, nextY, -1, GuiAreaSelectionEditorNormal.ButtonListener.Type.ANALYZE_AREA);
      var7 += var14 + 42;
      if (this.selection.getExplicitOrigin() != null) {
         this.createCoordinateInputs(var7, y, var14, PositionUtils.Corner.NONE);
      }

      var7 = this.createButton(22, nextY, -1, GuiAreaSelectionEditorNormal.ButtonListener.Type.CREATE_SCHEMATIC) + 26;
      this.addRenderingDisabledWarning(250, 48);
      return y;
   }

   @Nullable
   @Override
   protected Box getBox() {
      return this.selection.getSelectedSubRegionBox();
   }

   @Override
   protected void renameSubRegion() {
      String oldName = this.selection.getCurrentSubRegionBoxName();
      String newName = this.textFieldBoxName.getValue();
      this.selection.renameSubRegionBox(oldName, newName);
   }

   @Override
   protected void renameSelection(String newName) {
      SelectionManager.renameSubRegionBoxIfSingle(this.selection, newName);
      this.selection.setName(newName);
   }

   @Override
   protected void createOrigin() {
      if (this.getBox() != null) {
         BlockPos pos1 = this.getBox().getPos1();
         BlockPos pos2 = this.getBox().getPos2();
         BlockPos origin = PositionUtils.getMinCorner(pos1, pos2);
         this.selection.setExplicitOrigin(origin);
      }
   }

   protected WidgetListSelectionSubRegions getListWidget() {
      return null;
   }

   protected void reCreateListWidget() {
   }
}
