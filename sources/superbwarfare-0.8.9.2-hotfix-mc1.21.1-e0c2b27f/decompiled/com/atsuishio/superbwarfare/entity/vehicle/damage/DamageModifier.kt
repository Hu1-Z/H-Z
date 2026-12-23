package com.atsuishio.superbwarfare.entity.vehicle.damage

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.tools.FormatTool
import java.util.ArrayList
import java.util.Locale
import java.util.function.Function
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.TagKey
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType

@SourceDebugExtension(["SMAP\nDamageModifier.kt\nKotlin\n*S Kotlin\n*F\n+ 1 DamageModifier.kt\ncom/atsuishio/superbwarfare/entity/vehicle/damage/DamageModifier\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,380:1\n774#2:381\n865#2,2:382\n*S KotlinDebug\n*F\n+ 1 DamageModifier.kt\ncom/atsuishio/superbwarfare/entity/vehicle/damage/DamageModifier\n*L\n244#1:381\n244#1:382,2\n*E\n"])
public class DamageModifier {
   private final val immuneList: MutableList<DamageModify> = ArrayList() as java.util.List
   private final val modifyList: MutableList<DamageModify> = ArrayList() as java.util.List
   private final val customList: MutableList<DamageModify> = ArrayList() as java.util.List

   public fun immuneTo(): DamageModifier {
      this.immuneList.add(DamageModify(DamageModify.ModifyType.IMMUNITY, 0.0F))
      return this
   }

   public fun immuneTo(sourceTagKey: TagKey<DamageType>): DamageModifier {
      this.immuneList.add(DamageModify(DamageModify.ModifyType.IMMUNITY, 0.0F, sourceTagKey))
      return this
   }

   public fun immuneTo(sourceKey: ResourceKey<DamageType>): DamageModifier {
      this.immuneList.add(DamageModify(DamageModify.ModifyType.IMMUNITY, 0.0F, sourceKey))
      return this
   }

   public fun immuneTo(condition: Function<DamageSource, Boolean>): DamageModifier {
      this.immuneList.add(DamageModify(DamageModify.ModifyType.IMMUNITY, 0.0F, condition))
      return this
   }

   public fun immuneTo(entityId: String): DamageModifier {
      this.immuneList.add(DamageModify(DamageModify.ModifyType.IMMUNITY, 0.0F, entityId))
      return this
   }

   public fun immuneTo(type: EntityType<*>): DamageModifier {
      val var10001: java.lang.String = EntityType.getKey(type).toString()
      return this.immuneTo(var10001)
   }

   public fun reduce(value: Float): DamageModifier {
      this.modifyList.add(DamageModify(DamageModify.ModifyType.REDUCE, value))
      return this
   }

   public fun reduce(value: Float, sourceTagKey: TagKey<DamageType>): DamageModifier {
      this.modifyList.add(DamageModify(DamageModify.ModifyType.REDUCE, value, sourceTagKey))
      return this
   }

   public fun reduce(value: Float, sourceKey: ResourceKey<DamageType>): DamageModifier {
      this.modifyList.add(DamageModify(DamageModify.ModifyType.REDUCE, value, sourceKey))
      return this
   }

   public fun reduce(value: Float, condition: Function<DamageSource, Boolean>): DamageModifier {
      this.modifyList.add(DamageModify(DamageModify.ModifyType.REDUCE, value, condition))
      return this
   }

   public fun reduce(value: Float, entityId: String): DamageModifier {
      this.modifyList.add(DamageModify(DamageModify.ModifyType.REDUCE, value, entityId))
      return this
   }

   public fun reduce(value: Float, type: EntityType<*>): DamageModifier {
      val var10002: java.lang.String = EntityType.getKey(type).toString()
      return this.reduce(value, var10002)
   }

   public fun multiply(value: Float): DamageModifier {
      this.modifyList.add(DamageModify(DamageModify.ModifyType.MULTIPLY, value))
      return this
   }

   public fun multiply(value: Float, sourceTagKey: TagKey<DamageType>): DamageModifier {
      this.modifyList.add(DamageModify(DamageModify.ModifyType.MULTIPLY, value, sourceTagKey))
      return this
   }

   public fun multiply(value: Float, sourceKey: ResourceKey<DamageType>): DamageModifier {
      this.modifyList.add(DamageModify(DamageModify.ModifyType.MULTIPLY, value, sourceKey))
      return this
   }

