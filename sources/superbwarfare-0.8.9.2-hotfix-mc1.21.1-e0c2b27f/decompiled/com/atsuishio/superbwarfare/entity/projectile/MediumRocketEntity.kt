package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance
import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.TraceTool
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import java.util.LinkedHashSet
import kotlin.enums.EnumEntries
import net.minecraft.core.BlockPos
import net.minecraft.core.Position
import net.minecraft.core.RegistryAccess
import net.minecraft.core.Vec3i
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.Item
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.Vec3

public open class MediumRocketEntity : FastThrowableProjectile, BasicGeoProjectileEntity {
   private final var type: com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity.Type? = MediumRocketEntity.Type.AP
   private final var fireProbability: Float
   private final var fireTime: Int
   private final var spreadAmount: Int = 50
   private final var spreadAngle: Int = 15

   public constructor(type: EntityType<out MediumRocketEntity>, world: Level) : super(type, world)
   public constructor(pEntityType: EntityType<out MediumRocketEntity>,
      pX: Double,
      pY: Double,
      pZ: Double,
      pLevel: Level,
      damage: Float,
      radius: Float,
      explosionDamage: Float,
      fireProbability: Float,
      fireTime: Int,
      type: com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity.Type?,
      spreadAmount: Int,
      spreadAngle: Int
   ) : super(pEntityType, pX, pY, pZ, pLevel) {
      this.setDamageValue(damage)
      this.setExplosionRadiusValue(radius)
      this.setExplosionDamageValue(explosionDamage)
      this.fireProbability = fireProbability
      this.fireTime = fireTime
      this.type = type
      this.spreadAmount = spreadAmount
      this.spreadAngle = spreadAngle
   }

   protected open fun getDefaultItem(): Item {
      val var10000: Any = ModItems.SMALL_ROCKET.get()
      return var10000 as Item
   }

   public fun durability(durability: Int): MediumRocketEntity {
      this.setDurability(durability)
      return this
   }

   public open fun isColliding(pPos: BlockPos, pState: BlockState): Boolean {
      return true
   }

   public override fun addAdditionalSaveData(compound: CompoundTag) {
      super.addAdditionalSaveData(compound)
      compound.putFloat("FireProbability", this.fireProbability)
      compound.putInt("FireTime", this.fireTime)
   }

   public override fun readAdditionalSaveData(compound: CompoundTag) {
      super.readAdditionalSaveData(compound)
      if (compound.contains("FireProbability")) {
         this.fireProbability = compound.getFloat("FireProbability")
      }

      if (compound.contains("FireTime")) {
         this.fireTime = compound.getInt("FireTime")
      }
   }

   public override fun afterHitBlock(result: BlockHitResult) {
      val level: Level = this.level()
      if (level is ServerLevel) {
         if (this.type != MediumRocketEntity.Type.AP) {
            val var10001: Vec3 = result.getLocation()
            this.causeExplode(var10001)
            this.discard()
         } else if (ExplosionConfig.EXPLOSION_DESTROY.get() as java.lang.Boolean
            && ExplosionConfig.EXTRA_EXPLOSION_EFFECT.get() as java.lang.Boolean
            && this.getExplosionDestroyValue()) {
            val direction: Vec3 = this.getDeltaMovement().normalize()
            var rayPos: Vec3 = result.getLocation().add(direction.scale(0.01))
            val processedBlocks: java.util.Set = LinkedHashSet()

            repeat(29) { step ->
               if (this.getDurability() <= 0) {
                  this.causeExplode(rayPos)
                  this.discard()
                  return
               }

               val blockPos: BlockPos = BlockPos.containing(rayPos as Position)
               if (!processedBlocks.add(blockPos)) {
                  rayPos = rayPos.add(direction.scale(0.5))
               } else {
                  val blockState: BlockState = (level as ServerLevel).getBlockState(blockPos)
                  val hardness: Float = blockState.getBlock().defaultDestroyTime()
                  if (hardness == -1.0F) {
                     this.causeExplode(rayPos)
                     this.discard()
                     return
                  }

                  if (blockState.isAir()) {
                     rayPos = rayPos.add(direction.scale(0.5))
                  } else {
                     var cost: Int = 0
                     if (blockState.canOcclude() || blockState.getSoundType() == SoundType.GLASS) {
                        cost += 5 + (int)hardness
                     }

                     if (blockState.getSoundType() == SoundType.STONE) {
                        cost += 5
                     }

                     if (blockState.getSoundType() == SoundType.METAL
                        || blockState.getSoundType() == SoundType.COPPER
                        || blockState.getSoundType() == SoundType.NETHERITE_BLOCK) {
                        cost += 25
                     }

                     if (this.getDurability() < cost) {
                        this.causeExplode(rayPos)
                        this.discard()
                        return
                     }

                     (level as ServerLevel).destroyBlock(blockPos, true)
                     this.setDurability(this.getDurability() - cost)
                     val resistance: Double = 0.95 - RangesKt.coerceIn(hardness / (float)100, 0.0F, 1.0F)
                     this.setDeltaMovement(this.getDeltaMovement().scale(resistance))
                     this.setDamage((float)((double)this.getDamageValue() * resistance))
                     this.setExplosionDamage((float)((double)this.getExplosionDamageValue() * resistance))
                     this.setExplosionRadius((float)((double)this.getExplosionRadiusValue() * resistance))
                     val var10000: ServerLevel = level as ServerLevel
                     val var16: Vec3 = Vec3.atCenterOf(blockPos as Vec3i)
                     ParticleTool.cannonHitParticles(var10000, var16)
                     rayPos = rayPos.add(direction.scale(0.5))
                  }
               }
            }

            this.setPos(rayPos.x, rayPos.y, rayPos.z)
         } else {
            this.destroyBlock(result)
         }
      }
   }

