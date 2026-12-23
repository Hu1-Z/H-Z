package com.raiiiden.fracturepoint.gear;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.packengine.common.init.PackEngineItems;
import com.raiiiden.packengine.common.item.PackEngineItem;
import com.raiiiden.packengine.event.AnimationEvent;
import com.raiiiden.packengine.event.UseAction;
import com.raiiiden.packengine.event.UseActionRegistry;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem;

@EventBusSubscriber(modid = "fracturepoint")
public final class FilterActions {
   public static final ResourceLocation INSTALL = FracturePoint.id("install_filter");
   private static Map<Item, FilterActions.InstallFilter> byItem;

   private FilterActions() {
   }

   public static void register() {
      UseActionRegistry.register(INSTALL, FilterActions.InstallFilter::parse);
   }

   public static FilterActions.InstallFilter filterOf(ItemStack stack) {
      return stack.isEmpty() ? null : index().get(stack.getItem());
   }

   public static Component check(LivingEntity wearer) {
      ItemStack mask = Respirator.maskFor(wearer);
      if (mask.isEmpty()) {
         return failure("no_mask");
      } else {
         return Respirator.filterLeft(mask) >= Respirator.capacity(mask) ? failure("already_fresh") : null;
      }
   }

   private static Component failure(String key) {
      return Component.translatable("message.fracturepoint.filter." + key).withStyle(ChatFormatting.RED);
   }

   @SubscribeEvent
   public static void onRightClickItem(RightClickItem event) {
      if (filterOf(event.getItemStack()) != null) {
         Component failure = check(event.getEntity());
         if (failure != null) {
            event.setCanceled(true);
            if (!event.getLevel().isClientSide) {
               event.getEntity().displayClientMessage(failure, true);
            }
         }
      }
   }

   private static synchronized Map<Item, FilterActions.InstallFilter> index() {
      if (byItem != null) {
         return byItem;
      }

      Map<Item, FilterActions.InstallFilter> items = new IdentityHashMap<>();

      for (PackEngineItem item : PackEngineItems.getPackItems()) {
         for (AnimationEvent event : item.getDefinition().useEvents()) {
            if (event.action() instanceof FilterActions.InstallFilter install) {
               items.put(item, install);
            }
         }
      }

      byItem = items;
      return items;
   }

   public record InstallFilter(int capacity) implements UseAction {
      static FilterActions.InstallFilter parse(JsonObject json) {
         JsonElement value = json.get("capacity");
         if (value == null) {
            return new FilterActions.InstallFilter(-1);
         } else if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber() && value.getAsInt() >= 1) {
            return new FilterActions.InstallFilter(value.getAsInt());
         } else {
            throw new IllegalArgumentException("'capacity' must be a number, 1 or greater");
         }
      }

      public void execute(Player user, LivingEntity target, ItemStack stack) {
         ItemStack mask = Respirator.maskFor(target);
         Component failure = FilterActions.check(target);
         if (failure != null) {
            user.displayClientMessage(failure, true);
            this.refund(user);
         } else {
            Respirator.setFilterLeft(mask, this.capacity > 0 ? this.capacity : Respirator.capacity(mask));
            user.displayClientMessage(Component.translatable("message.fracturepoint.filter.installed").withStyle(ChatFormatting.GREEN), true);
         }
      }

      private void refund(Player user) {
         if (!user.getAbilities().instabuild) {
            for (Entry<Item, FilterActions.InstallFilter> entry : FilterActions.index().entrySet()) {
               if (entry.getValue() == this) {
                  ItemStack refund = new ItemStack((ItemLike)entry.getKey());
                  if (!user.getInventory().add(refund)) {
                     user.drop(refund, false);
                  }

                  return;
               }
            }
         }
      }
   }
}