   public fun multiply(value: Float, condition: Function<DamageSource, Boolean>): DamageModifier {
      this.modifyList.add(DamageModify(DamageModify.ModifyType.MULTIPLY, value, condition))
      return this
   }

   public fun multiply(value: Float, entityId: String): DamageModifier {
      this.modifyList.add(DamageModify(DamageModify.ModifyType.MULTIPLY, value, entityId))
      return this
   }

   public fun multiply(value: Float, type: EntityType<*>): DamageModifier {
      val var10002: java.lang.String = EntityType.getKey(type).toString()
      return this.multiply(value, var10002)
   }

   public fun custom(damageModifyFunction: com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier.CustomDamageModifier): DamageModifier {
      val modifier: DamageModify = DamageModify()
      modifier.type = DamageModify.ModifyType.CUSTOM
      modifier.modifyFunction = damageModifyFunction
      this.customList.add(modifier)
      return this
   }

   public fun addAll(list: MutableList<DamageModify>): DamageModifier {
      for (damageModify in list) {
         val var10000: DamageModify.ModifyType = damageModify.type
         when (if (var10000 == null) -1 else DamageModifier.WhenMappings.$EnumSwitchMapping$0[var10000.ordinal()]) {
            1 -> {
               this.immuneList.add(damageModify)
               continue
            }
            2 -> {
               this.modifyList.add(damageModify)
               continue
            }
            3 -> {
               this.modifyList.add(damageModify)
               continue
            }
            4 -> {
               this.customList.add(damageModify)
               continue
            }
            else -> Mod.LOGGER.error("unknown modify type ${damageModify.type}")
         }
      }

      return this
   }

   public fun toList(): List<DamageModify> {
      val var1: java.util.List = CollectionsKt.createListBuilder()
      var1.addAll(this.immuneList)
      var1.addAll(this.modifyList)
      var1.addAll(this.customList)
      return CollectionsKt.build(var1)
   }

   public fun match(source: DamageSource): List<DamageModify> {
      val `$this$filterTo$iv$iv`: java.lang.Iterable = this.toList()
      val `destination$iv$iv`: java.util.Collection = ArrayList()

      for (`element$iv$iv` in `$this$filterTo$iv$iv`) {
         if ((`element$iv$iv` as DamageModify).match(source)) {
            `destination$iv$iv`.add(`element$iv$iv`)
         }
      }

      return `destination$iv$iv` as MutableList<DamageModify>
   }

   public fun matchResult(entity: Entity, source: DamageSource, damage: Float): MutableList<
         com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier.ModifyResult
      > {
      var damagex: Float = damage
      val matchList: java.util.List = this.match(source)
      val list: ArrayList = ArrayList()

      for (func in matchList) {
         damagex = func.compute(entity, source, damagex)
         list.add(DamageModifier.ModifyResult(func, damagex))
         if (damagex <= 0.0F) {
            return list
         }
      }

      for (var10 in this.customList) {
         damagex = var10.compute(entity, source, damagex)
         list.add(DamageModifier.ModifyResult(null, damagex))
         if (damagex <= 0.0F) {
            break
         }
      }

      return list
   }

   public fun compute(entity: Entity, source: DamageSource, damage: Float): Float {
      var damagex: Float = damage

      for (func in this.match(source)) {
         damagex = func.compute(entity, source, damagex)
         if (damagex <= 0.0F) {
            return 0.0F
         }
      }

      for (var9 in this.customList) {
         damagex = var9.compute(entity, source, damagex)
         if (damagex <= 0.0F) {
            return 0.0F
         }
      }

      return damagex
   }

   public companion object {
      public fun createDefaultModifier(): DamageModifier {
         var var10000: DamageModifier = DamageModifier()
         var var10001: EntityType = EntityType.POTION
         var10000 = var10000.immuneTo(var10001)
         var10001 = EntityType.AREA_EFFECT_CLOUD
         var10000 = var10000.immuneTo(var10001)
         val var9: ResourceKey = DamageTypes.FALL
         var10000 = var10000.immuneTo(var9)
         val var10: ResourceKey = DamageTypes.CACTUS
         var10000 = var10000.immuneTo(var10)
         val var11: ResourceKey = DamageTypes.DROWN
         var10000 = var10000.immuneTo(var11)
         val var12: ResourceKey = DamageTypes.DRAGON_BREATH
         var10000 = var10000.immuneTo(var12)
         val var13: ResourceKey = DamageTypes.WITHER
         var10000 = var10000.immuneTo(var13)
         val var14: ResourceKey = DamageTypes.WITHER_SKULL
         return var10000.immuneTo(var14)
      }
   }

