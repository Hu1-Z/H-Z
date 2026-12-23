package team.creative.creativecore.common.config.gui;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.settings.KeyModifier;
import team.creative.creativecore.common.config.premade.KeyConfig;
import team.creative.creativecore.common.gui.control.simple.GuiButton;
import team.creative.creativecore.common.gui.event.GuiControlChangedEvent;

public class GuiButtonKeyConfig extends GuiButton {
   protected KeyConfig key;
   private boolean waiting;
   private Key lastPressedKey = InputConstants.UNKNOWN;
   private Key lastPressedModifier = InputConstants.UNKNOWN;
   private boolean isLastKeyHeldDown = false;
   private boolean isLastModifierHeldDown = false;

   public GuiButtonKeyConfig(String name, KeyConfig key) {
      super(name, null);
      this.pressed = x -> {
         if (!this.waiting) {
            this.waiting = true;
            this.updateTitle();
         }
      };
      this.key = key;
      this.updateTitle();
   }

   public void setValue(KeyConfig key) {
      this.key = key;
      this.updateTitle();
   }

   public KeyConfig getValue() {
      return this.key;
   }

   protected void setKeyPressed(KeyConfig config) {
      this.waiting = false;
      this.key = config;
      this.updateTitle();
      if (this.getParent() != null) {
         this.raiseEvent(new GuiControlChangedEvent<>(this));
      }
   }

   @Override
   public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
      if (this.waiting && (!Minecraft.ON_OSX || scanCode != 63)) {
         if (keyCode == 256) {
            this.setKeyPressed(KeyConfig.UNBOUND);
            this.lastPressedKey = InputConstants.UNKNOWN;
            this.lastPressedModifier = InputConstants.UNKNOWN;
            this.isLastKeyHeldDown = false;
            this.isLastModifierHeldDown = false;
            return true;
         }

         Key key = InputConstants.getKey(keyCode, scanCode);
         if (this.lastPressedKey.equals(key)) {
            this.isLastKeyHeldDown = false;
         } else if (this.lastPressedModifier.equals(key)) {
            this.isLastModifierHeldDown = false;
         }

         if (!this.isLastKeyHeldDown && !this.isLastModifierHeldDown) {
            if (!this.lastPressedKey.equals(InputConstants.UNKNOWN)) {
               this.setKeyPressed(new KeyConfig(this.lastPressedKey, KeyModifier.getKeyModifier(this.lastPressedModifier)));
            } else {
               this.setKeyPressed(new KeyConfig(this.lastPressedModifier, KeyModifier.NONE));
            }

            this.lastPressedKey = InputConstants.UNKNOWN;
            this.lastPressedModifier = InputConstants.UNKNOWN;
         }

         return true;
      } else {
         return super.keyReleased(keyCode, scanCode, modifiers);
      }
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (!this.waiting) {
         return super.keyPressed(keyCode, scanCode, modifiers);
      }

      Key key = InputConstants.getKey(keyCode, scanCode);
      if (this.lastPressedModifier == InputConstants.UNKNOWN && KeyModifier.isKeyCodeModifier(key)) {
         this.lastPressedModifier = key;
         this.isLastModifierHeldDown = true;
      } else {
         this.lastPressedKey = key;
         this.isLastKeyHeldDown = true;
      }

      return true;
   }

   public void updateTitle() {
      if (this.waiting) {
         this.setTitle(
            Component.literal("> ")
               .append(this.key.getTranslatedKeyMessage().copy().withStyle(new ChatFormatting[]{ChatFormatting.WHITE, ChatFormatting.UNDERLINE}))
               .append(" <")
               .withStyle(ChatFormatting.YELLOW)
         );
      } else {
         this.setTitle(this.key.getTranslatedKeyMessage());
      }
   }

   @Override
   public void looseFocus() {
      if (this.waiting) {
         this.waiting = false;
         this.updateTitle();
      }

      super.looseFocus();
   }
}
