package com.atsuishio.superbwarfare.entity.vehicle.damage

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.data.DeserializeFromString
import com.atsuishio.superbwarfare.data.STOFactory
import com.atsuishio.superbwarfare.data.StringInstanceBuilder
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier.CustomDamageModifier
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModify.ModifyType##Lambda_0_138
import com.atsuishio.superbwarfare.script.ScriptManager
import com.atsuishio.superbwarfare.script.ScriptManager.CustomScript
import com.google.gson.annotations.SerializedName
import java.util.function.Function
import java.util.regex.Matcher
import java.util.regex.Pattern
import kotlin.enums.EnumEntries
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType

@STOFactory(factory = DamageModify.DamageModifyInstanceBuilder::class)
@Serializable
public class DamageModify : DeserializeFromString {
   @Transient
   private final var script: CustomScript?

   @Transient
   public final var modifyFunction: CustomDamageModifier?

   @SerialName("Value")
   public final var value: Float

   @SerialName("Type")
   public final var type: com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModify.ModifyType? = DamageModify.ModifyType.IMMUNITY

   @SerialName("Source")
   public final var source: String = "All"

   @Transient
   public final var entityId: String? = ""

   @Transient
   public final var sourceType: com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModify.SourceType?

   @Transient
   public final var sourceTagKey: TagKey<DamageType>?

   @Transient
   public final var sourceKey: ResourceKey<DamageType>?

   @Transient
   public final var entityTag: TagKey<EntityType<*>>?

