package net.mehvahdjukaar.supplementaries.common.items;

import java.util.List;
import net.mehvahdjukaar.moonlight.api.item.ILeftClickReact;
import net.mehvahdjukaar.supplementaries.SuppPlatformStuff;
import net.mehvahdjukaar.supplementaries.common.items.components.LunchBaskedContent;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.common.utils.SlotReference;
import net.mehvahdjukaar.supplementaries.common.utils.VibeChecker;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.mixins.LivingEntityAccessor;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemCooldowns.CooldownInstance;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class LunchBoxItem extends SelectableContainerItem<LunchBaskedContent, LunchBaskedContent.Mutable> implements ILeftClickReact {
   public LunchBoxItem(Properties properties) {
      super(properties);
   }

   @OnlyIn(Dist.CLIENT)
   private static void addClientTooltip(List<Component> list) {
      list.add(
         Component.translatable("message.supplementaries.lunch_box.tooltip", new Object[]{Minecraft.getInstance().options.keyAttack.getTranslatedKeyMessage()})
            .withStyle(ChatFormatting.ITALIC)
            .withStyle(ChatFormatting.GRAY)
      );
   }

   private static boolean swapWithSelected(LivingEntity livingEntity, ItemStack result, LunchBaskedContent.Mutable data, ItemStack currentStack) {
      boolean success = false;
      if (result.isEmpty()) {
         data.getSelected().shrink(1);
         success = true;
      } else if (!ItemStack.isSameItemSameComponents(result, currentStack)) {
         data.getSelected().shrink(1);
         ItemStack remaining = data.tryAdding(result);
         success = true;
         if (!remaining.isEmpty() && livingEntity instanceof Player p && !p.getInventory().add(remaining)) {
            p.drop(remaining, false);
         }
      }

      return success;
   }

   @NotNull
   public static ItemStack findActiveLunchBox(LivingEntity entity) {
      return findActiveLunchBoxSlot(entity).get(entity);
   }

   @NotNull
   public static SlotReference findActiveLunchBoxSlot(LivingEntity entity) {
      return SuppPlatformStuff.getFirstInInventory(entity, i -> i.getItem() instanceof LunchBoxItem);
   }

   public static boolean canAcceptItem(ItemStack toInsert) {
      if (!toInsert.getItem().canFitInsideContainerItems()) {
         return false;
      }

      if (toInsert.is(ModTags.LUNCH_BASKET_BLACKLIST)) {
         return false;
      }

      UseAnim animation = toInsert.getItem().getUseAnimation(toInsert);
      return animation == UseAnim.DRINK || animation == UseAnim.EAT;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
      super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
      if (MiscUtils.showsHints(tooltipFlag)) {
         addClientTooltip(tooltipComponents);
      }
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      VibeChecker.assertSameLevel(level, player);
      ItemStack basket = player.getItemInHand(hand);
      LunchBaskedContent data = (LunchBaskedContent)basket.get(this.getComponentType());
      if (data != null && data.canEatFrom()) {
         ItemStack food = data.getSelected();
         if (food.isEmpty()) {
            return InteractionResultHolder.fail(basket);
         }

         if (player.getCooldowns().isOnCooldown(food.getItem())) {
            return InteractionResultHolder.fail(basket);
         }

         player.setItemInHand(hand, food);
         Item foodItem = food.getItem();
         InteractionResultHolder<ItemStack> result = food.use(level, player, hand);
         this.maybeAddCooldowns(player, foodItem);
         ItemStack resItem = (ItemStack)result.getObject();
         LunchBaskedContent.Mutable mutable = data.toMutable();
         boolean success = swapWithSelected(player, resItem, mutable, food);
         if (success) {
            basket.set(this.getComponentType(), mutable.toImmutable());
         }

         ((LivingEntityAccessor)player).setUseItem(basket);
         player.setItemInHand(hand, basket);
         return new InteractionResultHolder(result.getResult(), basket);
      } else {
         return super.use(level, player, hand);
      }
   }

   public boolean onLeftClick(ItemStack stack, Player player, InteractionHand hand) {
      LunchBaskedContent data = (LunchBaskedContent)stack.get(this.getComponentType());
      if (data == null) {
         return false;
      }

      boolean open = data.canEatFrom();
      if (open) {
         player.playSound(ModSounds.LUNCH_BASKET_CLOSE.get(), 0.3F, 1.0F + player.level().getRandom().nextFloat() * 0.3F);
      } else {
         player.playSound(ModSounds.LUNCH_BASKET_OPEN.get(), 0.3F, 1.6F + player.level().getRandom().nextFloat() * 0.3F);
      }

      LunchBaskedContent.Mutable mutable = data.toMutable();
      mutable.switchMode();
      stack.set(this.getComponentType(), mutable.toImmutable());
      return true;
   }

   public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
      return false;
   }

   @Nullable
   public FoodProperties getFoodProperties(ItemStack stack, @Nullable LivingEntity entity) {
      LunchBaskedContent data = (LunchBaskedContent)stack.get(this.getComponentType());
      return data != null && data.canEatFrom() ? SuppPlatformStuff.getFoodProperties(data.getSelected(), entity) : null;
   }

   public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
      return false;
   }

   public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
      return false;
   }

   @Override
   public int getUseDuration(ItemStack stack, LivingEntity livingEntity) {
      LunchBaskedContent data = (LunchBaskedContent)stack.get(this.getComponentType());
      return data != null && data.canEatFrom() ? data.getSelected().getUseDuration(livingEntity) : super.getUseDuration(stack, livingEntity);
   }

   public UseAnim getUseAnimation(ItemStack stack) {
      LunchBaskedContent data = (LunchBaskedContent)stack.get(this.getComponentType());
      return data != null && data.canEatFrom() ? data.getSelected().getUseAnimation() : super.getUseAnimation(stack);
   }

   public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
      LunchBaskedContent data = (LunchBaskedContent)stack.get(this.getComponentType());
      if (data != null && data.canEatFrom()) {
         LunchBaskedContent.Mutable mutable = data.toMutable();
         ItemStack selected = data.getSelected();
         Item selItem = selected.getItem();
         ItemStack copy = selected.copyWithCount(1);
         ItemStack result = SuppPlatformStuff.finishUsingItem(copy, level, livingEntity);
         if (livingEntity instanceof Player p) {
            this.maybeAddCooldowns(p, selItem);
         }

         boolean success = swapWithSelected(livingEntity, result, mutable, selected);
         if (success) {
            stack.set(this.getComponentType(), mutable.toImmutable());
         }

         return stack;
      } else {
         return super.finishUsingItem(stack, level, livingEntity);
      }
   }

   private void maybeAddCooldowns(Player p, Item item) {
      CooldownInstance foodCooldown = (CooldownInstance)p.getCooldowns().cooldowns.get(item);
      if (foodCooldown != null) {
         p.getCooldowns().addCooldown(this, foodCooldown.endTime - foodCooldown.startTime);
      }
   }

   public void onStopUsing(ItemStack stack, LivingEntity entity, int count) {
      LunchBaskedContent data = (LunchBaskedContent)stack.get(this.getComponentType());
      if (data != null && data.canEatFrom()) {
         ItemStack selected = data.getSelected();
         SuppPlatformStuff.releaseUsingItem(selected, entity);
      }
   }

   @Override
   protected void playInsertSound(Entity pEntity) {
      pEntity.playSound(ModSounds.LUNCH_BASKET_INSERT.get(), 0.8F, 0.8F + pEntity.level().getRandom().nextFloat() * 0.4F);
   }

   @Override
   public DataComponentType<LunchBaskedContent> getComponentType() {
      return ModComponents.LUNCH_BASKET_CONTENT.get();
   }

   @Override
   public int getMaxSlots() {
      return CommonConfigs.Tools.LUNCH_BOX_SLOTS.get();
   }
}
