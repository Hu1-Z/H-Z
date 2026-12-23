package com.raiiiden.fracturepoint.event;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.gear.GearInteractions;
import com.raiiiden.fracturepoint.pack.Gear;
import com.raiiiden.fracturepoint.pack.PackResourceProvider;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemStackedOnOtherEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = "fracturepoint")
public final class CommonEvents {
   private CommonEvents() {
   }

   @SubscribeEvent
   public static void onItemStackedOnOther(ItemStackedOnOtherEvent event) {
      if (event.getClickAction() == ClickAction.SECONDARY) {
         ItemStack inSlot = event.getCarriedItem();
         ItemStack carried = event.getStackedOnItem();
         Player player = event.getPlayer();
         Slot slot = event.getSlot();
         if (!Gear.is(carried) && GearInteractions.gearOntoSlot(carried, slot, player)) {
            event.setCanceled(true);
         } else {
            if (!Gear.is(inSlot) && slot.allowModification(player) && GearInteractions.cursorOntoGear(inSlot, carried, event.getCarriedSlotAccess(), player)) {
               event.setCanceled(true);
            }
         }
      }
   }

   public static void aliasLegacyItems(RegisterEvent event) {
      if (event.getRegistryKey().equals(Registries.ITEM)) {
         String prefix = "fracturepoint_";

         for (ResourceLocation id : List.copyOf(BuiltInRegistries.ITEM.keySet())) {
            if (id.getNamespace().equals("packengine")) {
               alias(ResourceLocation.fromNamespaceAndPath("animcore", id.getPath()), id);
               if (id.getPath().startsWith(prefix)) {
                  alias(FracturePoint.id(id.getPath().substring(prefix.length())), id);
               } else {
                  alias(FracturePoint.id(id.getPath()), id);
               }
            }
         }
      }
   }

   private static void alias(ResourceLocation from, ResourceLocation to) {
      if (!BuiltInRegistries.ITEM.containsKey(from)) {
         BuiltInRegistries.ITEM.addAlias(from, to);
      }
   }

   @SubscribeEvent
   public static void onRegisterCommands(RegisterCommandsEvent event) {
      event.getDispatcher().register((LiteralArgumentBuilder)Commands.literal("fracturepoint").then(Commands.literal("packs").executes(context -> {
         for (String line : PackResourceProvider.describe()) {
            ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal(line), false);
         }

         return 1;
      })));
   }
}
