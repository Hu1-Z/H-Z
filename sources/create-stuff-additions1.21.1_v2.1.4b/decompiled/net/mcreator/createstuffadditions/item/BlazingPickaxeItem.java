package net.mcreator.createstuffadditions.item;

import java.util.List;
import net.mcreator.createstuffadditions.procedures.BlazingPickaxeBlockDestroyedWithToolProcedure;
import net.mcreator.createstuffadditions.procedures.BlazingPickaxeLivingEntityIsHitWithToolProcedure;
import net.mcreator.createstuffadditions.procedures.LocalizationHandlerProcedure;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class BlazingPickaxeItem extends PickaxeItem {
   private static final Tier TOOL_TIER = new Tier() {
      public int getUses() {
         return 450;
      }

      public float getSpeed() {
         return 12.0F;
      }

      public float getAttackDamageBonus() {
         return 0.0F;
      }

      public TagKey<Block> getIncorrectBlocksForDrops() {
         return BlockTags.INCORRECT_FOR_DIAMOND_TOOL;
      }

      public int getEnchantmentValue() {
         return 2;
      }

      public Ingredient getRepairIngredient() {
         return Ingredient.of(new ItemStack[]{new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.BLAZE_POWDER)});
      }
   };

   public BlazingPickaxeItem() {
      super(TOOL_TIER, new Properties().attributes(DiggerItem.createAttributes(TOOL_TIER, 3.5F, -2.8F)));
   }

   public boolean mineBlock(ItemStack itemstack, Level world, BlockState blockstate, BlockPos pos, LivingEntity entity) {
      boolean retval = super.mineBlock(itemstack, world, blockstate, pos, entity);
      BlazingPickaxeBlockDestroyedWithToolProcedure.execute(world, pos.getX(), pos.getY(), pos.getZ(), entity, itemstack);
      return retval;
   }

   public boolean hurtEnemy(ItemStack itemstack, LivingEntity entity, LivingEntity sourceentity) {
      boolean retval = super.hurtEnemy(itemstack, entity, sourceentity);
      BlazingPickaxeLivingEntityIsHitWithToolProcedure.execute(entity, itemstack);
      return retval;
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack itemstack, TooltipContext context, List<Component> list, TooltipFlag flag) {
      super.appendHoverText(itemstack, context, list, flag);
      if (Screen.hasShiftDown()) {
         list.add(Component.literal(Component.translatable("item_desc.holdshift").getString().replace("§7", "§f") + ""));
         list.add(Component.literal(" "));
         list.addAll(LocalizationHandlerProcedure.execute(Component.translatable("item_desc.blazing_tools.desc").getString(), 0));
         list.add(Component.literal(" "));
         list.add(Component.literal(Component.translatable("item_desc.used").getString()));
         list.addAll(LocalizationHandlerProcedure.execute(Component.translatable("item_desc.blazing_tools.desc2").getString(), 1));
      } else {
         list.add(Component.literal(Component.translatable("item_desc.holdshift").getString() + ""));
      }
   }
}
