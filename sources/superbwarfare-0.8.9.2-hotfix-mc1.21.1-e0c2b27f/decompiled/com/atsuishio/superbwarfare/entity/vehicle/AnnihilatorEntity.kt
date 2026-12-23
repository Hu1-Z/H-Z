package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.ShootPos
import com.atsuishio.superbwarfare.entity.vehicle.base.ArtilleryEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.network.message.receive.VehicleShootClientMessage
import com.atsuishio.superbwarfare.tools.DamageHandler
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.TraceTool
import java.util.Locale
import java.util.UUID
import kotlin.jvm.internal.Intrinsics
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Position
import net.minecraft.core.RegistryAccess
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.ProjectileUtil
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import org.jetbrains.annotations.NotNull
import org.joml.Math
import org.joml.Matrix4d
import org.joml.Vector4d

@SourceDebugExtension(["SMAP\nAnnihilatorEntity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 AnnihilatorEntity.kt\ncom/atsuishio/superbwarfare/entity/vehicle/AnnihilatorEntity\n+ 2 Strings.kt\nkotlin/text/StringsKt__StringsKt\n*L\n1#1,292:1\n106#2:293\n78#2,22:294\n*S KotlinDebug\n*F\n+ 1 AnnihilatorEntity.kt\ncom/atsuishio/superbwarfare/entity/vehicle/AnnihilatorEntity\n*L\n91#1:293\n91#1:294,22\n*E\n"])
public open class AnnihilatorEntity(type: EntityType<AnnihilatorEntity>, world: Level) : ArtilleryEntity(type, world) {
   init {
      this.noCulling = true
   }

   protected override fun defineSynchedData(builder: Builder) {
      super.defineSynchedData(builder)
      builder.define(LASER_LEFT_LENGTH, 0.0F).define(LASER_MIDDLE_LENGTH, 0.0F).define(LASER_RIGHT_LENGTH, 0.0F)
   }

   public override fun interact(player: Player, hand: InteractionHand): InteractionResult {
      val mainStack: ItemStack = player.getMainHandItem()
      val offStack: ItemStack = player.getOffhandItem()
      if (mainStack.getItem() === ModItems.FIRING_PARAMETERS.get() && player.isCrouching()) {
         this.setTarget(mainStack)
         return InteractionResult.SUCCESS
      } else if (offStack.getItem() === ModItems.FIRING_PARAMETERS.get() && player.isCrouching()) {
         this.setTarget(offStack)
         return InteractionResult.SUCCESS
      } else if (mainStack.is(ModTags.Items.TOOLS_CROWBAR) && !player.isCrouching()) {
         if (this.getChargeProgress() >= 1.0F) {
            this.vehicleShoot(player as LivingEntity, "Main", null)
         }

         return InteractionResult.SUCCESS
      } else {
         return super.interact(player, hand)
      }
   }

   public fun setTarget(stack: ItemStack) {
      if (!this.isWreck()) {
         this.setTargetPos(firingParameters.pos)
      }
   }

   public override fun baseTick() {
      super.baseTick()
      if (!this.isWreck()) {
         val data: GunData = this.getGunData("Main")
         if (data != null) {
            val `$this$trim$iv$iv`: java.lang.CharSequence = data.get(GunProp.PROJECTILE).getId()
            var `startIndex$iv$iv`: Int = 0
            var `endIndex$iv$iv`: Int = `$this$trim$iv$iv`.length() - 1
            var `startFound$iv$iv`: Boolean = false

            while (`startIndex$iv$iv` <= `endIndex$iv$iv`) {
               val var18: Boolean = Intrinsics.compare(`$this$trim$iv$iv`.charAt(if (!`startFound$iv$iv`) `startIndex$iv$iv` else `endIndex$iv$iv`), 32) <= 0
               if (!`startFound$iv$iv`) {
                  if (!var18) {
                     `startFound$iv$iv` = true
                  } else {
                     `startIndex$iv$iv`++
                  }
               } else {
                  if (!var18) {
                     break
                  }

                  `endIndex$iv$iv`--
               }
            }

            val var10000: java.lang.String = `$this$trim$iv$iv`.subSequence(`startIndex$iv$iv`, `endIndex$iv$iv` + 1).toString().toLowerCase(Locale.ROOT)
            val var16: Int = (int)Math.ceil(20.0F / ((float)this.vehicleWeaponRpm("Main") / (float)60))
            if (var10000 == "ray" && this.getChargeProgress() < 1.0F && this.getEnergy() > data.get(GunProp.AMMO_COST_PER_SHOOT).intValue()) {
               this.setChargeProgress(Mth.clamp(this.getChargeProgress() + 1.0F / (float)var16, 0.0F, 1.0F))
            }
         }
      }
   }

