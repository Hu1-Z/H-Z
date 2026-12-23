package com.atsuishio.superbwarfare.recipe.vehicle

import com.mojang.datafixers.kinds.App
import com.mojang.datafixers.kinds.Applicative
import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.crafting.RecipeSerializer

public object VehicleAssemblingRecipeSerializer : RecipeSerializer<VehicleAssemblingRecipe> {
   public final val CODEC: MapCodec<VehicleAssemblingRecipe>
   public final val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, VehicleAssemblingRecipe>

   public open fun codec(): MapCodec<VehicleAssemblingRecipe> {
      return CODEC
   }

   public open fun streamCodec(): StreamCodec<RegistryFriendlyByteBuf, VehicleAssemblingRecipe> {
      return STREAM_CODEC
   }

   @JvmStatic
   fun {
      val var10000: MapCodec = RecordCodecBuilder.mapCodec({ builder: Instance ->
         builder.group(Codec.STRING.listOf().fieldOf("inputs").flatXmap({ p0: Any ->
            `$tmp0`(p0) as DataResult
         }, { p0: Any ->
            `$tmp0`(p0) as DataResult
         }).forGetter({ it: VehicleAssemblingRecipe ->
            it.inputs
         }) as App, Codec.STRING.flatXmap({ p0: Any ->
            `$tmp0`(p0) as DataResult
         }, { p0: Any ->
            `$tmp0`(p0) as DataResult
         }).fieldOf("category").orElse(VehicleAssemblingRecipe.Category.LAND).forGetter({ it: VehicleAssemblingRecipe ->
            it.category
         }) as App, VehicleAssemblingResult.Companion.CODEC.fieldOf("result").forGetter({ it: VehicleAssemblingRecipe ->
            it.result
         }) as App).apply(builder as Applicative, com/atsuishio/superbwarfare/recipe/vehicle/VehicleAssemblingRecipeSerializer##Lambda_16_316())
      })
      CODEC = var10000
      val var0: StreamCodec = StreamCodec.composite(
         VehicleAssemblingIngredient.Companion.STREAM_CODEC.apply(ByteBufCodecs.list()), { it: VehicleAssemblingRecipe ->
            it.inputs
         }, ByteBufCodecs.STRING_UTF8, { it: VehicleAssemblingRecipe ->
            it.category.toString()
         }, VehicleAssemblingResult.Companion.STREAM_CODEC, { it: VehicleAssemblingRecipe ->
            it.result
         }, com/atsuishio/superbwarfare/recipe/vehicle/VehicleAssemblingRecipeSerializer##Lambda_21_316()
      )
      STREAM_CODEC = var0
   }
}
