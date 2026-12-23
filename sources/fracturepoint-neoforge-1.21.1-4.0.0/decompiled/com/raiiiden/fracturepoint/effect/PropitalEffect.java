package com.raiiiden.fracturepoint.effect;

import com.google.gson.JsonObject;
import com.raiiiden.packengine.event.UseAction;
import com.raiiiden.packengine.event.UseActionRegistry;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.NotNull;

public class PropitalEffect extends MobEffect {
   private static UseAction bodyHeal;
   private static boolean bodyHealResolved;

   public PropitalEffect() {
      super(MobEffectCategory.BENEFICIAL, 65416);
   }

   public boolean applyEffectTick(@NotNull LivingEntity entity, int amplifier) {
      if (entity instanceof Player player) {
         if (player.getHealth() < player.getMaxHealth()) {
            player.heal(1.0F + amplifier);
         }

         UseAction heal = bodyHeal();
         if (heal != null) {
            heal.execute(player, player, ItemStack.EMPTY);
         }

         return true;
      } else {
         return true;
      }
   }

   public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
      return duration % 120 == 0;
   }

   private static UseAction bodyHeal() {
      if (bodyHealResolved) {
         return bodyHeal;
      }

      bodyHealResolved = true;
      if (!ModList.get().isLoaded("legendarysurvivaloverhaul")) {
         return null;
      }

      JsonObject json = new JsonObject();
      json.addProperty("type", "legendarysurvivaloverhaul:body_heal");
      json.addProperty("parts", "all");
      json.addProperty("amount", 1.0F);

      try {
         bodyHeal = UseActionRegistry.create("legendarysurvivaloverhaul:body_heal", json);
      } catch (Exception ignored) {
         bodyHeal = null;
      }

      return bodyHeal;
   }
}
