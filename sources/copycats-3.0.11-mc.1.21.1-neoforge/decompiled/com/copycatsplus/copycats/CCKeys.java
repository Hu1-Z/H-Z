package com.copycatsplus.copycats;

import com.copycatsplus.copycats.neoforge.CCKeysImpl;
import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;

public enum CCKeys {
   FILL_COPYCAT("fill_copycat", 342);

   public KeyMapping keybind;
   public final String description;
   public final int key;
   public final boolean modifiable;

   CCKeys(String description, int defaultKey) {
      this.description = "keyinfo.copycats." + description;
      this.key = defaultKey;
      this.modifiable = !description.isEmpty();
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

   public static boolean isKeyDown(int key) {
      return InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), key);
   }

   public static boolean isMouseButtonDown(int button) {
      return GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().getWindow(), button) == 1;
   }

   @ExpectPlatform
   @Transformed
   public static void register() {
      CCKeysImpl.register();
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
}
