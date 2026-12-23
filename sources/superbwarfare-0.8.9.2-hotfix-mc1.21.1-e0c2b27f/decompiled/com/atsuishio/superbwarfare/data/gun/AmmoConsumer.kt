package com.atsuishio.superbwarfare.data.gun

import com.atsuishio.superbwarfare.data.DeserializeFromString
import com.atsuishio.superbwarfare.data.JsonPropertyModifier
import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.Prop
import com.atsuishio.superbwarfare.data.PropertyModifier
import com.atsuishio.superbwarfare.data.STOFactory
import com.atsuishio.superbwarfare.data.StringInstanceBuilder
import com.atsuishio.superbwarfare.data.StringToObject
import com.atsuishio.superbwarfare.data.gun.ammo_consumer_strategy.AmmoConsumeStrategy
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.google.gson.JsonObject
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.items.IItemHandler

@STOFactory(factory = AmmoConsumer.AmmoConsumerInstanceBuilder::class)
@Serializable
@SourceDebugExtension(["SMAP\nAmmoConsumer.kt\nKotlin\n*S Kotlin\n*F\n+ 1 AmmoConsumer.kt\ncom/atsuishio/superbwarfare/data/gun/AmmoConsumer\n+ 2 Strings.kt\nkotlin/text/StringsKt__StringsKt\n+ 3 _Strings.kt\nkotlin/text/StringsKt___StringsKt\n*L\n1#1,205:1\n123#2:206\n112#2,5:207\n648#3,5:212\n*S KotlinDebug\n*F\n+ 1 AmmoConsumer.kt\ncom/atsuishio/superbwarfare/data/gun/AmmoConsumer\n*L\n171#1:206\n171#1:207,5\n184#1:212,5\n*E\n"])
public class AmmoConsumer : DeserializeFromString, PropertyModifier<GunData, DefaultGunData> {
   @SerialName("Ammo")
   public final var ammo: String?

   @SerialName("AmmoSlot")
   public final var ammoSlot: String = "Default"

   @SerialName("Projectile")
   public final var projectile: StringToObject<ProjectileInfo>?

   @SerialName("Override")
   public final var override: JsonObject?

   @SerialName("Icon")
   public final var icon: String

   @SerialName("ShouldUnload")
   public final var shouldUnload: Boolean

   @Transient
   public final var type: com.atsuishio.superbwarfare.data.gun.AmmoConsumer.AmmoConsumeType

   @Transient
   public final var loadAmount: Int

   @Transient
   public final var strategy: AmmoConsumeStrategy

   @Transient
   private final var initialized: Boolean

   @Transient
   public final var playerAmmoType: Ammo?

   @Transient
   public final var stack: ItemStack

