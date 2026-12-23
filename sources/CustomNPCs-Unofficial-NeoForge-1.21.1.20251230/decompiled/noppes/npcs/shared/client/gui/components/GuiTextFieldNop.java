package noppes.npcs.shared.client.gui.components;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import noppes.npcs.shared.client.gui.listeners.ITextfieldListener;

public class GuiTextFieldNop extends EditBox {
   public boolean enabled = true;
   public boolean inMenu = true;
   public boolean numbersOnly = false;
   public boolean floatsOnly = false;
   public ITextfieldListener listener;
   public int id;
   public int min = 0;
   public int max = Integer.MAX_VALUE;
   public int def = 0;
   public float minF = 0.0F;
   public float maxF = Float.MAX_VALUE;
   public float defF = 0.0F;
   private static GuiTextFieldNop activeTextfield = null;
   private String initialValue;
   private final int[] allowedSpecialChars = new int[]{14, 211, 203, 205};

   public GuiTextFieldNop(int id, Screen parent, int i, int j, int k, int l, String s) {
      this(id, parent, i, j, k, l, Component.translatable(s != null ? s : ""));
   }

   public GuiTextFieldNop(int id, Screen parent, int i, int j, int k, int l, Component s) {
      super(Minecraft.getInstance().font, i, j, k, l, s);
      this.setMaxLength(500);
      if (!s.getString().isEmpty()) {
         this.initialValue = s.getString();
         this.setValue(s.getString());
      }

      this.id = id;
      if (parent instanceof ITextfieldListener) {
         this.listener = (ITextfieldListener)parent;
      }
   }

   public static boolean isAnyActive() {
      return activeTextfield != null;
   }

   public static GuiTextFieldNop getActive() {
      return activeTextfield;
   }

   private boolean charAllowed(char c, int i) {
      if (this.numbersOnly && !Character.isDigit(c)) {
         for (int j : this.allowedSpecialChars) {
            if (j == i) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   public boolean charTyped(char c, int i) {
      return !this.charAllowed(c, i) ? false : super.charTyped(c, i);
   }

   public boolean isEmpty() {
      return this.getValue().trim().length() == 0;
   }

   public int getInteger() {
      return Integer.parseInt(this.getValue());
   }

   public boolean isInteger() {
      try {
         Integer.parseInt(this.getValue());
         return true;
      } catch (NumberFormatException e) {
         return false;
      }
   }

   public boolean isFloat() {
      try {
         Float.parseFloat(this.getValue());
         return true;
      } catch (NumberFormatException var2) {
         return false;
      }
   }

   public float getFloat() {
      return Float.parseFloat(this.getValue());
   }

   public boolean mouseClicked(double i, double j, int k) {
      if (!this.enabled) {
         return false;
      }

      boolean wasFocused = this.isFocused();
      boolean flag = i >= this.getX() && i < this.getX() + this.width && j >= this.getY() && j < this.getY() + this.height;
      this.setFocused(flag);
      boolean clicked = super.mouseClicked(i, j, k);
      if (!wasFocused && this.isFocused()) {
         unfocus();
         activeTextfield = this;
      }

      if (wasFocused && !this.isFocused()) {
         this.unFocused();
      }

      return clicked;
   }

   public void unFocused() {
      if (this.numbersOnly) {
         if (!this.isEmpty() && this.isInteger()) {
            if (this.getInteger() < this.min) {
               this.setValue(this.min + "");
            } else if (this.getInteger() > this.max) {
               this.setValue(this.max + "");
            }
         } else {
            this.setValue(this.def + "");
         }
      }

      if (this.floatsOnly) {
         if (!this.isEmpty() && this.isFloat()) {
            if (this.getFloat() < this.minF) {
               this.setValue(this.minF + "");
            } else if (this.getFloat() > this.maxF) {
               this.setValue(this.maxF + "");
            }
         } else {
            this.setValue(this.defF + "");
         }
      }

      if (this.listener != null) {
         this.listener.unFocused(this);
      }

      if (this == activeTextfield) {
         activeTextfield = null;
      }
   }

   public int getTextColor() {
      if (this.numbersOnly || this.floatsOnly) {
         if (this.numbersOnly && (!this.isInteger() || this.getInteger() < this.min || this.getInteger() > this.max)) {
            return 16515909;
         }

         if (this.floatsOnly && (!this.isFloat() || this.getFloat() < this.minF || this.getFloat() > this.maxF)) {
            return 16515909;
         }
      }

      return 14737632;
   }

   public void renderWidget(GuiGraphics graphics, int x, int y, float f) {
      if (this.enabled) {
         this.setTextColor(this.getTextColor());
         super.renderWidget(graphics, y, x, f);
      }
   }

   public GuiTextFieldNop setMinMaxDefault(int i, int j, int k) {
      this.min = i;
      this.max = j;
      this.def = k;
      return this;
   }

   public GuiTextFieldNop setMinMaxDefault(float i, float j, float k) {
      this.minF = i;
      this.maxF = j;
      this.defF = k;
      return this;
   }

   public static void unfocus() {
      GuiTextFieldNop field = activeTextfield;
      activeTextfield = null;
      if (field != null) {
         field.unFocused();
      }
   }

   public GuiTextFieldNop setNumbersOnly() {
      this.numbersOnly = true;
      return this;
   }

   public GuiTextFieldNop setFloatsOnly() {
      this.floatsOnly = true;
      return this;
   }
}
