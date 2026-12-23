package com.moulberry.axiom.editor.keybinds;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.utils.InputHelper;
import com.moulberry.lattice.keybind.KeybindInterface;
import com.moulberry.lattice.keybind.LatticeInputType;
import imgui.moulberry92.ImGuiIO;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_156;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_3675;
import net.minecraft.class_156.class_158;
import net.minecraft.class_3675.class_307;

public class Keybind implements KeybindInterface {
   private final String description;
   private int key;
   private boolean shiftMod;
   private boolean ctrlMod;
   private boolean altMod;
   private boolean superMod;
   private boolean ingameDownLastTime = false;

   public Keybind(String description, int key, boolean shiftMod, boolean ctrlMod, boolean altMod, boolean superMod) {
      this.description = description;
      this.key = key;
      this.shiftMod = shiftMod;
      this.ctrlMod = ctrlMod;
      this.altMod = altMod;
      this.superMod = superMod;
      Keybinds.updateMapping(this, 0);
   }

   public int getKey() {
      return this.key;
   }

   public boolean isShiftMod() {
      return this.shiftMod;
   }

   public boolean isCtrlMod() {
      return this.ctrlMod;
   }

   public boolean isAltMod() {
      return this.altMod;
   }

   public boolean isSuperMod() {
      return this.superMod;
   }

   public void clear() {
      int oldKey = this.key;
      this.key = 0;
      this.shiftMod = false;
      this.ctrlMod = false;
      this.altMod = false;
      this.superMod = false;
      Keybinds.updateMapping(this, oldKey);
   }

   public void set(Keybind other) {
      if (other.description.equals(this.description)) {
         int oldKey = this.key;
         this.key = other.key;
         this.shiftMod = other.shiftMod;
         this.ctrlMod = other.ctrlMod;
         this.altMod = other.altMod;
         this.superMod = other.superMod;
         Keybinds.updateMapping(this, oldKey);
      }
   }

   public String toConfigValue() {
      if (this.key == 0) {
         return "none";
      }

      String key = KeybindHelper.imguiToConfig(this.key);
      if (key.equals("none")) {
         return "none";
      }

      StringBuilder builder = new StringBuilder();
      if (this.shiftMod) {
         builder.append("shift+");
      }

      if (this.ctrlMod) {
         builder.append("ctrl+");
      }

      if (this.altMod) {
         builder.append("alt+");
      }

      if (this.superMod) {
         builder.append("super+");
      }

      builder.append(key);
      return builder.toString();
   }

   public void loadFromConfigValue(String configValue) {
      String originalConfigValue = configValue;
      configValue = configValue.toLowerCase(Locale.ROOT);
      configValue = configValue.replaceAll("[^a-z0-9+_]", "");
      if (configValue.equals("none")) {
         int oldKey = this.key;
         this.key = 0;
         this.shiftMod = this.ctrlMod = this.altMod = this.superMod = false;
         Keybinds.updateMapping(this, oldKey);
      } else {
         boolean shiftMod = false;
         boolean ctrlMod = false;
         boolean altMod = false;
         boolean superMod = false;

         while (true) {
            while (!configValue.startsWith("shift+")) {
               if (configValue.startsWith("ctrl+")) {
                  ctrlMod = true;
                  configValue = configValue.substring(5);
               } else if (configValue.startsWith("alt+")) {
                  altMod = true;
                  configValue = configValue.substring(4);
               } else {
                  if (!configValue.startsWith("super+")) {
                     configValue = configValue.substring(configValue.lastIndexOf("+") + 1);
                     int key = KeybindHelper.configToImgui(configValue);
                     if (key != 0) {
                        int oldKey = this.key;
                        this.key = key;
                        this.shiftMod = shiftMod;
                        this.ctrlMod = ctrlMod;
                        this.altMod = altMod;
                        this.superMod = superMod;
                        Keybinds.updateMapping(this, oldKey);
                     } else {
                        Axiom.dbg("Invalid keybind in config for " + this.description + ": " + originalConfigValue);
                     }

                     return;
                  }

                  superMod = true;
                  configValue = configValue.substring(6);
               }
            }

            shiftMod = true;
            configValue = configValue.substring(6);
         }
      }
   }

   public Keybind copy() {
      return new Keybind(this.description, this.key, this.shiftMod, this.ctrlMod, this.altMod, this.superMod);
   }

   public void set(int key, boolean shiftMod, boolean ctrlMod, boolean altMod, boolean superMod) {
      int oldKey = this.key;
      this.key = key;
      this.shiftMod = shiftMod;
      this.ctrlMod = ctrlMod;
      this.altMod = altMod;
      this.superMod = superMod;
      Keybinds.updateMapping(this, oldKey);
   }

