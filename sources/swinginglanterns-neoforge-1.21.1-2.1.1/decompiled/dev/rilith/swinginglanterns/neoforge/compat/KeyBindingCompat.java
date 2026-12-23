package dev.rilith.swinginglanterns.neoforge.compat;

import com.mojang.blaze3d.platform.InputConstants.Type;
import net.minecraft.client.KeyMapping;

public final class KeyBindingCompat {
   private KeyBindingCompat() {
   }

   public static KeyMapping createMisc(String translationKey, int keyCode) {
      return new KeyMapping(translationKey, Type.KEYSYM, keyCode, "key.categories.misc");
   }
}
