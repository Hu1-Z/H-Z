package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.client.lighting.VehicleLightingHandler
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption
import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.atsuishio.superbwarfare.data.loot.WreckageLootData
import com.atsuishio.superbwarfare.data.loot.WreckageLootDataManager
import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.init.ModParticleTypes
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.ParticleTool
import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.random.Random
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Position
import net.minecraft.core.RegistryAccess
import net.minecraft.core.Direction.Axis
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.vehicle.Boat
import net.minecraft.world.entity.vehicle.Minecart
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.entity.EntityTypeTest
import net.minecraft.world.phys.Vec3
import org.jetbrains.annotations.NotNull
import org.joml.Quaterniond
import org.joml.Quaternionf
import org.joml.Quaternionfc

@SourceDebugExtension(["SMAP\nTurretWreckEntity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 TurretWreckEntity.kt\ncom/atsuishio/superbwarfare/entity/vehicle/TurretWreckEntity\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,525:1\n1869#2:526\n1869#2,2:527\n1870#2:529\n774#2:530\n865#2,2:531\n*S KotlinDebug\n*F\n+ 1 TurretWreckEntity.kt\ncom/atsuishio/superbwarfare/entity/vehicle/TurretWreckEntity\n*L\n298#1:526\n315#1:527,2\n298#1:529\n451#1:530\n451#1:531,2\n*E\n"])
public open class TurretWreckEntity(type: EntityType<TurretWreckEntity>, level: Level) : Entity(type, level) {
   public open var qxO: Float
      internal final set

   public open var qyO: Float
      internal final set

   public open var qzO: Float
      internal final set

   public open var qwO: Float = 1.0F
      internal final set

   public open var supportByVehicle: Boolean
      internal final set

   public open var lastTickSpeed: Double
      internal final set

   public open var lastTickVerticalSpeed: Double
      internal final set

   public open var collisionCoolDown: Int
      internal final set

   public open var lastDamageSource: DamageSource?
      public open get() {
         if (this.level().getGameTime() - this.lastDamageStamp > 40L) {
            this.lastDamageSource = null
         }

         return this.lastDamageSource
      }

      internal final set

   public open var lastDamageStamp: Long
      internal final set

   public open var quaternion: Quaternionf
      public open get() {
         return EntityUtilKt.getValue(QUATERNION, this, $$delegatedProperties[0])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(QUATERNION, this, $$delegatedProperties[0], var1)
      }


   @JvmStatic
   fun `getQuaternion$delegate`(var0: TurretWreckEntity) {
      QUATERNION
   }

   public open var vehicleName: String
      public open get() {
         return EntityUtilKt.getValue(VEHICLE_NAME, this, $$delegatedProperties[1])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(VEHICLE_NAME, this, $$delegatedProperties[1], var1)
      }


   @JvmStatic
   fun `getVehicleName$delegate`(var0: TurretWreckEntity) {
      VEHICLE_NAME
   }

   public open var health: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(HEALTH, this, $$delegatedProperties[2]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(HEALTH, this, $$delegatedProperties[2], var1)
      }


   @JvmStatic
   fun `getHealth$delegate`(var0: TurretWreckEntity) {
      HEALTH
   }

   public open fun canBeCollidedWith(): Boolean {
      return true
   }

   public open fun canCollideWith(pEntity: Entity): Boolean {
      return true
   }

   public open fun isPickable(): Boolean {
      return !this.isRemoved()
   }

   public open fun hurt(source: DamageSource, amount: Float): Boolean {
      val var5: Float = DAMAGE_MODIFIER.compute(this, source, amount)
      this.entityData.set(HEALTH, (this.entityData.get(HEALTH) as java.lang.Number).floatValue() - var5)
      if (this.level() is ServerLevel) {
         val var10000: Level = this.level()
         val serverLevel: ServerLevel = var10000 as ServerLevel
         (var10000 as ServerLevel)
            .playSound(null, BlockPos.containing(this.position() as Position), ModSounds.HIT.get() as SoundEvent, SoundSource.PLAYERS, 1.0F, 1.0F)
            var var10001: ParticleOptions = (ParticleOptions)ModParticleTypes.FIRE_STAR.get()
         ParticleTool.sendParticle(serverLevel, var10001, this.position().x, this.getEyeY(), this.position().z, 2, 0.0, 0.0, 0.0, 0.2, false)
         var10001 = ParticleTypes.SMOKE
         ParticleTool.sendParticle(serverLevel, var10001, this.position().x, this.getEyeY(), this.position().z, 2, 0.0, 0.0, 0.0, 0.01, false)
         this.lastDamageSource = source
         this.lastDamageStamp = this.level().getGameTime()
      }

      return super.hurt(source, var5)
   }

