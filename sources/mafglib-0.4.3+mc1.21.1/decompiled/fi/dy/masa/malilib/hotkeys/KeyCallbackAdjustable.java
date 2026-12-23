package fi.dy.masa.malilib.hotkeys;

import fi.dy.masa.malilib.config.IConfigBoolean;
import javax.annotation.Nullable;

public class KeyCallbackAdjustable implements IHotkeyCallback {
   protected static boolean valueChanged;
   protected final IConfigBoolean config;
   @Nullable
   protected final IHotkeyCallback callback;

   public static void setValueChanged() {
      valueChanged = true;
   }

   public KeyCallbackAdjustable(IConfigBoolean config, @Nullable IHotkeyCallback callback) {
      this.config = config;
      this.callback = callback;
   }

   @Override
   public boolean onKeyAction(KeyAction action, IKeybind key) {
      KeybindSettings settings = key.getSettings();
      if (settings.getActivateOn() == KeyAction.BOTH) {
         if (action == KeyAction.PRESS) {
            return true;
         }

         if (valueChanged) {
            valueChanged = false;
            return true;
         }
      } else if (valueChanged) {
         valueChanged = false;
      }

      if (this.callback != null) {
         return this.callback.onKeyAction(action, key);
      }

      this.config.toggleBooleanValue();
      return true;
   }
}
