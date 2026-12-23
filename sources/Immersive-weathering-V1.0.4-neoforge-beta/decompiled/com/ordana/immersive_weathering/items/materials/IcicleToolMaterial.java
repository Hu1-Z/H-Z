package com.ordana.immersive_weathering.items.materials;

import com.ordana.immersive_weathering.reg.ModItems;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public class IcicleToolMaterial implements Tier {
   public static final IcicleToolMaterial INSTANCE = new IcicleToolMaterial();

   public int getUses() {
      return 3;
   }

   public float getSpeed() {
      return 8.0F;
   }

   public float getAttackDamageBonus() {
      return 1.0F;
   }

   public TagKey<Block> getIncorrectBlocksForDrops() {
      return BlockTags.INCORRECT_FOR_WOODEN_TOOL;
   }

   public int getEnchantmentValue() {
      return 10;
   }

   public Ingredient getRepairIngredient() {
      return Ingredient.of(new ItemLike[]{(ItemLike)ModItems.ICICLE.get()});
   }
}
