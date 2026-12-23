package ru.liko.warbornrenewed.content.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import ru.liko.warbornrenewed.content.armorset.WarbornArmorItem;
import ru.liko.warbornrenewed.registry.ModRecipes;

public class DyeArmorRecipe extends CustomRecipe {
   public DyeArmorRecipe(CraftingBookCategory category) {
      super(category);
   }

   public boolean matches(CraftingInput input, Level level) {
      ItemStack armor = ItemStack.EMPTY;
      List<ItemStack> dyes = new ArrayList<>();

      for (int i = 0; i < input.size(); i++) {
         ItemStack stack = input.getItem(i);
         if (!stack.isEmpty()) {
            if (stack.getItem() instanceof WarbornArmorItem) {
               if (!armor.isEmpty()) {
                  return false;
               }

               armor = stack;
            } else {
               if (!(stack.getItem() instanceof DyeItem)) {
                  return false;
               }

               dyes.add(stack);
            }
         }
      }

      return !armor.isEmpty() && !dyes.isEmpty();
   }

   public ItemStack assemble(CraftingInput input, Provider registries) {
      ItemStack armor = ItemStack.EMPTY;
      int colorCount = 0;
      int totalRed = 0;
      int totalGreen = 0;
      int totalBlue = 0;

      for (int i = 0; i < input.size(); i++) {
         ItemStack stack = input.getItem(i);
         if (!stack.isEmpty()) {
            if (stack.getItem() instanceof WarbornArmorItem armorItem) {
               armor = stack.copy();
               armor.setCount(1);
            } else if (stack.getItem() instanceof DyeItem dyeItem) {
               DyeColor dyeColor = dyeItem.getDyeColor();
               int color = dyeColor.getMapColor().col;
               int r = color >> 16 & 0xFF;
               int g = color >> 8 & 0xFF;
               int b = color & 0xFF;
               totalRed += r;
               totalGreen += g;
               totalBlue += b;
               colorCount++;
            }
         }
      }

      if (!armor.isEmpty() && colorCount != 0) {
         int avgRed = totalRed / colorCount;
         int avgGreen = totalGreen / colorCount;
         int avgBlue = totalBlue / colorCount;
         int newColor = avgRed << 16 | avgGreen << 8 | avgBlue;
         return armor;
      } else {
         return ItemStack.EMPTY;
      }
   }

   public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
      NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);

      for (int i = 0; i < remaining.size(); i++) {
         ItemStack stack = input.getItem(i);
         if (stack.hasCraftingRemainingItem()) {
            remaining.set(i, stack.getCraftingRemainingItem());
         }
      }

      return remaining;
   }

   public boolean canCraftInDimensions(int width, int height) {
      return width * height >= 2;
   }

   public RecipeSerializer<?> getSerializer() {
      return (RecipeSerializer<?>)ModRecipes.DYE_ARMOR_SERIALIZER.get();
   }

   public static class Serializer implements RecipeSerializer<DyeArmorRecipe> {
      private static final MapCodec<DyeArmorRecipe> CODEC = RecordCodecBuilder.mapCodec(
         instance -> instance.group(CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(CustomRecipe::category))
            .apply(instance, DyeArmorRecipe::new)
      );
      private static final StreamCodec<RegistryFriendlyByteBuf, DyeArmorRecipe> STREAM_CODEC = StreamCodec.of(
         (buffer, recipe) -> buffer.writeEnum(recipe.category()),
         buffer -> new DyeArmorRecipe((CraftingBookCategory)buffer.readEnum(CraftingBookCategory.class))
      );

      public MapCodec<DyeArmorRecipe> codec() {
         return CODEC;
      }

      public StreamCodec<RegistryFriendlyByteBuf, DyeArmorRecipe> streamCodec() {
         return STREAM_CODEC;
      }
   }
}
