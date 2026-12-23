package com.railwayteam.railways.registry;

import com.mojang.blaze3d.platform.InputConstants;
import com.railwayteam.railways.registry.neoforge.CRKeysImpl;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;

public enum CRKeys {
   BOGEY_MENU("bogey_menu", 342),
   CYCLE_MENU("cycle_menu", 342);

   private KeyMapping keybind;
   private final String description;
   private final int key;
   private final boolean modifiable;
   public static final Set<KeyMapping> NON_CONFLICTING_KEYMAPPINGS = new HashSet<>();

   CRKeys(String description, int defaultKey) {
      this.description = "railways.keyinfo." + description;
      this.key = defaultKey;
      this.modifiable = !description.isEmpty();
   }

   public static void register() {
      for (CRKeys key : values()) {
         if (key.modifiable) {
            key.keybind = new KeyMapping(key.description, key.key, "Steam 'n' Rails");
            NON_CONFLICTING_KEYMAPPINGS.add(key.keybind);
            registerKeyBinding(key.keybind);
         }
      }
   }

   public static void fixBinds() {
      long window = Minecraft.getInstance().getWindow().getWindow();

      for (CRKeys key : values()) {
         if (key.keybind != null && !key.keybind.isUnbound()) {
            key.keybind.setDown(InputConstants.isKeyDown(window, key.getBoundCode()));
         }
      }
   }

   public KeyMapping getKeybind() {
      return this.keybind;
   }

   public boolean isPressed() {
      return !this.modifiable ? isKeyDown(this.key) : this.keybind.isDown();
   }

   public String getBoundKey() {
      return this.keybind.getTranslatedKeyMessage().getString().toUpperCase();
   }

   public int getBoundCode() {
      return getBoundCode(this.keybind);
   }

   public static boolean isKeyDown(int key) {
      return InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), key);
   }

   public static boolean isMouseButtonDown(int button) {
      return GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().getWindow(), button) == 1;
   }

   public static boolean ctrlDown() {
      return Screen.hasControlDown();
   }

   public static boolean shiftDown() {
      return Screen.hasShiftDown();
   }

   public static boolean altDown() {
      return Screen.hasAltDown();
   }

   private static void registerKeyBinding(KeyMapping keyMapping) {
      CRKeysImpl.registerKeyBinding(keyMapping);
   }

   private static int getBoundCode(KeyMapping keyMapping) {
      return CRKeysImpl.getBoundCode(keyMapping);
   }
}
