package com.atsuishio.superbwarfare.mobeffect

import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.network.message.receive.ClientPhosphorusFireMessage
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.core.Holder
import net.minecraft.core.RegistryAccess
import net.minecraft.core.Holder.Reference
import net.minecraft.core.registries.Registries
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.enchantment.EnchantmentHelper
import net.minecraft.world.item.enchantment.Enchantments
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.common.EffectCure
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Added
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Expired
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove
import net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking
import net.neoforged.neoforge.event.tick.EntityTickEvent.Post

@EventBusSubscriber
public object PhosphorusFireMobEffect : MobEffect(MobEffectCategory.HARMFUL, 11649522) {
   public const val TAG_PHOSPHORUS_FIRE_COUNT: String = "SbwPhosphorusFireCount"
   public const val TAG_PHOSPHORUS_FIRE_ATTACKER: String = "SbwPhosphorusFireAttacker"

   public open fun applyEffectTick(entity: LivingEntity, amplifier: Int): Boolean {
      val attacker: Entity = if (!entity.getPersistentData().contains("SbwPhosphorusFireAttacker"))
         null
         else
         entity.level().getEntity(entity.getPersistentData().getInt("SbwPhosphorusFireAttacker"))
         val fireCount: Int = entity.getPersistentData().getInt("SbwPhosphorusFireCount")
      var damage: Float = 1.0F
         + 0.5F * amplifier
         + RangesKt.coerceAtMost((float)(amplifier + 1) * 5.0F, (float)(fireCount / 4) * ((float)amplifier * 0.6F + 1.2F))
         if (entity.isInWater()) {
         damage /= 1.5F
      }

      if (entity.hasEffect(MobEffects.FIRE_RESISTANCE)) {
         damage /= 2.0F
      }

      val enchantment: Reference = entity.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.FIRE_PROTECTION).orElse(null) as Reference
      if (enchantment != null) {
         damage /= 1 + EnchantmentHelper.getEnchantmentLevel(enchantment as Holder, entity) * 0.1F
      }

      val var10000: Entity = entity as Entity
      val var10001: RegistryAccess = entity.level().registryAccess()
      DamageHandlerKt.forceHurt(var10000, ModDamageTypes.causePhosphorusFireDamage(var10001, null, attacker), damage)
      entity.invulnerableTime = 0
      entity.getPersistentData().putInt("SbwPhosphorusFireCount", fireCount + 1)
      return true
   }

   public open fun shouldApplyEffectTickThisTick(pDuration: Int, pAmplifier: Int): Boolean {
      return pDuration % 10 == 0
   }

   public open fun fillEffectCures(cures: Set<EffectCure?>, effectInstance: MobEffectInstance) {
   }

   @SubscribeEvent
   public fun onEffectAdded(event: Added) {
      val living: LivingEntity = event.getEntity()
      val var10000: MobEffectInstance = event.getEffectInstance()
      if (var10000 != null) {
         if (var10000.getEffect().value() == ModMobEffects.PHOSPHORUS_FIRE.value()) {
            val source: Entity = event.getEffectSource()
            if (source is LivingEntity) {
               living.getPersistentData().putInt("SbwPhosphorusFireAttacker", (source as LivingEntity).getId())
            }

            MinecraftUtil.sendPacketToTrackingThis(living as Entity, ClientPhosphorusFireMessage(living.getId(), true))
         }
      }
   }

   @SubscribeEvent
   public fun onEffectExpired(event: Expired) {
      val living: LivingEntity = event.getEntity()
      val var10000: MobEffectInstance = event.getEffectInstance()
      if (var10000 != null) {
         if (var10000.getEffect().value() == ModMobEffects.PHOSPHORUS_FIRE.value()) {
            living.getPersistentData().remove("SbwPhosphorusFireAttacker")
            living.getPersistentData().remove("SbwPhosphorusFireCount")
            MinecraftUtil.sendPacketToTrackingThis(living as Entity, ClientPhosphorusFireMessage(living.getId(), false))
         }
      }
   }

   @SubscribeEvent
   public fun onEffectRemoved(event: Remove) {
      val living: LivingEntity = event.getEntity()
      val var10000: MobEffectInstance = event.getEffectInstance()
      if (var10000 != null) {
         if (var10000.getEffect().value() == ModMobEffects.PHOSPHORUS_FIRE.value()) {
            living.getPersistentData().remove("SbwPhosphorusFireAttacker")
            living.getPersistentData().remove("SbwPhosphorusFireCount")
            MinecraftUtil.sendPacketToTrackingThis(living as Entity, ClientPhosphorusFireMessage(living.getId(), false))
         }
      }
   }

   @SubscribeEvent
   public fun onStartTracking(event: StartTracking) {
      val target: Entity = event.getTarget()
      if (target is LivingEntity && (target as LivingEntity).hasEffect(ModMobEffects.PHOSPHORUS_FIRE)) {
         val var10000: Player = event.getEntity()
         MinecraftUtil.sendPacketToTrackingThis(var10000 as Entity, ClientPhosphorusFireMessage((target as LivingEntity).getId(), true))
      }
   }

   @SubscribeEvent
   public fun onLivingTick(event: Post) {
      val var3: Entity = event.getEntity()
      val var10000: LivingEntity = var3 as? LivingEntity
      if ((var3 as? LivingEntity) != null) {
         if (!var10000.level().isClientSide && var10000.hasEffect(ModMobEffects.PHOSPHORUS_FIRE) && var10000.level().getGameTime() % 1000 == 0L) {
            val var4: Entity = event.getEntity()
            MinecraftUtil.sendPacketToTrackingThis(var4, ClientPhosphorusFireMessage(var10000.getId(), true))
         }
      }
   }
}
