package fi.dy.masa.malilib.util;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiTextFieldDouble;
import fi.dy.masa.malilib.gui.GuiTextFieldGeneric;
import fi.dy.masa.malilib.gui.GuiTextFieldInteger;
import fi.dy.masa.malilib.gui.MaLiLibIcons;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.interfaces.ITextFieldListener;
import fi.dy.masa.malilib.interfaces.ICoordinateValueModifier;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public class GuiUtils {
   public static int getScaledWindowWidth() {
      return Minecraft.getInstance().getWindow().getGuiScaledWidth();
   }

   public static int getScaledWindowHeight() {
      return Minecraft.getInstance().getWindow().getGuiScaledHeight();
   }

   public static int getDisplayWidth() {
      return Minecraft.getInstance().getWindow().getScreenWidth();
   }

   public static int getDisplayHeight() {
      return Minecraft.getInstance().getWindow().getScreenHeight();
   }

   @Nullable
   public static Screen getCurrentScreen() {
      return Minecraft.getInstance().screen;
   }

   public static int getCurrentScreenHeight() {
      return getCurrentScreen() != null ? getCurrentScreen().height : getScaledWindowHeight();
   }

   public static int getCurrentScreenWidth() {
      return getCurrentScreen() != null ? getCurrentScreen().width : getScaledWindowWidth();
   }

   public static void createBlockPosInputsVertical(
      int x, int y, int textFieldWidth, BlockPos pos, ICoordinateValueModifier modifier, boolean addButton, GuiBase gui
   ) {
      createBlockPosInput(x, y, textFieldWidth, PositionUtils.CoordinateType.X, pos, modifier, addButton, gui);
      createBlockPosInput(x, y + 17, textFieldWidth, PositionUtils.CoordinateType.Y, pos, modifier, addButton, gui);
      createBlockPosInput(x, y + 34, textFieldWidth, PositionUtils.CoordinateType.Z, pos, modifier, addButton, gui);
   }

   public static void createVec3dInputsVertical(int x, int y, int textFieldWidth, Vec3 pos, ICoordinateValueModifier modifier, boolean addButton, GuiBase gui) {
      createVec3dInput(x, y, textFieldWidth, PositionUtils.CoordinateType.X, pos, modifier, addButton, gui);
      createVec3dInput(x, y + 17, textFieldWidth, PositionUtils.CoordinateType.Y, pos, modifier, addButton, gui);
      createVec3dInput(x, y + 34, textFieldWidth, PositionUtils.CoordinateType.Z, pos, modifier, addButton, gui);
   }

   public static void createBlockPosInput(
      int x, int y, int textFieldWidth, PositionUtils.CoordinateType type, BlockPos pos, ICoordinateValueModifier modifier, boolean addButton, GuiBase gui
   ) {
      x = addLabel(x, y, type, gui);
      GuiTextFieldInteger textField = new GuiTextFieldInteger(x, y + 1, textFieldWidth, 14, Minecraft.getInstance().font);
      textField.setValue(getCoordinateValueString(type, pos));
      addTextFieldAndButton(x + textFieldWidth + 4, y, type, modifier, textField, addButton, gui);
   }

   public static void createVec3dInput(
      int x, int y, int textFieldWidth, PositionUtils.CoordinateType type, Vec3 pos, ICoordinateValueModifier modifier, boolean addButton, GuiBase gui
   ) {
      x = addLabel(x, y, type, gui);
      GuiTextFieldDouble textField = new GuiTextFieldDouble(x, y + 1, textFieldWidth, 14, Minecraft.getInstance().font);
      textField.setValue(getCoordinateValueString(type, pos));
      addTextFieldAndButton(x + textFieldWidth + 4, y, type, modifier, textField, addButton, gui);
   }

   protected static void addTextFieldAndButton(
      int x, int y, PositionUtils.CoordinateType type, ICoordinateValueModifier modifier, GuiTextFieldGeneric textField, boolean addButton, GuiBase gui
   ) {
      gui.addTextField(textField, new GuiUtils.TextFieldListenerCoordinateInput(type, modifier));
      if (addButton) {
         String hover = StringUtils.translate("malilib.gui.button.hover.plus_minus_tip");
         ButtonGeneric button = new ButtonGeneric(x, y, MaLiLibIcons.BTN_PLUSMINUS_16, hover);
         gui.addButton(button, new GuiUtils.ButtonListenerCoordinateInput(type, modifier));
      }
   }

   public static String getCoordinateValueString(PositionUtils.CoordinateType type, BlockPos pos) {
      return switch (type) {
         case X -> String.valueOf(pos.getX());
         case Y -> String.valueOf(pos.getY());
         case Z -> String.valueOf(pos.getZ());
      };
   }

   public static String getCoordinateValueString(PositionUtils.CoordinateType type, Vec3 pos) {
      return switch (type) {
         case X -> String.format("%.2f", pos.x);
         case Y -> String.format("%.2f", pos.y);
         case Z -> String.format("%.2f", pos.z);
      };
   }

   protected static int addLabel(int x, int y, PositionUtils.CoordinateType type, GuiBase gui) {
      String label = type.name() + ":";
      int labelWidth = 0;

      for (PositionUtils.CoordinateType t : PositionUtils.CoordinateType.values()) {
         labelWidth = Math.max(labelWidth, StringUtils.getStringWidth(t.name() + ":") + 4);
      }

      gui.addLabel(x, y, labelWidth, 20, -1, label);
      return x + labelWidth;
   }

   public static class ButtonListenerCoordinateInput implements IButtonActionListener {
      protected final ICoordinateValueModifier modifier;
      protected final PositionUtils.CoordinateType type;

      public ButtonListenerCoordinateInput(PositionUtils.CoordinateType type, ICoordinateValueModifier modifier) {
         this.modifier = modifier;
         this.type = type;
      }

      @Override
      public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
         int amount = mouseButton == 1 ? -1 : 1;
         if (GuiBase.isShiftDown()) {
            amount *= 8;
         }

         if (GuiBase.isAltDown()) {
            amount *= 4;
         }

         this.modifier.modifyValue(this.type, amount);
      }

      public enum Type {
         NUDGE_COORD_X,
         NUDGE_COORD_Y,
         NUDGE_COORD_Z;
      }
   }

   public static class TextFieldListenerCoordinateInput implements ITextFieldListener<GuiTextFieldGeneric> {
      protected final ICoordinateValueModifier modifier;
      protected final PositionUtils.CoordinateType type;

      public TextFieldListenerCoordinateInput(PositionUtils.CoordinateType type, ICoordinateValueModifier modifier) {
         this.modifier = modifier;
         this.type = type;
      }

      public boolean onTextChange(GuiTextFieldGeneric textField) {
         this.modifier.setValueFromString(this.type, textField.getValue());
         return false;
      }
   }
}
