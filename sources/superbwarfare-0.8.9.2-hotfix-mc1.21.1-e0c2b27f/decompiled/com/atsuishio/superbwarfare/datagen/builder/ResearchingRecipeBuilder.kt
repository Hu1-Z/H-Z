package com.atsuishio.superbwarfare.datagen.builder

import com.atsuishio.superbwarfare.recipe.ResearchingRecipe
import java.util.ArrayList
import java.util.LinkedHashMap
import java.util.Objects
import java.util.Optional
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.jvm.optionals.OptionalsKt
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
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.ItemLike

@SourceDebugExtension(["SMAP\nResearchingRecipeBuilder.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ResearchingRecipeBuilder.kt\ncom/atsuishio/superbwarfare/datagen/builder/ResearchingRecipeBuilder\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 _Maps.kt\nkotlin/collections/MapsKt___MapsKt\n+ 4 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,207:1\n1869#2,2:208\n1011#2,2:210\n1563#2:215\n1634#2,3:216\n216#3,2:212\n1#4:214\n*S KotlinDebug\n*F\n+ 1 ResearchingRecipeBuilder.kt\ncom/atsuishio/superbwarfare/datagen/builder/ResearchingRecipeBuilder\n*L\n41#1:208,2\n42#1:210,2\n38#1:215\n38#1:216,3\n71#1:212,2\n*E\n"])
public open class ResearchingRecipeBuilder private constructor(resultItem: Item? = null, resultTag: TagKey<Item>? = null, count: Int = 1, input: Ingredient) :
   RecipeBuilder {
   public final var resultItem: Item?
      internal set

   public final val resultTag: TagKey<Item>?
   public final val count: Int
   public final val input: Ingredient
   private final val criteria: MutableMap<String, Criterion<*>>
   private final var base: Ingredient
   private final var addition: Ingredient
   private final var special: Ingredient
   private final var color: Int
   private final var selectable: Boolean
   private final var time: Int

   init {
      this.resultItem = resultItem
      this.resultTag = resultTag
      this.count = count
      this.input = input
      this.criteria = LinkedHashMap<>()
      this.base = Ingredient.EMPTY
      this.addition = Ingredient.EMPTY
      this.special = Ingredient.EMPTY
      this.time = 1200
      if (this.resultItem == null && this.resultTag != null) {
         val var10000: Optional = BuiltInRegistries.ITEM.getTag(this.resultTag).map({ p0: Any ->
            `$tmp0`(p0) as java.util.List
         })
         var var15: java.util.List = OptionalsKt.getOrNull(var10000) as java.util.List
         if (var15 == null) {
            var15 = ArrayList()
         }

         val list: java.util.List = ArrayList()

         for (`element$iv` in var15) {
            val it: Item = `element$iv` as Item
            list.add(it)
         }

         if (list.size() > 1) {
            CollectionsKt.sortWith(list, ResearchingRecipeBuilder$special$$inlined$sortBy$1())
         }

         if (!list.isEmpty()) {
            this.resultItem = CollectionsKt.first(list) as Item
         }
      }
   }

   public open fun unlockedBy(s: String, criterion: Criterion<*>): RecipeBuilder {
      this.criteria.put(s, criterion)
      return this
   }

   public open fun group(pGroupName: String?): RecipeBuilder {
      return this
   }

   public open fun getResult(): Item {
      var var10000: Item = this.resultItem
      if (this.resultItem == null) {
         var10000 = Items.AIR
      }

      return var10000
   }

   public open fun save(recipeOutput: RecipeOutput, id: ResourceLocation) {
      this.ensureValid(id)
      val builder: Builder = recipeOutput.advancement()
         .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
         .rewards(net.minecraft.advancements.AdvancementRewards.Builder.recipe(id))
         .requirements(Strategy.OR)
         Objects.requireNonNull(builder)

      for (`element$iv` in this.criteria.entrySet()) {
         builder.addCriterion(`element$iv`.getKey() as java.lang.String, `element$iv`.getValue() as Criterion)
      }

      val var13: ResearchingRecipe
      if (this.resultTag != null) {
         val var10000: ResearchingRecipe.Companion = ResearchingRecipe.Companion
         val var10001: Ingredient = this.input
         val var10002: Ingredient = this.base
         val var10003: Ingredient = this.addition
         val var10004: Ingredient = this.special
         var13 = var10000.create(var10001, var10002, var10003, var10004, this.selectable, this.color, this.time, this.count, this.resultTag)
      } else {
         val var14: ResearchingRecipe.Companion = ResearchingRecipe.Companion
         val var15: Ingredient = this.input
         val var16: Ingredient = this.base
         val var17: Ingredient = this.addition
         val var18: Ingredient = this.special
         val var10005: Boolean = this.selectable
         val var10006: Int = this.color
         val var10007: Int = this.time
         val var10008: Int = this.count
         val var10009: Item = this.resultItem
         var13 = var14.create(var15, var16, var17, var18, var10005, var10006, var10007, var10008, var10009)
      }

      recipeOutput.accept(id, var13, builder.build(id.withPrefix("recipes/${RecipeCategory.MISC.getFolderName()}/")))
   }

   private fun ensureValid(id: ResourceLocation?) {
      if (this.criteria.isEmpty()) {
         throw IllegalStateException(("No way of obtaining recipe $id").toString())
      }
   }

   public fun base(ingredient: Ingredient): ResearchingRecipeBuilder {
      this.base = ingredient
      return this
   }

   public fun base(item: ItemLike): ResearchingRecipeBuilder {
      val var10001: Ingredient = Ingredient.of(arrayOf(item))
      return this.base(var10001)
   }

   public fun base(tag: TagKey<Item>): ResearchingRecipeBuilder {
      val var10001: Ingredient = Ingredient.of(tag)
      return this.base(var10001)
   }

   public fun addition(ingredient: Ingredient): ResearchingRecipeBuilder {
      this.addition = ingredient
      return this
   }

   public fun addition(item: ItemLike): ResearchingRecipeBuilder {
      val var10001: Ingredient = Ingredient.of(arrayOf(item))
      return this.addition(var10001)
   }

   public fun addition(tag: TagKey<Item>): ResearchingRecipeBuilder {
      val var10001: Ingredient = Ingredient.of(tag)
      return this.addition(var10001)
   }

   public fun special(ingredient: Ingredient): ResearchingRecipeBuilder {
      this.special = ingredient
      return this
   }

   public fun special(item: ItemLike): ResearchingRecipeBuilder {
      val var10001: Ingredient = Ingredient.of(arrayOf(item))
      return this.special(var10001)
   }

   public fun special(tag: TagKey<Item>): ResearchingRecipeBuilder {
      val var10001: Ingredient = Ingredient.of(tag)
      return this.special(var10001)
   }

   public fun color(color: Int): ResearchingRecipeBuilder {
      this.color = RangesKt.coerceIn(color, 0, 4)
      return this
   }

   public fun time(time: Int): ResearchingRecipeBuilder {
      this.time = time
      return this
   }

   public fun selectable(): ResearchingRecipeBuilder {
      this.selectable = true
      return this
   }

   public companion object {
      @JvmOverloads
      public fun item(result: Item, count: Int = 1, input: ItemLike): ResearchingRecipeBuilder {
         val var10005: Ingredient = Ingredient.of(arrayOf(input))
         return ResearchingRecipeBuilder(result, null, count, var10005, 2, null)
      }

      @JvmOverloads
      public fun item(result: Item, count: Int = 1, input: TagKey<Item>): ResearchingRecipeBuilder {
         val var10005: Ingredient = Ingredient.of(input)
         return ResearchingRecipeBuilder(result, null, count, var10005, 2, null)
      }

      @JvmOverloads
      public fun tag(resultTag: TagKey<Item>, count: Int = 1, input: ItemLike): ResearchingRecipeBuilder {
         val var10005: Ingredient = Ingredient.of(arrayOf(input))
         return ResearchingRecipeBuilder(null, resultTag, count, var10005, 1, null)
      }

      @JvmOverloads
      public fun tag(resultTag: TagKey<Item>, count: Int = 1, input: TagKey<Item>): ResearchingRecipeBuilder {
         val var10005: Ingredient = Ingredient.of(input)
         return ResearchingRecipeBuilder(null, resultTag, count, var10005, 1, null)
      }

      @JvmOverloads
      fun item(result: Item, input: ItemLike): ResearchingRecipeBuilder {
         item$default(this, result, 0, input, 2, null)
      }

      @JvmOverloads
      fun item(result: Item, input: TagKey<Item>): ResearchingRecipeBuilder {
         item$default(this, result, 0, input, 2, null)
      }

      @JvmOverloads
      fun tag(resultTag: TagKey<Item>, input: ItemLike): ResearchingRecipeBuilder {
         tag$default(this, resultTag, 0, input, 2, null)
      }

      @JvmOverloads
      fun tag(resultTag: TagKey<Item>, input: TagKey<Item>): ResearchingRecipeBuilder {
         tag$default(this, resultTag, 0, input, 2, null)
      }
   }
}
