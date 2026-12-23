package fi.dy.masa.malilib;

import fi.dy.masa.malilib.hotkeys.IHotkey;
import fi.dy.masa.malilib.hotkeys.IKeybindManager;
import fi.dy.masa.malilib.hotkeys.IKeybindProvider;

public class MaLiLibInputHandler implements IKeybindProvider {
   private static final MaLiLibInputHandler INSTANCE = new MaLiLibInputHandler();

   private MaLiLibInputHandler() {
   }

   public static MaLiLibInputHandler getInstance() {
      return INSTANCE;
   }

   @Override
   public void addKeysToMap(IKeybindManager manager) {
      for (IHotkey hotkey : MaLiLibConfigs.Generic.HOTKEY_LIST) {
         manager.addKeybindToMap(hotkey.getKeybind());
      }

      for (IHotkey hotkey : MaLiLibConfigs.Debug.HOTKEY_LIST) {
         manager.addKeybindToMap(hotkey.getKeybind());
      }
   }

   @Override
   public void addHotkeys(IKeybindManager manager) {
      manager.addHotkeysForCategory("MaLiLib", "malilib.hotkeys.category.generic_hotkeys", MaLiLibConfigs.Generic.HOTKEY_LIST);
      manager.addHotkeysForCategory("MaLiLib", "malilib.hotkeys.category.debug_hotkeys", MaLiLibConfigs.Debug.HOTKEY_LIST);
   }
}