   public override fun onHitEntity(result: EntityHitResult) {
      if (this.tickCount >= 2) {
         super.onHitEntity(result)
      }
   }

   public override fun afterHitEntity(result: EntityHitResult) {
      val level: Level = this.level()
      if (level is ServerLevel) {
         val entity: Entity = result.getEntity()
         val owner: Entity = this.getOwner()
         if (owner == null || !(entity == owner.getVehicle())) {
            if (entity is VehicleEntity) {
               val var13: Vec3 = result.getLocation()
               this.causeExplode(var13)
               this.discard()
            } else {
               if (this.type === MediumRocketEntity.Type.AP) {
                  val pos: Vec3 = entity.getBoundingBox().getCenter()
                  val var10002: Vec3 = this.getDeltaMovement()
                  val resultEntities: java.util.List = TraceTool.getEntitiesAlongVector(level, pos, var10002, { it: Entity ->
                     true
                  })
                  var resistance: Double = 1.0

                  for (rayTraceResultEntity in resultEntities) {
                     if (rayTraceResultEntity.entity != null) {
                        resistance *= 0.95
                        val target: Entity = rayTraceResultEntity.entity
                        if (rayTraceResultEntity.entity != entity) {
                           val var10001: RegistryAccess = (level as ServerLevel).registryAccess()
                           DamageHandlerKt.forceHurt(
                              target,
                              ModDamageTypes.causeProjectileHitDamage(var10001, this as Entity, owner),
                              (float)((double)this.getDamageValue() * resistance)
                           )
                           if (target is LivingEntity) {
                              (target as LivingEntity).invulnerableTime = 0
                           }

                           if (target is VehicleEntity) {
                              val var12: Vec3 = (target as VehicleEntity).getBoundingBox().getCenter()
                              this.causeExplode(var12)
                              this.discard()
                              return
                           }
                        }
                     }
                  }

                  this.setDeltaMovement(this.getDeltaMovement().scale(resistance))
                  this.setDamage((float)((double)this.getDamageValue() * resistance))
               }
            }
         }
      }
   }

   public override fun tick() {
      super.tick()
      this.largeTrail()
      if (this.type === MediumRocketEntity.Type.CM
         && this.level()
            .clip(ClipContext(this.position(), this.position().add(this.getDeltaMovement().scale(8.0)), Block.OUTLINE, Fluid.ANY, this as Entity))
            .getType() === net.minecraft.world.phys.HitResult.Type.BLOCK) {
         this.releaseClusterMunitions(this.getOwner())
      }
   }

   public override fun discardAfterExplode(): Boolean {
      return true
   }

   public override fun forceLoadChunk(): Boolean {
      return true
   }

   public open fun releaseClusterMunitions(shooter: Entity?) {
      val level: Level = this.level()
      if (level is ServerLevel) {
         val var10001: Vec3 = this.position()
         ParticleTool.spawnMediumExplosionParticles(level, var10001)
         val var3: Int = this.spreadAmount

         repeat(var3) { var4 ->
            val gunGrenadeEntity: GunGrenadeEntity = GunGrenadeEntity(
               shooter,
               level,
               6 * this.getDamageValue() / this.spreadAmount,
               5 * this.getExplosionDamageValue() / this.spreadAmount,
               this.getExplosionRadiusValue() / 2
            )
            gunGrenadeEntity.setPos(this.position().x, this.position().y, this.position().z)
            gunGrenadeEntity.shoot(
               this.getDeltaMovement().x,
               this.getDeltaMovement().y,
               this.getDeltaMovement().z,
               (float)((double)(this.random.nextFloat() * 0.2F) + (double)0.4F * this.getDeltaMovement().length()),
               (float)this.spreadAngle
            )
            (level as ServerLevel).addFreshEntity(gunGrenadeEntity as Entity)
         }

         this.discard()
      }
   }

   public override fun getSound(): SoundEvent {
      val var10000: Any = ModSounds.ROCKET_FLY.get()
      return var10000 as SoundEvent
   }

   public override fun getVolume(): Float {
      return 0.7F
   }

   public fun setType(type: com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity.Type?) {
      this.type = type
   }

   public fun setSpreadAmount(spreadAmount: Int) {
      this.spreadAmount = spreadAmount
   }

   public fun setSpreadAngle(spreadAngle: Int) {
      this.spreadAngle = spreadAngle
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

   public enum class Type {
      AP,
      HE,
      CM;

      @JvmStatic
      fun getEntries(): EnumEntries<MediumRocketEntity.Type> {
         $ENTRIES
      }
   }
}