   protected open fun defineSynchedData(builder: Builder) {
      builder.define(QUATERNION, Quaternionf())
      builder.define(VEHICLE_NAME, "GunMu")
      builder.define(HEALTH, 100.0F)
   }

   protected open fun readAdditionalSaveData(compound: CompoundTag) {
      this.entityData.set(QUATERNION, Quaternionf(compound.getFloat("Qx"), compound.getFloat("Qy"), compound.getFloat("Qz"), compound.getFloat("Qw")))
      this.entityData.set(VEHICLE_NAME, compound.getString("VehicleName"))
      this.entityData.set(HEALTH, compound.getFloat("Health"))
   }

   protected open fun addAdditionalSaveData(compound: CompoundTag) {
      val q: Quaternionf = this.entityData.get(QUATERNION) as Quaternionf
      compound.putFloat("Qx", q.x())
      compound.putFloat("Qy", q.y())
      compound.putFloat("Qz", q.z())
      compound.putFloat("Qw", q.w())
      compound.putString("VehicleName", this.entityData.get(VEHICLE_NAME) as java.lang.String)
      val var10002: Any = this.entityData.get(HEALTH)
      compound.putFloat("Health", (var10002 as java.lang.Number).floatValue())
   }

   public open fun baseTick() {
      this.qxO = this.quaternion.x()
      this.qyO = this.quaternion.y()
      this.qzO = this.quaternion.z()
      this.qwO = this.quaternion.w()
      this.lastTickSpeed = Vec3(this.getDeltaMovement().x, this.getDeltaMovement().y + 0.04, this.getDeltaMovement().z).length()
      this.lastTickVerticalSpeed = this.getDeltaMovement().y + 0.04
      if (this.collisionCoolDown > 0) {
         this.collisionCoolDown = this.collisionCoolDown + -1
      }

      super.baseTick()
      val var10001: MoverType = MoverType.SELF
      var var10002: Vec3 = this.getDeltaMovement()
      this.move(var10001, var10002)
      var var4: Float = 0.98F
      if (!this.onGround() && !this.supportByVehicle) {
         this.setQuaternion(Quaterniond(this.getQuaternion(1.0F).rotateX(0.015F + 0.002F * (float)this.getDeltaMovement().y) as Quaternionfc))
      } else {
         val random: BlockPos = this.getBlockPosBelowThatAffectsMyMovement()
         var4 = this.level().getBlockState(random).getFriction(this.level() as LevelReader, random, this) * 0.98F
         var rot: Float = 0.6F
         if (this.getUpVec(1.0F).y < 0.0) {
            rot = -0.6F
         }

         this.setQuaternion(Quaterniond(this.getQuaternion(1.0F).rotateX(rot * (float)this.getFrontVec(1.0F).y) as Quaternionfc))
         this.setQuaternion(Quaterniond(this.getQuaternion(1.0F).rotateZ(rot * (float)this.getRightVec(1.0F).y) as Quaternionfc))
         this.supportByVehicle = false
      }

      if (this.level().isClientSide) {
         VehicleLightingHandler.handleTurretWreckLight(this)
         val var5: Float = 2 * (this.random.nextFloat() - 0.5F)
         val var6: SimpleParticleType = ParticleTypes.LARGE_SMOKE
         val var7: ParticleOptions = var6 as ParticleOptions
         var10002 = Vec3(this.getX(), this.getY() + 0.7F * this.getBbHeight(), this.getZ())
         var var10003: Float = 0.35F * this.getBbWidth()
         var var10004: Level = this.level()
         this.addRandomParticle(var7, var10002, var10003, var10004, 0.01F, 1)
         val var8: SimpleParticleType = ParticleTypes.CAMPFIRE_COSY_SMOKE
         val var9: ParticleOptions = var8 as ParticleOptions
         var10002 = Vec3(this.getX(), this.getY() + 0.7F * this.getBbHeight(), this.getZ())
         var10003 = 0.35F * this.getBbWidth()
         var10004 = this.level()
         this.addRandomParticle(var9, var10002, var10003, var10004, 0.005F, 1)
         val var10: ParticleOptions = CustomCloudOption(1.0F, 0.1F, 0.0F, (int)(240 + 40 * var5), 2.5F + 0.5F * var5, -0.07F, true, true)
         var10002 = Vec3(this.getX(), this.getY() + 0.85F * this.getBbHeight(), this.getZ())
         var10003 = 0.35F * this.getBbWidth()
         var10004 = this.level()
         this.addRandomParticle(var10, var10002, var10003, var10004, 0.01F, 1)
         val var11: ParticleOptions = CustomCloudOption(1.0F, 0.35F, 0.0F, (int)(80 + 40 * var5), 1.5F + 0.5F * var5, -0.07F, false, true)
         var10002 = Vec3(this.getX(), this.getY() + 0.85F * this.getBbHeight(), this.getZ())
         var10003 = 0.3F * this.getBbWidth()
         var10004 = this.level()
         this.addRandomParticle(var11, var10002, var10003, var10004, 0.01F, 1)
      }

      if (this.tickCount % 15 == 0) {
         this.level().playSound(null, this.getOnPos(), SoundEvents.FIRE_AMBIENT, SoundSource.PLAYERS, 1.0F, 1.0F)
      }

      this.setDeltaMovement(this.getDeltaMovement().multiply((double)var4, 0.98, (double)var4).add(0.0, -0.04, 0.0))
      this.health = this.health - 0.1F
      if (this.health <= 0.0F) {
         this.discard()
         CustomExplosion.Builder(this).attacker(null).radius(4.0F).damage(1.0F).keepBlock().explode()
         this.generateWreckageLoot()
      }
   }