   public boolean hasSameMods(Keybind other) {
      return this.shiftMod == other.shiftMod && this.ctrlMod == other.ctrlMod && this.altMod == other.altMod && this.superMod == other.superMod;
   }

   private static String getKeyNameFor(int imguiKey) {
      int key = InputHelper.imguiKeyToGlfwKeysym(imguiKey);
      return class_3675.method_15985(key, -1).method_27445().getString();
   }

   public String shortKeyIdentifier() {
      if (this.key == 0) {
         return "";
      }

      String keyName;
      if (this.key < 0) {
         keyName = "M" + -this.key;
      } else {
         keyName = getKeyNameFor(this.key);
      }

      if (!this.shiftMod && !this.ctrlMod && !this.altMod && !this.superMod) {
         return keyName;
      }

      char macCmd = 8984;
      char alt = 9095;
      char shift = 8679;
      char superKey = 10070;
      StringBuilder builder = new StringBuilder();
      if (this.shiftMod) {
         builder.append('⇧');
      }

      if (this.ctrlMod) {
         if (class_310.field_1703) {
            builder.append('⌘');
         } else {
            builder.append(AxiomI18n.get("axiom.keymod.ctrl")).append("+");
         }
      }

      if (this.altMod) {
         builder.append('⎇');
      }

      if (this.superMod) {
         if (class_310.field_1703) {
            builder.append(AxiomI18n.get("axiom.keymod.ctrl")).append("+");
         } else {
            builder.append('❖');
         }
      }

      builder.append(keyName);
      return builder.toString();
   }

   public String longKeyIdentifier() {
      if (this.key == 0) {
         return AxiomI18n.get("key.keyboard.unknown");
      }

      String keyName;
      if (this.key < 0) {
         int mouseButton = InputHelper.imguiMouseToGlfwMouse(-this.key - 1);
         keyName = class_307.field_1672.method_1447(mouseButton).method_27445().getString();
      } else {
         keyName = getKeyNameFor(this.key);
      }

      if (!this.shiftMod && !this.ctrlMod && !this.altMod && !this.superMod) {
         return keyName;
      }

      StringBuilder builder = new StringBuilder();
      if (this.shiftMod) {
         builder.append(AxiomI18n.get("axiom.keymod.shift")).append("+");
      }

      if (this.ctrlMod) {
         if (class_310.field_1703) {
            builder.append(AxiomI18n.get("axiom.keymod.mac_cmd")).append("+");
         } else {
            builder.append(AxiomI18n.get("axiom.keymod.ctrl")).append("+");
         }
      }

      if (this.altMod) {
         builder.append(AxiomI18n.get("axiom.keymod.alt")).append("+");
      }

      if (this.superMod) {
         if (class_310.field_1703) {
            builder.append(AxiomI18n.get("axiom.keymod.ctrl")).append("+");
         } else if (class_156.method_668() == class_158.field_1133) {
            builder.append(AxiomI18n.get("axiom.keymod.win_super")).append("+");
         } else {
            builder.append(AxiomI18n.get("axiom.keymod.super")).append("+");
         }
      }

      builder.append(keyName);
      return builder.toString();
   }

   public boolean wouldBePressed(int key, boolean shiftMod, boolean ctrlMod, boolean altMod, boolean superMod) {
      if (this.key == 0) {
         return false;
      } else {
         boolean isBackspaceOnDelete = this.key == 522 && key == 523;
         if (this.key != key && !isBackspaceOnDelete) {
            return false;
         } else if (this.shiftMod != shiftMod) {
            return false;
         } else if (this.ctrlMod != (class_310.field_1703 ? superMod : ctrlMod)) {
            return false;
         } else {
            return this.altMod != altMod ? false : this.superMod == (class_310.field_1703 ? ctrlMod : superMod);
         }
      }
   }

   private boolean checkKeyRaw(long window) {
      if (this.key < 0) {
         return InputHelper.isMouseDownRaw(window, -this.key - 1);
      } else {
         return InputHelper.isKeyDownRaw(window, this.key) ? true : this.key == 522 && InputHelper.isKeyDownRaw(window, 523);
      }
   }

   public boolean isDownRaw() {
      if (this.key == 0) {
         return false;
      }

      class_310 minecraft = class_310.method_1551();
      long window = minecraft.method_22683().method_4490();
      if (!this.checkKeyRaw(window)) {
         return false;
      }

      boolean ctrlMod = this.ctrlMod;
      boolean superMod = this.superMod;
      if (class_310.field_1703) {
         ctrlMod = this.superMod;
         superMod = this.ctrlMod;
      }

      if (!isShift(this.key) && this.shiftMod != InputHelper.isShiftDownRaw(window)) {
         return false;
      } else if (!isCtrl(this.key) && ctrlMod != InputHelper.isCtrlDownRaw(window)) {
         return false;
      } else {
         return !isAlt(this.key) && this.altMod != InputHelper.isAltDownRaw(window)
            ? false
            : isSuper(this.key) || superMod == InputHelper.isSuperDownRaw(window);
      }
   }