   @Transient
   private final val jsonPropModifier: JsonPropertyModifier<GunData, DefaultGunData>

   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      null,
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/gun/AmmoConsumer##Lambda_0_514()),
      null,
      null,
      null
   );

   public fun stack(): ItemStack {
      return this.stack
   }

   public fun initialized(): Boolean {
      return this.initialized
   }

   public fun isAmmoItem(stack: ItemStack): Boolean {
      return MinecraftUtil.isSameItemStack(stack, this.stack)
   }

   public fun consume(data: GunData, shooter: Entity, count: Int): Int {
      if (!this.initialized) {
         this.init()
      }

      return if (count > 0 && (shooter !is Player || !(shooter as Player).isCreative())) this.strategy.consume(data, this, shooter, count) else 0
   }

   public fun consume(data: GunData, handler: IItemHandler, count: Int): Int {
      if (!this.initialized) {
         this.init()
      }

      return if (count <= 0) 0 else this.strategy.consume(data, this, handler, count)
   }

   public fun count(data: GunData, entity: Entity?): Int {
      if (!this.initialized) {
         this.init()
      }

      return if (entity == null) 0 else RangesKt.coerceAtLeast(this.strategy.count(data, this, entity), 0)
   }

   public fun count(data: GunData, handler: IItemHandler?): Int {
      if (!this.initialized) {
         this.init()
      }

      return if (handler == null) 0 else RangesKt.coerceAtLeast(this.strategy.count(data, this, handler), 0)
   }

   public fun withdraw(ammoSupplier: Entity, count: Int): Int {
      if (!this.initialized) {
         this.init()
      }

      return if (count <= 0) 0 else this.strategy.withdraw(this, ammoSupplier, count)
   }

   public fun withdraw(handler: IItemHandler, count: Int): Int {
      if (!this.initialized) {
         this.init()
      }

      return if (count <= 0) 0 else this.strategy.withdraw(this, handler, count)
   }

   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      if (this.projectile != null) {
         val var10001: Prop = GunProp.PROJECTILE
         val var10002: StringToObject = this.projectile
         modifier.set(var10001, var10002.value)
      }

      this.jsonPropModifier.update(this.override)
      this.jsonPropModifier.modifyProperty(modifier)
   }

   public fun init() {
      if (this.ammo != null) {
         var var10000: java.lang.CharSequence = this.ammo
         val trimmed: java.lang.String = StringsKt.trim(var10000).toString()
         val count: Int = this.extractCount(trimmed)
         this.loadAmount = count
         val `$this$trimStart$iv$iv`: java.lang.CharSequence = trimmed
         var `index$iv$iv`: Int = 0
         val var9: Int = `$this$trimStart$iv$iv`.length()

         while (true) {
            if (`index$iv$iv` >= var9) {
               var10000 = ""
               break
            }

            val it: Char = `$this$trimStart$iv$iv`.charAt(`index$iv$iv`)
            if (!Character.isDigit(it) && !CharsKt.isWhitespace(it)) {
               var10000 = `$this$trimStart$iv$iv`.subSequence(`index$iv$iv`, `$this$trimStart$iv$iv`.length())
               break
            }

            `index$iv$iv`++
         }

         val ammoStr: java.lang.String = StringsKt.trimEnd(var10000.toString()).toString()
         val var12: AmmoConsumeStrategy = AmmoConsumeStrategy.Companion.match(ammoStr).create()
         this.strategy = var12
         this.type = var12.defaultType
         var12.init(this, count, ammoStr)
         this.initialized = true
      }
   }

   private fun extractCount(ammo: String): Int {
      val parsed: java.lang.String = ammo
      var `index$iv`: Int = 0
      val var6: Int = ammo.length()

      var var10000: java.lang.String
      while (true) {
         if (`index$iv` >= var6) {
            var10000 = parsed
            break
         }

         if (!Character.isDigit(parsed.charAt(`index$iv`))) {
            var10000 = parsed.substring(0, `index$iv`)
            break
         }

         `index$iv`++
      }

      val var9: Int = if (var10000.length() == 0) 1 else Integer.parseInt(var10000)
      return if (var9 < 1) 1 else var9
   }

   public override fun deserializeFromString(str: String?) {
      this.ammo = str
      this.init()
   }

   public enum class AmmoConsumeType {
      INVALID,
      EMPTY,
      INFINITE,
      PLAYER_AMMO,
      ITEM,
      ENERGY;

      @JvmStatic
      fun getEntries(): EnumEntries<AmmoConsumer.AmmoConsumeType> {
         $ENTRIES
      }
   }

   public object AmmoConsumerInstanceBuilder : StringInstanceBuilder<AmmoConsumer> {
      public open fun fromString(value: String): AmmoConsumer {
         val var2: AmmoConsumer = AmmoConsumer()
         var2.ammo = value
         var2.init()
         return var2
      }
   }

   public companion object {
      public final val INVALID: AmmoConsumer

      public fun serializer(): KSerializer<AmmoConsumer> {
         return AmmoConsumer.$serializer.INSTANCE as KSerializer<AmmoConsumer>
      }
   }
}
