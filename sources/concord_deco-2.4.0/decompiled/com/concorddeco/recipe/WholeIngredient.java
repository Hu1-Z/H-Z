package com.concorddeco.recipe;

import com.mojang.serialization.MapCodec;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;

public record WholeIngredient(Item item) implements ICustomIngredient {
   public static final MapCodec<WholeIngredient> CODEC = BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").xmap(WholeIngredient::new, WholeIngredient::item);
   public static final IngredientType<WholeIngredient> TYPE = new IngredientType(CODEC);

   public static Ingredient of(ItemLike item) {
      return new WholeIngredient(item.asItem()).toVanilla();
   }

   public static boolean is(Ingredient ingredient) {
      return ingredient.getCustomIngredient() instanceof WholeIngredient;
   }

   public boolean test(ItemStack stack) {
      return stack != null && stack.is(this.item) && !stack.isDamaged();
   }

   public Stream<ItemStack> getItems() {
      return Stream.of(new ItemStack(this.item));
   }

   public boolean isSimple() {
      return false;
   }

   public IngredientType<?> getType() {
      return TYPE;
   }
}
