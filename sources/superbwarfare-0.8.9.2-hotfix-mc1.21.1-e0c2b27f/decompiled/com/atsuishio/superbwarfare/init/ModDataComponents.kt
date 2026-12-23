package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.item.ammo.AmmoBoxInfo
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem.Parameters
import com.mojang.datafixers.kinds.App
import com.mojang.datafixers.kinds.Applicative
import com.mojang.datafixers.util.Pair
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance
import java.util.function.UnaryOperator
import kotlin.jvm.functions.Function1
import net.minecraft.core.BlockPos
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.component.DataComponentType.Builder
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import net.neoforged.neoforge.registries.DeferredRegister.DataComponents
import org.jetbrains.annotations.NotNull

public object ModDataComponents {
   @JvmField
   @NotNull
   public final val DATA_COMPONENT_TYPES: DeferredRegister<DataComponentType<*>>

   @JvmField
   @NotNull
   public final val FIRING_PARAMETERS: DeferredHolder<DataComponentType<*>, DataComponentType<Parameters>> =
      INSTANCE.register("firing_parameters", { it: Builder ->
         it.persistent(RecordCodecBuilder.create({ instance: Instance ->
            instance.group(BlockPos.CODEC.fieldOf("pos").forGetter({ p0: FiringParametersItem.Parameters ->
               (`$tmp0` as Function1)(p0) as BlockPos
            }) as App, Codec.INT.fieldOf("radius").forGetter({ p0: FiringParametersItem.Parameters ->
               (`$tmp0` as Function1)(p0) as Int
            }) as App, Codec.BOOL.fieldOf("is_depressed").forGetter({ p0: FiringParametersItem.Parameters ->
               (`$tmp0` as Function1)(p0) as java.lang.Boolean
            }) as App).apply(instance as Applicative, com/atsuishio/superbwarfare/init/ModDataComponents##Lambda_6_234())
         }))
      })

   @JvmField
   @NotNull
   public final val ENERGY: DeferredHolder<DataComponentType<*>, DataComponentType<Int>> = INSTANCE.register("energy", { it: Builder ->
      it.persistent(Codec.INT as Codec)
   })

   @JvmField
   @NotNull
   public final val TRANSCRIPT_SCORE: DeferredHolder<DataComponentType<*>, DataComponentType<List<Pair<Int, Double>>>> =
      INSTANCE.register("transcript_score", { it: Builder ->
         it.persistent(Codec.pair(Codec.INT.fieldOf("score").codec(), Codec.DOUBLE.fieldOf("distance").codec()).listOf())
      })

   @JvmField
   @NotNull
   public final val AMMO_BOX_INFO: DeferredHolder<DataComponentType<*>, DataComponentType<AmmoBoxInfo>> = INSTANCE.register("ammo_box_info", { it: Builder ->
      it.persistent(AmmoBoxInfo.Companion.CODEC)
   })

   @JvmField
   @NotNull
   public final val DOG_TAG_IMAGE: DeferredHolder<DataComponentType<*>, DataComponentType<List<List<Short>>>> =
      INSTANCE.register("dog_tag_image", { it: Builder ->
         it.persistent(Codec.SHORT.listOf().listOf())
      })

   private fun <T> register(name: String, builderOperator: UnaryOperator<Builder<T>>): DeferredHolder<DataComponentType<*>, DataComponentType<T>> {
      val var10000: DeferredHolder = DATA_COMPONENT_TYPES.register(name, { it: ResourceLocation ->
         `$builderOperator`.apply(DataComponentType.builder()).build()
      })
      return var10000
   }

   public fun register(eventBus: IEventBus) {
      for (type in ModDataComponents.EntriesMappings.entries$0) {
         type.dataComponent = this.register("ammo_${type.name}", { it: Builder ->
            it.persistent(Codec.INT as Codec)
         })
      }

      DATA_COMPONENT_TYPES.register(eventBus)
   }

   @JvmStatic
   fun {
      val var10000: DataComponents = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, "superbwarfare")
      DATA_COMPONENT_TYPES = var10000 as DeferredRegister<DataComponentType<?>>
   }
}
