package com.github.talrey.createdeco.api;

import com.simibubi.create.AllItems;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance;
import net.minecraft.advancements.critereon.ItemPredicate.Builder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public class Placards {
   public static <T extends Block> void recipeCrafting(DyeColor color, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov) {
      ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, (ItemLike)ctx.get())
         .requires(Items.ITEM_FRAME)
         .requires(AllItems.BRASS_SHEET)
         .requires(DyeItem.byColor(color))
         .unlockedBy("has_item", TriggerInstance.hasItems(new ItemPredicate[]{Builder.item().of(new ItemLike[]{AllItems.BRASS_SHEET}).build()}))
         .save(prov, color.getName() + "_placard");
   }

   public static <T extends Block> void recipeDyeing(DyeColor color, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov) {
      ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, (ItemLike)ctx.get())
         .requires(CreateDecoTags.PLACARDS)
         .requires(DyeItem.byColor(color))
         .unlockedBy("has_item", TriggerInstance.hasItems(new ItemPredicate[]{Builder.item().of(CreateDecoTags.PLACARDS).build()}))
         .unlockedBy("has_dye", TriggerInstance.hasItems(new ItemPredicate[]{Builder.item().of(new ItemLike[]{DyeItem.byColor(color)}).build()}))
         .group("dye_placard")
         .save(prov, color.getName() + "_placard_from_dyeing");
   }
}