   @Transient
   public final var condition: Function<DamageSource, Boolean>?

   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/entity/vehicle/damage/DamageModify##Lambda_1_527()),
      null
   );

   public override fun deserializeFromString(str: String) {
      val var10000: Matcher = MODIFY_PATTERN.matcher(StringsKt.trim(str).toString())
      if (!var10000.matches()) {
         Mod.LOGGER.warn("invalid damage modify: {}", str)
      } else {
         var operator: java.lang.String
         var value: java.lang.String
         var var10001: DamageModify.ModifyType
         run label62@{
            run label61@{
               val var8: java.lang.String = var10000.group("prefix")
val prefix: java.lang.String = StringsKt.trim(var8).toString()
val var9: java.lang.String = var10000.group("id")
val id: java.lang.String = StringsKt.trim(var9).toString()
val var10: java.lang.String = var10000.group("operator")
operator = StringsKt.trim(var10).toString()
val var11: java.lang.String = var10000.group("value")
value = StringsKt.trim(var11).toString()
this.source = "$prefix$id"
this.generateSourceType()
               when (operator.hashCode()) {
                  42 -> {
                     if (operator.equals("*")) {
                        var10001 = DamageModify.ModifyType.MULTIPLY
                        return@label62
                     }
                  }
                  43 -> {
                     if (operator.equals("+")) {
                        return@label61
                     }
                  }
                  44 -> {}
                  45 -> {
                     if (operator.equals("-")) {
                        return@label61
                     }
                  }
                  else -> {}
               }

               var10001 = if (value == "0") DamageModify.ModifyType.IMMUNITY else DamageModify.ModifyType.INVALID
               return@label62
            }

            var10001 = DamageModify.ModifyType.REDUCE
         }

         this.type = var10001
         if (this.type === DamageModify.ModifyType.INVALID) {
            Mod.LOGGER.warn("invalid damage modify: {}", str)
         } else {
            this.value = if (value.length() == 0) 0.0F else java.lang.Float.parseFloat(value) * (if (operator == "+") -1 else 1)
         }
      }
   }


   public constructor(type: com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModify.ModifyType?, value: Float)  {
      this.type = type
      this.value = value
      this.sourceType = DamageModify.SourceType.ALL
   }

   public constructor(type: com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModify.ModifyType?, value: Float, sourceTagKey: TagKey<DamageType>?)  {
      this.type = type
      this.value = value
      this.sourceTagKey = sourceTagKey
      this.sourceType = DamageModify.SourceType.TAG_KEY
   }

   public constructor(type: com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModify.ModifyType?, value: Float, sourceKey: ResourceKey<DamageType>?)  {
      this.type = type
      this.value = value
      this.sourceKey = sourceKey
      this.sourceType = DamageModify.SourceType.RESOURCE_KEY
   }

   public constructor(type: com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModify.ModifyType?,
      value: Float,
      condition: Function<DamageSource, Boolean>?
   )  {
      this.type = type
      this.value = value
      this.condition = condition
      this.sourceType = DamageModify.SourceType.FUNCTION
   }

   public constructor(type: com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModify.ModifyType, value: Float, entityId: String?)  {
      this.type = type
      this.value = value
      this.entityId = entityId
      this.sourceType = DamageModify.SourceType.ENTITY_ID
   }

   private fun generateSourceType() {
      if (StringsKt.startsWith$default(this.source, "#", false, 2, null)) {
         this.sourceType = DamageModify.SourceType.TAG_KEY
         val var10001: ResourceKey = Registries.DAMAGE_TYPE
         val var10002: java.lang.String = this.source.substring(1)
         this.sourceTagKey = TagKey.create(var10001, ResourceLocation.parse(var10002))
      } else if (StringsKt.startsWith$default(this.source, "@#", false, 2, null)) {
         this.sourceType = DamageModify.SourceType.ENTITY_TAG
         val var1: ResourceKey = Registries.ENTITY_TYPE
         val var3: java.lang.String = this.source.substring(2)
         this.entityTag = TagKey.create(var1, ResourceLocation.parse(var3))
      } else if (StringsKt.startsWith$default(this.source, "@", false, 2, null)) {
         this.sourceType = DamageModify.SourceType.ENTITY_ID
         val var2: java.lang.String = this.source.substring(1)
         this.entityId = var2
      } else if (!(this.source == "All")) {
         this.sourceType = DamageModify.SourceType.RESOURCE_KEY
         this.sourceKey = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.parse(this.source))
      } else {
         this.sourceType = DamageModify.SourceType.ALL
      }
   }

   public fun match(source: DamageSource?): Boolean {
      if (source == null) {
         return false
      } else {
         if (this.sourceType == null) {
            this.generateSourceType()
         }

         if (this.sourceType == null) {
            return false
         } else {
            var var10000: Boolean
            when (DamageModify.WhenMappings.$EnumSwitchMapping$0[this.sourceType.ordinal()]) {
               1 -> {
                  if (this.sourceTagKey == null) {
                     return false
                  }

                  var10000 = source.is(this.sourceTagKey)
                  break
               }
               2 -> {
                  if (this.sourceKey == null) {
                     return false
                  }

                  var10000 = source.is(this.sourceKey)
                  break
               }
               3 -> {
                  val var7: Function = this.condition
                  val var8: Any = var7.apply(source)
                  var10000 = var8 as java.lang.Boolean
               }
               4 -> {
                  val directEntity: Entity = source.getDirectEntity()
                  val entity: Entity = source.getEntity()
                  var10000 = if (directEntity != null)
                     EntityType.getKey(directEntity.getType()).toString() == this.entityId
                     else
                     entity != null && EntityType.getKey(entity.getType()).toString() == this.entityId
                  }
               5 -> {
                  val var5: Entity = source.getDirectEntity()
                  if (var5 != null) {
                     val var6: EntityType = var5.getType()
                     if (var6 != null) {
                        if (this.entityTag == null) {
                           return false
                        }

                        var10000 = var6.is(this.entityTag)
                        break
                     }
                  }

                  var10000 = false
                  break
               }
               6 -> var10000 = true
               else -> throw NoWhenBranchMatchedException()
            }

            return var10000
         }
      }
   }

   public fun compute(entity: Entity, source: DamageSource, damage: Float): Float {
      if (this.type == null) {
         return 0.0F
      } else {
         var var10000: Float
         when (if (this.type == null) -1 else DamageModify.WhenMappings.$EnumSwitchMapping$1[this.type.ordinal()]) {
            1 -> var10000 = 0.0F
            2 -> var10000 = Math.max(damage - this.value, 0.0F)
            3 -> var10000 = damage * this.value
            4 -> {
               if (this.modifyFunction == null) {
                  var10000 = damage
               } else {
                  val var4: DamageModifier.CustomDamageModifier = this.modifyFunction
                  var10000 = var4.compute(entity, source, damage)
               }
            }
            5 -> var10000 = damage
            else -> throw IllegalStateException("invalid type!".toString())
         }

         return var10000
      }
   }

   @JvmStatic
   fun {
      val var10000: Pattern = Pattern.compile("^(?<prefix>(@#|#|@)?)(?<id>\\w+(:\\w+)?)\\s*(?<operator>[-*+]?)\\s*(?<value>([+-]?\\d+(\\.\\d*)?)?)$")
      MODIFY_PATTERN = var10000
   }

   public companion object {
      private final val MODIFY_PATTERN: Pattern

      public fun serializer(): KSerializer<DamageModify> {
         return DamageModify.$serializer.INSTANCE as KSerializer<DamageModify>
      }
   }

   public object DamageModifyInstanceBuilder : StringInstanceBuilder<DamageModify> {
      public open fun fromString(value: String): DamageModify {
         val var2: DamageModify = DamageModify()
         if (StringsKt.startsWith$default(StringsKt.trim(value).toString(), "$", false, 2, null)) {
            val var10000: java.lang.String = StringsKt.trim(value).toString().substring(1)
            val prefix: ScriptManager.CustomScript = ScriptManager.INSTANCE.createSafeScript("damageModifier", var10000)
            if (prefix == null) {
               var2.type = DamageModify.ModifyType.INVALID
               Mod.LOGGER.warn("invalid damage modify script: {}", value)
            } else {
               var2.script = prefix
               var2.type = DamageModify.ModifyType.CUSTOM
               var2.modifyFunction = lambda_1_lambda_0@{ entity: Entity, source: DamageSource, damage: Float ->
                  try {
                     var var10000: ScriptManager.CustomScript = `$this_apply`.script
                     var10000.putProperty("entity", entity)
                     var10000 = `$this_apply`.script
                     var10000.putProperty("source", source)
                     var10000 = `$this_apply`.script
                     var10000.putProperty("damage", damage)
                     var10000 = `$this_apply`.script
                     val exception: Any = var10000.exec()
                     if (exception is java.lang.Number) {
                        return@lambda_1_lambda_0 (exception as java.lang.Number).floatValue()
                     } else {
                        throw IllegalArgumentException("damage modifier script result($exception) is not a number!")
                     }
                  } catch (var5: Exception) {
                     Mod.LOGGER.error("error computing damage", var5)
                     return@lambda_1_lambda_0 damage
                  }
               }
            }
         } else {
            val var13: Matcher = DamageModify.MODIFY_PATTERN.matcher(StringsKt.trim(value).toString())
            if (!var13.matches()) {
               Mod.LOGGER.warn("invalid damage modify: {}", value)
            } else {
               var operator: java.lang.String
               var valuex: java.lang.String
               var var10001: DamageModify.ModifyType
               run label67@{
                  run label66@{
                     val var14: java.lang.String = var13.group("prefix")
val var12: java.lang.String = StringsKt.trim(var14).toString()
val var15: java.lang.String = var13.group("id")
val id: java.lang.String = StringsKt.trim(var15).toString()
val var16: java.lang.String = var13.group("operator")
operator = StringsKt.trim(var16).toString()
val var17: java.lang.String = var13.group("value")
valuex = StringsKt.trim(var17).toString()
var2.source = "$var12$id"
var2.generateSourceType()
                     when (operator.hashCode()) {
                        42 -> {
                           if (operator.equals("*")) {
                              var10001 = DamageModify.ModifyType.MULTIPLY
                              return@label67
                           }
                        }
                        43 -> {
                           if (operator.equals("+")) {
                              return@label66
                           }
                        }
                        44 -> {}
                        45 -> {
                           if (operator.equals("-")) {
                              return@label66
                           }
                        }
                        else -> {}
                     }

                     var10001 = if (valuex == "0") DamageModify.ModifyType.IMMUNITY else DamageModify.ModifyType.INVALID
                     return@label67
                  }

                  var10001 = DamageModify.ModifyType.REDUCE
               }

               var2.type = var10001
               if (var2.type === DamageModify.ModifyType.INVALID) {
                  Mod.LOGGER.warn("invalid damage modify: {}", valuex)
               } else {
                  var2.value = if (valuex.length() == 0) 0.0F else java.lang.Float.parseFloat(valuex) * (float)(if (operator == "+") -1 else 1)
               }
            }
         }

         return var2
      }
   }

   @Serializable
   public enum class ModifyType {
      @SerializedName("Immunity")
      @SerialName("Immunity")
      IMMUNITY,
      @SerializedName("Reduce")
      @SerialName("Reduce")
      REDUCE,
      @SerializedName("Multiply")
      @SerialName("Multiply")
      MULTIPLY,
      @SerializedName("Custom")
      @SerialName("Custom")
      CUSTOM,
      @SerializedName("Invalid")
      @SerialName("Invalid")
      INVALID;

      @JvmStatic
      private Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ModifyType##Lambda_0_138());

      @JvmStatic
      fun getEntries(): EnumEntries<DamageModify.ModifyType> {
         $ENTRIES
      }

      public companion object {
         public fun serializer(): KSerializer<com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModify.ModifyType> {
            return this.get$cachedSerializer()
         }
      }
   }

   public enum class SourceType {
      TAG_KEY,
      RESOURCE_KEY,
      FUNCTION,
      ENTITY_ID,
      ENTITY_TAG,
      ALL;

      @JvmStatic
      fun getEntries(): EnumEntries<DamageModify.SourceType> {
         $ENTRIES
      }
   }
}
