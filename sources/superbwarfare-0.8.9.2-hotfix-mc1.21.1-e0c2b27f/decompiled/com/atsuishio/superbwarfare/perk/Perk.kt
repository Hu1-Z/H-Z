package com.atsuishio.superbwarfare.perk

import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.PropertyModifier
import com.atsuishio.superbwarfare.data.gun.DamageReduce
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModPerks
import com.atsuishio.superbwarfare.item.misc.PerkItem
import java.util.ArrayList
import java.util.Locale
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.ChatFormatting
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.Item
import net.neoforged.neoforge.registries.DeferredHolder

@SourceDebugExtension(["SMAP\nPerk.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Perk.kt\ncom/atsuishio/superbwarfare/perk/Perk\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,113:1\n774#2:114\n865#2,2:115\n774#2:117\n865#2,2:118\n1#3:120\n*S KotlinDebug\n*F\n+ 1 Perk.kt\ncom/atsuishio/superbwarfare/perk/Perk\n*L\n24#1:114\n24#1:115,2\n31#1:117\n31#1:118,2\n*E\n"])
public open class Perk(descriptionId: String, type: com.atsuishio.superbwarfare.perk.Perk.Type) : PropertyModifier<GunData, DefaultGunData> {
   public final val descriptionId: String
   public final val type: com.atsuishio.superbwarfare.perk.Perk.Type
   public final val name: String
   private final val perkKey: ResourceKey<Perk>

   init {
      this.descriptionId = descriptionId
      this.type = type
      val var13: java.lang.Iterable = StringsKt.split$default(this.descriptionId, arrayOf("_"), false, 0, 6, null)
      val `destination$iv$iv`: java.util.Collection = ArrayList()

      for (`element$iv$iv` in var13) {
         if ((`element$iv$iv` as java.lang.String).length() > 0) {
            `destination$iv$iv`.add(`element$iv$iv`)
         }
      }

      this.name = CollectionsKt.joinToString$default(`destination$iv$iv` as java.util.List, "", null, null, 0, null, { word: java.lang.String ->
         val var8: java.lang.String
         if (word.length() > 0) {
            val var10000: StringBuilder = StringBuilder()
            val it: Char = word.charAt(0)
            val var10001: Locale = Locale.ROOT
            val var7: StringBuilder = var10000.append((Object)CharsKt.uppercase(it, var10001))
            val var9: java.lang.String = word.substring(1)
            var8 = var7.append(var9).toString()
         } else {
            var8 = word
         }

         var8 as java.lang.CharSequence
      }, 30, null)
      this.perkKey = ResourceKey.create(ModPerks.PERK_KEY, ResourceLocation.parse(this.descriptionId))
   }

   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
   }

   public fun getItem(): DeferredHolder<Item, out Item> {
      val var10000: java.util.Collection = ModItems.PERKS.getEntries()
      val `$this$filterTo$iv$iv`: java.lang.Iterable = var10000
      val `destination$iv$iv`: java.util.Collection = ArrayList()

      for (`element$iv$iv` in `$this$filterTo$iv$iv`) {
         val item: Item = (`element$iv$iv` as DeferredHolder).get() as Item
         if (item is PerkItem && (item as PerkItem).perk == this) {
            `destination$iv$iv`.add(`element$iv$iv`)
         }
      }

      val result: DeferredHolder = CollectionsKt.firstOrNull(`destination$iv$iv` as java.util.List) as DeferredHolder
      if (result == null) {
         throw IllegalStateException("Perk ${this.name} not found")
      } else {
         return result
      }
   }

   public open fun tick(data: GunData, instance: PerkInstance, entity: Entity?) {
   }

   public open fun preReload(data: GunData, instance: PerkInstance, entity: Entity?) {
   }

   public open fun postReload(data: GunData, instance: PerkInstance, entity: Entity?) {
   }

   public open fun onKill(data: GunData, instance: PerkInstance, target: Entity, source: DamageSource) {
   }

   public open fun onHurtEntity(damage: Float, data: GunData, instance: PerkInstance, target: Entity, source: DamageSource) {
   }

   public open fun onHit(attacker: LivingEntity, data: GunData, instance: PerkInstance, target: Entity) {
   }

   public open fun getModifiedCustomRPM(rpm: Int, data: GunData, instance: PerkInstance): Int {
      return rpm
   }

   public open fun onChangeSlot(data: GunData, instance: PerkInstance, living: Entity?) {
   }

   public open fun getModifiedDamage(damage: Float, data: GunData, instance: PerkInstance, target: Entity, source: DamageSource): Float {
      return damage
   }

   public open fun modifyProjectile(data: GunData, instance: PerkInstance, entity: Entity) {
   }

   public open fun getModifiedDamageReduceRate(reduce: DamageReduce?): Double {
      return if (reduce != null) reduce.rate else 0.0
   }

   public open fun getModifiedDamageReduceMinDistance(reduce: DamageReduce?): Double {
      return if (reduce != null) reduce.minDistance else 0.0
   }

   public open fun onMeleeAttack(data: GunData, instance: PerkInstance, target: Entity, source: DamageSource) {
   }

   public open fun onMeleeSwing(data: GunData, instance: PerkInstance, entity: Entity?) {
   }

   public open fun `is`(tag: TagKey<Perk>): Boolean {
      val var10000: Any = ModPerks.PERK_REGISTRY.getHolder(this.perkKey).map({ p0: Any ->
         `$tmp0`(p0) as java.lang.Boolean
      }).orElseGet({ 
         false
      })
      return var10000 as java.lang.Boolean
   }

   public enum class Type(typeName: String, color: ChatFormatting) {
      AMMO("Ammo", ChatFormatting.YELLOW),
      FUNCTIONAL("Functional", ChatFormatting.GREEN),
      DAMAGE("Damage", ChatFormatting.RED);

      public final val typeName: String
      public final val color: ChatFormatting

      init {
         this.typeName = typeName
         this.color = color
      }

      @JvmStatic
      fun getEntries(): EnumEntries<Perk.Type> {
         $ENTRIES
      }
   }
}
