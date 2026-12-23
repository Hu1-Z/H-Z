package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance
import com.atsuishio.superbwarfare.client.particle.CustomSmokeOption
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
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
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
import net.minecraft.world.phys.Vec3

public open class M18SmokeGrenadeEntity : BounceProjectile, BasicGeoProjectileEntity {
   private final var count: Int = 8
   private final var fuse: Int = 100

   public final var red: Float = 1.0F
      private set

   public final var green: Float = 1.0F
      private set

   public final var blue: Float = 1.0F
      private set

   public constructor(type: EntityType<out M18SmokeGrenadeEntity>, level: Level) : super(type, level) {
      this.setDamageValue(1.0F)
      this.setHeadShotValue(5.0F)
   }

   public constructor(type: EntityType<out M18SmokeGrenadeEntity>, x: Double, y: Double, z: Double, world: Level) : super(type, x, y, z, world) {
      this.setDamageValue(1.0F)
      this.setHeadShotValue(5.0F)
   }

   public constructor(entity: LivingEntity?, level: Level, fuse: Int)  {
      val var10001: Any = ModEntities.M18_SMOKE_GRENADE.get()
      super(var10001 as EntityType<out ThrowableItemProjectile>, entity as Entity, level)
      this.count = 8
      this.fuse = 100
      this.red = 1.0F
      this.green = 1.0F
      this.blue = 1.0F
      this.setDamageValue(1.0F)
      this.setHeadShotValue(5.0F)
      this.fuse = fuse
   }

   public override fun addAdditionalSaveData(compound: CompoundTag) {
      super.addAdditionalSaveData(compound)
      compound.putFloat("Fuse", (float)this.fuse)
      compound.putInt("Count", this.count)
      compound.putFloat("RColor", this.red)
      compound.putFloat("GColor", this.green)
      compound.putFloat("BColor", this.blue)
   }

   public override fun readAdditionalSaveData(compound: CompoundTag) {
      super.readAdditionalSaveData(compound)
      if (compound.contains("Fuse")) {
         this.fuse = compound.getInt("Fuse")
      }

      if (compound.contains("Count")) {
         this.count = Mth.clamp(compound.getInt("Count"), 1, 64)
      }

      if (compound.contains("RColor")) {
         this.red = compound.getFloat("RColor")
      }

      if (compound.contains("GColor")) {
         this.green = compound.getFloat("GColor")
      }

      if (compound.contains("BColor")) {
         this.blue = compound.getFloat("BColor")
      }
   }

   public override fun canPassThroughFluid(): Boolean {
      return true
   }

   protected open fun getDefaultItem(): Item {
      val var10000: Any = ModItems.M18_SMOKE_GRENADE.get()
      return var10000 as Item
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

   public override fun afterHitBlock(result: BlockHitResult) {
      val resultPos: BlockPos = result.getBlockPos()
      val state: BlockState = this.level().getBlockState(resultPos)
      val event: SoundEvent = state.getBlock().getSoundType(state, this.level() as LevelReader, resultPos, this as Entity).getBreakSound()
      val speed: Double = this.getDeltaMovement().length()
      if (speed > 0.5) {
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

   public override fun tick() {
      super.tick()
      this.fuse += -1
      if (this.tickCount > 200) {
         this.discard()
      }

      if (this.fuse == -20) {
         this.releaseSmoke()
      }

      val level: Level = this.level()
      if (this.fuse == 0) {
         level.playSound(null, this as Entity, ModSounds.SM0KE_GRENADE_RELEASE.get() as SoundEvent, this.getSoundSource(), 2.0F, 1.0F)
      }

      if (this.fuse <= 0 && this.tickCount % 2 == 0 && level is ServerLevel) {
         ParticleTool.sendParticle(
            level as ServerLevel,
            CustomSmokeOption(this.red, this.green, this.blue),
            this.getX(),
            this.getY() + (double)this.getBbHeight(),
            this.getZ(),
            8,
            0.075,
            0.01,
            0.075,
            0.08,
            true
         )
      }

      if (level is ServerLevel) {
         val var10000: ServerLevel = level as ServerLevel
         val var10001: SimpleParticleType = ParticleTypes.SMOKE
         ParticleTool.sendParticle(var10000, var10001 as ParticleOptions, this.xo, this.yo, this.zo, 1, 0.0, 0.0, 0.0, 0.01, true)
      }
   }

   public open fun releaseSmoke() {
      val vec3: Vec3 = Vec3(1.0, 0.05, 0.0)
      var i: Int = 0

      for (var3 in this.count..i) {
         var var10002: EntityType = (EntityType)ModEntities.SMOKE_DECOY.get()
         var10002 = var10002
         val var10003: Level = this.level()
         val decoy: SmokeDecoyEntity = SmokeDecoyEntity(var10002, var10003, false)
         decoy.setPos(this.getX(), this.getY() + (double)this.getBbHeight(), this.getZ())
         val var10001: Entity = this as Entity
         val var6: Vec3 = vec3.yRot((float)i * (360.0F / (float)this.count) * (float) (Math.PI / 180.0))
         decoy.decoyShoot(var10001, var6, 1.5F, 5.0F)
         this.level().addFreshEntity(decoy)
      }
   }

   public override fun getCustomGravity(): Float {
      return 0.07F
   }

   public fun setColor(r: Float, g: Float, b: Float): M18SmokeGrenadeEntity {
      this.red = r
      this.green = g
      this.blue = b
      return this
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