   private fun laserLength(pos: Vec3, living: LivingEntity?, data: GunData): Float {
      val result: BlockHitResult = this.level().clip(ClipContext(pos, pos.add(this.getBarrelVector(1.0F).scale(512.0)), Block.COLLIDER, Fluid.NONE, this))
      val hitPos: Vec3 = result.getLocation()
      val blockPos: BlockPos = result.getBlockPos()
      this.causeLaserExplode(hitPos, data, living as Entity)
      if (ExplosionConfig.EXPLOSION_DESTROY.get() as java.lang.Boolean
         && ExplosionConfig.EXTRA_EXPLOSION_EFFECT.get() as java.lang.Boolean
         && this.level().getBlockState(blockPos).getBlock().defaultDestroyTime() != -1.0F) {
         net.minecraft.world.level.block.Block.dropResources(this.level().getBlockState(blockPos), this.level() as LevelAccessor, blockPos, null)
         this.level().destroyBlock(blockPos, true)
      }

      return (float)pos.distanceTo(hitPos)
   }

   private fun laserLengthEntity(pos: Vec3, living: LivingEntity?, data: GunData): Float {
      if (this.level() is ServerLevel) {
         var distance: Double = 262144.0
         var hitResult: HitResult = TraceTool.pickNew(pos, 512.0, this.getBarrelVector(1.0F), this)
         if (hitResult.getType() != Type.MISS) {
            distance = hitResult.getLocation().distanceToSqr(pos)
            if (distance > 5.0 * 5.0) {
               val aabb: Vec3 = hitResult.getLocation()
               val var10000: BlockHitResult = BlockHitResult.miss(aabb, Direction.getNearest(pos.x, pos.y, pos.z), BlockPos.containing(aabb as Position))
               hitResult = var10000 as HitResult
            }
         }

         val var16: Vec3 = this.getBarrelVector(1.0F)
         val result: EntityHitResult = ProjectileUtil.getEntityHitResult(
            this,
            pos,
            pos.add(var16.x * (double)512, var16.y * (double)512, var16.z * (double)512),
            this.getBoundingBox().expandTowards(var16.scale(512.0)).inflate(1.0),
            { it: Entity ->
               !it.isSpectator()
            },
            distance
         )
         if (result != null) {
            val targetPos: Vec3 = result.getLocation()
            val distanceToTarget: Double = pos.distanceToSqr(targetPos)
            if (distanceToTarget > distance || distanceToTarget > 262144.0) {
               val var18: BlockHitResult = BlockHitResult.miss(
                  targetPos, Direction.getNearest(var16.x, var16.y, var16.z), BlockPos.containing(targetPos as Position)
               )
               hitResult = var18 as HitResult
            } else if (distanceToTarget < distance) {
               hitResult = result as HitResult
            }

            if (hitResult.getType() === Type.ENTITY) {
               val passenger: Entity = this.getFirstPassenger()
               val target: Entity = (hitResult as EntityHitResult).getEntity()
               val var10001: RegistryAccess = this.level().registryAccess()
               DamageHandler.doDamage(target, ModDamageTypes.causeLaserDamage(var10001, this, passenger), (float)data.get(GunProp.DAMAGE).doubleValue())
               target.invulnerableTime = 0
               this.causeLaserExplode(targetPos, data, living as Entity)
               return (float)pos.distanceTo(hitResult.getLocation())
            }
         }
      }

      return 512.0F
   }

   private fun causeLaserExplode(vec3: Vec3, gunData: GunData, living: Entity?) {
      this.createCustomExplosion()
         .damage((float)gunData.get(GunProp.EXPLOSION_DAMAGE).doubleValue())
         .radius((float)gunData.get(GunProp.EXPLOSION_RADIUS).doubleValue())
         .attacker(living)
         .position(vec3)
         .explode()
      }

   public override fun vehicleShoot(living: LivingEntity?, weaponName: String, targetPos: Vec3?) {
      if (!this.isWreck()) {
         this.shoot(living, this.getGunData(weaponName))
      }
   }

   public override fun vehicleShoot(living: LivingEntity?, uuid: UUID?, targetPos: Vec3?) {
      if (!this.isWreck()) {
         this.shoot(living, this.getGunData(living as Entity))
      }
   }