   public fun interface CustomDamageModifier {
      public abstract fun compute(entity: Entity, source: DamageSource, damage: Float): Float {
      }
   }

   @JvmRecord
   public data class ModifyResult(modify: DamageModify?, damage: Float) : Record {
      public final val modify: DamageModify?
      public final val damage: Float

      init {
         this.modify = modify
         this.damage = damage
      }

      public fun getDamageInfo(): MutableComponent {
         if (this.modify == null) {
            val var17: MutableComponent = Component.translatable("tips.superbwarfare.modify_result.function").withStyle({ style: Style ->
               style.withColor(14810987)
            }).append(Component.literal(" ${FormatTool.format2D$default((double)this.damage, null, 2, null)}").withStyle(ChatFormatting.WHITE) as Component)
            return var17
         } else {
            var var10000: DamageModify.SourceType = this.modify.sourceType
var var6: Int
var var7: java.lang.String
            when (if (var10000 == null) -1 else DamageModifier.ModifyResult.WhenMappings.$EnumSwitchMapping$0[var10000.ordinal()]) {
               1 -> {
                  var6 = 16750718
                  val var10: TagKey = this.modify.sourceTagKey
                  var7 = var10.location().toString()
               }
               2 -> {
                  var6 = 16765054
                  val var9: TagKey = this.modify.entityTag
                  var7 = var9.location().toString()
               }
               3 -> {
                  var6 = 14810987
                  var7 = ""
               }
               4 -> {
                  var6 = 7071487
                  var7 = this.modify.entityId
               }
               5 -> {
                  var6 = 7043839
                  val var8: ResourceKey = this.modify.sourceKey
                  var7 = var8.location().toString()
               }
               else -> {
                  var6 = 16739295
                  var7 = ""
               }
            }

            val var11: DamageModify.ModifyType = this.modify.type
var var12: MutableComponent
            when (if (var11 == null) -1 else DamageModifier.ModifyResult.WhenMappings.$EnumSwitchMapping$1[var11.ordinal()]) {
               1 -> var12 = Component.literal(" 0").withStyle(ChatFormatting.GRAY)
               2 -> var12 = Component.literal(" - ")
                     .withStyle(ChatFormatting.GREEN)
                     .append(Component.literal("${this.modify.value}").withStyle(ChatFormatting.RESET) as Component)
                     .append(
                        Component.literal(" = ${FormatTool.format2D$default((double)this.damage, null, 2, null)}").withStyle(ChatFormatting.WHITE) as Component
                     )
                  3 -> var12 = Component.literal(" * ")
                     .withStyle(ChatFormatting.YELLOW)
                     .append(Component.literal("${this.modify.value}").withStyle(ChatFormatting.RESET) as Component)
                     .append(
                        Component.literal(" = ${FormatTool.format2D$default((double)this.damage, null, 2, null)}").withStyle(ChatFormatting.WHITE) as Component
                     )
                  4 -> var12 = Component.empty()
               else -> var12 = Component.literal("INVALID!").withStyle(ChatFormatting.RED)
            }

            var10000 = this.modify.sourceType
            val var14: java.lang.String = var10000.name().toLowerCase(Locale.ROOT)
            val var16: MutableComponent = Component.translatable("tips.superbwarfare.modify_result.$var14", arrayOf(var7)).withStyle({ style: Style ->
               style.withColor(`$color`)
            }).append(var12 as Component)
            return var16
         }
      }

      public operator fun component1(): DamageModify? {
         return this.modify
      }

      public operator fun component2(): Float {
         return this.damage
      }

      public fun copy(modify: DamageModify? = this.modify, damage: Float = this.damage): com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier.ModifyResult {
         return DamageModifier.ModifyResult(modify, damage)
      }

      public override fun toString(): String {
         return "ModifyResult(modify=${this.modify}, damage=${this.damage})"
      }

      public override fun hashCode(): Int {
         return (if (this.modify == null) 0 else this.modify.hashCode()) * 31 + java.lang.Float.hashCode(this.damage)
      }

      public override operator fun equals(other: Any?): Boolean {
         label28@
         if (this === other) {
            return true
         } else {
            return other is DamageModifier.ModifyResult
               && this.modify == (other as DamageModifier.ModifyResult).modify
               && java.lang.Float.compare(this.damage, (other as DamageModifier.ModifyResult).damage) == 0
            }
      }
   }
}
