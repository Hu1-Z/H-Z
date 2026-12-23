package fi.dy.masa.malilib.hotkeys;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.MaLiLibConfigs;
import fi.dy.masa.malilib.gui.Message;
import fi.dy.masa.malilib.util.GuiUtils;
import fi.dy.masa.malilib.util.IF3KeyStateSetter;
import fi.dy.masa.malilib.util.InfoUtils;
import fi.dy.masa.malilib.util.KeyCodes;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class KeybindMulti implements IKeybind {
   private static final ArrayList<Integer> PRESSED_KEYS = new ArrayList<>();
   private static int triggeredCount;
   private final String defaultStorageString;
   private final KeybindSettings defaultSettings;
   private List<Integer> keyCodes = new ArrayList<>(4);
   private KeybindSettings settings;
   private boolean pressed;
   private boolean pressedLast;
   private int heldTime;
   @Nullable
   private IHotkeyCallback callback;

   private KeybindMulti(String defaultStorageString, KeybindSettings settings) {
      this.defaultStorageString = defaultStorageString;
      this.defaultSettings = settings;
      this.settings = settings;
   }

   @Override
   public KeybindSettings getSettings() {
      return this.settings;
   }

   @Override
   public void setSettings(KeybindSettings settings) {
      this.settings = settings;
   }

   @Override
   public void setCallback(@Nullable IHotkeyCallback callback) {
      this.callback = callback;
   }

   @Override
   public boolean isValid() {
      return !this.keyCodes.isEmpty() || this.settings.getAllowEmpty();
   }

   @Override
   public boolean isPressed() {
      return this.pressed && !this.pressedLast && this.heldTime == 0;
   }

   @Override
   public boolean isKeybindHeld() {
      return this.pressed || this.settings.getAllowEmpty() && this.keyCodes.isEmpty();
   }

   @Override
   public boolean updateIsPressed() {
      if (!this.keyCodes.isEmpty()
         && (
            this.settings.getContext() == KeybindSettings.Context.ANY
               || this.settings.getContext() == KeybindSettings.Context.INGAME == (GuiUtils.getCurrentScreen() == null)
         )) {
         boolean allowExtraKeys = this.settings.getAllowExtraKeys();
         boolean allowOutOfOrder = !this.settings.isOrderSensitive();
         boolean pressedLast = this.pressed;
         int sizePressed = PRESSED_KEYS.size();
         int sizeRequired = this.keyCodes.size();
         if (sizePressed >= sizeRequired && (allowExtraKeys || sizePressed == sizeRequired)) {
            int keyCodeIndex = 0;
            this.pressed = PRESSED_KEYS.containsAll(this.keyCodes);

            for (int i = 0; i < sizePressed; i++) {
               Integer keyCodeObj = PRESSED_KEYS.get(i);
               if (this.keyCodes.get(keyCodeIndex).equals(keyCodeObj)) {
                  if (++keyCodeIndex >= sizeRequired) {
                     break;
                  }
               } else if (!allowOutOfOrder && (keyCodeIndex > 0 || sizePressed == sizeRequired) || !this.keyCodes.contains(keyCodeObj) && !allowExtraKeys) {
                  this.pressed = false;
                  break;
               }
            }
         } else {
            this.pressed = false;
         }

         KeyAction activateOn = this.settings.getActivateOn();
         if (this.pressed != pressedLast
            && (triggeredCount == 0 || !this.settings.isExclusive())
            && (activateOn == KeyAction.BOTH || this.pressed == (activateOn == KeyAction.PRESS))) {
            boolean cancel = this.triggerKeyAction(pressedLast) && this.settings.shouldCancel();
            if (cancel) {
               triggeredCount++;
            }

            return cancel;
         } else {
            return false;
         }
      } else {
         this.pressed = false;
         return false;
      }
   }

   private boolean triggerKeyAction(boolean pressedLast) {
      boolean cancel = false;
      if (!this.pressed) {
         this.heldTime = 0;
         KeyAction activateOn = this.settings.getActivateOn();
         if (pressedLast && this.callback != null && (activateOn == KeyAction.RELEASE || activateOn == KeyAction.BOTH)) {
            cancel = this.callback.onKeyAction(KeyAction.RELEASE, this);
         }
      } else if (!pressedLast && this.heldTime == 0) {
         if (this.keyCodes.contains(292)) {
            ((IF3KeyStateSetter)Minecraft.getInstance().keyboardHandler).malilib$setF3KeyState(true);
         }

         KeyAction activateOn = this.settings.getActivateOn();
         if (this.callback != null && (activateOn == KeyAction.PRESS || activateOn == KeyAction.BOTH)) {
            cancel = this.callback.onKeyAction(KeyAction.PRESS, this);
         }
      }

      if (cancel && MaLiLibConfigs.Debug.INPUT_CANCELLATION_DEBUG.getBooleanValue()) {
         String msg = String.format("Cancel requested by callback '%s'", this.callback.getClass().getName());
         InfoUtils.showInGameMessage(Message.MessageType.INFO, msg);
         MaLiLib.LOGGER.info(msg);
      }

      return cancel;
   }

   @Override
   public void clearKeys() {
      this.keyCodes.clear();
      this.pressed = false;
      this.heldTime = 0;
   }

   @Override
   public void addKey(int keyCode) {
      if (!this.keyCodes.contains(keyCode)) {
         this.keyCodes.add(keyCode);
      }
   }

   @Override
   public void tick() {
      if (this.pressed) {
         this.heldTime++;
      }

      this.pressedLast = this.pressed;
   }

   @Override
   public void removeKey(int keyCode) {
      this.keyCodes.remove(keyCode);
   }

   @Override
   public List<Integer> getKeys() {
      return this.keyCodes;
   }

   @Override
   public String getKeysDisplayString() {
      return this.getStringValue().replaceAll(",", " + ");
   }

   @Override
   public boolean isModified() {
      return !this.getStringValue().equals(this.defaultStorageString);
   }

   @Override
   public boolean isModified(String newValue) {
      return !this.defaultStorageString.equals(newValue);
   }

   @Override
   public void resetToDefault() {
      this.setValueFromString(this.defaultStorageString);
   }

   @Override
   public boolean areSettingsModified() {
      return !this.settings.equals(this.defaultSettings);
   }

   @Override
   public void resetSettingsToDefaults() {
      this.settings = this.defaultSettings;
   }

   @Override
   public String getStringValue() {
      StringBuilder sb = new StringBuilder(32);

      for (int i = 0; i < this.keyCodes.size(); i++) {
         if (i > 0) {
            sb.append(",");
         }

         int keyCode = this.keyCodes.get(i);
         String name = getStorageStringForKeyCode(keyCode);
         if (name != null) {
            sb.append(name);
         }
      }

      return sb.toString();
   }

   @Override
   public String getDefaultStringValue() {
      return this.defaultStorageString;
   }

   @Override
   public void setValueFromString(String str) {
      this.clearKeys();
      String[] keys = str.split(",");

      for (String keyName : keys) {
         keyName = keyName.trim();
         if (!keyName.isEmpty()) {
            int keyCode = KeyCodes.getKeyCodeFromName(keyName);
            if (keyCode != -1) {
               this.addKey(keyCode);
            }
         }
      }
   }

   @Override
   public boolean matches(int keyCode) {
      return this.keyCodes.size() == 1 && this.keyCodes.get(0) == keyCode;
   }

   public static int getKeyCode(KeyMapping keybind) {
      Key input = InputConstants.getKey(keybind.saveString());
      return input.getType() == Type.MOUSE ? input.getValue() - 100 : input.getValue();
   }

   public static boolean hotkeyMatchesKeybind(IHotkey hotkey, KeyMapping keybind) {
      int keyCode = getKeyCode(keybind);
      return hotkey.getKeybind().matches(keyCode);
   }

   @Override
   public boolean overlaps(IKeybind other) {
      if (other == this || other.getKeys().size() > this.getKeys().size()) {
         return false;
      }

      if (!this.contextOverlaps(other)) {
         return false;
      }

      KeybindSettings settingsOther = other.getSettings();
      boolean o1 = this.settings.isOrderSensitive();
      boolean o2 = settingsOther.isOrderSensitive();
      List<Integer> keys1 = this.getKeys();
      List<Integer> keys2 = other.getKeys();
      int l1 = keys1.size();
      int l2 = keys2.size();
      if (l1 != 0 && l2 != 0) {
         if ((this.settings.getAllowExtraKeys() || l1 >= l2 || keys1.get(0) == keys2.get(0))
            && (settingsOther.getAllowExtraKeys() || l2 >= l1 || keys1.get(0) == keys2.get(0))) {
            if (o1 && o2) {
               return l1 < l2 ? Collections.indexOfSubList(keys2, keys1) != -1 : Collections.indexOfSubList(keys1, keys2) != -1;
            } else {
               return l1 <= l2 ? keys2.containsAll(keys1) : keys1.containsAll(keys2);
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean contextOverlaps(IKeybind other) {
      KeybindSettings settingsOther = other.getSettings();
      KeybindSettings.Context c1 = this.settings.getContext();
      KeybindSettings.Context c2 = settingsOther.getContext();
      if (c1 == KeybindSettings.Context.ANY || c2 == KeybindSettings.Context.ANY || c1 == c2) {
         KeyAction a1 = this.settings.getActivateOn();
         KeyAction a2 = settingsOther.getActivateOn();
         if (a1 == KeyAction.BOTH || a2 == KeyAction.BOTH || a1 == a2) {
            return true;
         }
      }

      return false;
   }

   public static KeybindMulti fromStorageString(String str, KeybindSettings settings) {
      KeybindMulti keybind = new KeybindMulti(str, settings);
      keybind.setValueFromString(str);
      return keybind;
   }

   public static boolean isKeyDown(int keyCode) {
      if (keyCode == -1) {
         return false;
      }

      long window = Minecraft.getInstance().getWindow().getWindow();
      if (keyCode >= 0) {
         return GLFW.glfwGetKey(window, keyCode) == 1;
      }

      keyCode += 100;
      return keyCode >= 0 && GLFW.glfwGetMouseButton(window, keyCode) == 1;
   }

   public static void onKeyInputPre(int keyCode, int scanCode, int modifiers, int action) {
      if (keyCode != -1) {
         Integer valObj = keyCode;
         boolean state = action != 0;
         if (state) {
            if (!PRESSED_KEYS.contains(valObj)) {
               Collection<Integer> ignored = MaLiLibConfigs.Generic.IGNORED_KEYS.getKeybind().getKeys();
               if (ignored.size() == 0 || !ignored.contains(valObj)) {
                  PRESSED_KEYS.add(valObj);
               }
            }
         } else {
            PRESSED_KEYS.remove(valObj);
         }
      }

      if (MaLiLibConfigs.Debug.KEYBIND_DEBUG.getBooleanValue()) {
         printKeybindDebugMessage(keyCode, scanCode, modifiers, action);
      }
   }

   public static void reCheckPressedKeys() {
      Iterator<Integer> iter = PRESSED_KEYS.iterator();

      while (iter.hasNext()) {
         int keyCode = iter.next();
         if (!isKeyDown(keyCode)) {
            iter.remove();
         }
      }

      if (PRESSED_KEYS.size() == 0) {
         triggeredCount = 0;
      }
   }

   private static void printKeybindDebugMessage(int keyCode, int scanCode, int modifiers, int action) {
      String keyName = keyCode != -1 ? KeyCodes.getNameForKey(keyCode) : "<unknown>";
      String type = action == 1 ? "PRESS" : (action == 0 ? "RELEASE" : "REPEAT");
      String held = getActiveKeysString();
      String msg = String.format("%s %s (%d, m: %d), held: %s", type, keyName, keyCode, modifiers, held);
      String msgConsole = String.format("%s %s (keyCode: %d, scanCode: %d, modifiers: %d), held keys: %s", type, keyName, keyCode, scanCode, modifiers, held);
      if (action != 2) {
         MaLiLib.LOGGER.info(msgConsole);
      }

      if (MaLiLibConfigs.Debug.KEYBIND_DEBUG_ACTIONBAR.getBooleanValue()) {
         InfoUtils.printActionbarMessage(msg);
      }
   }

   public static String getActiveKeysString() {
      if (!PRESSED_KEYS.isEmpty()) {
         StringBuilder sb = new StringBuilder(128);
         int i = 0;

         for (int key : PRESSED_KEYS) {
            if (i > 0) {
               sb.append(" + ");
            }

            String name = getStorageStringForKeyCode(key);
            if (name != null) {
               sb.append(String.format("%s (%d)", name, key));
            }

            i++;
         }

         return sb.toString();
      } else {
         return "<none>";
      }
   }

   @Nullable
   public static String getStorageStringForKeyCode(int keyCode) {
      return KeyCodes.getNameForKey(keyCode);
   }

   public static int getTriggeredCount() {
      return triggeredCount;
   }

   public IHotkeyCallback getCallback() {
      return this.callback;
   }
}
