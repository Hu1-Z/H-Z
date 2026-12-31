package dev.fieldmed;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Items;

final class ThermalItems {
   private static final Items ITEMS = DeferredRegister.createItems("fieldmed");
   static final DeferredItem<Item> WARMER = ITEMS.registerSimpleItem("warmer", new Properties().durability(10));
   static final DeferredItem<Item> SNOWBALL = ITEMS.registerSimpleItem("snowball", new Properties().durability(10));

   static void register(IEventBus var0) {
      ITEMS.register(var0);
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (net.neoforged.neoforge.event.entity.player.ItemTooltipEvent var0x) -> {
         ItemStack var1 = var0x.getItemStack();
         if (var1.is((Item)WARMER.get()) || var1.is((Item)SNOWBALL.get())) {
            List var2 = var0x.getToolTip();
            var2.add(Math.min(1, var2.size()), Component.translatable(var1.getDescriptionId() + ".desc").withStyle(ChatFormatting.GRAY));
         }
      });
      var0.addListener((net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent var0x) -> {
         if (var0x.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            var0x.accept(WARMER);
            var0x.accept(SNOWBALL);
         }
      });
   }
}
