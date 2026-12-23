package com.atsuishio.superbwarfare.recipe.vehicle

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.data.DeserializeFromString
import com.google.gson.annotations.SerializedName
import com.mojang.datafixers.kinds.App
import com.mojang.datafixers.kinds.Applicative
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance
import java.util.regex.Matcher
import java.util.regex.Pattern
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import net.minecraft.world.item.crafting.Ingredient
import org.jetbrains.annotations.NotNull

public class VehicleAssemblingIngredient : DeserializeFromString {
   @SerializedName("ingredient")
   @NotNull
   public final var ingredientString: String = ""

   @SerializedName("count")
   @JvmField
   public final var count: Int = 1
      private set

   public final var ingredientObject: Ingredient?
      internal set


   public constructor(ingredientString: String, count: Int)  {
      this.ingredientString = ingredientString
      this.count = count
   }

   public final val ingredient: Ingredient
      public final get() {
         if (this.ingredientObject == null) {
            this.deserializeFromString(this.ingredientString)
         }

         val var10000: Ingredient = this.ingredientObject
         return var10000
      }


   public override fun deserializeFromString(str: String) {
      this.ingredientString = str
      val var10000: Matcher = INGREDIENT_PATTERN.matcher(str)
      if (!var10000.matches()) {
         Mod.LOGGER.warn("invalid vehicle assembling ingredient: {}", str)
         this.ingredientObject = Ingredient.EMPTY
      } else {
         val countString: java.lang.String = var10000.group("count")
         if (countString.length() != 0) {
            this.count = Math.max(1, Integer.parseInt(countString))
         }

         val id: java.lang.String = var10000.group("id")
         this.ingredientObject = if (var10000.group("prefix") == "#")
            Ingredient.of(TagKey.create(Registries.ITEM, ResourceLocation.parse(id)))
            else
            Ingredient.of(arrayOf(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id))))
         }
   }

   @JvmStatic
   fun {
      val var10000: Codec = RecordCodecBuilder.mapCodec({ builder: Instance ->
         builder.group(Codec.STRING.fieldOf("ingredient").forGetter({ it: VehicleAssemblingIngredient ->
            it.ingredientString
         }) as App, Codec.INT.fieldOf("count").forGetter({ it: VehicleAssemblingIngredient ->
            it.count
         }) as App).apply(builder as Applicative, com/atsuishio/superbwarfare/recipe/vehicle/VehicleAssemblingIngredient##Lambda_2_247())
      }).codec()
      CODEC = var10000
      val var0: StreamCodec = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, { it: VehicleAssemblingIngredient ->
         it.ingredientString
      }, ByteBufCodecs.VAR_INT, { it: VehicleAssemblingIngredient ->
         it.count
      }, com/atsuishio/superbwarfare/recipe/vehicle/VehicleAssemblingIngredient##Lambda_2_247())
      STREAM_CODEC = var0
      val var1: Pattern = Pattern.compile("^(?<count>(\\d+)?)\\s*(x\\s*)?(?<prefix>#?)(?<id>\\w+:\\S+)$")
      INGREDIENT_PATTERN = var1
   }

   public companion object {
      public final val CODEC: Codec<VehicleAssemblingIngredient>
      public final val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, VehicleAssemblingIngredient>
      private final val INGREDIENT_PATTERN: Pattern
   }
}
