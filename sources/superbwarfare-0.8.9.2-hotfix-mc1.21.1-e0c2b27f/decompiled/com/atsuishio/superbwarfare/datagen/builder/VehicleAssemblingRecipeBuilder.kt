package com.atsuishio.superbwarfare.datagen.builder

import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.recipe.vehicle.VehicleAssemblingRecipe
import com.atsuishio.superbwarfare.recipe.vehicle.VehicleAssemblingRecipe.Category
import com.google.common.collect.Maps
import java.util.LinkedHashMap
import java.util.Objects
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.advancements.Criterion
import net.minecraft.advancements.Advancement.Builder
import net.minecraft.advancements.AdvancementRequirements.Strategy
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.recipes.RecipeBuilder
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.level.ItemLike

@SourceDebugExtension(["SMAP\nVehicleAssemblingRecipeBuilder.kt\nKotlin\n*S Kotlin\n*F\n+ 1 VehicleAssemblingRecipeBuilder.kt\ncom/atsuishio/superbwarfare/datagen/builder/VehicleAssemblingRecipeBuilder\n+ 2 _Maps.kt\nkotlin/collections/MapsKt___MapsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,107:1\n216#2,2:108\n1#3:110\n*S KotlinDebug\n*F\n+ 1 VehicleAssemblingRecipeBuilder.kt\ncom/atsuishio/superbwarfare/datagen/builder/VehicleAssemblingRecipeBuilder\n*L\n77#1:108,2\n*E\n"])
public class VehicleAssemblingRecipeBuilder : RecipeBuilder {
   private final val result: Item
   private final val entityType: EntityType<*>?
   private final val count: Int
   private final val category: Category
   private final val ingredients: MutableMap<String, Int>
   private final val criteria: MutableMap<String, Criterion<*>>

   public constructor(pResult: ItemLike, pCount: Int, category: Category)  {
      val var10001: LinkedHashMap = Maps.newLinkedHashMap()
      this.ingredients = var10001
      this.criteria = LinkedHashMap<>()
      val var4: Item = pResult.asItem()
      this.result = var4
      this.entityType = null
      this.count = pCount
      this.category = category
   }

   public constructor(type: EntityType<*>, category: Category)  {
      val var10001: LinkedHashMap = Maps.newLinkedHashMap()
      this.ingredients = var10001
      this.criteria = LinkedHashMap<>()
      val var3: Any = ModItems.CONTAINER.get()
      this.result = var3 as Item
      this.entityType = type
      this.count = 1
      this.category = category
   }

   @JvmOverloads
   public fun require(item: ItemLike, count: Int = 1): VehicleAssemblingRecipeBuilder {
      this.ingredients.merge(BuiltInRegistries.ITEM.getKey(item.asItem()).toString(), count, { p0: Any, p1: Any ->
         `$tmp0`(p0, p1) as Int
      })
      return this
   }

   @JvmOverloads
   public fun require(tag: TagKey<Item>, count: Int = 1): VehicleAssemblingRecipeBuilder {
      this.ingredients.merge("#${tag.location()}", count, { p0: Any, p1: Any ->
         `$tmp0`(p0, p1) as Int
      })
      return this
   }

   public open fun unlockedBy(s: String, criterion: Criterion<*>): RecipeBuilder {
      this.criteria.put(s, criterion)
      return this
   }

   public open fun group(s: String?): RecipeBuilder {
      return this
   }

   public open fun getResult(): Item {
      return this.result
   }

   public open fun save(recipeOutput: RecipeOutput, pRecipeId: ResourceLocation) {
      this.ensureValid(pRecipeId)
      val builder: Builder = recipeOutput.advancement()
         .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(pRecipeId))
         .rewards(net.minecraft.advancements.AdvancementRewards.Builder.recipe(pRecipeId))
         .requirements(Strategy.OR)
         Objects.requireNonNull(builder)

      for (`element$iv` in this.criteria.entrySet()) {
         builder.addCriterion(`element$iv`.getKey() as java.lang.String, `element$iv`.getValue() as Criterion)
      }

      recipeOutput.accept(
         pRecipeId,
         if (this.entityType != null)
            VehicleAssemblingRecipe.Companion.create(this.ingredients, this.category, this.entityType)
            else
            VehicleAssemblingRecipe.Companion.create(this.ingredients, this.category, this.result, this.count),
         builder.build(pRecipeId.withPrefix("recipes/${RecipeCategory.MISC.getFolderName()}/"))
      )
   }

   private fun ensureValid(id: ResourceLocation?) {
      if (this.criteria.isEmpty()) {
         throw IllegalStateException(("No way of obtaining recipe $id").toString())
      }
   }

   @JvmOverloads
   fun require(item: ItemLike): VehicleAssemblingRecipeBuilder {
      require$default(this, item, 0, 2, null)
   }

   @JvmOverloads
   fun require(tag: TagKey<Item>): VehicleAssemblingRecipeBuilder {
      require$default(this, tag, 0, 2, null)
   }

   public companion object {
      public fun item(pResult: ItemLike, pCount: Int, category: Category): VehicleAssemblingRecipeBuilder {
         return VehicleAssemblingRecipeBuilder(pResult, pCount, category)
      }

      public fun entity(type: EntityType<*>, category: Category): VehicleAssemblingRecipeBuilder {
         return VehicleAssemblingRecipeBuilder(type, category)
      }
   }
}
