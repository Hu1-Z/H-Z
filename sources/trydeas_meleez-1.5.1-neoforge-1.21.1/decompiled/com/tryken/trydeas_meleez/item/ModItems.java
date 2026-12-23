package com.tryken.trydeas_meleez.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Items;

public class ModItems {
   public static final Items ITEMS = DeferredRegister.createItems("trydeas_meleez");
   public static final DeferredItem<Item> CHROMITE = ITEMS.register("chromite", () -> new Item(new Properties()) {
      public void appendHoverText(ItemStack pStack, TooltipContext pContext, List<Component> pTooltipComponents, TooltipFlag pFlag) {
         pTooltipComponents.add(Component.translatable("tooltip.trydeas_meleez.chromite").withStyle(ChatFormatting.GRAY));
         super.appendHoverText(pStack, pContext, pTooltipComponents, pFlag);
      }
   });
   public static final DeferredItem<Item> REFINED_CHROMITE = ITEMS.register("refined_chromite", () -> new Item(new Properties()));
   public static final DeferredItem<Item> CHROME = ITEMS.register("chrome", () -> new Item(new Properties()));
   public static final DeferredItem<Item> RAW_ALLOY_STEEL = ITEMS.register("raw_alloy_steel", () -> new Item(new Properties()));
   public static final DeferredItem<Item> ALLOY_STEEL_INGOT = ITEMS.register("alloy_steel_ingot", () -> new Item(new Properties()));
   public static final DeferredItem<Item> WEAPON_BOX = ITEMS.register("weapon_box", () -> new WeaponBoxItem(new Properties().stacksTo(16)));

   public static void register(IEventBus eventBus) {
      ITEMS.register(eventBus);
   }
}
