package noppes.npcs;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent.Pre;
import noppes.npcs.items.ItemScripted;

public class ScriptItemEventHandler {
   @SubscribeEvent
   public void invoke(ItemTossEvent event) {
      if (!event.getPlayer().level().isClientSide) {
         ItemEntity entity = event.getEntity();
         ItemStack stack = entity.getItem();
         if (!stack.isEmpty()
            && stack.getItem() == CustomItems.scripted_item
            && EventHooks.onScriptItemTossed(ItemScripted.GetWrapper(stack), event.getPlayer(), entity)) {
            event.setCanceled(true);
         }
      }
   }

   @SubscribeEvent
   public void invoke(Pre event) {
      if (!event.getPlayer().level().isClientSide) {
         ItemEntity entity = event.getItemEntity();
         ItemStack stack = entity.getItem();
         if (!stack.isEmpty() && stack.getItem() == CustomItems.scripted_item) {
            EventHooks.onScriptItemPickedUp(ItemScripted.GetWrapper(stack), event.getPlayer(), entity);
         }
      }
   }
}
