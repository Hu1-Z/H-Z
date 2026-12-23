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
import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.advancements.critereon.SimpleCriterionTrigger
import net.minecraft.advancements.critereon.SimpleCriterionTrigger.SimpleInstance
import net.minecraft.server.level.ServerPlayer

public class RPGMeleeExplosionTrigger : SimpleCriterionTrigger<RPGMeleeExplosionTrigger.TriggerInstance> {
   public fun trigger(pPlayer: ServerPlayer) {
      this.trigger(pPlayer, { it: RPGMeleeExplosionTrigger.TriggerInstance ->
         true
      })
   }

   public open fun codec(): Codec<com.atsuishio.superbwarfare.advancement.criteria.RPGMeleeExplosionTrigger.TriggerInstance> {
      return RPGMeleeExplosionTrigger.TriggerInstance.Companion.CODEC
   }

   @JvmRecord
   public data class TriggerInstance(playerVar: Optional<ContextAwarePredicate>) : Record, SimpleInstance {
      public final val playerVar: Optional<ContextAwarePredicate>

      init {
         this.playerVar = playerVar
      }

      public open fun player(): Optional<ContextAwarePredicate> {
         return this.playerVar
      }

      public operator fun component1(): Optional<ContextAwarePredicate> {
         return this.playerVar
      }

      public fun copy(playerVar: Optional<ContextAwarePredicate> = this.playerVar): com.atsuishio.superbwarfare.advancement.criteria.RPGMeleeExplosionTrigger.TriggerInstance {
         return RPGMeleeExplosionTrigger.TriggerInstance(playerVar)
      }

      public override fun toString(): String {
         return "TriggerInstance(playerVar=${this.playerVar})"
      }

      public override fun hashCode(): Int {
         return this.playerVar.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         label22@
         if (this === other) {
            return true
         } else {
            return other is RPGMeleeExplosionTrigger.TriggerInstance && this.playerVar == (other as RPGMeleeExplosionTrigger.TriggerInstance).playerVar
         }
      }

      @JvmStatic
      fun {
         val var10000: Codec = RecordCodecBuilder.create({ instance: Instance ->
            instance.group(EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter({ p0: RPGMeleeExplosionTrigger.TriggerInstance ->
               (`$tmp0` as Function1)(p0) as Optional
            }) as App).apply(instance as Applicative, { player: Optional ->
               RPGMeleeExplosionTrigger.TriggerInstance(player)
            })
         })
         CODEC = var10000
      }

      public companion object {
         public final val CODEC: Codec<com.atsuishio.superbwarfare.advancement.criteria.RPGMeleeExplosionTrigger.TriggerInstance>

         public fun get(): Criterion<com.atsuishio.superbwarfare.advancement.criteria.RPGMeleeExplosionTrigger.TriggerInstance> {
            val var10000: RPGMeleeExplosionTrigger = ModCriteriaTriggers.RPG_MELEE_EXPLOSION.get()
            val var10003: Optional = Optional.empty()
            val var1: Criterion = var10000.createCriterion(RPGMeleeExplosionTrigger.TriggerInstance(var10003) as CriterionTriggerInstance)
            return var1
         }
      }
   }
}
