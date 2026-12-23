package com.tacz.guns.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.tacz.guns.init.ModItems;
import com.tacz.guns.init.ModRecipe;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

public class AmmoStorageUpgradeRecipe extends CustomRecipe {
   private final boolean diamond;
   private final Item from;
   private final Item material;
   private final Item to;

   public AmmoStorageUpgradeRecipe(CraftingBookCategory category, boolean diamond) {
      super(category);
      this.diamond = diamond;
      if (diamond) {
         this.from = (Item)ModItems.AMMO_STORAGE_GOLD.get();
         this.material = Items.DIAMOND;
         this.to = (Item)ModItems.AMMO_STORAGE_DIAMOND.get();
      } else {
         this.from = (Item)ModItems.AMMO_STORAGE.get();
         this.material = Items.GOLD_INGOT;
         this.to = (Item)ModItems.AMMO_STORAGE_GOLD.get();
      }
   }

   public boolean matches(CraftingInput container, Level level) {
      if (container.width() == 3 && container.height() == 3) {
         for (int slot = 0; slot < container.size(); slot++) {
            ItemStack stack = container.getItem(slot);
            if (slot == 4) {
               if (!stack.is(this.from)) {
                  return false;
               }
            } else if (!stack.is(this.material)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public ItemStack assemble(CraftingInput container, Provider registryAccess) {
      ItemStack result = this.getResultItem(registryAccess);
      CustomData blockEntityData = (CustomData)container.getItem(4).get(DataComponents.BLOCK_ENTITY_DATA);
      if (blockEntityData != null) {
         result.set(DataComponents.BLOCK_ENTITY_DATA, blockEntityData);
      }

      return result;
   }

   public NonNullList<Ingredient> getIngredients() {
      NonNullList<Ingredient> ingredients = NonNullList.withSize(9, Ingredient.EMPTY);
      Ingredient materialIngredient = Ingredient.of(new ItemLike[]{this.material});

      for (int slot = 0; slot < ingredients.size(); slot++) {
         ingredients.set(slot, slot == 4 ? Ingredient.of(new ItemLike[]{this.from}) : materialIngredient);
      }

      return ingredients;
   }

   public ItemStack getResultItem(Provider registryAccess) {
      return new ItemStack(this.to);
   }

   public boolean canCraftInDimensions(int width, int height) {
      return width >= 3 && height >= 3;
   }

   public int getRecipeWidth() {
      return 3;
   }

   public int getRecipeHeight() {
      return 3;
   }

   public RecipeSerializer<?> getSerializer() {
      return (RecipeSerializer<?>)ModRecipe.AMMO_STORAGE_UPGRADE_RECIPE_SERIALIZER.get();
   }

   public static class Serializer implements RecipeSerializer<AmmoStorageUpgradeRecipe> {
      private static final MapCodec<AmmoStorageUpgradeRecipe> CODEC = RecordCodecBuilder.mapCodec(
         instance -> instance.group(
               CraftingBookCategory.CODEC.optionalFieldOf("category", CraftingBookCategory.MISC).forGetter(CustomRecipe::category),
               Codec.BOOL.optionalFieldOf("diamond", false).forGetter(recipe -> recipe.diamond)
            )
            .apply(instance, AmmoStorageUpgradeRecipe::new)
      );
      private static final StreamCodec<RegistryFriendlyByteBuf, AmmoStorageUpgradeRecipe> STREAM_CODEC = StreamCodec.of((buffer, recipe) -> {
         buffer.writeEnum(recipe.category());
         buffer.writeBoolean(recipe.diamond);
      }, buffer -> new AmmoStorageUpgradeRecipe((CraftingBookCategory)buffer.readEnum(CraftingBookCategory.class), buffer.readBoolean()));

      public MapCodec<AmmoStorageUpgradeRecipe> codec() {
         return CODEC;
      }

      public StreamCodec<RegistryFriendlyByteBuf, AmmoStorageUpgradeRecipe> streamCodec() {
         return STREAM_CODEC;
      }
   }
}