   private static boolean isShift(int key) {
      return key == 528 || key == 532;
   }

   private static boolean isCtrl(int key) {
      return key == 527 || key == 531;
   }

   private static boolean isAlt(int key) {
      return key == 529 || key == 533;
   }

   private static boolean isSuper(int key) {
      return key == 530 || key == 534;
   }

   public boolean isDown() {
      return this.areAllModifiersDown() && this.isDownIgnoreMods();
   }

   public boolean isDownIgnoreMods() {
      if (this.key == 0) {
         return false;
      } else if (!EditorUI.isActive() || !EditorUI.isImGuiContextActive()) {
         long window = class_310.method_1551().method_22683().method_4490();
         return this.checkKeyRaw(window);
      } else {
         return ImGuiHelper.isImGuiBindingDown(this.key) ? true : this.key == 522 && ImGuiHelper.isImGuiBindingDown(523);
      }
   }

   public boolean isPressed(boolean repeat) {
      return this.areAllModifiersDown() && this.isPressedIgnoreMods(repeat);
   }

   public boolean isPressedIgnoreMods(boolean repeat) {
      if (this.key == 0) {
         return false;
      } else if (!EditorUI.isActive() || !EditorUI.isImGuiContextActive()) {
         boolean down = this.isDownIgnoreMods();
         boolean wasDown = this.ingameDownLastTime;
         this.ingameDownLastTime = down;
         return down && !wasDown;
      } else {
         return ImGuiHelper.isImGuiBindingClicked(this.key, repeat) ? true : this.key == 522 && ImGuiHelper.isImGuiBindingClicked(523, repeat);
      }
   }

   public boolean areAllModifiersDown() {
      if (this.key == 0) {
         return false;
      }

      if (EditorUI.isActive() && EditorUI.isImGuiContextActive()) {
         ImGuiIO io = EditorUI.getIO();
         if (!isShift(this.key) && this.shiftMod != io.getKeyShift()) {
            return false;
         }

         if (!isCtrl(this.key) && this.ctrlMod != io.getKeyCtrl()) {
            return false;
         }

         if (!isAlt(this.key) && this.altMod != io.getKeyAlt()) {
            return false;
         }

         if (!isSuper(this.key) && this.superMod != io.getKeySuper()) {
            return false;
         }
      } else {
         boolean ctrlMod = this.ctrlMod;
         boolean superMod = this.superMod;
         if (class_310.field_1703) {
            ctrlMod = this.superMod;
            superMod = this.ctrlMod;
         }

         class_310 minecraft = class_310.method_1551();
         long window = minecraft.method_22683().method_4490();
         if (!isShift(this.key) && this.shiftMod != InputHelper.isShiftDownRaw(window)) {
            return false;
         }

         if (!isCtrl(this.key) && ctrlMod != InputHelper.isCtrlDownRaw(window)) {
            return false;
         }

         if (!isAlt(this.key) && this.altMod != InputHelper.isAltDownRaw(window)) {
            return false;
         }

         if (!isSuper(this.key) && superMod != InputHelper.isSuperDownRaw(window)) {
            return false;
         }
      }

      return true;
   }

   public String getDescriptionRaw() {
      return this.description;
   }

   public String getDescription() {
      return AxiomI18n.get("axiom.keybinds." + this.description);
   }

   public class_2561 getKeyMessage() {
      return class_2561.method_43470(this.longKeyIdentifier());
   }

   public void setKey(LatticeInputType type, int value, boolean shiftMod, boolean ctrlMod, boolean altMod, boolean superMod) {
      int oldKey = this.key;
      switch (type) {
         case KEYSYM:
            this.key = InputHelper.glfwKeysymToImguiKey(value);
            break;
         case SCANCODE:
            return;
         case MOUSE:
            this.key = -InputHelper.glfwMouseToImguiMouse(value) - 1;
      }

      this.shiftMod = shiftMod;
      this.ctrlMod = class_310.field_1703 ? superMod : ctrlMod;
      this.altMod = altMod;
      this.superMod = class_310.field_1703 ? ctrlMod : superMod;
      Keybinds.updateMapping(this, oldKey);
   }

   public void setUnbound() {
      int oldKey = this.key;
      this.key = 0;
      this.shiftMod = this.ctrlMod = this.altMod = this.superMod = false;
      Keybinds.updateMapping(this, oldKey);
   }

   public Collection<class_2561> getConflicts() {
      return List.of();
   }
}
