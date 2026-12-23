package fi.dy.masa.malilib.config.gui;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import fi.dy.masa.malilib.config.ConfigManager;
import fi.dy.masa.malilib.event.InputEventHandler;
import fi.dy.masa.malilib.gui.GuiConfigsBase;
import fi.dy.masa.malilib.hotkeys.IHotkey;
import fi.dy.masa.malilib.hotkeys.KeybindCategory;
import java.util.List;

public class ConfigPanelAllHotkeys extends GuiModConfigs {
   public ConfigPanelAllHotkeys() {
      super("malilib", createWrappers(), false, "malilib.gui.title.all_hotkeys");
   }

   protected static List<GuiConfigsBase.ConfigOptionWrapper> createWrappers() {
      List<KeybindCategory> categories = InputEventHandler.getKeybindManager().getKeybindCategories();
      Builder<GuiConfigsBase.ConfigOptionWrapper> builder = ImmutableList.builder();
      boolean first = true;

      for (KeybindCategory category : categories) {
         String header = category.getModName() + " - " + category.getCategory();
         if (!first) {
            builder.add(new GuiConfigsBase.ConfigOptionWrapper(""));
         }

         builder.add(new GuiConfigsBase.ConfigOptionWrapper(header));
         builder.add(new GuiConfigsBase.ConfigOptionWrapper("-------------------------------------------------------------------"));
         first = false;

         for (IHotkey hotkey : category.getHotkeys()) {
            builder.add(new GuiConfigsBase.ConfigOptionWrapper(hotkey));
         }
      }

      return builder.build();
   }

   @Override
   protected void onSettingsChanged() {
      ((ConfigManager)ConfigManager.getInstance()).saveAllConfigs();
      InputEventHandler.getKeybindManager().updateUsedKeys();
   }
}
