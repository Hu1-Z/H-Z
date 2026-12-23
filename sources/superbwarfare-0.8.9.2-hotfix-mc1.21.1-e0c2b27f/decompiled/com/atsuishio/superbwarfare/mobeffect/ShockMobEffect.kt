package com.atsuishio.superbwarfare.mobeffect

import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.core.BlockPos
import net.minecraft.core.RegistryAccess
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Added
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Expired
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove
import net.neoforged.neoforge.event.tick.EntityTickEvent.Post

@EventBusSubscriber
public object ShockMobEffect : MobEffect(MobEffectCategory.HARMFUL, -256) {
   public const val TAG_ATTACKER: String = "TargetShockAttacker"

   public open fun applyEffectTick(entity: LivingEntity, amplifier: Int): Boolean {
      val attacker: Entity = if (!entity.getPersistentData().contains("TargetShockAttacker"))
         null
         else
         entity.level().getEntity(entity.getPersistentData().getInt("TargetShockAttacker"))
         val var10000: Entity = entity as Entity
      val var10001: RegistryAccess = entity.level().registryAccess()
      DamageHandlerKt.forceHurt(var10000, ModDamageTypes.causeShockDamage(var10001, attacker), (float)2 + 1.25F * (float)amplifier)
      entity.level().playSound(null, entity.getOnPos(), ModSounds.ELECTRIC.get() as SoundEvent, SoundSource.PLAYERS, 1.0F, 1.0F)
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
         if (var10000.getEffect().value() == ModMobEffects.SHOCK.value()) {
            if (living is Player) {
               if (!(living as Player).level().isClientSide()) {
                  (living as Player)
                     .level()
                     .playSound(
                        null,
                        BlockPos.containing((living as Player).getX(), (living as Player).getY(), (living as Player).getZ()),
                        ModSounds.SHOCK.get() as SoundEvent,
                        SoundSource.HOSTILE,
                        1.0F,
                        1.0F
                     )
                  } else {
                  (living as Player)
                     .level()
                     .playLocalSound(
                        (living as Player).getX(),
                        (living as Player).getY(),
                        (living as Player).getZ(),
                        ModSounds.SHOCK.get() as SoundEvent,
                        SoundSource.HOSTILE,
                        1.0F,
                        1.0F,
                        false
                     )
                  }
            }

            val var5: Entity = living as Entity
            val var10001: RegistryAccess = living.level().registryAccess()
            DamageHandlerKt.forceHurt(
               var5, ModDamageTypes.causeShockDamage(var10001, event.getEffectSource()), (float)2 + 1.25F * (float)var10000.getAmplifier()
            )
            val source: Entity = event.getEffectSource()
            if (source is LivingEntity) {
               living.getPersistentData().putInt("TargetShockAttacker", (source as LivingEntity).getId())
            }
         }
      }
   }

   @SubscribeEvent
   public fun onEffectExpired(event: Expired) {
      val living: LivingEntity = event.getEntity()
      val var10000: MobEffectInstance = event.getEffectInstance()
      if (var10000 != null) {
         if (var10000.getEffect().value() == ModMobEffects.SHOCK.value()) {
            living.getPersistentData().remove("TargetShockAttacker")
         }
      }
   }

   @SubscribeEvent
   public fun onEffectRemoved(event: Remove) {
      val living: LivingEntity = event.getEntity()
      val var10000: MobEffectInstance = event.getEffectInstance()
      if (var10000 != null) {
         if (var10000.getEffect().value() == ModMobEffects.SHOCK.value()) {
            living.getPersistentData().remove("TargetShockAttacker")
         }
      }
   }

   @SubscribeEvent
   public fun onLivingTick(event: Post) {
      val var3: Entity = event.getEntity()
      val var10000: LivingEntity = var3 as? LivingEntity
      if ((var3 as? LivingEntity) != null) {
         if (var10000.hasEffect(ModMobEffects.SHOCK)) {
            var10000.setXRot((float)Mth.nextDouble(RandomSource.create(), -23.0, -36.0))
            var10000.xRotO = var10000.getXRot()
         }
      }
   }

   @SubscribeEvent
   public fun onEntityAttacked(event: LivingIncomingDamageEvent) {
      if (event.getEntity() != null) {
         val var10000: Entity = event.getSource().getDirectEntity()
         if (var10000 != null) {
            if (var10000 is LivingEntity && (var10000 as LivingEntity).hasEffect(ModMobEffects.SHOCK)) {
               event.setCanceled(true)
            }
         }
      }
   }

   @JvmStatic
   fun {
      INSTANCE.addAttributeModifier(Attributes.MOVEMENT_SPEED, ResourceLocation.withDefaultNamespace("effect.speed"), -10.0, Operation.ADD_VALUE)
   }
}
