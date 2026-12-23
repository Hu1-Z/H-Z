package com.mrcrayfish.furniture.refurbished.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.AdvancementRequirements.Strategy;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.StringRepresentable.EnumCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public abstract class ProcessingRecipe implements Recipe<SingleRecipeInput> {
   protected final RecipeType<?> type;
   protected final ProcessingRecipe.Category category;
   protected final Ingredient ingredient;
   protected final ItemStack result;
   protected final int time;

   public ProcessingRecipe(RecipeType<?> type, ProcessingRecipe.Category category, Ingredient ingredient, ItemStack result, int time) {
      this.type = type;
      this.category = category;
      this.ingredient = ingredient;
      this.result = result;
      this.time = time;
   }

   public RecipeType<?> getType() {
      return this.type;
   }

   public ProcessingRecipe.Category getCategory() {
      return this.category;
   }

   public ItemStack getResultItem(Provider provider) {
      return this.result;
   }

   public boolean matches(SingleRecipeInput input, Level level) {
      return this.ingredient.test(input.item());
   }

   public ItemStack assemble(SingleRecipeInput input, Provider provider) {
      return this.result.copy();
   }

   public boolean canCraftInDimensions(int width, int height) {
      return true;
   }

   public NonNullList<Ingredient> getIngredients() {
      NonNullList<Ingredient> ingredients = NonNullList.create();
      ingredients.add(this.ingredient);
      return ingredients;
   }

   public Ingredient getIngredient() {
      return this.ingredient;
   }

   public ItemStack getResult() {
      return this.result;
   }

   public int getTime() {
      return this.time;
   }

   public static <T extends ProcessingRecipe> ProcessingRecipe.Builder<T> builder(
      ProcessingRecipe.Factory<T> factory, ProcessingRecipe.Category category, Ingredient input, ItemStack output, int processTime
   ) {
      return new ProcessingRecipe.Builder<>(factory, category, input, output, processTime);
   }

   public static class Builder<T extends ProcessingRecipe> implements RecipeBuilder {
      protected final ProcessingRecipe.Category category;
      protected final ProcessingRecipe.Factory<T> factory;
      protected final Ingredient input;
      protected final ItemStack output;
      protected final int processTime;
      protected final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();

      private Builder(ProcessingRecipe.Factory<T> factory, ProcessingRecipe.Category category, Ingredient input, ItemStack output, int processTime) {
         this.factory = factory;
         this.category = category;
         this.input = input;
         this.output = output;
         this.processTime = processTime;
      }

      public RecipeBuilder unlockedBy(String s, Criterion<?> instance) {
         this.criteria.put(s, instance);
         return this;
      }

      public RecipeBuilder group(@Nullable String group) {
         throw new UnsupportedOperationException("Group not supported for ProcessingRecipes");
      }

      public net.minecraft.world.item.Item getResult() {
         return this.output.getItem();
      }

      public void save(RecipeOutput output, ResourceLocation id) {
         net.minecraft.advancements.Advancement.Builder builder = output.advancement()
            .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
            .rewards(net.minecraft.advancements.AdvancementRewards.Builder.recipe(id))
            .requirements(Strategy.OR);
         this.criteria.forEach(builder::addCriterion);
         output.accept(
            id,
            this.factory.create(this.category, this.input, this.output, this.processTime),
            builder.build(id.withPrefix("recipes/" + this.category.getSerializedName() + "/"))
         );
      }
   }

   public enum Category implements StringRepresentable {
      BLOCKS("blocks"),
      ITEMS("items"),
      FOOD("food"),
      MISC("misc");

      public static final EnumCodec<ProcessingRecipe.Category> CODEC = StringRepresentable.fromEnum(ProcessingRecipe.Category::values);
      private final String name;

      Category(String name) {
         this.name = name;
      }

      public String getSerializedName() {
         return this.name;
      }

      public void toNetwork(FriendlyByteBuf buf) {
         buf.writeUtf(this.name, 6);
      }

      public static ProcessingRecipe.Category fromNetwork(FriendlyByteBuf buf) {
         return byName(buf.readUtf(6));
      }

      public static ProcessingRecipe.Category byName(String name) {
         return (ProcessingRecipe.Category)CODEC.byName(name, MISC);
      }
   }

   public interface Factory<T extends ProcessingRecipe> {
      T create(ProcessingRecipe.Category var1, Ingredient var2, ItemStack var3, int var4);
   }

   public abstract static class Item extends ProcessingRecipe {
      public Item(RecipeType<?> type, ProcessingRecipe.Category category, Ingredient ingredient, ItemStack result, int time) {
         super(type, category, ingredient, result, time);
      }

      public static ProcessingRecipe from(final AbstractCookingRecipe recipe, RegistryAccess access) {
         return new ProcessingRecipe(
            recipe.getType(), ProcessingRecipe.Category.FOOD, (Ingredient)recipe.getIngredients().get(0), recipe.getResultItem(access), recipe.getCookingTime()
         ) {
            public RecipeSerializer<?> getSerializer() {
               return recipe.getSerializer();
            }
         };
      }

      public static class Serializer<T extends ProcessingRecipe> implements RecipeSerializer<T> {
         private final ProcessingRecipe.Factory<T> factory;
         private final int defaultTime;
         private final MapCodec<T> codec;
         private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;

         public Serializer(ProcessingRecipe.Factory<T> factory, int defaultTime) {
            this.factory = factory;
            this.defaultTime = defaultTime;
            this.codec = RecordCodecBuilder.mapCodec(
               builder -> builder.group(
                     ProcessingRecipe.Category.CODEC.fieldOf("category").forGetter(recipe -> recipe.category),
                     Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(recipe -> recipe.ingredient),
                     ItemStack.SINGLE_ITEM_CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
                     Codec.INT.fieldOf("time").orElse(this.defaultTime).forGetter(recipe -> recipe.time)
                  )
                  .apply(builder, this.factory::create)
            );
            this.streamCodec = StreamCodec.of((buf, recipe) -> {
               recipe.category.toNetwork(buf);
               Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.ingredient);
               ItemStack.STREAM_CODEC.encode(buf, recipe.result);
               buf.writeVarInt(recipe.time);
            }, buf -> {
               ProcessingRecipe.Category category = ProcessingRecipe.Category.fromNetwork(buf);
               Ingredient input = (Ingredient)Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
               ItemStack output = (ItemStack)ItemStack.STREAM_CODEC.decode(buf);
               int processTime = buf.readVarInt();
               return this.factory.create(category, input, output, processTime);
            });
         }

         public MapCodec<T> codec() {
            return this.codec;
         }

         public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec() {
            return this.streamCodec;
         }
      }
   }

   public abstract static class ItemWithCount extends ProcessingRecipe {
      public ItemWithCount(RecipeType<?> type, ProcessingRecipe.Category category, Ingredient ingredient, ItemStack result, int time) {
         super(type, category, ingredient, result, time);
      }

      public static class Serializer<T extends ProcessingRecipe> implements RecipeSerializer<T> {
         private final ProcessingRecipe.Factory<T> factory;
         private final int defaultTime;
         private final MapCodec<T> codec;
         private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;

         public Serializer(ProcessingRecipe.Factory<T> factory, int defaultTime) {
            this.factory = factory;
            this.defaultTime = defaultTime;
            this.codec = RecordCodecBuilder.mapCodec(
               builder -> builder.group(
                     ProcessingRecipe.Category.CODEC.fieldOf("category").forGetter(recipe -> recipe.category),
                     Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(recipe -> recipe.ingredient),
                     ItemStack.CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
                     Codec.INT.fieldOf("time").orElse(this.defaultTime).forGetter(recipe -> recipe.time)
                  )
                  .apply(builder, this.factory::create)
            );
            this.streamCodec = StreamCodec.of((buf, recipe) -> {
               recipe.category.toNetwork(buf);
               Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.ingredient);
               ItemStack.STREAM_CODEC.encode(buf, recipe.result);
               buf.writeVarInt(recipe.time);
            }, buf -> {
               ProcessingRecipe.Category category = ProcessingRecipe.Category.fromNetwork(buf);
               Ingredient input = (Ingredient)Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
               ItemStack output = (ItemStack)ItemStack.STREAM_CODEC.decode(buf);
               int processTime = buf.readVarInt();
               return this.factory.create(category, input, output, processTime);
            });
         }

         public MapCodec<T> codec() {
            return this.codec;
         }

         public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec() {
            return this.streamCodec;
         }
      }
   }
}
