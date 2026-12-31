package dev.fieldmed;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

final class ThermalBelt {
   private static final String CLOCK = "fieldmed_seconds";

   static int tickSecond(ServerPlayer var0, ThermalRules var1) {
      ICurioStacksHandler var2 = CuriosApi.getCuriosInventory(var0).flatMap(var0x -> var0x.getStacksHandler("belt")).orElse(null);
      if (var2 == null) {
         return 0;
      } else {
         IDynamicStackHandler var3 = var2.getStacks();
         int var4 = 0;

         for (int var5 = 0; var5 < var3.getSlots(); var5++) {
            if (var5 >= var2.getActiveStates().size() || (Boolean)var2.getActiveStates().get(var5)) {
               ItemStack var6 = var3.getStackInSlot(var5);
               boolean var7 = var6.is((Item)ThermalItems.WARMER.get());
               if (var7 || var6.is((Item)ThermalItems.SNOWBALL.get())) {
                  int var8 = var7 ? var1.warmer : var1.snowball;
                  if (var6.getMaxDamage() != var8) {
                     var6.set(DataComponents.MAX_DAMAGE, var8);
                  }

                  if (var6.getDamageValue() >= var8) {
                     var3.setStackInSlot(var5, ItemStack.EMPTY);
                  } else {
                     var4 += var7 ? 150 : -150;
                     CompoundTag var9 = ((CustomData)var6.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag();
                     int var10 = var9.getInt("fieldmed_seconds") + 1;
                     if (var10 >= 180) {
                        var10 = 0;
                        if (var6.getDamageValue() + 1 >= var8) {
                           var3.setStackInSlot(var5, ItemStack.EMPTY);
                           continue;
                        }

                        var6.setDamageValue(var6.getDamageValue() + 1);
                     }

                     var9.putInt("fieldmed_seconds", var10);
                     var6.set(DataComponents.CUSTOM_DATA, CustomData.of(var9));
                  }
               }
            }
         }

         return var4;
      }
   }
}
