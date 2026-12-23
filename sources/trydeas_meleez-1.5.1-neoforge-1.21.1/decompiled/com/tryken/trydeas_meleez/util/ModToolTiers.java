package com.tryken.trydeas_meleez.util;

import com.tryken.trydeas_meleez.item.ModItems;
import java.util.function.Supplier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public enum ModToolTiers implements Tier {
   HAMMER(237, 2.0F, 3.6F, 14, BlockTags.INCORRECT_FOR_GOLD_TOOL, () -> Ingredient.of(new ItemLike[]{Items.IRON_INGOT})),
   BASEBALL_BAT(122, 2.0F, 4.0F, 15, BlockTags.INCORRECT_FOR_IRON_TOOL, () -> Ingredient.of(ItemTags.PLANKS)),
   SPIKE_BASEBALL_BAT(163, 2.0F, 4.8F, 18, BlockTags.INCORRECT_FOR_IRON_TOOL, () -> Ingredient.of(ItemTags.PLANKS)),
   ALLOY_STEEL_BAT(560, 4.0F, 7.0F, 16, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   GOLF_CLUB(140, 1.0F, 4.0F, 14, BlockTags.INCORRECT_FOR_IRON_TOOL, () -> Ingredient.of(new ItemLike[]{Items.IRON_INGOT})),
   HOCKEY_STICK(138, 1.0F, 4.5F, 10, BlockTags.INCORRECT_FOR_IRON_TOOL, () -> Ingredient.of(ItemTags.PLANKS)),
   PLANK(135, 1.0F, 4.2F, 15, BlockTags.INCORRECT_FOR_IRON_TOOL, () -> Ingredient.of(ItemTags.PLANKS)),
   PLANK_WITH_NAILS(135, 1.0F, 4.8F, 10, BlockTags.INCORRECT_FOR_IRON_TOOL, () -> Ingredient.of(ItemTags.PLANKS)),
   MACUAHUITL(390, 1.0F, 7.0F, 20, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{Items.IRON_INGOT})),
   SPIKED_MACE(602, 6.0F, 9.0F, 20, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   ROLLING_PIN(156, 1.0F, 4.3F, 11, BlockTags.INCORRECT_FOR_IRON_TOOL, () -> Ingredient.of(ItemTags.PLANKS)),
   TABLE_KNIFE(96, 1.0F, 2.5F, 15, BlockTags.INCORRECT_FOR_STONE_TOOL, () -> Ingredient.of(new ItemLike[]{Items.IRON_INGOT})),
   BONE_DAGGER(66, 1.0F, 3.5F, 14, BlockTags.INCORRECT_FOR_STONE_TOOL, () -> Ingredient.of(new ItemLike[]{Items.BONE})),
   KNIFE(189, 1.0F, 5.0F, 14, BlockTags.INCORRECT_FOR_GOLD_TOOL, () -> Ingredient.of(new ItemLike[]{Items.IRON_INGOT})),
   KA_BAR(397, 6.0F, 6.0F, 20, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   TACTICAL_KAMA(389, 6.0F, 6.0F, 20, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   BUTCHER_KNIFE(356, 1.0F, 5.5F, 14, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   KITCHEN_FORK(198, 6.0F, 4.0F, 15, BlockTags.INCORRECT_FOR_IRON_TOOL, () -> Ingredient.of(new ItemLike[]{Items.IRON_INGOT})),
   LUMBERJACK_AXE(284, 6.0F, 8.2F, 18, BlockTags.INCORRECT_FOR_NETHERITE_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   TOMAHAWK(532, 6.0F, 7.0F, 20, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   FIREFIGHTER_AXE(522, 7.0F, 9.5F, 22, BlockTags.INCORRECT_FOR_NETHERITE_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   SHORT_AXE(476, 5.0F, 6.5F, 18, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   SAW(212, 8.0F, 8.0F, 16, BlockTags.INCORRECT_FOR_NETHERITE_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   TACTICAL_SHOVEL(598, 6.0F, 8.45F, 18, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   HEAVY_SHOVEL(752, 6.0F, 9.95F, 20, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   SAPPER_SHOVEL(293, 5.0F, 5.25F, 20, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   BOW_SAW(363, 6.0F, 5.6F, 15, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   HANDSAW(534, 6.0F, 6.5F, 15, BlockTags.INCORRECT_FOR_NETHERITE_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   MACHETE(707, 2.0F, 10.0F, 18, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   KUKRI(803, 5.0F, 10.75F, 24, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   KATANA(1107, 2.0F, 10.5F, 22, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   LONGSWORD(815, 5.0F, 8.75F, 18, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   SCYTHE(249, 2.0F, 6.0F, 14, BlockTags.INCORRECT_FOR_IRON_TOOL, () -> Ingredient.of(new ItemLike[]{Items.IRON_INGOT})),
   IMPROVISED_HALBERD(434, 4.0F, 8.5F, 13, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   WRENCH(566, 4.0F, 4.0F, 16, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   F_TYPE_WRENCH(668, 4.0F, 5.5F, 18, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   CROWBAR(302, 3.0F, 6.0F, 14, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{Items.IRON_INGOT})),
   HOOLIGAN_TOOL(287, 5.0F, 6.75F, 15, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{Items.IRON_INGOT})),
   SLEDGE_HAMMER(1420, 8.0F, 13.0F, 20, BlockTags.INCORRECT_FOR_NETHERITE_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT})),
   METAL_PIPE(202, 3.0F, 5.5F, 12, BlockTags.INCORRECT_FOR_STONE_TOOL, () -> Ingredient.of(new ItemLike[]{Items.IRON_INGOT})),
   LONG_METAL_PIPE(454, 5.0F, 9.75F, 20, BlockTags.INCORRECT_FOR_STONE_TOOL, () -> Ingredient.of(new ItemLike[]{Items.IRON_INGOT})),
   STOP_SIGN(570, 4.0F, 9.0F, 14, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{Items.IRON_INGOT})),
   FARM_FORK(218, 2.0F, 5.5F, 12, BlockTags.INCORRECT_FOR_GOLD_TOOL, () -> Ingredient.of(new ItemLike[]{Items.IRON_INGOT})),
   WOODEN_SPEAR(62, 1.0F, 3.0F, 7, BlockTags.INCORRECT_FOR_IRON_TOOL, () -> Ingredient.of(ItemTags.LOGS)),
   WOODEN_SPEAR_WITH_STONE(124, 1.0F, 4.5F, 16, BlockTags.INCORRECT_FOR_IRON_TOOL, () -> Ingredient.of(ItemTags.STONE_CRAFTING_MATERIALS)),
   STOP_SIGN_HEAD(320, 4.0F, 3.0F, 14, BlockTags.INCORRECT_FOR_STONE_TOOL, () -> Ingredient.of(new ItemLike[]{Items.IRON_INGOT})),
   FIRST_BLOOD(466, 6.0F, 6.0F, 24, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(new ItemLike[]{ModItems.ALLOY_STEEL_INGOT}));

   private final int durability;
   private final float miningSpeed;
   private final float attackDamageBonus;
   private final int enchantmentValue;
   private final TagKey<Block> incorrectBlocksForDrops;
   private final Supplier<Ingredient> repairIngredient;

   ModToolTiers(
      int pDurability,
      float pMiningSpeed,
      float pAttackDamageBonus,
      int pEnchantmentValue,
      TagKey<Block> pIncorrectBlocksForDrops,
      Supplier<Ingredient> pRepairIngredient
   ) {
      this.durability = pDurability;
      this.miningSpeed = pMiningSpeed;
      this.attackDamageBonus = pAttackDamageBonus;
      this.enchantmentValue = pEnchantmentValue;
      this.incorrectBlocksForDrops = pIncorrectBlocksForDrops;
      this.repairIngredient = pRepairIngredient;
   }

   public int getUses() {
      return this.durability;
   }

   public float getSpeed() {
      return this.miningSpeed;
   }

   public float getAttackDamageBonus() {
      return this.attackDamageBonus;
   }

   public TagKey<Block> getIncorrectBlocksForDrops() {
      return this.incorrectBlocksForDrops;
   }

   public int getEnchantmentValue() {
      return this.enchantmentValue;
   }

   public Ingredient getRepairIngredient() {
      return this.repairIngredient.get();
   }
}
