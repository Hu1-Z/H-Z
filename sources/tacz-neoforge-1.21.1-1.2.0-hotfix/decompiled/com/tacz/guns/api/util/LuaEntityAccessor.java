package com.tacz.guns.api.util;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public record LuaEntityAccessor(LivingEntity entity) {
   public void sendSystemMessage(Component message) {
      this.entity.sendSystemMessage(message);
   }

   public void sendActionBar(Component message) {
      if (this.entity instanceof Player player) {
         player.displayClientMessage(message, true);
      }
   }

   public float getHealth() {
      return this.entity.getHealth();
   }

   public boolean hurt(float amount) {
      return this.entity.hurt(this.entity.level().damageSources().generic(), amount);
   }

   public Component literal(String text) {
      return Component.literal(text);
   }

   public Component translatable(String key) {
      return Component.translatable(key);
   }

   public Component translatable(String key, Component... components) {
      return Component.translatable(key, components);
   }
}
