package com.atsuishio.superbwarfare.item.weapon

import net.minecraft.tags.BlockTags
import net.minecraft.tags.TagKey
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.Tier
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.block.Block

private final val TIER: <unrepresentable> = object : Tier {
   public open fun getUses(): Int {
      return 400
   }

   public open fun getSpeed(): Float {
      return 4.0F
   }

   public open fun getAttackDamageBonus(): Float {
      return 3.5F
   }

   public open fun getIncorrectBlocksForDrops(): TagKey<Block?> {
      val var10000: TagKey = BlockTags.INCORRECT_FOR_IRON_TOOL
      return var10000
   }

   public open fun getEnchantmentValue(): Int {
      return 9
   }

   public open fun getRepairIngredient(): Ingredient {
      val var10000: Ingredient = Ingredient.of(arrayOf(ItemStack(Items.IRON_INGOT as ItemLike)))
      return var10000
   }
}
