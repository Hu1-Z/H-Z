package com.raiiiden.fracturepoint.client.compat;

import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.plate.PlateCarrier;
import com.raiiiden.fracturepoint.plate.PlateData;
import java.lang.reflect.Proxy;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = "fracturepoint", bus = Bus.MOD, value = Dist.CLIENT)
public final class AutoHudCompat {
   private AutoHudCompat() {
   }

   @SubscribeEvent
   public static void onClientSetup(FMLClientSetupEvent event) {
      if (ModList.get().isLoaded("autohud")) {
         try {
            Class<?> autoHud = Class.forName("mod.crend.autohud.AutoHud");
            Class<?> api = Class.forName("mod.crend.autohud.api.AutoHudApi");
            Object instance = Proxy.newProxyInstance(AutoHudCompat.class.getClassLoader(), new Class[]{api}, (proxy, method, args) -> {
               if (method.getName().equals("modId")) {
                  return "fracturepoint";
               }

               if (method.getName().equals("tickState") && args[0] instanceof LocalPlayer player && platesWorn(player)) {
                  Class.forName("mod.crend.autohud.component.Components$Health").getMethod("reveal").invoke(null);
               }

               return null;
            });
            autoHud.getMethod("addApi", api).invoke(null, instance);
         } catch (Exception e) {
            FracturePoint.LOGGER.error("Failed to initialize AutoHUD compat", e);
         }
      }
   }

   private static boolean platesWorn(LocalPlayer player) {
      ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);

      for (PlateCarrier.Side side : PlateCarrier.Side.values()) {
         PlateData plate = PlateCarrier.get(chest, side);
         if (plate != null && plate.durability() < plate.maxDurability()) {
            return true;
         }
      }

      return false;
   }
}
