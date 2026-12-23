package me.xjqsh.lrtactical.handler;

import me.xjqsh.lrtactical.item.FlashShieldItem;
import me.xjqsh.lrtactical.network.NetworkHandler;
import me.xjqsh.lrtactical.network.message.SShieldShake;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;

@EventBusSubscriber(modid = "lrtactical", bus = Bus.GAME)
public class ShieldBlockEventHandler {
   @SubscribeEvent(priority = EventPriority.LOW)
   public static void onShieldBlock(LivingShieldBlockEvent event) {
      LivingEntity livingEntity = event.getEntity();
      ItemStack stack = livingEntity.getMainHandItem();
      if (stack.getItem() instanceof FlashShieldItem flashShieldItem) {
         int restDurability = stack.getMaxDamage() - stack.getDamageValue();
         restDurability = Math.max(0, restDurability);
         float blockedDamage = Math.min(event.getBlockedDamage(), restDurability);
         event.setBlockedDamage(blockedDamage);
         stack.hurtAndBreak((int)blockedDamage, livingEntity, EquipmentSlot.MAINHAND);
         if (blockedDamage >= 1.0F && livingEntity instanceof ServerPlayer serverPlayer) {
            NetworkHandler.sendToClientPlayer(new SShieldShake(), serverPlayer);
         }
      }
   }
}
