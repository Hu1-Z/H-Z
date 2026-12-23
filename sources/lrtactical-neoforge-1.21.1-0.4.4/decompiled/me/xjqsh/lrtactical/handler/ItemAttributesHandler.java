package me.xjqsh.lrtactical.handler;

import me.xjqsh.lrtactical.api.LrTacticalAPI;
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

@EventBusSubscriber(modid = "lrtactical")
public final class ItemAttributesHandler {
   @SubscribeEvent
   public static void attributes(ItemAttributeModifierEvent event) {
      LrTacticalAPI.getMeleeIndex(event.getItemStack()).ifPresent(index -> {
         for (Entry entry : index.getDefaultModifiers().modifiers()) {
            event.replaceModifier(entry.attribute(), entry.modifier(), entry.slot());
         }
      });
   }
}
