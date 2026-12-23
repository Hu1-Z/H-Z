package fi.dy.masa.malilib.hotkeys;

import java.util.List;

public interface IKeybindManager {
   void registerKeybindProvider(IKeybindProvider var1);

   void unregisterKeybindProvider(IKeybindProvider var1);

   List<KeybindCategory> getKeybindCategories();

   void updateUsedKeys();

   void addKeybindToMap(IKeybind var1);

   void addHotkeysForCategory(String var1, String var2, List<? extends IHotkey> var3);
}
