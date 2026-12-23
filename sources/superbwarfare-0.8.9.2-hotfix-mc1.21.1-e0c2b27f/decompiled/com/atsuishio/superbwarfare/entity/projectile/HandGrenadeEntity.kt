package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance
import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.world.phys.ExtendedEntityRayTraceResult
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.item.Item
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult

public open class HandGrenadeEntity : BounceProjectile, BasicGeoProjectileEntity {
   public constructor(type: EntityType<out HandGrenadeEntity>, level: Level) : super(type, level) {
      this.setDamageValue(1.0F)
      this.setExplosionDamageValue((float)(ExplosionConfig.M67_GRENADE_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue())
      this.setExplosionRadiusValue((float)(ExplosionConfig.M67_GRENADE_EXPLOSION_RADIUS.get() as java.lang.Number).intValue())
      this.setHeadShotValue(10.0F)
   }

   public constructor(type: EntityType<out HandGrenadeEntity>, x: Double, y: Double, z: Double, level: Level) : super(type, x, y, z, level) {
      this.setDamageValue(1.0F)
      this.setExplosionDamageValue((float)(ExplosionConfig.M67_GRENADE_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue())
      this.setExplosionRadiusValue((float)(ExplosionConfig.M67_GRENADE_EXPLOSION_RADIUS.get() as java.lang.Number).intValue())
      this.setHeadShotValue(10.0F)
   }

   public constructor(entity: LivingEntity?, level: Level)  {
      val var10001: Any = ModEntities.HAND_GRENADE.get()
      super(var10001 as EntityType<out ThrowableItemProjectile>, entity as Entity, level)
      this.setDamageValue(1.0F)
      this.setExplosionDamageValue((float)(ExplosionConfig.M67_GRENADE_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue())
      this.setExplosionRadiusValue((float)(ExplosionConfig.M67_GRENADE_EXPLOSION_RADIUS.get() as java.lang.Number).intValue())
      this.setHeadShotValue(10.0F)
   }

   protected open fun getDefaultItem(): Item {
      val var10000: Any = ModItems.HAND_GRENADE.get()
      return var10000 as Item
   }

   public override fun canPassThroughFluid(): Boolean {
      return true
   }

   public override fun afterHitBlock(result: BlockHitResult) {
      val resultPos: BlockPos = result.getBlockPos()
      val state: BlockState = this.level().getBlockState(resultPos)
      val event: SoundEvent = state.getBlock().getSoundType(state, this.level() as LevelReader, resultPos, this as Entity).getBreakSound()
      val speed: Double = this.getDeltaMovement().length()
      if (speed > 0.3) {
         this.level()
            .playSound(
               null,
               result.getLocation().x,
               result.getLocation().y,
               result.getLocation().z,
               event,
               SoundSource.AMBIENT,
               Math.min(4.0F, (float)speed / 4.0F + 0.5F),
               1.0F
            )
         }

      val var10001: Direction = result.getDirection()
      this.bounce(var10001)
   }

   public override fun afterHitEntity(result: EntityHitResult) {
      if (result is ExtendedEntityRayTraceResult) {
         val entity: Entity = (result as ExtendedEntityRayTraceResult).getEntity()
         val owner: Entity = this.getOwner()
         if (!(entity == owner) && !(entity == this.getVehicle())) {
            if (this.getDeltaMovement().length() > 0.1 && owner is ServerPlayer) {
               (owner as ServerPlayer)
                  .level()
                  .playSound(null, (owner as ServerPlayer).blockPosition(), ModSounds.INDICATION.get() as SoundEvent, SoundSource.VOICE, 1.0F, 1.0F)
                  MinecraftUtil.sendPacketTo(owner as Player, ClientIndicatorMessage(0, 5))
            }

            val var10001: Direction = Direction.getNearest(this.getDeltaMovement().x(), this.getDeltaMovement().y(), this.getDeltaMovement().z()).getOpposite()
            this.bounce(var10001)
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.25, 1.0, 0.25))
         }
      }
   }

   public override fun tick() {
      super.tick()
      val level: Level = this.level()
      if (level is ServerLevel) {
         val var10000: ServerLevel = level as ServerLevel
         val var10001: SimpleParticleType = ParticleTypes.SMOKE
         ParticleTool.sendParticle(var10000, var10001 as ParticleOptions, this.xo, this.yo, this.zo, 1, 0.0, 0.0, 0.0, 0.01, true)
      }
   }

   public override fun isFastMoving(): Boolean {
      return false
   }

   /** @deprecated */
   @Deprecated(message = "Model location is auto loaded now")
   override fun getModel(): ResourceLocation {
      BasicGeoProjectileEntity.DefaultImpls.getModel(this)
   }

   /** @deprecated */
   @Deprecated(message = "Animation location is auto loaded now")
   override fun getAnimation(): ResourceLocation {
      BasicGeoProjectileEntity.DefaultImpls.getAnimation(this)
   }

   override fun getAnimationInstance(): BasicProjectileAnimationInstance<*>? {
      BasicGeoProjectileEntity.DefaultImpls.getAnimationInstance(this)
   }

   override fun getEmissiveTexture(): ResourceLocation? {
      BasicGeoProjectileEntity.DefaultImpls.getEmissiveTexture(this)
   }

   override fun getHiddenTicks(): Int {
      BasicGeoProjectileEntity.DefaultImpls.getHiddenTicks(this)
   }

   override fun getFlareHiddenTicks(): Int {
      BasicGeoProjectileEntity.DefaultImpls.getFlareHiddenTicks(this)
   }

   override fun getModelInstance(): BakedModelInstance? {
      BasicGeoProjectileEntity.DefaultImpls.getModelInstance(this)
   }
}
