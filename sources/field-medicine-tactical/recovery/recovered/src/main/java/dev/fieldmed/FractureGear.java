package dev.fieldmed;

import com.raiiiden.fracturepoint.gear.GearMenu;
import com.raiiiden.fracturepoint.gear.GearMenus;
import com.raiiiden.fracturepoint.gear.GearStorage;
import com.raiiiden.fracturepoint.init.FPComponents;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.Gear;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

final class FractureGear {
   static int group(ItemStack var0) {
      ArmorDefinition var1 = Gear.of(var0);
      if (var1 == null) {
         return -1;
      } else {
         return switch (var1.category()) {
            case CHESTPLATE, VEST -> 2;
            case UNIFORM -> 1;
            case LEGGINGS -> 0;
            default -> -1;
            case BACKPACK -> 3;
         };
      }
   }

   static int pocketCapacity(ItemStack stack) {
      ArmorDefinition definition=Gear.of(stack);
      if(definition==null || group(stack)<0 || group(stack)>2)return 0;
      if(!ClothPocketCapacity.hzcloth(definition.info().namespace()))return 9;
      return ClothPocketCapacity.slots(definition.info().id());
   }

   static float headDamageMultiplier(Player player) {
      int tier = helmetTier(player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD));
      for (ItemStack stack : worn(player)) tier = Math.max(tier, helmetTier(stack));
      return ArmorLoad.headDamageMultiplier(tier);
   }

   private static int helmetTier(ItemStack stack) {
      ArmorDefinition definition = Gear.of(stack);
      if (definition == null || !definition.category().name().equals("HELMET")) return 0;
      ArmorLoad rating = ArmorLoad.classify("HELMET", definition.info().id());
      return rating == null ? 0 : rating.tier();
   }

   static List<ItemStack> worn(Player var0) {
      return GearMenus.worn(var0);
   }

   static void preview(ItemStack var0, List<ItemStack> var1) {
      ItemContainerContents var2 = (ItemContainerContents)var0.get((DataComponentType)FPComponents.STORAGE.get());
      if (var2 != null) {
         var2.nonEmptyItemsCopy().forEach(var1::add);
      }
   }

   static void migrate(ServerPlayer var0, ItemStack var1) {
      ItemContainerContents var2 = (ItemContainerContents)var1.get((DataComponentType)FPComponents.STORAGE.get());
      if (var2 != null) {
         NonNullList<ItemStack> var3 = Pockets.contents(var1);
         ArrayList<ItemStack> var4 = new ArrayList<>();

         for (ItemStack var5 : var2.nonEmptyItemsCopy()) {
            if (Pockets.accepts(var5)) {
               Pockets.insert(var3.subList(0,Pockets.capacity(var1)), var5);
            }

            if (!var5.isEmpty()) {
               var4.add(var5);
            }
         }

         Pockets.store(var1, var3);
         var1.remove((DataComponentType)FPComponents.STORAGE.get());

         for (ItemStack var7 : var4) {
            var0.getInventory().placeItemBackInInventory(var7);
         }
      }
   }

   static void pack(Player var0, ItemStack var1, ItemStack var2) {
      if (!(var0.containerMenu instanceof GearMenu)) {
         GearStorage.of(var1).ifPresent(var1x -> {
            for (int var2x = 0; var2x < var1x.unlockedSlots() && !var2.isEmpty(); var2x++) {
               ItemStack var3 = var1x.insertItem(var2x, var2.copy(), false);
               var2.setCount(var3.getCount());
            }
         });
      }
   }

   static void open(ServerPlayer var0) {
      ItemStack var1 = Pockets.worn(var0)[3];
      if (!var1.isEmpty()) {
         GearMenus.open(var0, var1);
      } else {
         var0.displayClientMessage(Component.literal("Наденьте рюкзак Fracture Point"), true);
      }
   }
}

