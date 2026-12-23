package com.tacz.guns.event;

import com.tacz.guns.api.item.IGun;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock;

@EventBusSubscriber
public class PreventGunClick {
   @SubscribeEvent
   public static void onLeftClickBlock(LeftClickBlock event) {
      ItemStack itemInHand = event.getEntity().getItemInHand(InteractionHand.MAIN_HAND);
      if (itemInHand.getItem() instanceof IGun) {
         event.setCanceled(true);
      }
   }
}
