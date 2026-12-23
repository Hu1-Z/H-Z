@file:SourceDebugExtension(["SMAP\nAmmoBoxItem.kt\nKotlin\n*S Kotlin\n*F\n+ 1 AmmoBoxItem.kt\ncom/atsuishio/superbwarfare/item/ammo/AmmoBoxItemKt\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 4 _Maps.kt\nkotlin/collections/MapsKt___MapsKt\n*L\n1#1,226:1\n1617#2,9:227\n1869#2:236\n1870#2:238\n1626#2:239\n1#3:237\n216#4,2:240\n*S KotlinDebug\n*F\n+ 1 AmmoBoxItem.kt\ncom/atsuishio/superbwarfare/item/ammo/AmmoBoxItemKt\n*L\n32#1:227,9\n32#1:236\n32#1:238\n32#1:239\n32#1:237\n45#1:240,2\n*E\n"])

package com.atsuishio.superbwarfare.item.ammo

import com.atsuishio.superbwarfare.data.gun.Ammo
import com.atsuishio.superbwarfare.init.ModDataComponents
import com.atsuishio.superbwarfare.item.ammo.AmmoBoxItem.AmmoBoxData
import java.util.ArrayList
import java.util.function.Supplier
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.component.DataComponentType

public final var ammoBoxData: AmmoBoxData
   public final get() {
      var var10000: AmmoBoxInfo = `$this$ammoBoxData`.get(ModDataComponents.AMMO_BOX_INFO as Supplier) as AmmoBoxInfo
      if (var10000 == null) {
         var10000 = AmmoBoxInfo("All", false)
      }

      val `$this$mapNotNullTo$iv$iv`: java.lang.Iterable = AmmoBoxItemKt.EntriesMappings.entries$0 as java.lang.Iterable
      val `destination$iv$iv`: java.util.Collection = ArrayList()

      for (`element$iv$iv$iv` in `$this$mapNotNullTo$iv$iv`) {
         val var19: Int = `$this$ammoBoxData`.get((`element$iv$iv$iv` as Ammo).dataComponent.get() as DataComponentType) as Int
         val var20: Any = if (var19 != null) TuplesKt.to(`element$iv$iv$iv` as Ammo, var19) else null
         if (var20 != null) {
            `destination$iv$iv`.add(var20)
         }
      }

      return AmmoBoxItem.AmmoBoxData(Ammo.getType(var10000.type), var10000.isDrop, MapsKt.toMap(`destination$iv$iv` as java.util.List))
   }

   public final set(value) {
      if (!(value == `$this$ammoBoxData`)) {
         var var11: java.lang.String
         var var10000: AmmoBoxInfo
         run label30@{
            var10000 = AmmoBoxInfo
            val var10002: Ammo = value.type
            if (var10002 != null) {
               var11 = var10002.toString()
               if (var11 != null) {
                  return@label30
               }
            }

            var11 = "All"
         }

         var10000./* $VF: Unable to resugar constructor */<init>(var11, value.isDrop)
         `$this$ammoBoxData`.set(ModDataComponents.AMMO_BOX_INFO as Supplier, var10000)

         for (`element$iv` in value.storedAmmo.entrySet()) {
            (`element$iv`.getKey() as Ammo).set(`$this$ammoBoxData`, (`element$iv`.getValue() as java.lang.Number).intValue())
         }
      }
   }

