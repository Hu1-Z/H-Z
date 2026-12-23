package com.concorddeco.item;

import com.concorddeco.client.binoculars.BinocularsItemExtensions;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public class BinocularsItem extends Item {
   public static final int USE_DURATION = 72000;

   public BinocularsItem(Properties properties) {
      super(properties);
   }

   public static boolean isLookingThrough(LivingEntity entity) {
      return entity.isUsingItem() && entity.getUseItem().getItem() instanceof BinocularsItem;
   }

   public int getUseDuration(ItemStack stack, LivingEntity user) {
      return 72000;
   }

   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.CUSTOM;
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      player.playSound(SoundEvents.SPYGLASS_USE, 1.0F, 0.8F);
      player.awardStat(Stats.ITEM_USED.get(this));
      return ItemUtils.startUsingInstantly(level, player, hand);
   }

   public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
      this.stopUsing(entity);
      return stack;
   }

   public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
      this.stopUsing(entity);
   }

   private void stopUsing(LivingEntity entity) {
      entity.playSound(SoundEvents.SPYGLASS_STOP_USING, 1.0F, 0.8F);
   }

   public void appendHoverText(ItemStack stack, TooltipContext level, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("item.concord_deco.binoculars.tooltip").withStyle(ChatFormatting.GRAY));
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(BinocularsItemExtensions.INSTANCE);
   }
}
