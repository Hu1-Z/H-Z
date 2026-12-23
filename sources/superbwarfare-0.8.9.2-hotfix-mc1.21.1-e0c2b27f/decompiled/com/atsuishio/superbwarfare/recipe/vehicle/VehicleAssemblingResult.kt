package com.atsuishio.superbwarfare.recipe.vehicle

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.item.container.ContainerBlockItem
import com.atsuishio.superbwarfare.tools.TagDataParser
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import com.mojang.datafixers.kinds.App
import com.mojang.datafixers.kinds.Applicative
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance
import net.minecraft.core.RegistryAccess
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import org.jetbrains.annotations.NotNull
import org.jetbrains.annotations.Nullable

public class VehicleAssemblingResult {
   @SerializedName("item")
   @JvmField
   @NotNull
   public final var itemString: String = ""
      private set

   @SerializedName("entity")
   @JvmField
   @NotNull
   public final var entityTypeString: String = ""
      private set

   @SerializedName("count")
   @JvmField
   public final var count: Int = 1
      private set

   @SerializedName("nbt")
   @JvmField
   @Nullable
   public final var nbt: JsonObject?
      private set

   public final var result: ItemStack?
      public final get() {
         return this.result
      }

      internal set


   public constructor(itemString: String, entityTypeString: String, count: Int)  {
      this.itemString = itemString
      this.entityTypeString = entityTypeString
      this.count = count
   }

   public fun getResult(): ItemStack {
      if (this.result != null) {
         val var6: ItemStack = this.result
         return var6
      } else {
         if (this.entityTypeString.length() != 0) {
            val location: EntityType = EntityType.byString(this.entityTypeString).orElse(null) as EntityType
            if (location == null) {
               Mod.LOGGER.warn("invalid entity type: {}", this.entityTypeString)
               this.result = ItemStack.EMPTY
            } else {
               this.result = ContainerBlockItem.Companion.createInstance(location).copyWithCount(this.count)
            }
         } else if (this.itemString.length() != 0) {
            val var4: ResourceLocation = ResourceLocation.parse(this.itemString)
            val var10000: Any = BuiltInRegistries.ITEM.get(var4)
            val item: Item = var10000 as Item
            if (this.nbt != null) {
               val tag: CompoundTag = TagDataParser.parseObject$default(this.nbt, null, 2, null)
               tag.putString("id", var4.toString())
               tag.putInt("count", 1)
               ItemStack.parse(RegistryAccess.EMPTY as Provider, tag as Tag).ifPresent({ p0: Any ->
                  `$tmp0`(p0)
               })
            } else {
               this.result = ItemStack(item as ItemLike, this.count)
            }
         } else {
            this.result = ItemStack.EMPTY
         }

         val var5: ItemStack = this.result
         return var5
      }
   }

   @JvmStatic
   fun {
      val var10000: Codec = RecordCodecBuilder.mapCodec(
            { builder: Instance ->
               builder.group(
                     Codec.STRING
                        .optionalFieldOf("item", BuiltInRegistries.ITEM.getKey(ModItems.CONTAINER.value()).toString())
                        .forGetter({ it: VehicleAssemblingResult ->
                           it.itemString
                        }) as App,
                     Codec.STRING.optionalFieldOf("entity", "").forGetter({ it: VehicleAssemblingResult ->
                        it.entityTypeString
                     }) as App,
                     Codec.INT.optionalFieldOf("count", 1).forGetter({ it: VehicleAssemblingResult ->
                        it.count
                     }) as App
                  )
                  .apply(builder as Applicative, com/atsuishio/superbwarfare/recipe/vehicle/VehicleAssemblingResult##Lambda_5_320())
               }
         )
         .codec()
         CODEC = var10000
      val var0: StreamCodec = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, { it: VehicleAssemblingResult ->
         it.itemString
      }, ByteBufCodecs.STRING_UTF8, { it: VehicleAssemblingResult ->
         it.entityTypeString
      }, ByteBufCodecs.VAR_INT, { it: VehicleAssemblingResult ->
         it.count
      }, com/atsuishio/superbwarfare/recipe/vehicle/VehicleAssemblingResult##Lambda_5_320())
      STREAM_CODEC = var0
   }

   public companion object {
      public final val CODEC: Codec<VehicleAssemblingResult>
      public final val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, VehicleAssemblingResult>
   }
}
