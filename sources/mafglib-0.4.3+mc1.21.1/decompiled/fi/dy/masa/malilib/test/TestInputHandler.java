package fi.dy.masa.malilib.test;

import com.google.common.collect.ImmutableList;
import fi.dy.masa.malilib.MaLiLibConfigs;
import fi.dy.masa.malilib.hotkeys.IHotkey;
import fi.dy.masa.malilib.hotkeys.IHotkeyCallback;
import fi.dy.masa.malilib.hotkeys.IKeybind;
import fi.dy.masa.malilib.hotkeys.IKeybindManager;
import fi.dy.masa.malilib.hotkeys.IKeybindProvider;
import fi.dy.masa.malilib.hotkeys.KeyAction;
import fi.dy.masa.malilib.render.InventoryOverlayScreen;
import fi.dy.masa.malilib.util.time.TimeTestExample;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.ApiStatus.Experimental;

@Experimental
public class TestInputHandler implements IKeybindProvider {
   private static final TestInputHandler INSTANCE = new TestInputHandler();
   private final TestInputHandler.Callbacks callback = new TestInputHandler.Callbacks();

   private TestInputHandler() {
      this.init();
   }

   public static TestInputHandler getInstance() {
      return INSTANCE;
   }

   public TestInputHandler.Callbacks getCallback() {
      return this.callback;
   }

   public void init() {
      MaLiLibConfigs.Test.TEST_INVENTORY_OVERLAY.getKeybind().setCallback(this.callback);
      MaLiLibConfigs.Test.TEST_INVENTORY_OVERLAY_TOGGLE.getKeybind().setCallback(this.callback);
      MaLiLibConfigs.Test.TEST_GUI_KEYBIND.getKeybind().setCallback(this.callback);
      MaLiLibConfigs.Test.TEST_RUN_DATETIME_TEST.getKeybind().setCallback(this.callback);
   }

   @Override
   public void addKeysToMap(IKeybindManager manager) {
      for (IHotkey hotkey : MaLiLibConfigs.Test.HOTKEY_LIST) {
         manager.addKeybindToMap(hotkey.getKeybind());
      }

      for (ConfigTestEnum toggle : ConfigTestEnum.values()) {
         manager.addKeybindToMap(toggle.getKeybind());
      }
   }

   @Override
   public void addHotkeys(IKeybindManager manager) {
      manager.addHotkeysForCategory("MaLiLib", "malilib.hotkeys.category.test_hotkeys", MaLiLibConfigs.Test.HOTKEY_LIST);
      manager.addHotkeysForCategory("MaLiLib", "malilib.hotkeys.category.test_enum_hotkeys", ImmutableList.copyOf(ConfigTestEnum.values()));
   }

   public static class Callbacks implements IHotkeyCallback {
      @Override
      public boolean onKeyAction(KeyAction action, IKeybind key) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.player == null) {
            return false;
         }

         if (key == MaLiLibConfigs.Test.TEST_INVENTORY_OVERLAY.getKeybind()) {
            return true;
         }

         if (key == MaLiLibConfigs.Test.TEST_INVENTORY_OVERLAY_TOGGLE.getKeybind()) {
            if (!(mc.screen instanceof InventoryOverlayScreen)) {
               if (MaLiLibConfigs.Test.TEST_INVENTORY_OVERLAY.getBooleanValue() && MaLiLibConfigs.Test.TEST_INVENTORY_OVERLAY.getKeybind().isKeybindHeld()) {
                  TestInventoryOverlayHandler.getInstance().refreshInventoryOverlay(mc, true, true);
                  return true;
               }

               return false;
            }

            mc.setScreen(null);
         } else if (key == MaLiLibConfigs.Test.TEST_GUI_KEYBIND.getKeybind()) {
            System.out.printf("testGuiKeybind Callback Action: [%s] (Cancel = false)\n", action.getStringValue());
         } else if (key == MaLiLibConfigs.Test.TEST_RUN_DATETIME_TEST.getKeybind()) {
            mc.gui.getChat().addMessage(Component.nullToEmpty(TimeTestExample.runTimeDateTest()));
            mc.gui.getChat().addMessage(Component.nullToEmpty(TimeTestExample.runDurationTest()));
            return true;
         }

         return false;
      }
   }
}
