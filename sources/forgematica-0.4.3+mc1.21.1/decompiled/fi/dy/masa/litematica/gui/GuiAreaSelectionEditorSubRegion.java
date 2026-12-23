package fi.dy.masa.litematica.gui;

import fi.dy.masa.litematica.gui.widgets.WidgetListSelectionSubRegions;
import fi.dy.masa.litematica.selection.AreaSelection;
import fi.dy.masa.litematica.selection.Box;
import fi.dy.masa.litematica.util.PositionUtils;
import fi.dy.masa.malilib.gui.GuiTextFieldGeneric;
import fi.dy.masa.malilib.util.StringUtils;
import javax.annotation.Nullable;

public class GuiAreaSelectionEditorSubRegion extends GuiAreaSelectionEditorSimple {
   protected final Box box;

   public GuiAreaSelectionEditorSubRegion(AreaSelection selection, Box box) {
      super(selection);
      this.box = box;
      this.title = StringUtils.translate("litematica.gui.title.area_editor_sub_region", new Object[0]);
   }

   @Override
   protected void createSelectionEditFields() {
   }

   @Override
   protected int addSubRegionFields(int x, int y) {
      int var5 = 12;
      int var9 = 24;
      String label = StringUtils.translate("litematica.gui.label.area_editor.box_name", new Object[0]);
      this.addLabel(var5, var9, -1, 16, -1, new String[]{label});
      var9 += 13;
      int width = 202;
      this.textFieldBoxName = new GuiTextFieldGeneric(var5, var9 + 2, width, 16, this.textRenderer);
      this.textFieldBoxName.setValue(this.getBox().getName());
      this.addTextField(this.textFieldBoxName, new GuiAreaSelectionEditorNormal.TextFieldListenerDummy());
      this.createButton(var5 + width + 4, var9, -1, GuiAreaSelectionEditorNormal.ButtonListener.Type.SET_BOX_NAME);
      var9 += 20;
      var5 = (byte)12;
      int var12 = 68;
      this.createCoordinateInputs(var5, var9, var12, PositionUtils.Corner.CORNER_1);
      var5 += var12 + 42;
      this.createCoordinateInputs(var5, var9, var12, PositionUtils.Corner.CORNER_2);
      var5 += var12 + 42;
      return var9;
   }

   @Nullable
   @Override
   protected Box getBox() {
      return this.box;
   }

   @Override
   protected void renameSubRegion() {
      String oldName = this.box.getName();
      String newName = this.textFieldBoxName.getValue();
      this.selection.renameSubRegionBox(oldName, newName);
   }

   @Override
   protected void createOrigin() {
   }

   @Override
   protected WidgetListSelectionSubRegions getListWidget() {
      return null;
   }

   @Override
   protected void reCreateListWidget() {
   }
}
