package com.mrcrayfish.furniture.refurbished.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.furniture.refurbished.core.ModRecipeSerializers;
import com.mrcrayfish.furniture.refurbished.core.ModRecipeTypes;
import com.mrcrayfish.furniture.refurbished.data.Material;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.IntStream;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.AdvancementRequirements.Strategy;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class WorkbenchContructingRecipe implements Recipe<SingleRecipeInput> {
   private final NonNullList<StackedIngredient> materials;
   private final ItemStack result;
   private final boolean notification;

   public WorkbenchContructingRecipe(NonNullList<StackedIngredient> materials, ItemStack result, boolean notification) {
      this.materials = materials;
      this.result = result;
      this.notification = notification;
   }

   public RecipeType<?> getType() {
      return (RecipeType<?>)ModRecipeTypes.WORKBENCH_CONSTRUCTING.get();
   }

   public RecipeSerializer<?> getSerializer() {
      return (RecipeSerializer<?>)ModRecipeSerializers.WORKBENCH_RECIPE.get();
   }

   public boolean matches(SingleRecipeInput input, Level level) {
      return true;
   }

   public ItemStack assemble(SingleRecipeInput input, Provider provider) {
      return this.result.copy();
   }

   public boolean canCraftInDimensions(int width, int height) {
      return true;
   }

   public ItemStack getResultItem(Provider provider) {
      return this.result;
   }

   public boolean showNotification() {
      return this.notification;
   }

   public NonNullList<StackedIngredient> getMaterials() {
      return this.materials;
   }

   public int getResultId() {
      return Item.getId(this.result.getItem());
   }

   public ItemStack getResult() {
      return this.result;
   }

   public static WorkbenchContructingRecipe.Builder builder(
      ItemLike result, int count, Function<ItemLike, Criterion<?>> hasItem, Function<TagKey<Item>, Criterion<?>> hasTag
   ) {
      return new WorkbenchContructingRecipe.Builder(result.asItem(), count, hasItem, hasTag);
   }

   public static class Builder implements RecipeBuilder {
      private final Item result;
      private final int count;
      private final Function<ItemLike, Criterion<?>> hasItem;
      private final Function<TagKey<Item>, Criterion<?>> hasTag;
      private final NonNullList<StackedIngredient> materials = NonNullList.create();
      private final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();
      private RecipeCategory category = RecipeCategory.MISC;
      private boolean showNotification;

      private Builder(Item result, int count, Function<ItemLike, Criterion<?>> hasItem, Function<TagKey<Item>, Criterion<?>> hasTag) {
         this.result = result;
         this.count = count;
         this.hasItem = hasItem;
         this.hasTag = hasTag;
      }

      public WorkbenchContructingRecipe.Builder requiresMaterial(Material<?> material) {
         this.materials.add(material.asStackedIngredient());
         return this.unlockedBy("has_" + material.getName(), material.createTrigger(this.hasItem, this.hasTag));
      }

      public WorkbenchContructingRecipe.Builder unlockedBy(String name, Criterion<?> trigger) {
         this.criteria.put(name, trigger);
         return this;
      }

      public WorkbenchContructingRecipe.Builder group(@Nullable String group) {
         return this;
      }

      public WorkbenchContructingRecipe.Builder category(RecipeCategory category) {
         this.category = category;
         return this;
      }

      public WorkbenchContructingRecipe.Builder showNotification(boolean show) {
         this.showNotification = show;
         return this;
      }

      public Item getResult() {
         return this.result;
      }

      public void save(RecipeOutput output, ResourceLocation id) {
         this.validate(id);
         net.minecraft.advancements.Advancement.Builder builder = output.advancement()
            .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
            .rewards(net.minecraft.advancements.AdvancementRewards.Builder.recipe(id))
            .requirements(Strategy.OR);
         this.criteria.forEach(builder::addCriterion);
         output.accept(
            id,
            new WorkbenchContructingRecipe(this.materials, new ItemStack(this.result), this.showNotification),
            builder.build(id.withPrefix("recipes/" + this.category.getFolderName() + "/"))
         );
      }

      private void validate(ResourceLocation id) {
         if (this.materials.isEmpty()) {
            throw new IllegalArgumentException("There must be at least one material for workbench crafting recipe %s".formatted(id));
         }

         if (this.criteria.isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + id);
         }
      }
   }

   public static class Serializer implements RecipeSerializer<WorkbenchContructingRecipe> {
      public static final MapCodec<WorkbenchContructingRecipe> CODEC = RecordCodecBuilder.mapCodec(
         builder -> builder.group(
               StackedIngredient.CODEC
                  .listOf()
                  .fieldOf("materials")
                  .flatXmap(
                     materials -> {
                        StackedIngredient[] inputs = materials.stream()
                           .filter(ingredient -> !ingredient.ingredient().isEmpty() || ingredient.count() <= 0)
                           .toArray(StackedIngredient[]::new);
                        return DataResult.success(NonNullList.of(StackedIngredient.EMPTY, inputs));
                     },
                     DataResult::success
                  )
                  .forGetter(o -> o.materials),
               ItemStack.CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
               Codec.BOOL.optionalFieldOf("show_notification", false).forGetter(recipe -> recipe.notification)
            )
            .apply(builder, WorkbenchContructingRecipe::new)
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, WorkbenchContructingRecipe> STREAM_CODEC = StreamCodec.of((buf, recipe) -> {
         buf.writeInt(recipe.materials.size());
         recipe.materials.forEach(ingredient -> ingredient.toNetwork(buf));
         ItemStack.STREAM_CODEC.encode(buf, recipe.result);
         buf.writeBoolean(recipe.notification);
      }, buf -> {
         int materialCount = buf.readInt();
         NonNullList<StackedIngredient> materials = NonNullList.withSize(materialCount, StackedIngredient.EMPTY);
         IntStream.range(0, materialCount).forEach(i -> materials.set(i, StackedIngredient.fromNetwork(buf)));
         ItemStack result = (ItemStack)ItemStack.STREAM_CODEC.decode(buf);
         boolean notification = buf.readBoolean();
         return new WorkbenchContructingRecipe(materials, result, notification);
      });

      public MapCodec<WorkbenchContructingRecipe> codec() {
         return CODEC;
      }

      public StreamCodec<RegistryFriendlyByteBuf, WorkbenchContructingRecipe> streamCodec() {
         return STREAM_CODEC;
      }
   }
}
