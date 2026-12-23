package com.raiiiden.fracturepoint.gear;

import com.raiiiden.fracturepoint.config.FPConfig;
import com.raiiiden.fracturepoint.item.StackData;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.Gear;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.Result;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "fracturepoint")
public final class Respirator {
   private static final String FILTER = "FilterLeft";
   private static final int MAX_COST = 15;

   private Respirator() {
   }

   @Nullable
   public static ArmorDefinition.Respirator spec(ItemStack stack) {
      ArmorDefinition armor = stack.isEmpty() ? null : Gear.of(stack);
      return armor == null ? null : armor.respirator();
   }

   public static boolean isRespirator(ItemStack stack) {
      return spec(stack) != null;
   }

   public static int filterLeft(ItemStack stack) {
      CompoundTag tag = StackData.tag(stack);
      return tag != null && tag.contains("FilterLeft") ? tag.getInt("FilterLeft") : -1;
   }

   public static boolean hasFilter(ItemStack stack) {
      return filterLeft(stack) > 0;
   }

   public static void setFilterLeft(ItemStack stack, int left) {
      StackData.edit(stack, tag -> {
         if (left < 0) {
            tag.remove("FilterLeft");
         } else {
            tag.putInt("FilterLeft", left);
         }
      });
   }

   public static int capacity(ItemStack mask) {
      ArmorDefinition.Respirator spec = spec(mask);
      return spec != null && spec.capacity() >= 0 ? spec.capacity() : FPConfig.filterCapacity();
   }

   public static ItemStack maskFor(LivingEntity wearer) {
      if (wearer instanceof Player player) {
         ItemStack best = ItemStack.EMPTY;
         float bestLeft = Float.MAX_VALUE;

         for (ItemStack stack : GearMenus.worn(player)) {
            if (isRespirator(stack)) {
               float left = (float)Math.max(0, filterLeft(stack)) / capacity(stack);
               if (left < bestLeft) {
                  best = stack;
                  bestLeft = left;
               }
            }
         }

         return best;
      } else {
         return ItemStack.EMPTY;
      }
   }

   @SubscribeEvent
   public static void onEffectApplicable(Applicable event) {
      LivingEntity wearer = event.getEntity();
      if (!wearer.level().isClientSide && wearer instanceof Player player) {
         MobEffectInstance instance = event.getEffectInstance();
         ResourceLocation effect = BuiltInRegistries.MOB_EFFECT.getKey((MobEffect)instance.getEffect().value());
         if (effect != null) {
            for (ItemStack stack : GearMenus.worn(player)) {
               ArmorDefinition.Respirator spec = spec(stack);
               if (spec != null && spec.blocksEffects().contains(effect) && !LensGlass.broken(stack)) {
                  int left = filterLeft(stack);
                  if (left > 0) {
                     int cost = Math.max(1, Math.min(15, instance.getDuration() / 20));
                     int after = Math.max(0, left - cost);
                     setFilterLeft(stack, after);
                     event.setResult(Result.DO_NOT_APPLY);
                     warn(player, stack, left, after);
                     return;
                  }
               }
            }
         }
      }
   }

   private static void warn(Player player, ItemStack stack, int before, int after) {
      int capacity = capacity(stack);
      if (after == 0) {
         player.displayClientMessage(Component.translatable("message.fracturepoint.filter.spent").withStyle(ChatFormatting.RED), true);
         player.level().playSound(null, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 0.5F, 1.4F);
      } else if (before > capacity / 5 && after <= capacity / 5) {
         player.displayClientMessage(Component.translatable("message.fracturepoint.filter.low").withStyle(ChatFormatting.GOLD), true);
      }
   }
}