   public open fun generateWreckageLoot() {
      val var10000: WreckageLootDataManager = WreckageLootDataManager.INSTANCE
      val var10001: ResourceLocation = ResourceLocation.parse(this.vehicleName)
      val var32: WreckageLootData = var10000.getLootData(var10001)
      if (var32 != null) {
         val pools: java.util.List = var32.pools
         if (!pools.isEmpty()) {
            for (`element$iv` in pools) {
               val pool: WreckageLootData.Pool = `element$iv` as WreckageLootData.Pool
               val type: WreckageLootData.Pool.Type = (`element$iv` as WreckageLootData.Pool).type
               if (type != WreckageLootData.Pool.Type.VEHICLE_ONLY && type != WreckageLootData.Pool.Type.COMPLETE) {
                  val entries: java.util.List = pool.entries
                  if (!entries.isEmpty()) {
                     val source: java.lang.String = pool.source
                     if (!(source == "@Default")) {
                        val var33: DamageSource = this.lastDamageSource
                        if (var33 == null) {
                           continue
                        }

                        val var34: ResourceLocation = ResourceLocation.tryParse(source)
                        if (var34 == null) {
                           continue
                        }

                        if (!var33.is(ResourceKey.create(Registries.DAMAGE_TYPE, var34))) {
                           continue
                        }
                     } else {
                        val var35: DamageSource = this.lastDamageSource
                        if (var35 != null && var35.is(ModDamageTypes.REPAIR_TOOL)) {
                           continue
                        }
                     }

                     val var30: Int = pool.rolls

                     repeat(var30) { var31 ->
                        for (`element$ivx` in entries) {
                           val entry: WreckageLootData.Entry = `element$ivx` as WreckageLootData.Entry
                           val random: Double = Random.Default.nextDouble()
                           val var37: Double
                           if (type === WreckageLootData.Pool.Type.DEFAULT) {
                              val var36: Double = entry.chance
                              val var39: Any = VehicleConfig.TURRET_WRECKAGE_LOOT_RATE.get()
                              var37 = var36 * (var39 as java.lang.Number).doubleValue()
                           } else {
                              var37 = entry.chance
                           }

                           if (!(random > var37)) {
                              val var38: Any = BuiltInRegistries.ITEM.get(ResourceLocation.parse(entry.name))
                              val entity: ItemEntity = ItemEntity(
                                 this.level(), this.getX(), this.getY() + 1, this.getZ(), ItemStack((var38 as Item) as ItemLike, entry.count)
                              )
                              entity.setPickUpDelay(10)
                              this.level().addFreshEntity(entity as Entity)
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public open fun addRandomParticle(particleOptions: ParticleOptions, pos: Vec3, randomPos: Float, level: Level, speed: Float, count: Int) {
      val randomX: Float = 2 * (this.random.nextFloat() - 0.5F)
      val randomY: Float = 2 * (this.random.nextFloat() - 0.5F)
      val randomZ: Float = 2 * (this.random.nextFloat() - 0.5F)

      repeat(count) { var10 ->
         level.addAlwaysVisibleParticle(
            particleOptions,
            true,
            pos.x + (double)(randomPos * randomX),
            pos.y + (double)(randomPos * randomY),
            pos.z + (double)(randomPos * randomZ),
            (double)(randomX * speed),
            (double)(randomY * speed),
            (double)(randomZ * speed)
         )
      }
   }

   private fun lerpRotationToTarget(targetRotation: Quaternionf, lerpFactor: Float) {
      val currentRotation: Quaternionf = this.getQuaternion(1.0F)
      currentRotation.slerp(targetRotation as Quaternionfc, lerpFactor)
      this.setQuaternion(Quaterniond(currentRotation as Quaternionfc))
   }

   public open fun setQuaternion0(quaternion: Quaterniond) {
      this.qxO = (float)quaternion.x
      this.qyO = (float)quaternion.y
      this.qzO = (float)quaternion.z
      this.qwO = (float)quaternion.w
   }

   public open fun setQuaternion(quaternion: Quaterniond) {
      this.quaternion = Quaternionf((float)quaternion.x, (float)quaternion.y, (float)quaternion.z, (float)quaternion.w)
   }

   public open fun getQuaternion(tickDelta: Float): Quaternionf {
      return Quaternionf(
         Mth.lerp(tickDelta, this.qxO, this.quaternion.x()),
         Mth.lerp(tickDelta, this.qyO, this.quaternion.y()),
         Mth.lerp(tickDelta, this.qzO, this.quaternion.z()),
         Mth.lerp(tickDelta, this.qwO, this.quaternion.w())
      )
   }

   public open fun getUpVec(ticks: Float): Vec3 {
      return VehicleVecUtils.getUpVec(this.getQuaternion(ticks))
   }

   public open fun getFrontVec(ticks: Float): Vec3 {
      return VehicleVecUtils.getFrontVec(this.getQuaternion(ticks))
   }

   public open fun getRightVec(ticks: Float): Vec3 {
      return VehicleVecUtils.getRightVec(this.getQuaternion(ticks))
   }

   public open fun move(movementType: MoverType, movement: Vec3) {
      super.move(movementType, movement)
      if (!(this.lastTickSpeed < 0.3) && this.collisionCoolDown <= 0) {
         if (this.verticalCollision && Mth.abs((float)this.lastTickVerticalSpeed) > 0.4) {
            if (!this.level().isClientSide) {
               this.level().playSound(null, this, ModSounds.VEHICLE_STRIKE.get() as SoundEvent, this.getSoundSource(), 1.0F, 1.0F)
            }

            val var10001: Direction = Direction.getNearest(this.getDeltaMovement().x(), this.getDeltaMovement().y(), this.getDeltaMovement().z()).getOpposite()
            this.bounceVertical(var10001)
         }

         if (this.horizontalCollision) {
            val var3: Direction = Direction.getNearest(this.getDeltaMovement().x(), this.getDeltaMovement().y(), this.getDeltaMovement().z()).getOpposite()
            this.bounceHorizontal(var3)
            if (!this.level().isClientSide) {
               this.level().playSound(null, this, ModSounds.VEHICLE_STRIKE.get() as SoundEvent, this.getSoundSource(), 1.0F, 1.0F)
            }
         }
      }
   }

   public fun bounceHorizontal(direction: Direction) {
      val var10000: Axis = direction.getAxis()
      when (if (var10000 == null) -1 else TurretWreckEntity.WhenMappings.$EnumSwitchMapping$0[var10000.ordinal()]) {
         1 -> this.setDeltaMovement(this.getDeltaMovement().multiply(0.8, 0.99, 0.99))
         2 -> this.setDeltaMovement(this.getDeltaMovement().multiply(0.99, 0.99, 0.8))
         else -> {}
      }
   }

   public fun bounceVertical(direction: Direction) {
      this.collisionCoolDown = 4
      if (direction.getAxis() === Axis.Y) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.9, -0.8, 0.9))
      }
   }

   public fun crushEntities() {
      if (!this.isRemoved()) {
         val vec3: Vec3 = this.getDeltaMovement()
         val `$this$filter$iv`: java.util.List = this.level().getEntities(EntityTypeTest.forClass(Entity.class), this.getBoundingBox().move(vec3), { p0: Any ->
            `$tmp0`(p0)
         })
         val entitySize: java.lang.Iterable = `$this$filter$iv`
         val `destination$iv$iv`: java.util.Collection = ArrayList()

         for (f in entitySize) {
            var var30: Boolean
            val entity: Entity = f as Entity
            label97@
            if ((f as Entity).isAlive()) {
               val var10000: ResourceLocation = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType())
               if (entity !is VehicleEntity
                  && entity !is Boat
                  && entity !is Minecart
                  && (entity !is TurretWreckEntity || (entity as TurretWreckEntity).tickCount <= 5)
                  && (entity !is LivingEntity || entity is Player && (entity as Player).isSpectator())) {
                  val var29: Any = VehicleConfig.COLLISION_ENTITY_WHITELIST.get()
                  if (!CollectionsKt.contains(var29 as java.lang.Iterable, var10000.toString())) {
                     var30 = false
                     break@label97
                  }
               }

               var30 = true
            } else {
               var30 = false
            }

            if (var30) {
               `destination$iv$iv`.add(f)
            }
         }

         for (var21 in CollectionsKt.toList(`destination$iv$iv` as java.util.List)) {
            val var22: Double = var21.getBoundingBox().getSize()
            val var23: Double = this.getBoundingBox().getSize()
            var var24: Double = 0.0
            var var26: Double = 0.0
            val v0: Vec3 = vec3.subtract(var21.getDeltaMovement())
            if (this.getDeltaMovement().lengthSqr() < 0.09) {
               return
            }

            if (var21 !is LivingEntity || !(var21 as LivingEntity).hasEffect(ModMobEffects.STRIKE_PROTECTION)) {
               if (var21 is VehicleEntity) {
                  var24 = Mth.clamp((double)((var21 as VehicleEntity).mass / (float)3), 0.25, 4.0)
                  var26 = Mth.clamp((double)((float)3 / (var21 as VehicleEntity).mass), 0.25, 4.0)
               } else {
                  var24 = Mth.clamp(var22 / var23, 0.25, 4.0)
                  var26 = Mth.clamp(var23 / var22, 0.25, 4.0)
               }

               val length: Float = (float)v0.length()
               val velAdd: Vec3 = v0.normalize().scale(0.8 * (double)length)
               if (!(length <= 0.3)) {
                  this.level().playSound(null, this, ModSounds.VEHICLE_STRIKE.get() as SoundEvent, this.getSoundSource(), 1.0F, 1.0F)
                  if (var21 is LivingEntity) {
                     val var31: LivingEntity = var21 as LivingEntity
                     val var10001: RegistryAccess = this.level().registryAccess()
                     var31.hurt(
                        ModDamageTypes.causeVehicleStrikeDamage(var10001, this, this),
                        (float)(var26 * (double)80 * ((double)Mth.abs(length) - 0.3) * ((double)Mth.abs(length) - 0.3))
                     )
                  }

                  this.pushNew((double)-0.3F * var24 * velAdd.x, (double)-0.3F * var24 * velAdd.y, (double)-0.3F * var24 * velAdd.z)
                  if (var21 is VehicleEntity) {
                     val vec31: Vec3 = this.getDeltaMovement().normalize().scale(velAdd.length())
                     (var21 as VehicleEntity).pushNew(var26 * vec31.x, var26 * vec31.y, var26 * vec31.z)
                  } else {
                     val var28: Vec3 = this.getDeltaMovement().normalize().scale(velAdd.length())
                     var21.push(var26 * var28.x, var26 * var28.y, var26 * var28.z)
                  }
               }
            }
         }
      }
   }

   public open fun pushNew(pX: Double, pY: Double, pZ: Double) {
      this.setDeltaMovement(this.getDeltaMovement().add(pX, pY, pZ))
   }

   public open fun onRemovedFromLevel() {
      super.onRemovedFromLevel()
      if (this.level().isClientSide) {
         VehicleLightingHandler.handleTurretWreckExplosion(this)
      }
   }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(TurretWreckEntity.class, EntityDataSerializers.QUATERNION)
      QUATERNION = var10000
      var10000 = SynchedEntityData.defineId(TurretWreckEntity.class, EntityDataSerializers.STRING)
      VEHICLE_NAME = var10000
      var10000 = SynchedEntityData.defineId(TurretWreckEntity.class, EntityDataSerializers.FLOAT)
      HEALTH = var10000
      val var3: DamageModifier = DamageModifier.Companion
         .createDefaultModifier()
         .multiply(0.02F, ModDamageTypes.CUSTOM_EXPLOSION)
         .multiply(0.02F, ModDamageTypes.MINE)
         .multiply(0.02F, ModDamageTypes.PROJECTILE_EXPLOSION)
         val var10002: ResourceKey = DamageTypes.EXPLOSION
      DAMAGE_MODIFIER = var3.multiply(0.02F, var10002)
   }

   public companion object {
      @JvmField
      @NotNull
      public final val QUATERNION: EntityDataAccessor<Quaternionf>

      @JvmField
      @NotNull
      public final val VEHICLE_NAME: EntityDataAccessor<String>

      @JvmField
      @NotNull
      public final val HEALTH: EntityDataAccessor<Float>

      private final val DAMAGE_MODIFIER: DamageModifier
   }
}
