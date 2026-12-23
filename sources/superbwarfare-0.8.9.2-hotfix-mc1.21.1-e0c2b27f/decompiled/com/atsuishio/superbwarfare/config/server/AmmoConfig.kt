package com.atsuishio.superbwarfare.config.server

import com.atsuishio.superbwarfare.data.gun.Ammo
import java.util.LinkedHashMap
import kotlin.jvm.internal.SourceDebugExtension
import net.neoforged.neoforge.common.ModConfigSpec.Builder
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue
import net.neoforged.neoforge.common.ModConfigSpec.IntValue

@SourceDebugExtension(["SMAP\nAmmoConfig.kt\nKotlin\n*S Kotlin\n*F\n+ 1 AmmoConfig.kt\ncom/atsuishio/superbwarfare/config/server/AmmoConfig\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 ServerConfig.kt\ncom/atsuishio/superbwarfare/config/ServerConfigKt\n*L\n1#1,37:1\n1285#2,2:38\n1299#2,2:40\n1302#2:43\n1285#2,2:44\n1299#2,2:46\n1302#2:49\n8#3:42\n8#3:48\n*S KotlinDebug\n*F\n+ 1 AmmoConfig.kt\ncom/atsuishio/superbwarfare/config/server/AmmoConfig\n*L\n16#1:38,2\n16#1:40,2\n16#1:43\n24#1:44,2\n24#1:46,2\n24#1:49\n17#1:42\n25#1:48\n*E\n"])
public object AmmoConfig {
   public final val AMMO_LIMIT: Map<Ammo, IntValue>
   public final val AMMO_BOX_LIMIT: Map<Ammo, IntValue>

   @JvmStatic
   fun {
      SERVER_CONFIG_BUILDER.push("ammo")
      var `$this$associateWith$iv`: java.lang.Iterable = AmmoConfig.EntriesMappings.entries$0 as java.lang.Iterable
      var `destination$iv$iv`: java.util.Map = LinkedHashMap(
         RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(AmmoConfig.EntriesMappings.entries$0 as java.lang.Iterable, 10)), 16)
      )

      for (`element$iv$iv` in `$this$associateWith$iv`) {
         val it: Ammo = `element$iv$iv` as Ammo
         val `$this$AMMO_BOX_LIMIT_u24lambda_u243_u24lambda_u242`: Builder = SERVER_CONFIG_BUILDER
         `$this$AMMO_BOX_LIMIT_u24lambda_u243_u24lambda_u242`.comment("The max ammo limit of ${it.serializationName}")
         `$this$AMMO_BOX_LIMIT_u24lambda_u243_u24lambda_u242`.comment("玩家身上能存储的最大弹药数量")
         val var10000: IntValue = `$this$AMMO_BOX_LIMIT_u24lambda_u243_u24lambda_u242`.defineInRange(
            "${it.name}_ammo_limit", Integer.MAX_VALUE, 0, Integer.MAX_VALUE
         )
         `destination$iv$iv`.put(`element$iv$iv`, (var10000 as ConfigValue) as IntValue)
      }

      AMMO_LIMIT = `destination$iv$iv`
      `$this$associateWith$iv` = AmmoConfig.EntriesMappings.entries$0 as java.lang.Iterable
      `destination$iv$iv` = LinkedHashMap(
         RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(AmmoConfig.EntriesMappings.entries$0 as java.lang.Iterable, 10)), 16)
      )

      for (var23 in `$this$associateWith$iv`) {
         val var24: Ammo = var23 as Ammo
         val var27: Builder = SERVER_CONFIG_BUILDER
         var27.comment("The max ammo limit for ammo boxes of ${var24.serializationName}")
         var27.comment("弹药箱能存储的最大弹药数量")
         val var32: IntValue = var27.defineInRange("${var24.name}_ammo_box_limit", Integer.MAX_VALUE, 0, Integer.MAX_VALUE)
         `destination$iv$iv`.put(var23, (var32 as ConfigValue) as IntValue)
      }

      AMMO_BOX_LIMIT = `destination$iv$iv`
      SERVER_CONFIG_BUILDER.pop()
   }
}
