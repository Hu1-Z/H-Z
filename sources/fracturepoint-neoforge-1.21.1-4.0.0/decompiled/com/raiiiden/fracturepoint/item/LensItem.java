package com.raiiiden.fracturepoint.item;

import com.raiiiden.fracturepoint.gear.GearMenus;
import com.raiiiden.fracturepoint.gear.LensGlass;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.Level;

public class LensItem extends Item {
   public LensItem() {
      super(new Properties().stacksTo(16));
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack lens = player.getItemInHand(hand);
      ItemStack worst = ItemStack.EMPTY;
      float most = -1.0F;

      for (ItemStack stack : GearMenus.worn(player)) {
         if (LensGlass.canReplace(stack)) {
            float wear = LensGlass.wear(stack);
            if (wear > most) {
               most = wear;
               worst = stack;
            }
         }
      }

      if (worst.isEmpty()) {
         if (!level.isClientSide) {
            player.displayClientMessage(Component.translatable("message.fracturepoint.lens.none").withStyle(ChatFormatting.RED), true);
         }

         return InteractionResultHolder.fail(lens);
      } else {
         if (!level.isClientSide) {
            LensGlass.replace(worst);
            if (!player.getAbilities().instabuild) {
               lens.shrink(1);
            }

            level.playSound(null, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.GLASS_PLACE, SoundSource.PLAYERS, 0.8F, 1.3F);
            player.displayClientMessage(Component.translatable("message.fracturepoint.lens.replaced").withStyle(ChatFormatting.GREEN), true);
         }

         player.getCooldowns().addCooldown(this, 20);
         return InteractionResultHolder.sidedSuccess(lens, level.isClientSide);
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("tooltip.fracturepoint.spare_lens").withStyle(ChatFormatting.GRAY));
   }
}
