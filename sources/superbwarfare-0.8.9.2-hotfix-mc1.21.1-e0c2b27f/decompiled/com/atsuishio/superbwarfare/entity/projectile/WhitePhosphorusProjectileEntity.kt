package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.SeekTool
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.RegistryAccess
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.item.Item
import net.minecraft.world.level.Level
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.Vec3

@SourceDebugExtension(["SMAP\nWhitePhosphorusProjectileEntity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 WhitePhosphorusProjectileEntity.kt\ncom/atsuishio/superbwarfare/entity/projectile/WhitePhosphorusProjectileEntity\n+ 2 _Sequences.kt\nkotlin/sequences/SequencesKt___SequencesKt\n*L\n1#1,127:1\n1321#2,2:128\n*S KotlinDebug\n*F\n+ 1 WhitePhosphorusProjectileEntity.kt\ncom/atsuishio/superbwarfare/entity/projectile/WhitePhosphorusProjectileEntity\n*L\n82#1:128,2\n*E\n"])
public open class WhitePhosphorusProjectileEntity : FastThrowableProjectile {
   public constructor(type: EntityType<out WhitePhosphorusProjectileEntity>, world: Level) : super(type, world) {
      this.setExplosionRadiusValue(5.0F)
   }

   public constructor(entity: Entity?, level: Level)  {
      val var10001: Any = ModEntities.WHITE_PHOSPHORUS_PROJECTILE.get()
      super(var10001 as EntityType<out ThrowableItemProjectile>, entity, level)
      this.setExplosionRadiusValue(5.0F)
   }

   protected open fun getDefaultItem(): Item {
      val var10000: Any = ModItems.WP_HEAD.get()
      return var10000 as Item
   }

   public override fun performDamage(entity: Entity, damage: Float, isHeadshot: Boolean) {
      entity.invulnerableTime = 0
      val headShotModifier: Float = if (isHeadshot) this.getHeadShot() else 1.0F
      if (damage > 0.0F) {
         val var10001: RegistryAccess = this.level().registryAccess()
         DamageHandlerKt.forceHurt(entity, ModDamageTypes.causeBurnDamage(var10001, this.getOwner()), damage * headShotModifier)
         entity.invulnerableTime = 0
      }
   }

   public override fun afterHitEntity(result: EntityHitResult) {
      val entity: Entity = result.getEntity()
      if (entity is LivingEntity && !(entity as LivingEntity).level().isClientSide()) {
         (entity as LivingEntity).addEffect(MobEffectInstance(ModMobEffects.PHOSPHORUS_FIRE, 200, 4), this.getOwner())
      }

      super.afterHitEntity(result)
   }

   public override fun afterHitBlock(result: BlockHitResult) {
      val owner: Entity = this.getOwner()
      if (owner != null) {
         val var10001: Vec3 = result.getLocation()
         this.causeWPEffect(var10001, owner)
      }

      this.discard()
   }

   public open fun causeWPEffect(pos: Vec3, shooter: Entity) {
      if (this.level() is ServerLevel) {
         for (`element$iv` in SequencesKt.filter(
            CollectionsKt.asSequence(
               SeekTool.Builder(shooter, false, 2, null)
                  .withinRange(pos, (double)this.getExplosionRadiusValue())
                  .notItsVehicle()
                  .baseFilter()
                  .noVehicle()
                  .build()
            ),
            { it: Entity ->
               it is LivingEntity && (it !is Player || !(it as Player).isCreative())
            }
         )) {
            val it: Entity = `element$iv` as Entity
            val dis: Double = pos.distanceTo((`element$iv` as Entity).position())
            if (this.checkNoClip(it, pos)) {
               val owner: Entity = this.getOwner()
               val var10001: RegistryAccess = this.level().registryAccess()
               DamageHandlerKt.forceHurt(it, ModDamageTypes.causeBurnDamage(var10001, owner), 1.0F)
               it.invulnerableTime = 0
               (it as LivingEntity)
                  .addEffect(
                     MobEffectInstance(
                        ModMobEffects.PHOSPHORUS_FIRE, (int)((double)300 - (double)30 * dis), (int)Math.max((double)this.getExplosionRadiusValue() - dis, 0.0)
                     ),
                     this.getOwner()
                  )
                  if (owner is ServerPlayer) {
                  (owner as ServerPlayer)
                     .level()
                     .playSound(null, (owner as ServerPlayer).blockPosition(), ModSounds.INDICATION.get() as SoundEvent, SoundSource.VOICE, 1.0F, 1.0F)
                     MinecraftUtil.sendPacketTo(owner as Player, ClientIndicatorMessage(0, 5))
               }
            }
         }
      }
   }

   public override fun tick() {
      super.tick()
      this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.02, 0.0))
      this.move(MoverType.SELF, this.getDeltaMovement())
      if (this.level().isClientSide()) {
         this.level().addAlwaysVisibleParticle(ParticleTypes.END_ROD as ParticleOptions, true, this.xo, this.yo, this.zo, 0.0, 0.0, 0.0)
         this.level().addAlwaysVisibleParticle(ParticleTypes.CLOUD as ParticleOptions, true, this.xo, this.yo, this.zo, 0.0, 0.0, 0.0)
      }

      if (this.tickCount > 200 || this.isInWater()) {
         this.discard()
      }
   }
}
