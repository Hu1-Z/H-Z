package com.atsuishio.superbwarfare.mobeffect

import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.core.Holder
import net.minecraft.core.RegistryAccess
import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Added
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Expired
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove
import net.neoforged.neoforge.event.tick.EntityTickEvent.Post

@EventBusSubscriber
public object BurnMobEffect : MobEffect(MobEffectCategory.HARMFUL, -12708330) {
   public const val TAG_ATTACKER: String = "BurnAttacker"

   public open fun applyEffectTick(entity: LivingEntity, amplifier: Int): Boolean {
      val attacker: Entity = if (!entity.getPersistentData().contains("BurnAttacker"))
         null
         else
         entity.level().getEntity(entity.getPersistentData().getInt("BurnAttacker"))
         val var10000: Entity = entity as Entity
      val var10001: RegistryAccess = entity.level().registryAccess()
      DamageHandlerKt.forceHurt(var10000, ModDamageTypes.causeBurnDamage(var10001, attacker), 0.6F + 0.3F * (float)amplifier)
      entity.invulnerableTime = 0
      if (attacker != null) {
         val var6: Level = attacker.level()
         if (var6 != null) {
            val var7: ServerPlayer = attacker as? ServerPlayer
            if ((attacker as? ServerPlayer) == null) {
               return false
            }

            if (var6 is ServerLevel) {
               (var6 as ServerLevel).playSound(null, var7.blockPosition(), ModSounds.INDICATION.get() as SoundEvent, SoundSource.VOICE, 1.0F, 1.0F)
               MinecraftUtil.sendPacket(var7 as Player, ClientIndicatorMessage(0, 5))
            }

            return true
         }
      }

      return false
   }

   public open fun shouldApplyEffectTickThisTick(pDuration: Int, pAmplifier: Int): Boolean {
      return pDuration % 20 == 0
   }

   @SubscribeEvent
   public fun onEffectAdded(event: Added) {
      val living: LivingEntity = event.getEntity()
      val var10000: MobEffectInstance = event.getEffectInstance()
      if (var10000 != null) {
         if (var10000.getEffect().value() == ModMobEffects.BURN.value()) {
            DamageHandlerKt.forceHurt(
               living as Entity,
               DamageSource(
                  living.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.IN_FIRE) as Holder,
                  event.getEffectSource()
               ),
               0.6F + 0.3F * (float)var10000.getAmplifier()
            )
            living.invulnerableTime = 0
            val source: Entity = event.getEffectSource()
            if (source is LivingEntity) {
               living.getPersistentData().putInt("BurnAttacker", (source as LivingEntity).getId())
            }
         }
      }
   }

   @SubscribeEvent
   public fun onEffectExpired(event: Expired) {
      val living: LivingEntity = event.getEntity()
      val var10000: MobEffectInstance = event.getEffectInstance()
      if (var10000 != null) {
         if (var10000.getEffect().value() == ModMobEffects.BURN.value()) {
            living.getPersistentData().remove("BurnAttacker")
         }
      }
   }

   @SubscribeEvent
   public fun onEffectRemoved(event: Remove) {
      val living: LivingEntity = event.getEntity()
      val var10000: MobEffectInstance = event.getEffectInstance()
      if (var10000 != null) {
         if (var10000.getEffect().value() == ModMobEffects.BURN.value()) {
            living.getPersistentData().remove("BurnAttacker")
         }
      }
   }

   @SubscribeEvent
   public fun onLivingTick(event: Post) {
      val var3: Entity = event.getEntity()
      val var10000: LivingEntity = var3 as? LivingEntity
      if ((var3 as? LivingEntity) != null) {
         if (var10000.hasEffect(ModMobEffects.BURN)) {
            var10000.setRemainingFireTicks(2)
         }

         if (var10000.isInWater()) {
            var10000.removeEffect(ModMobEffects.BURN)
         }
      }
   }
}
