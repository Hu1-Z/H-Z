package com.duffopuffo.weatherglass;

import java.util.function.BiConsumer;
import java.util.function.IntConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

final class Sliders {
   private Sliders() {
   }

   static final class Percent extends AbstractSliderButton {
      private static final int STEPS = 20;
      private final String key;
      private final IntConsumer set;

      Percent(int x, int y, int width, String key, int percent, IntConsumer set) {
         super(x, y, width, 20, Component.empty(), percent / 100.0);
         this.key = key;
         this.set = set;
         this.updateMessage();
      }

      private int percent() {
         return (int)Math.round(this.value * 20.0) * 5;
      }

      protected void updateMessage() {
         this.setMessage(Component.translatable(this.key).append(": ").append(Component.literal(this.percent() + "%").withStyle(ChatFormatting.AQUA)));
      }

      protected void applyValue() {
         this.set.accept(this.percent());
      }
   }

   static final class Thickness extends AbstractSliderButton {
      private static final int STEPS = 21;
      private final String key;
      private final BiConsumer<Boolean, Integer> set;
      private int percent;

      Thickness(int x, int y, int width, String key, boolean on, int percent, BiConsumer<Boolean, Integer> set) {
         super(x, y, width, 20, Component.empty(), on ? (1.0 + (percent - 50) / 10.0) / 21.0 : 0.0);
         this.key = key;
         this.set = set;
         this.percent = percent;
         this.updateMessage();
      }

      private int step() {
         return (int)Math.round(this.value * 21.0);
      }

      protected void updateMessage() {
         int step = this.step();
         this.setMessage(
            Component.translatable(this.key)
               .append(": ")
               .append(
                  step == 0
                     ? CommonComponents.OPTION_OFF.copy().withStyle(ChatFormatting.RED)
                     : Component.literal(50 + (step - 1) * 10 + "%").withStyle(ChatFormatting.GREEN)
               )
         );
      }

      protected void applyValue() {
         int step = this.step();
         if (step > 0) {
            this.percent = 50 + (step - 1) * 10;
         }

         this.set.accept(step > 0, this.percent);
      }
   }
}
