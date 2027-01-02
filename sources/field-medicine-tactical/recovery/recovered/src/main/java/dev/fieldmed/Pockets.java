package dev.fieldmed;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.fml.ModList;

public final class Pockets {
   public static final boolean FP = ModList.get().isLoaded("fracturepoint");

   public static boolean gun(ItemStack var0) {
      return !var0.isEmpty() && var0.getItem() instanceof IGun;
   }

   public static boolean pistol(ItemStack var0) {
      Item var2;
      if ((var2 = var0.getItem()) instanceof IGun) {
         IGun var1 = (IGun)var2;
         return TimelessAPI.getCommonGunIndex(var1.getGunId(var0)).map(var0x -> var0x.getType().equalsIgnoreCase("pistol")).orElse(false);
      } else {
         return false;
      }
   }

   public static boolean allows(int var0, ItemStack var1) {
      return var0 >= 9 && var0 < 36 ? false : !gun(var1) || var0 == 0 || var0 == 1 || var0 == 2 && pistol(var1);
   }

   public static int group(ItemStack var0) {
      return FP && !var0.isEmpty() ? FractureGear.group(var0) : -1;
   }

   public static int capacity(ItemStack stack) {
      return FP && !stack.isEmpty() ? FractureGear.pocketCapacity(stack) : 0;
   }

   public static boolean accepts(ItemStack var0) {
      return !gun(var0) && group(var0) < 0 && var0.getItem().canFitInsideContainerItems() && !var0.has(DataComponents.CONTAINER);
   }

   static ItemStack[] worn(Player var0) {
      ItemStack[] var1 = new ItemStack[]{ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};
      if (FP) {
         for (ItemStack var2 : FractureGear.worn(var0)) {
            int var4 = group(var2);
            if (var4 >= 0 && var1[var4].isEmpty()) {
               var1[var4] = var2;
            }
         }
      }

      return var1;
   }

   public static NonNullList<ItemStack> contents(ItemStack var0) {
      NonNullList var1 = NonNullList.withSize(9, ItemStack.EMPTY);
      ((ItemContainerContents)var0.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)).copyInto(var1);
      return var1;
   }

   public static List<ItemStack> preview(ItemStack var0) {
      ArrayList var1 = new ArrayList(contents(var0));
      if (FP) {
         FractureGear.preview(var0, var1);
      }

      return var1;
   }

   static void store(ItemStack var0, List<ItemStack> var1) {
      if (var1.stream().allMatch(ItemStack::isEmpty)) {
         var0.remove(DataComponents.CONTAINER);
      } else {
         var0.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(var1));
      }
   }

   static void migrate(ServerPlayer var0, ItemStack var1) {
      if (!var1.isEmpty() && FP) {
         FractureGear.migrate(var0, var1);
      }
   }

   static void insert(List<ItemStack> var0, ItemStack var1) {
      for (int var2 = 0; var2 < 2; var2++) {
         for (int var3 = 0; var3 < var0.size() && !var1.isEmpty(); var3++) {
            ItemStack var4 = (ItemStack)var0.get(var3);
            if (var2 == 0 && !var4.isEmpty() && ItemStack.isSameItemSameComponents(var4, var1)) {
               int var5 = Math.min(var1.getCount(), Math.max(0, var4.getMaxStackSize() - var4.getCount()));
               var4.grow(var5);
               var1.shrink(var5);
            } else if (var2 == 1 && var4.isEmpty()) {
               var0.set(var3, var1.split(Math.min(var1.getCount(), var1.getMaxStackSize())));
            }
         }
      }
   }

   public static void collect(ServerPlayer var0, ItemStack var1) {
      NonNullList var2 = var0.getInventory().items;
      if (gun(var1)) {
         int[] var6;
         for (int var3 : var6 = pistol(var1) ? new int[]{2, 0, 1} : new int[]{0, 1}) {
            if (((ItemStack)var2.get(var3)).isEmpty()) {
               var2.set(var3, var1.split(1));
               return;
            }
         }
      } else {
         insert(var2.subList(3, 9), var1);
      }

      if (!var1.isEmpty()) {
         ItemStack[] var8 = worn(var0);
         if (accepts(var1)) {
            for (int var9 = 0; var9 < 3 && !var1.isEmpty(); var9++) {
               ItemStack var10 = var8[var9];
               if (capacity(var10)>0) {
                  NonNullList var11 = contents(var10);
                  int var7 = var1.getCount();
                  insert(var11.subList(0,capacity(var10)), var1);
                  if (var1.getCount() != var7) {
                     store(var10, var11);
                  }
               }
            }
         }

         if (!var1.isEmpty() && group(var1) < 0 && !var8[3].isEmpty()) {
            FractureGear.pack(var0, var8[3], var1);
         }

         if (!var1.isEmpty() && !gun(var1)) {
            insert(var2.subList(0, 3), var1);
         }
      }
   }
}

