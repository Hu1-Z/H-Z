package com.yuushya.item;

import com.yuushya.registries.YuushyaRegistryData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.Foods;
import net.minecraft.world.food.FoodProperties.Builder;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class FoodItem extends BlockItem {
   private ResourceLocation finishedItem = null;

   public FoodItem(Block block, YuushyaRegistryData.Block yuushyaBlock, Properties properties) {
      super(block, properties.food(foodProperties(yuushyaBlock)));
      if (yuushyaBlock.properties != null && yuushyaBlock.properties.food != null && yuushyaBlock.properties.food.finishedItem != null) {
         this.finishedItem = ResourceLocation.parse(yuushyaBlock.properties.food.finishedItem);
      }
   }

   public InteractionResult useOn(UseOnContext context) {
      Player player = context.getPlayer();
      if (player.isSecondaryUseActive()) {
         return super.useOn(context);
      }

      InteractionResultHolder<ItemStack> result = this.use(context.getLevel(), player, context.getHand());
      return result.getResult();
   }

   public static FoodProperties foodProperties(YuushyaRegistryData.Block block) {
      int forms = 1;
      if (block.blockstate != null && block.blockstate.forms != null) {
         forms = block.blockstate.forms.size();
      }

      if (block.properties != null && block.properties.food != null) {
         YuushyaRegistryData.Item.Properties.Food food = block.properties.food;
         return new Builder().nutrition(food.nutrition * forms).saturationModifier(food.saturation * forms).build();
      } else {
         return Foods.APPLE;
      }
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
      ItemStack itemStack = player.getItemInHand(usedHand);
      FoodProperties foodProperties = (FoodProperties)itemStack.get(DataComponents.FOOD);
      if (foodProperties != null) {
         if (player.canEat(foodProperties.canAlwaysEat())) {
            player.startUsingItem(usedHand);
            return InteractionResultHolder.consume(itemStack);
         } else {
            return InteractionResultHolder.fail(itemStack);
         }
      } else {
         return InteractionResultHolder.pass(itemStack);
      }
   }

   public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
      ItemStack itemStack = super.finishUsingItem(stack, level, livingEntity);
      if (livingEntity instanceof Player && ((Player)livingEntity).getAbilities().instabuild) {
         return itemStack;
      }

      if (!level.isClientSide && livingEntity instanceof Player player && this.finishedItem != null && BuiltInRegistries.ITEM.containsKey(this.finishedItem)) {
         giveItem((Item)BuiltInRegistries.ITEM.get(this.finishedItem), player, 1);
      }

      return itemStack;
   }

   private static void giveItem(Item item, Player player, int count) {
      int maxStackSize = item.getDefaultMaxStackSize();
      int currenCount = count;
      int onceGiveCount = Math.min(maxStackSize, currenCount);
      currenCount -= onceGiveCount;
      ItemStack itemStack = new ItemStack(item, count);
      boolean canGive = player.getInventory().add(itemStack);
      if (canGive && itemStack.isEmpty()) {
         itemStack.setCount(1);
         ItemEntity itemEntity = player.drop(itemStack, false);
         if (itemEntity != null) {
            itemEntity.makeFakeItem();
         }

         player.level()
            .playSound(
               (Player)null,
               player.getX(),
               player.getY(),
               player.getZ(),
               SoundEvents.ITEM_PICKUP,
               SoundSource.PLAYERS,
               0.2F,
               ((player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F
            );
         player.containerMenu.broadcastChanges();
      } else {
         ItemEntity itemEntity = player.drop(itemStack, false);
         if (itemEntity != null) {
            itemEntity.setNoPickUpDelay();
            itemEntity.setTarget(player.getUUID());
         }
      }
   }
}
