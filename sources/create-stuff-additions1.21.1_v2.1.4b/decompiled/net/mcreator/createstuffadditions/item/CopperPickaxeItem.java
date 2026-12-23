package net.mcreator.createstuffadditions.item;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

public class CopperPickaxeItem extends PickaxeItem {
   private static final Tier TOOL_TIER = new Tier() {
      public int getUses() {
         return 131;
      }

      public float getSpeed() {
         return 5.0F;
      }

      public float getAttackDamageBonus() {
         return 0.0F;
      }

      public TagKey<Block> getIncorrectBlocksForDrops() {
         return BlockTags.INCORRECT_FOR_IRON_TOOL;
      }

      public int getEnchantmentValue() {
         return 11;
      }

      public Ingredient getRepairIngredient() {
         return Ingredient.of(ItemTags.create(ResourceLocation.parse("c:ingots/copper")));
      }
   };

   public CopperPickaxeItem() {
      super(TOOL_TIER, new Properties().attributes(DiggerItem.createAttributes(TOOL_TIER, 4.0F, -2.8F)));
   }
}
