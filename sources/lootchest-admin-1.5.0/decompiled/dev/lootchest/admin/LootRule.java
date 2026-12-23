package dev.lootchest.admin;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public final class LootRule {
   public static final int MAX_ENTRIES = 24;
   public static final int MAX_INTERVAL = 604800;
   public static final int MAX_COUNT = 576;
   public final boolean enabled;
   public final boolean clearBeforeRefill;
   public final int seconds;
   public final List<LootRule.Entry> entries;
   long nextTick;

   public LootRule(boolean var1, boolean var2, int var3, List<LootRule.Entry> var4) {
      this.enabled = var1;
      this.clearBeforeRefill = var2;
      this.seconds = var3;
      this.entries = List.copyOf(var4);
   }

   public static LootRule defaults() {
      return new LootRule(false, false, 300, List.of());
   }

   public CompoundTag write(Provider var1) {
      CompoundTag var2 = new CompoundTag();
      var2.putBoolean("enabled", this.enabled);
      var2.putBoolean("clearBeforeRefill", this.clearBeforeRefill);
      var2.putInt("seconds", this.seconds);
      var2.putLong("nextTick", this.nextTick);
      ListTag var3 = new ListTag();

      for (LootRule.Entry var5 : this.entries) {
         CompoundTag var6 = new CompoundTag();
         var6.put("item", var5.item().save(var1));
         var6.putInt("chance", var5.chance());
         var6.putInt("min", var5.min());
         var6.putInt("max", var5.max());
         var3.add(var6);
      }

      var2.put("entries", var3);
      return var2;
   }

   public static Optional<LootRule> read(CompoundTag var0, Provider var1) {
      int var2 = var0.getInt("seconds");
      ListTag var3 = var0.getList("entries", 10);
      if (var2 >= 1 && var2 <= 604800 && var3.size() <= 24) {
         ArrayList var4 = new ArrayList();

         for (int var5 = 0; var5 < var3.size(); var5++) {
            CompoundTag var6 = var3.getCompound(var5);
            ItemStack var7 = ItemStack.parseOptional(var1, var6.getCompound("item"));
            int var8 = var6.getInt("chance");
            int var9 = var6.getInt("min");
            int var10 = var6.getInt("max");
            if (var7.isEmpty() || var8 < 0 || var8 > 100 || var9 < 1 || var10 < var9 || var10 > 576) {
               return Optional.empty();
            }

            var4.add(new LootRule.Entry(var7, var8, var9, var10));
         }

         boolean var11 = var0.getBoolean("enabled");
         if (var11 && var4.isEmpty()) {
            return Optional.empty();
         }

         LootRule var12 = new LootRule(var11, var0.getBoolean("clearBeforeRefill"), var2, var4);
         var12.nextTick = Math.max(0L, var0.getLong("nextTick"));
         return Optional.of(var12);
      } else {
         return Optional.empty();
      }
   }

   void resetClock(long var1) {
      this.nextTick = var1 + this.seconds * 20L;
   }

   void generate(IItemHandler var1, RandomSource var2) {
      if (!this.clearBeforeRefill || clearInventory(var1)) {
         ArrayList var3 = new ArrayList<>(this.entries);

         for (int var4 = var3.size() - 1; var4 > 0; var4--) {
            int var5 = var2.nextInt(var4 + 1);
            LootRule.Entry var6 = (LootRule.Entry)var3.get(var4);
            var3.set(var4, (LootRule.Entry)var3.get(var5));
            var3.set(var5, var6);
         }

         for (LootRule.Entry var10 : var3) {
            if (var2.nextInt(100) < var10.chance()) {
               int var11 = var10.min() + var2.nextInt(var10.max() - var10.min() + 1);

               while (var11 > 0) {
                  int var7 = Math.min(var11, var10.item().getMaxStackSize());
                  ItemStack var8 = ItemHandlerHelper.insertItemStacked(var1, var10.item().copyWithCount(var7), false);
                  if (!var8.isEmpty()) {
                     break;
                  }

                  var11 -= var7;
               }
            }
         }
      }
   }

   private static boolean clearInventory(IItemHandler var0) {
      if (var0 instanceof IItemHandlerModifiable var1) {
         for (int var2 = 0; var2 < var0.getSlots(); var2++) {
            if (!var0.getStackInSlot(var2).isEmpty()) {
               var1.setStackInSlot(var2, ItemStack.EMPTY);
            }
         }
      } else {
         for (int var5 = 0; var5 < var0.getSlots(); var5++) {
            int var3 = var0.getStackInSlot(var5).getCount();
            if (var3 > 0 && var0.extractItem(var5, var3, true).getCount() != var3) {
               return false;
            }
         }

         for (int var6 = 0; var6 < var0.getSlots(); var6++) {
            int var7 = var0.getStackInSlot(var6).getCount();
            if (var7 > 0) {
               var0.extractItem(var6, var7, false);
            }
         }
      }

      for (int var4 = 0; var4 < var0.getSlots(); var4++) {
         if (!var0.getStackInSlot(var4).isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public record Entry(ItemStack item, int chance, int min, int max) {
      public Entry(ItemStack item, int chance, int min, int max) {
         item = item.copyWithCount(1);
         this.item = item;
         this.chance = chance;
         this.min = min;
         this.max = max;
      }
   }
}
