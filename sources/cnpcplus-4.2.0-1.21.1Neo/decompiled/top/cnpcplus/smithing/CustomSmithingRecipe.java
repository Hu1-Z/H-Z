package top.cnpcplus.smithing;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.RecipeMatcher;
import noppes.npcs.controllers.data.Availability;

public class CustomSmithingRecipe extends SmithingTransformRecipe {
   private final ItemStack exactTemplate;
   private final ItemStack exactBase;
   private final ItemStack exactAddition;
   private final ItemStack exactResult;
   private final boolean nameOnly;
   boolean shapeless;
   public Availability availability = new Availability();

   public CustomSmithingRecipe(ItemStack template, ItemStack base, ItemStack addition, ItemStack result, boolean nameOnly) {
      super(Ingredient.of(new ItemStack[]{template}), Ingredient.of(new ItemStack[]{base}), Ingredient.of(new ItemStack[]{addition}), result);
      this.exactTemplate = template;
      this.exactBase = base;
      this.exactAddition = addition;
      this.exactResult = result;
      this.nameOnly = nameOnly;
   }

   public boolean matches(SmithingRecipeInput input, Level level) {
      if (this.shapeless) {
         ArrayList<Predicate<ItemStack>> required = new ArrayList<>();

         for (ItemStack want : List.of(this.exactTemplate, this.exactBase, this.exactAddition)) {
            required.add(stack -> this.nameOnly ? nameMatch(stack, want) : ItemStack.isSameItemSameComponents(stack, want));
         }

         return RecipeMatcher.findMatches(List.of(input.template(), input.base(), input.addition()), required) != null;
      } else {
         return this.nameOnly
            ? nameMatch(input.template(), this.exactTemplate) && nameMatch(input.base(), this.exactBase) && nameMatch(input.addition(), this.exactAddition)
            : ItemStack.isSameItemSameComponents(input.template(), this.exactTemplate)
               && ItemStack.isSameItemSameComponents(input.base(), this.exactBase)
               && ItemStack.isSameItemSameComponents(input.addition(), this.exactAddition);
      }
   }

   public ItemStack assemble(SmithingRecipeInput input, Provider registries) {
      return this.exactResult.copy();
   }

   private static boolean nameMatch(ItemStack slot, ItemStack want) {
      if (want.isEmpty()) {
         return slot.isEmpty();
      } else if (slot.isEmpty()) {
         return false;
      } else {
         return slot.getItem() != want.getItem() ? false : slot.getHoverName().getString().equals(want.getHoverName().getString());
      }
   }

   public boolean isIncomplete() {
      return false;
   }

   public boolean isTemplateIngredient(ItemStack stack) {
      return super.isTemplateIngredient(stack) || this.shapeless && (super.isBaseIngredient(stack) || super.isAdditionIngredient(stack));
   }

   public boolean isBaseIngredient(ItemStack stack) {
      return super.isBaseIngredient(stack) || this.shapeless && (super.isTemplateIngredient(stack) || super.isAdditionIngredient(stack));
   }

   public boolean isAdditionIngredient(ItemStack stack) {
      return super.isAdditionIngredient(stack) || this.shapeless && (super.isTemplateIngredient(stack) || super.isBaseIngredient(stack));
   }

   public RecipeSerializer<?> getSerializer() {
      return (RecipeSerializer<?>)SmithingSerializers.SMITHING_TRANSFORM.get();
   }

   public static class Serializer implements RecipeSerializer<CustomSmithingRecipe> {
      private static final MapCodec<CustomSmithingRecipe> CODEC = RecordCodecBuilder.mapCodec(
         instance -> instance.group(
               ItemStack.OPTIONAL_CODEC.fieldOf("template").forGetter(r -> r.exactTemplate),
               ItemStack.OPTIONAL_CODEC.fieldOf("base").forGetter(r -> r.exactBase),
               ItemStack.OPTIONAL_CODEC.fieldOf("addition").forGetter(r -> r.exactAddition),
               ItemStack.CODEC.fieldOf("result").forGetter(r -> r.exactResult),
               Codec.BOOL.optionalFieldOf("name_only", false).forGetter(r -> r.nameOnly)
            )
            .apply(instance, CustomSmithingRecipe::new)
      );
      private static final StreamCodec<RegistryFriendlyByteBuf, CustomSmithingRecipe> STREAM_CODEC = StreamCodec.of(
         CustomSmithingRecipe.Serializer::toNetwork, CustomSmithingRecipe.Serializer::fromNetwork
      );

      public MapCodec<CustomSmithingRecipe> codec() {
         return CODEC;
      }

      public StreamCodec<RegistryFriendlyByteBuf, CustomSmithingRecipe> streamCodec() {
         return STREAM_CODEC;
      }

      private static CustomSmithingRecipe fromNetwork(RegistryFriendlyByteBuf buf) {
         ItemStack template = (ItemStack)ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
         ItemStack base = (ItemStack)ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
         ItemStack addition = (ItemStack)ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
         ItemStack result = (ItemStack)ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
         boolean nameOnly = buf.readBoolean();
         CustomSmithingRecipe recipe = new CustomSmithingRecipe(template, base, addition, result, nameOnly);
         recipe.shapeless = buf.readBoolean();
         recipe.availability.load(buf.registryAccess(), buf.readNbt());
         return recipe;
      }

      private static void toNetwork(RegistryFriendlyByteBuf buf, CustomSmithingRecipe recipe) {
         ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, recipe.exactTemplate);
         ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, recipe.exactBase);
         ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, recipe.exactAddition);
         ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, recipe.exactResult);
         buf.writeBoolean(recipe.nameOnly);
         buf.writeBoolean(recipe.shapeless);
         buf.writeNbt(recipe.availability.save(buf.registryAccess(), new CompoundTag()));
      }
   }
}