   public fun shoot(living: LivingEntity?, gunData: GunData?) {
      if (gunData != null) {
         if (this.level() is ServerLevel) {
            this.setChargeProgress(0.0F)
            this.consumeEnergy(gunData.get(GunProp.AMMO_COST_PER_SHOOT).intValue())
            val transform: Matrix4d = this.getBarrelTransform(1.0F)
            val worldPosition1: Vector4d = this.transformPosition(transform, 2.703, -0.045, 15.75)
            val worldPosition2: Vector4d = this.transformPosition(transform, 0.0, -0.045, 15.75)
            val worldPosition3: Vector4d = this.transformPosition(transform, -2.703, -0.045, 15.75)
            val barrelLeftPos: Vec3 = Vec3(worldPosition1.x, worldPosition1.y, worldPosition1.z)
            val barrelMiddlePos: Vec3 = Vec3(worldPosition2.x, worldPosition2.y, worldPosition2.z)
            val barrelRightPos: Vec3 = Vec3(worldPosition3.x, worldPosition3.y, worldPosition3.z)

            repeat(9) { reloadTime ->
               Mod.Companion
                  .queueServerWork(
                     reloadTime,
                     { 
                        `this$0`.entityData
                           .set(
                              LASER_LEFT_LENGTH,
                              Math.min(
                                 `this$0`.laserLength(`$barrelLeftPos`, `$living`, `$gunData`),
                                 `this$0`.laserLengthEntity(`$barrelLeftPos`, `$living`, `$gunData`)
                              )
                           )
                           `this$0`.entityData
                           .set(
                              LASER_MIDDLE_LENGTH,
                              Math.min(
                                 `this$0`.laserLength(`$barrelMiddlePos`, `$living`, `$gunData`),
                                 `this$0`.laserLengthEntity(`$barrelMiddlePos`, `$living`, `$gunData`)
                              )
                           )
                           `this$0`.entityData
                           .set(
                              LASER_RIGHT_LENGTH,
                              Math.min(
                                 `this$0`.laserLength(`$barrelRightPos`, `$living`, `$gunData`),
                                 `this$0`.laserLengthEntity(`$barrelRightPos`, `$living`, `$gunData`)
                              )
                           )
                        }
                  )
               }

            Mod.Companion
               .queueServerWork((int)Mth.clamp((float)20 / ((float)Math.max(this.vehicleWeaponRpm("Main"), 1) / (float)60), 1.0F, 2.1474836E9F) - 20, { 
                  if (`this$0`.isAlive()) {
                     `this$0`.level().playSound(null, `this$0`.getOnPos(), `$gunData`.get(GunProp.SOUND_INFO).vehicleReload, SoundSource.PLAYERS, 1.0F, 1.0F)
                  }
               })
               if (living != null) {
               val shootPos: ShootPos = gunData.get(GunProp.SHOOT_POS)
               val size: Int = shootPos.positions.size()
               val index: Int = if (shootPos.boundUpWithAmmoAmount) Mth.clamp(gunData.ammo.get() - 1, 0, size) else gunData.fireIndex.get() % size
               val var10002: UUID = living.getUUID()
               val var10003: UUID = this.uuid
               MinecraftUtil.sendPacketToAll(VehicleShootClientMessage(var10002, var10003, index, null, 8, null))
            }

            this.setLaserScale((float)gunData.get(GunProp.SHOOT_ANIMATION_TIME).intValue())
            gunData.shakePlayers(this)
            this.playShootSound3p(living, gunData, barrelMiddlePos)
         }
      }
   }

   public override fun canShoot(living: LivingEntity?): Boolean {
      val gunData: GunData = this.getGunData(this.getSeatIndex(living as Entity))
      return gunData != null
         && gunData.canShoot(this.getAmmoSupplier())
         && this.canConsume(gunData.get(GunProp.AMMO_COST_PER_SHOOT).intValue())
         && !this.isWreck()
      }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(AnnihilatorEntity.class, EntityDataSerializers.FLOAT)
      LASER_LEFT_LENGTH = var10000
      var10000 = SynchedEntityData.defineId(AnnihilatorEntity.class, EntityDataSerializers.FLOAT)
      LASER_MIDDLE_LENGTH = var10000
      var10000 = SynchedEntityData.defineId(AnnihilatorEntity.class, EntityDataSerializers.FLOAT)
      LASER_RIGHT_LENGTH = var10000
   }

   public companion object {
      @JvmField
      @NotNull
      public final val LASER_LEFT_LENGTH: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val LASER_MIDDLE_LENGTH: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val LASER_RIGHT_LENGTH: EntityDataAccessor<Float>
   }
}
