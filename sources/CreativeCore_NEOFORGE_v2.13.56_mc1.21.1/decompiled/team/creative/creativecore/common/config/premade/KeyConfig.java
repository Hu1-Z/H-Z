package team.creative.creativecore.common.config.premade;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.settings.KeyModifier;

public class KeyConfig {
   public static final KeyConfig UNBOUND = new KeyConfig(-1, -1, 3);
   public final int keyCode;
   public final int scanCode;
   public final int modifier;

   public KeyConfig(int keyCode, int scanCode, int modifier) {
      this.keyCode = keyCode;
      this.scanCode = scanCode;
      this.modifier = modifier;
   }

   @OnlyIn(Dist.CLIENT)
   public KeyConfig(int keyCode, KeyModifier modifier) {
      this(Type.KEYSYM, keyCode, modifier);
   }

   @OnlyIn(Dist.CLIENT)
   public KeyConfig(Type type, int code, KeyModifier modifier) {
      this(type == Type.KEYSYM ? code : -1, type == Type.SCANCODE ? code : -1, modifier.ordinal());
   }

   @OnlyIn(Dist.CLIENT)
   public KeyConfig(Key key, KeyModifier modifier) {
      this(key.getType(), key.getValue(), modifier);
   }

   @OnlyIn(Dist.CLIENT)
   public KeyModifier getModifier() {
      return KeyModifier.values()[this.modifier];
   }

   @OnlyIn(Dist.CLIENT)
   public Key getKey() {
      return this.isUnbound() ? InputConstants.UNKNOWN : InputConstants.getKey(this.keyCode, this.scanCode);
   }

   public boolean isUnbound() {
      return this.keyCode == -1 && this.scanCode == -1;
   }

   public Component getTranslatedKeyMessage() {
      Key key = this.getKey();
      return this.getModifier().getCombinedName(key, () -> key.getDisplayName());
   }

   public boolean matchesPress(net.neoforged.neoforge.client.event.InputEvent.Key key) {
      return this.keyCode == key.getKey() && key.getAction() == 1 && this.getModifier().isActive(null);
   }

   public boolean matchesPress(int keyCode, int action) {
      return this.keyCode == keyCode && action == 1 && this.getModifier().isActive(null);
   }

   public boolean matches(net.neoforged.neoforge.client.event.InputEvent.Key key) {
      return this.keyCode == key.getKey() && this.getModifier().isActive(null);
   }

   public boolean matches(int keyCode) {
      return this.keyCode == keyCode && this.getModifier().isActive(null);
   }

   @Override
   public boolean equals(Object obj) {
      return !(obj instanceof KeyConfig key) ? false : key.keyCode == this.keyCode && key.scanCode == this.scanCode && key.modifier == this.modifier;
   }
}
