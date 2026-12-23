package com.atsuishio.superbwarfare.init

import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.Holder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.ai.attributes.Attribute
import net.minecraft.world.entity.ai.attributes.RangedAttribute
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import org.jetbrains.annotations.NotNull

@EventBusSubscriber
@SourceDebugExtension(["SMAP\nModAttributes.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ModAttributes.kt\ncom/atsuishio/superbwarfare/init/ModAttributes\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,34:1\n1869#2,2:35\n*S KotlinDebug\n*F\n+ 1 ModAttributes.kt\ncom/atsuishio/superbwarfare/init/ModAttributes\n*L\n32#1:35,2\n*E\n"])
public object ModAttributes {
   public final val ATTRIBUTES: DeferredRegister<Attribute>

   @JvmField
   @NotNull
   public final val BULLET_RESISTANCE: DeferredHolder<Attribute, out Attribute>

   @SubscribeEvent
   public fun addAttributes(event: EntityAttributeModificationEvent) {
      val var10000: java.util.List = event.getTypes()

      for (`element$iv` in var10000) {
         event.add(`element$iv` as EntityType, BULLET_RESISTANCE as Holder)
      }
   }

   @JvmStatic
   fun {
      val var10000: DeferredRegister = DeferredRegister.create(BuiltInRegistries.ATTRIBUTE, "superbwarfare")
      ATTRIBUTES = var10000
      val var0: DeferredHolder = ATTRIBUTES.register("bullet_resistance", { 
         RangedAttribute("attribute.superbwarfare.bullet_resistance", 0.0, 0.0, 1.0).setSyncable(true)
      })
      BULLET_RESISTANCE = var0
   }
}
