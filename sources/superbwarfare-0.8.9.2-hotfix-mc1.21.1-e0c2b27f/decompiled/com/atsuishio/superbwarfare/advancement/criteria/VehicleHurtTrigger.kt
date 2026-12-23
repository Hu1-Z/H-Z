package com.atsuishio.superbwarfare.advancement.criteria

import com.atsuishio.superbwarfare.init.ModCriteriaTriggers
import com.mojang.datafixers.kinds.App
import com.mojang.datafixers.kinds.Applicative
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance
import java.util.Optional
import kotlin.jvm.functions.Function1
import net.minecraft.advancements.Criterion
import net.minecraft.advancements.CriterionTriggerInstance
import net.minecraft.advancements.critereon.ContextAwarePredicate
import net.minecraft.advancements.critereon.DamagePredicate
import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.advancements.critereon.SimpleCriterionTrigger
import net.minecraft.advancements.critereon.DamagePredicate.Builder
import net.minecraft.advancements.critereon.SimpleCriterionTrigger.SimpleInstance
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.damagesource.DamageSource

public class VehicleHurtTrigger : SimpleCriterionTrigger<VehicleHurtTrigger.TriggerInstance> {
   public open fun codec(): Codec<com.atsuishio.superbwarfare.advancement.criteria.VehicleHurtTrigger.TriggerInstance> {
      return VehicleHurtTrigger.TriggerInstance.Companion.CODEC
   }

   public fun trigger(pPlayer: ServerPlayer, source: DamageSource, amount: Float) {
      this.trigger(pPlayer, { instance: VehicleHurtTrigger.TriggerInstance ->
         instance.matches(`$pPlayer`, `$source`, `$amount`)
      })
   }

   @JvmRecord
   public data class TriggerInstance(playerVar: Optional<ContextAwarePredicate>, damage: Optional<DamagePredicate>) : Record, SimpleInstance {
      public final val playerVar: Optional<ContextAwarePredicate>
      public final val damage: Optional<DamagePredicate>

      init {
         this.playerVar = playerVar
         this.damage = damage
      }

      public open fun player(): Optional<ContextAwarePredicate> {
         return this.playerVar
      }

      public fun matches(pPlayer: ServerPlayer, source: DamageSource, amount: Float): Boolean {
         return this.damage.isPresent() && this.damage.get().matches(pPlayer, source, amount, amount, false)
      }

      public operator fun component1(): Optional<ContextAwarePredicate> {
         return this.playerVar
      }

      public operator fun component2(): Optional<DamagePredicate> {
         return this.damage
      }

      public fun copy(playerVar: Optional<ContextAwarePredicate> = this.playerVar, damage: Optional<DamagePredicate> = this.damage): com.atsuishio.superbwarfare.advancement.criteria.VehicleHurtTrigger.TriggerInstance {
         return VehicleHurtTrigger.TriggerInstance(playerVar, damage)
      }

      public override fun toString(): String {
         return "TriggerInstance(playerVar=${this.playerVar}, damage=${this.damage})"
      }

      public override fun hashCode(): Int {
         return this.playerVar.hashCode() * 31 + this.damage.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         label28@
         if (this === other) {
            return true
         } else {
            return other is VehicleHurtTrigger.TriggerInstance
               && this.playerVar == (other as VehicleHurtTrigger.TriggerInstance).playerVar
               && this.damage == (other as VehicleHurtTrigger.TriggerInstance).damage
            }
      }

      @JvmStatic
      fun {
         val var10000: Codec = RecordCodecBuilder.create({ instance: Instance ->
            instance.group(EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter({ p0: VehicleHurtTrigger.TriggerInstance ->
               (`$tmp0` as Function1)(p0) as Optional
            }) as App, DamagePredicate.CODEC.optionalFieldOf("damage").forGetter({ p0: VehicleHurtTrigger.TriggerInstance ->
               (`$tmp0` as Function1)(p0) as Optional
            }) as App).apply(instance as Applicative, { player: Optional, damage: Optional ->
               VehicleHurtTrigger.TriggerInstance(player, damage)
            })
         })
         CODEC = var10000
      }

      public companion object {
         public final val CODEC: Codec<com.atsuishio.superbwarfare.advancement.criteria.VehicleHurtTrigger.TriggerInstance>

         public fun vehicleHurt(): Criterion<com.atsuishio.superbwarfare.advancement.criteria.VehicleHurtTrigger.TriggerInstance> {
            val var10000: VehicleHurtTrigger = ModCriteriaTriggers.VEHICLE_HURT.get()
            val var10003: Optional = Optional.empty()
            val var10004: Optional = Optional.empty()
            val var1: Criterion = var10000.createCriterion(VehicleHurtTrigger.TriggerInstance(var10003, var10004) as CriterionTriggerInstance)
            return var1
         }

         public fun vehicleHurt(damage: DamagePredicate): Criterion<com.atsuishio.superbwarfare.advancement.criteria.VehicleHurtTrigger.TriggerInstance> {
            val var10000: VehicleHurtTrigger = ModCriteriaTriggers.VEHICLE_HURT.get()
            val var10003: Optional = Optional.empty()
            val var10004: Optional = Optional.of(damage)
            val var2: Criterion = var10000.createCriterion(VehicleHurtTrigger.TriggerInstance(var10003, var10004) as CriterionTriggerInstance)
            return var2
         }

         public fun vehicleHurt(damageBuilder: Builder): Criterion<com.atsuishio.superbwarfare.advancement.criteria.VehicleHurtTrigger.TriggerInstance> {
            val var10000: VehicleHurtTrigger = ModCriteriaTriggers.VEHICLE_HURT.get()
            val var10003: Optional = Optional.empty()
            val var10004: Optional = Optional.of(damageBuilder.build())
            val var2: Criterion = var10000.createCriterion(VehicleHurtTrigger.TriggerInstance(var10003, var10004) as CriterionTriggerInstance)
            return var2
         }
      }
   }
}
