package com.atsuishio.superbwarfare.recipe

import com.atsuishio.superbwarfare.init.ModRecipes
import com.atsuishio.superbwarfare.recipe.ResearchingRecipe.Serializer##Lambda_10_338
import com.atsuishio.superbwarfare.recipe.ResearchingRecipe.Serializer##Lambda_11_345
import com.atsuishio.superbwarfare.recipe.ResearchingRecipe.Serializer##Lambda_8_305
import com.atsuishio.superbwarfare.tools.TagDataParser
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import com.mojang.datafixers.kinds.App
import com.mojang.datafixers.kinds.Applicative
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance
import java.util.ArrayList
import java.util.Optional
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.jvm.optionals.OptionalsKt
import kotlin.random.Random
import net.minecraft.core.RegistryAccess
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.ItemTags
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.neoforged.neoforge.items.wrapper.RecipeWrapper
import org.jetbrains.annotations.NotNull
import org.jetbrains.annotations.Nullable

public class ResearchingRecipe(input: Ingredient,
      base: Ingredient,
      addition: Ingredient,
      special: Ingredient,
      selectable: Boolean,
      color: Int,
      time: Int,
      result: com.atsuishio.superbwarfare.recipe.ResearchingRecipe.Result
   ) :
   Recipe<RecipeWrapper> {
   public final val input: Ingredient
   public final val base: Ingredient
   public final val addition: Ingredient
   public final val special: Ingredient
   public final val selectable: Boolean
   public final val color: Int
   public final val time: Int
   public final val result: com.atsuishio.superbwarfare.recipe.ResearchingRecipe.Result

   init {
      this.input = input
      this.base = base
      this.addition = addition
      this.special = special
      this.selectable = selectable
      this.color = color
      this.time = time
      this.result = result
   }

   public open fun matches(container: RecipeWrapper, level: Level): Boolean {
      return container.size() >= 4
         && this.input.test(container.getItem(0))
         && this.base.test(container.getItem(1))
         && this.addition.test(container.getItem(2))
         && this.special.test(container.getItem(3))
      }

   public open fun assemble(input: RecipeWrapper, registries: Provider): ItemStack {
      val var10000: ItemStack = this.result.getResult().copy()
      return var10000
   }

   public open fun isSpecial(): Boolean {
      return true
   }

   public open fun canCraftInDimensions(pWidth: Int, pHeight: Int): Boolean {
      return true
   }

   public open fun getResultItem(registries: Provider): ItemStack {
      val var10000: ItemStack = this.result.getResult().copy()
      return var10000
   }

   public open fun getSerializer(): RecipeSerializer<*> {
      val var10000: Any = ModRecipes.RESEARCHING_SERIALIZER.get()
      return var10000 as RecipeSerializer<*>
   }

   public open fun getType(): RecipeType<*> {
      val var10000: Any = ModRecipes.RESEARCHING_TYPE.get()
      return var10000 as RecipeType<*>
   }

   public companion object {
      public fun create(
         input: Ingredient,
         base: Ingredient,
         addition: Ingredient,
         special: Ingredient,
         selectable: Boolean,
         color: Int,
         time: Int,
         count: Int,
         result: Item
      ): ResearchingRecipe {
         val var10011: java.lang.String = BuiltInRegistries.ITEM.getKey(result).toString()
         return ResearchingRecipe(input, base, addition, special, selectable, color, time, ResearchingRecipe.Result(var10011, null, count, null, 10, null))
      }

      public fun create(
         input: Ingredient,
         base: Ingredient,
         addition: Ingredient,
         special: Ingredient,
         selectable: Boolean,
         color: Int,
         time: Int,
         count: Int,
         tag: TagKey<Item>
      ): ResearchingRecipe {
         val var10012: java.lang.String = tag.location().toString()
         return ResearchingRecipe(input, base, addition, special, selectable, color, time, ResearchingRecipe.Result(null, var10012, count, null, 9, null))
      }
   }

   @SourceDebugExtension(["SMAP\nResearchingRecipe.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ResearchingRecipe.kt\ncom/atsuishio/superbwarfare/recipe/ResearchingRecipe$Result\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,271:1\n1869#2,2:272\n1011#2,2:274\n1563#2:276\n1634#2,3:277\n*S KotlinDebug\n*F\n+ 1 ResearchingRecipe.kt\ncom/atsuishio/superbwarfare/recipe/ResearchingRecipe$Result\n*L\n179#1:272,2\n180#1:274,2\n176#1:276\n176#1:277,3\n*E\n"])
   public class Result(item: String = "", tag: String = "", count: Int = 1, nbt: JsonObject? = null) {
      @SerializedName("item")
      @NotNull
      public final var item: String

      @SerializedName("tag")
      @NotNull
      public final var tag: String

      @SerializedName("count")
      public final var count: Int

      @SerializedName("nbt")
      @Nullable
      public final var nbt: JsonObject?

      public final var resultStack: ItemStack?
         internal set

      public final var list: MutableList<Item>?
         internal set

      init {
         this.item = item
         this.tag = tag
         this.count = count
         this.nbt = nbt
      }

      public fun getResult(): ItemStack {
         if (this.resultStack != null) {
            val var5: ItemStack = this.resultStack
            return var5
         } else {
            if (this.item.length() != 0) {
               val var10000: Any = BuiltInRegistries.ITEM.get(ResourceLocation.parse(this.item))
               val item: Item = var10000 as Item
               if (this.nbt != null) {
                  val tag: CompoundTag = TagDataParser.parseObject$default(this.nbt, null, 2, null)
                  val tmp: CompoundTag = CompoundTag()
                  tmp.put("components", tag as Tag)
                  tmp.putString("id", this.item)
                  tmp.putInt("count", this.count)
                  this.resultStack = ItemStack.parseOptional(RegistryAccess.EMPTY as Provider, tmp)
               } else {
                  this.resultStack = ItemStack(item as ItemLike, this.count)
               }
            } else if (!this.getResultList().isEmpty()) {
               this.resultStack = ItemStack(CollectionsKt.random(this.getResultList(), Random.Default as Random) as ItemLike, this.count)
            } else {
               this.resultStack = ItemStack.EMPTY
            }

            val var4: ItemStack = this.resultStack
            return var4
         }
      }

      public fun getResultList(): MutableList<Item> {
         if (this.list != null) {
            var var10000: java.util.List = this.list
            if (!var10000.isEmpty()) {
               var10000 = this.list
               return var10000
            }
         }

         if (this.tag.length() == 0) {
            return ArrayList<>()
         } else {
            val var12: Optional = BuiltInRegistries.ITEM.getTag(ItemTags.create(ResourceLocation.parse(this.tag))).map({ p0: Any ->
               `$tmp0`(p0) as java.util.List
            })
            val var13: java.util.List = OptionalsKt.getOrNull(var12) as java.util.List
            if (var13 == null) {
               return ArrayList<>()
            } else {
               val list: java.util.List = ArrayList()

               for (`element$iv` in var13) {
                  val it: Item = `element$iv` as Item
                  list.add(it)
               }

               if (list.size() > 1) {
                  CollectionsKt.sortWith(list, ResearchingRecipe$Result$getResultList$$inlined$sortBy$1())
               }

               this.list = list
               val var14: java.util.List = this.list
               return var14
            }
         }
      }

      public fun getItemByIndex(index: Int): ItemStack {
         return if (this.isRandom() && this.getResultList().size() > index)
            ItemStack(this.getResultList().get(index) as ItemLike, this.count)
            else
            this.getResult()
         }

      public fun isRandom(): Boolean {
         return this.tag.length() > 0
      }

      public fun rollItem(): ItemStack {
         return if (this.isRandom() && !this.getResultList().isEmpty())
            ItemStack(CollectionsKt.random(this.getResultList(), Random.Default as Random) as ItemLike, this.count)
            else
            this.getResult()
         }

      fun Result() {
         this(null, null, 0, null, 15, null)
      }

      @JvmStatic
      fun {
         val var10000: Codec = RecordCodecBuilder.mapCodec({ builder: Instance ->
            builder.group(Codec.STRING.optionalFieldOf("item", "").forGetter({ it: ResearchingRecipe.Result ->
               it.item
            }) as App, Codec.STRING.optionalFieldOf("tag", "").forGetter({ it: ResearchingRecipe.Result ->
               it.tag
            }) as App, Codec.INT.optionalFieldOf("count", 1).forGetter({ it: ResearchingRecipe.Result ->
               it.count
            }) as App).apply(builder as Applicative, { p0: java.lang.String, p1: java.lang.String, p2: Int ->
               ResearchingRecipe.Result(p0, p1, p2, null, 8, null)
            })
         }).codec()
         CODEC = var10000
         val var0: StreamCodec = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, { r: ResearchingRecipe.Result ->
            r.item
         }, ByteBufCodecs.STRING_UTF8, { r: ResearchingRecipe.Result ->
            r.tag
         }, ByteBufCodecs.VAR_INT, { r: ResearchingRecipe.Result ->
            r.count
         }, { p0: java.lang.String, p1: java.lang.String, p2: Int ->
            ResearchingRecipe.Result(p0, p1, p2, null, 8, null)
         })
         STREAM_CODEC = var0
      }

      public companion object {
         public final val CODEC: Codec<com.atsuishio.superbwarfare.recipe.ResearchingRecipe.Result>
         public final val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, com.atsuishio.superbwarfare.recipe.ResearchingRecipe.Result>
      }
   }

   public object Serializer : RecipeSerializer<ResearchingRecipe> {
      public final val CODEC: MapCodec<ResearchingRecipe>
      public final val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, ResearchingRecipe>

      public fun fromNetwork(buffer: RegistryFriendlyByteBuf): ResearchingRecipe {
         val input: Ingredient = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer) as Ingredient
         val base: Ingredient = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer) as Ingredient
         val addition: Ingredient = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer) as Ingredient
         val special: Ingredient = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer) as Ingredient
         val selectable: Boolean = buffer.readBoolean()
         val color: Int = buffer.readInt()
         val time: Int = buffer.readInt()
         val res: ResearchingRecipe.Result = ResearchingRecipe.Result(null, null, 0, null, 15, null)
         if (buffer.readBoolean()) {
            val var10001: java.lang.String = buffer.readUtf()
            res.tag = var10001
         } else {
            res.resultStack = ItemStack.STREAM_CODEC.decode(buffer) as ItemStack
         }

         return ResearchingRecipe(input, base, addition, special, selectable, color, time, res)
      }

      public fun toNetwork(buffer: RegistryFriendlyByteBuf, recipe: ResearchingRecipe) {
         Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.input)
         Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.base)
         Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.addition)
         Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.special)
         buffer.writeBoolean(recipe.selectable)
         buffer.writeInt(recipe.color)
         buffer.writeInt(recipe.time)
         val res: ResearchingRecipe.Result = recipe.result
         val flag: Boolean = res.isRandom()
         buffer.writeBoolean(flag)
         if (flag) {
            buffer.writeUtf(res.tag)
         } else {
            ItemStack.STREAM_CODEC.encode(buffer, res.getResult())
         }
      }

      public open fun codec(): MapCodec<ResearchingRecipe> {
         return CODEC
      }

      public open fun streamCodec(): StreamCodec<RegistryFriendlyByteBuf, ResearchingRecipe> {
         return STREAM_CODEC
      }

      @JvmStatic
      fun {
         val var10000: MapCodec = RecordCodecBuilder.mapCodec({ builder: Instance ->
            builder.group(Ingredient.CODEC.fieldOf("input").forGetter({ it: ResearchingRecipe ->
               it.input
            }) as App, Ingredient.CODEC.optionalFieldOf("base", Ingredient.EMPTY).forGetter({ it: ResearchingRecipe ->
               it.base
            }) as App, Ingredient.CODEC.optionalFieldOf("addition", Ingredient.EMPTY).forGetter({ it: ResearchingRecipe ->
               it.addition
            }) as App, Ingredient.CODEC.optionalFieldOf("special", Ingredient.EMPTY).forGetter({ it: ResearchingRecipe ->
               it.special
            }) as App, Codec.BOOL.optionalFieldOf("selectable", false).forGetter({ it: ResearchingRecipe ->
               it.selectable
            }) as App, Codec.INT.optionalFieldOf("color", 0).forGetter({ it: ResearchingRecipe ->
               it.color
            }) as App, Codec.INT.optionalFieldOf("time", 1200).forGetter({ it: ResearchingRecipe ->
               it.time
            }) as App, ResearchingRecipe.Result.Companion.CODEC.fieldOf("result").forGetter({ it: ResearchingRecipe ->
               it.result
            }) as App).apply(builder as Applicative, Serializer##Lambda_8_305())
         })
         CODEC = var10000
         val var0: StreamCodec = StreamCodec.of(
            INSTANCE.com/atsuishio/superbwarfare/recipe/ResearchingRecipe$Serializer##Lambda_10_338(INSTANCE),
            INSTANCE.com/atsuishio/superbwarfare/recipe/ResearchingRecipe$Serializer##Lambda_11_345(INSTANCE)
         )
         STREAM_CODEC = var0
      }
   }
}
