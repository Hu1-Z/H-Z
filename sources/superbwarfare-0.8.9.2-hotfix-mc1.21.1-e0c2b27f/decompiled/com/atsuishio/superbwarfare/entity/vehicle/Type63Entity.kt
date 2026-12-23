package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModSerializers
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.item.projectile.MediumRocketItem
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.OBB
import com.atsuishio.superbwarfare.tools.ParticleTool
import it.unimi.dsi.fastutil.ints.IntArrayList
import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.RegistryAccess
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializer
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.level.entity.EntityTypeTest
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.jetbrains.annotations.NotNull
import org.joml.Math
import org.joml.Vector4d

@SourceDebugExtension(["SMAP\nType63Entity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Type63Entity.kt\ncom/atsuishio/superbwarfare/entity/vehicle/Type63Entity\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,519:1\n774#2:520\n865#2,2:521\n*S KotlinDebug\n*F\n+ 1 Type63Entity.kt\ncom/atsuishio/superbwarfare/entity/vehicle/Type63Entity\n*L\n46#1:520\n46#1:521,2\n*E\n"])
public open class Type63Entity(type: EntityType<Type63Entity>, level: Level) : VehicleEntity(type, level) {
   public final var interactionTick: Double
      internal set

   public final var cooldown: Int
      internal set

   public open var maxStackSize: Int = 1
      internal final set

   private final val allInteractives: List<OBB>
      private final get() {
         val `$this$filterTo$iv$iv`: java.lang.Iterable = this.getOBBs()
         val `destination$iv$iv`: java.util.Collection = ArrayList()

         for (`element$iv$iv` in `$this$filterTo$iv$iv`) {
            if ((`element$iv$iv` as OBB).part === OBB.Part.INTERACTIVE) {
               `destination$iv$iv`.add(`element$iv$iv`)
            }
         }

         return `destination$iv$iv` as MutableList<OBB>
      }


   public final val barrelObbs: List<OBB>
      public final get() {
         return CollectionsKt.take(this.allInteractives, 12)
      }


   public final val pitchController: OBB
      public final get() {
         return this.allInteractives.get(12)
      }


   public final val yawController: OBB
      public final get() {
         return this.allInteractives.get(13)
      }


   public final val hoe1: OBB
      public final get() {
         return this.allInteractives.get(14)
      }


   public final val hoe2: OBB
      public final get() {
         return this.allInteractives.get(15)
      }


   public override fun canBeCollidedWith(): Boolean {
      return true
   }

   public open fun playerTouch(pPlayer: Player) {
      if (!(this.position().distanceTo(pPlayer.position()) > 1.4)
         && pPlayer != this.getFirstPassenger()
         && !(pPlayer.position().y > this.position().y)
         && pPlayer.isShiftKeyDown()) {
         if (!this.level().isClientSide && pPlayer.getY() < this.getY() + this.getBbHeight() && pPlayer.getY() + pPlayer.getBbHeight() > this.getY()) {
            this.setDeltaMovement(
               this.getDeltaMovement()
                  .add(
                     Vec3(pPlayer.position().vectorTo(this.position()).toVector3f())
                        .scale(
                           0.5
                              * Math.min((double)(pPlayer.getBbWidth() * pPlayer.getBbHeight()) / (double)(this.getBbWidth() * this.getBbHeight()), 2.0)
                              * pPlayer.getDeltaMovement().length()
                        )
                  )
            )
            this.setYRot(pPlayer.getYHeadRot())
         }
      }
   }

   protected override fun defineSynchedData(builder: Builder) {
      super.defineSynchedData(builder)
      val list: IntArrayList = IntArrayList()
      val `$this$defineSynchedData_u24lambda_u242`: Int = this.getContainerSize()

      repeat(`$this$defineSynchedData_u24lambda_u242`) { var4 ->
         list.add(-1)
      }

      builder.define(TARGET_PITCH, 0.0F)
      builder.define(TARGET_YAW, 0.0F)
      builder.define(BODY_YAW, 0.0F)
      builder.define(SHOOT_PITCH, 0.0F)
      builder.define(SHOOT_YAW, 0.0F)
      builder.define(LOADED_AMMO, list)
   }

   public override fun addAdditionalSaveData(compound: CompoundTag) {
      super.addAdditionalSaveData(compound)
      var var10002: Any = this.entityData.get(TARGET_PITCH)
      compound.putFloat("Pitch", (var10002 as java.lang.Number).floatValue())
      var10002 = this.entityData.get(TARGET_YAW)
      compound.putFloat("Yaw", (var10002 as java.lang.Number).floatValue())
   }

   public override fun readAdditionalSaveData(compound: CompoundTag) {
      super.readAdditionalSaveData(compound)
      this.entityData.set(TARGET_PITCH, compound.getFloat("Pitch"))
      this.entityData.set(TARGET_YAW, compound.getFloat("Yaw"))
      this.setChanged()
   }

   public override fun interact(player: Player, hand: InteractionHand): InteractionResult {
      val result: InteractionResult = super.interact(player, hand)
      if (result != InteractionResult.PASS) {
         return result
      } else {
         val stack: ItemStack = player.getMainHandItem()
         val lookingObb: OBB = OBB.Companion.getLookingObb(player, MinecraftUtil.getEntityReach(player))
         val level: Level = this.level()
         if (stack.isEmpty()) {
            if (player.isShiftKeyDown()) {
               if (lookingObb === this.hoe1) {
                  if (level is ServerLevel) {
                     this.entityData.set(BODY_YAW, (this.entityData.get(BODY_YAW) as java.lang.Number).floatValue() + 0.2F * (float)this.interactionTick)
                     val var10: Int = this.interactionTick++
                     if (this.cooldown == 0) {
                        this.cooldown = 6
                        val var11: Vec3 = OBB.Companion.vector3dToVec3(this.hoe1.center)
                        (level as ServerLevel)
                           .playSound(
                              null,
                              var11.x,
                              var11.y,
                              var11.z,
                              ModSounds.WHEEL_VEHICLE_STEP.get() as SoundEvent,
                              SoundSource.PLAYERS,
                              0.5F,
                              this.random.nextFloat() * 0.05F + 0.975F
                           )
                        }
                  }

                  player.swing(InteractionHand.MAIN_HAND)
               }

               if (lookingObb === this.hoe2) {
                  if (level is ServerLevel) {
                     this.entityData.set(BODY_YAW, (this.entityData.get(BODY_YAW) as java.lang.Number).floatValue() - 0.2F * (float)this.interactionTick)
                     val var12: Int = this.interactionTick++
                     if (this.cooldown == 0) {
                        this.cooldown = 6
                        val var13: Vec3 = OBB.Companion.vector3dToVec3(this.hoe1.center)
                        (level as ServerLevel)
                           .playSound(
                              null,
                              var13.x,
                              var13.y,
                              var13.z,
                              ModSounds.WHEEL_VEHICLE_STEP.get() as SoundEvent,
                              SoundSource.PLAYERS,
                              0.5F,
                              this.random.nextFloat() * 0.05F + 0.975F
                           )
                        }
                  }

                  player.swing(InteractionHand.MAIN_HAND)
               }
            } else {
               player.swing(InteractionHand.MAIN_HAND)
               if (level is ServerLevel && this.cooldown == 0) {
                  var i: Int = 0

                  for (var8 in this.barrelObbs.size()..i) {
                     if (lookingObb === this.barrelObbs.get(i) && !(this.getItems().get(i) as ItemStack).isEmpty()) {
                        player.addItem((this.getItems().get(i) as ItemStack).copyWithCount(1))
                        val vec3: Vec3 = OBB.Companion.vector3dToVec3(this.barrelObbs.get(i).center)
                        (level as ServerLevel)
                           .playSound(
                              null,
                              vec3.x,
                              vec3.y,
                              vec3.z,
                              ModSounds.TYPE_63_RELOAD.get() as SoundEvent,
                              SoundSource.PLAYERS,
                              1.0F,
                              this.random.nextFloat() * 0.1F + 0.9F
                           )
                           this.cooldown = 5
                        this.getItems().set(i, ItemStack.EMPTY)
                        this.setChanged()
                     }
                  }
               }
            }

            if (lookingObb === this.yawController) {
               this.interactEvent(OBB.Companion.vector3dToVec3(this.yawController.center))
               this.entityData
                  .set(
                     TARGET_YAW,
                     Mth.clamp(
                        (this.entityData.get(TARGET_YAW) as java.lang.Number).floatValue()
                           + (if (player.isShiftKeyDown()) -0.02F else 0.02F) * (float)this.interactionTick,
                        -this.getTurretMaxYaw(),
                        -this.getTurretMinYaw()
                     )
                  )
                  player.swing(InteractionHand.MAIN_HAND)
            }

            if (lookingObb === this.pitchController) {
               this.interactEvent(OBB.Companion.vector3dToVec3(this.pitchController.center))
               this.entityData
                  .set(
                     TARGET_PITCH,
                     Mth.clamp(
                        (this.entityData.get(TARGET_PITCH) as java.lang.Number).floatValue()
                           + (if (player.isShiftKeyDown()) 0.02F else -0.02F) * (float)this.interactionTick,
                        -this.getTurretMaxPitch(),
                        -this.getTurretMinPitch()
                     )
                  )
                  player.swing(InteractionHand.MAIN_HAND)
            }
         }

         if (stack.getItem() is MediumRocketItem) {
            var var14: Int = 0

            for (var17 in this.barrelObbs.size()..var14) {
               if (lookingObb === this.barrelObbs.get(var14)
                  && (this.getItems().get(var14) as ItemStack).isEmpty()
                  && level is ServerLevel
                  && this.cooldown == 0) {
                  val var10002: ItemStack = stack.copyWithCount(1)
                  this.setItem(var14, var10002)
                  if (!player.isCreative()) {
                     stack.shrink(1)
                  }

                  val var19: Vec3 = OBB.Companion.vector3dToVec3(this.barrelObbs.get(var14).center)
                  (level as ServerLevel)
                     .playSound(
                        null,
                        var19.x,
                        var19.y,
                        var19.z,
                        ModSounds.TYPE_63_RELOAD.get() as SoundEvent,
                        SoundSource.PLAYERS,
                        1.0F,
                        this.random.nextFloat() * 0.1F + 0.9F
                     )
                     this.cooldown = 5
                  this.setChanged()
               }

               player.swing(InteractionHand.MAIN_HAND)
            }
         }

         if (this.cooldown == 0 && (stack.is(ModTags.Items.TOOLS_CROWBAR) || stack.is(Items.FLINT_AND_STEEL))) {
            if (this.lookingAtBarrel(player)) {
               var var15: Int = 0

               for (var18 in this.barrelObbs.size()..var15) {
                  if (lookingObb === this.barrelObbs.get(var15) && (this.getItems().get(var15) as ItemStack).getItem() is MediumRocketItem) {
                     this.shoot(player, var15)
                     this.getItems().set(var15, ItemStack.EMPTY)
                     this.setChanged()
                  }
               }

               player.swing(InteractionHand.MAIN_HAND)
            } else {
               repeat(11) { var16 ->
                  if ((this.getItems().get(var16) as ItemStack).getItem() is MediumRocketItem) {
                     this.shoot(player, var16)
                     this.getItems().set(var16, ItemStack.EMPTY)
                     this.setChanged()
                     player.swing(InteractionHand.MAIN_HAND)
                     return InteractionResult.SUCCESS
                  }
               }
            }
         }

         return InteractionResult.FAIL
      }
   }

   public fun lookingAtBarrel(player: Player): Boolean {
      val lookingObb: OBB = OBB.Companion.getLookingObb(player, MinecraftUtil.getEntityReach(player))

      repeat(11) { i ->
         if (lookingObb === this.barrelObbs.get(i)) {
            return true
         }
      }

      return false
   }

   public fun interactEvent(vec3: Vec3) {
      val level: Level = this.level()
      if (level is ServerLevel) {
         val var3: Int = this.interactionTick++
         if (this.cooldown <= 0) {
            this.cooldown = 6
            (level as ServerLevel)
               .playSound(
                  null,
                  vec3.x,
                  vec3.y,
                  vec3.z,
                  ModSounds.HAND_WHEEL_ROT.get() as SoundEvent,
                  SoundSource.PLAYERS,
                  1.0F,
                  this.random.nextFloat() * 0.05F + 0.975F
               )
            }
      }
   }

   public fun shoot(player: Player?, i: Int) {
      val var10000: Any = this.getItems().get(i)
      val item: Item = (var10000 as ItemStack).getItem()
      if (item is MediumRocketItem) {
         val var20: GunData = this.getGunData((item as MediumRocketItem).type.toString())
         if (var20 != null) {
            val shootVelocity: Float = this.getProjectileVelocity(var20)
            val shootSpread: Float = this.getProjectileSpread(var20)
            val shootGravity: Float = this.getProjectileGravity(var20)
            val shootPos: Vec3 = OBB.Companion.vector3dToVec3(this.barrelObbs.get(i).center)
            var var10002: EntityType = (EntityType)ModEntities.MEDIUM_ROCKET.get()
            var10002 = var10002
            val var10003: Double = shootPos.x
            val var10004: Double = shootPos.y
            val var10005: Double = shootPos.z
            val var10006: Level = this.level()
            val entityToSpawn: MediumRocketEntity = MediumRocketEntity(
               var10002,
               var10003,
               var10004,
               var10005,
               var10006,
               (float)var20.get(GunProp.DAMAGE).doubleValue(),
               (float)var20.get(GunProp.EXPLOSION_RADIUS).doubleValue(),
               (float)var20.get(GunProp.EXPLOSION_DAMAGE).doubleValue(),
               0.0F,
               0,
               (item as MediumRocketItem).type,
               var20.get(GunProp.SPREAD_AMOUNT).intValue(),
               var20.get(GunProp.SPREAD_ANGLE).intValue()
            )
            entityToSpawn.durability(var20.get(GunProp.AP_DURABILITY).intValue())
            entityToSpawn.setCustomGravity(shootGravity)
            entityToSpawn.setOwner(player as Entity)
            val barrelVector: Vec3 = this.getBarrelVector(1.0F)
            entityToSpawn.shoot(barrelVector.x, barrelVector.y, barrelVector.z, shootVelocity, shootSpread)
            this.level().addFreshEntity(entityToSpawn as Entity)
            val sound: SoundEvent = var20.get(GunProp.SOUND_INFO).fire3P
            if (sound != null) {
               this.level()
                  .playSound(
                     null,
                     shootPos.x,
                     shootPos.y,
                     shootPos.z,
                     sound,
                     SoundSource.PLAYERS,
                     (float)var20.get(GunProp.SOUND_RADIUS).doubleValue(),
                     this.random.nextFloat() * 0.1F + 0.95F
                  )
               }

            for (entity in this.level()
               .getEntities(
                  EntityTypeTest.forClass(Entity.class),
                  AABB(this.getBoundingBox().getCenter(), this.getBoundingBox().getCenter())
                     .inflate(0.75)
                     .move(barrelVector.scale(-2.0))
                     .expandTowards(barrelVector.scale(-5.0)),
                  { p0: Any ->
                     `$tmp0`(p0)
                  }
               )) {
               val var10001: RegistryAccess = entity.level().registryAccess()
               entity.hurt(ModDamageTypes.causeBurnDamage(var10001, player as Entity), (float)30 - (float)2 * entity.distanceTo(this))
               val force: Double = 4 - 0.7 * entity.distanceTo(this)
               entity.push(-force * barrelVector.x, -force * barrelVector.y, -force * barrelVector.z)
            }

            this.cooldown = 10
            val var19: Level = this.level()
            if (var19 is ServerLevel) {
               val var21: Vec3 = barrelVector.scale(-1.0)
               var var23: Vec3 = shootPos.add(barrelVector.scale(-0.5))
               ParticleTool.spawnMediumCannonMuzzleParticles(var21, var23, var19 as ServerLevel, this)
               val var22: Vec3 = barrelVector.scale(-1.0)
               var23 = shootPos.add(barrelVector.scale(-1.5))
               ParticleTool.spawnMediumCannonMuzzleParticles(var22, var23, var19 as ServerLevel, this)
               var23 = shootPos.add(barrelVector.scale(1.5))
               ParticleTool.spawnMediumCannonMuzzleParticles(barrelVector, var23, var19 as ServerLevel, this)
            }

            var20.shakePlayers(this)
         }
      }
   }

   public override fun baseTick() {
      this.setTurretYRotO(this.getTurretYRot())
      this.setTurretXRotO(this.getTurretXRot())
      this.setLeftWheelRotO(this.getLeftWheelRot())
      this.setRightWheelRotO(this.getRightWheelRot())
      super.baseTick()
      var var10001: Vec3 = this.getDeltaMovement().add(0.0, 0.052 * VehicleVecUtils.getSubmergedHeight(this), 0.0)
      this.setDeltaMovement(var10001)
      if (this.onGround()) {
         val var10002: Float = 90
         val var10003: Vec3 = this.getDeltaMovement()
         val var10004: Vec3 = this.getViewVector(1.0F)
         val f1: Float = 0.35F + 0.5F * java.lang.Math.abs(var10002 - (float)VehicleVecUtils.calculateAngle(var10003, var10004)) / 90
         var10001 = this.getDeltaMovement().add(this.getViewVector(1.0F).normalize().scale(0.05 * this.getDeltaMovement().dot(this.getViewVector(1.0F))))
         this.setDeltaMovement(var10001)
         var10001 = this.getDeltaMovement().multiply((double)f1, 0.99, (double)f1)
         this.setDeltaMovement(var10001)
      } else {
         var10001 = this.getDeltaMovement().multiply(0.99, 0.99, 0.99)
         this.setDeltaMovement(var10001)
      }

      if (this.isInWater()) {
         val var10000: Double = 0.7F - 0.04F * Math.min(VehicleVecUtils.getSubmergedHeight(this), (double)this.getBbHeight())
         val var10: Float = 90
         val var12: Vec3 = this.getDeltaMovement()
         val var13: Vec3 = this.getViewVector(1.0F)
         val var4: Float = (float)(var10000 + 0.08F * java.lang.Math.abs(var10 - (float)VehicleVecUtils.calculateAngle(var12, var13)) / 90)
         this.setDeltaMovement(
            this.getDeltaMovement().add(this.getViewVector(1.0F).normalize().scale(0.04 * this.getDeltaMovement().dot(this.getViewVector(1.0F))))
         )
         this.setDeltaMovement(this.getDeltaMovement().multiply((double)var4, 0.85, (double)var4))
      }

      if (this.cooldown > 0) {
         this.cooldown += -1
      }

      this.interactionTick *= 0.94
      if (this.level() is ServerLevel) {
         this.entityData.set(SHOOT_PITCH, (float)VehicleVecUtils.getXRotFromVector(this.getBarrelVector(1.0F)))
         this.entityData.set(SHOOT_YAW, -((float)VehicleVecUtils.getYRotFromVector(this.getBarrelVector(1.0F))))
      }

      this.entityData.set(BODY_YAW, (this.entityData.get(BODY_YAW) as java.lang.Number).floatValue() * 0.8F)
      val var9: Float = this.getYRot()
      val var11: Any = this.entityData.get(BODY_YAW)
      this.setYRot(var9 + (var11 as java.lang.Number).floatValue())
      this.refreshDimensions()
   }

   public override fun travel() {
      this.setTurretYRot(
         Mth.clamp(
            this.getTurretYRot() + 0.1F * ((this.entityData.get(TARGET_YAW) as java.lang.Number).floatValue() - this.getTurretYRot()),
            -this.getTurretMaxYaw(),
            -this.getTurretMinYaw()
         )
      )
      this.setTurretXRot(
         Mth.clamp(
            this.getTurretXRot() + 0.1F * ((this.entityData.get(TARGET_PITCH) as java.lang.Number).floatValue() - this.getTurretXRot()),
            -this.getTurretMaxPitch(),
            -this.getTurretMinPitch()
         )
      )
      val s0: Double = this.getDeltaMovement().dot(this.getViewVector(1.0F))
      this.setLeftWheelRot((float)((double)this.getLeftWheelRot() - 1.167 * s0))
      this.setRightWheelRot((float)((double)this.getRightWheelRot() - 1.167 * s0))
   }

   public fun getShootPos(pPartialTicks: Float): Vec3 {
      val rootPosition: Vector4d = this.transformPosition(this.getBarrelTransform(pPartialTicks), 0.0, 6.25E-4, -0.44625)
      return Vec3(rootPosition.x, rootPosition.y, rootPosition.z)
   }

   public override fun canPlaceItem(slot: Int, stack: ItemStack): Boolean {
      return false
   }

   public override fun setChanged() {
      super.setChanged()
      val list: ArrayList = ArrayList()
      val var10000: java.util.Iterator = this.getItems().iterator()
      val var2: java.util.Iterator = var10000

      while (var2.hasNext()) {
         val i: Item = (var2.next() as ItemStack).getItem()
         if (i is MediumRocketItem) {
            list.add((i as MediumRocketItem).type.ordinal())
         } else {
            list.add(-1)
         }
      }

      this.entityData.set(LOADED_AMMO, list)
   }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(Type63Entity.class, EntityDataSerializers.FLOAT)
      TARGET_PITCH = var10000
      var10000 = SynchedEntityData.defineId(Type63Entity.class, EntityDataSerializers.FLOAT)
      TARGET_YAW = var10000
      var10000 = SynchedEntityData.defineId(Type63Entity.class, EntityDataSerializers.FLOAT)
      BODY_YAW = var10000
      var10000 = SynchedEntityData.defineId(Type63Entity.class, EntityDataSerializers.FLOAT)
      SHOOT_PITCH = var10000
      var10000 = SynchedEntityData.defineId(Type63Entity.class, EntityDataSerializers.FLOAT)
      SHOOT_YAW = var10000
      var10000 = SynchedEntityData.defineId(Type63Entity.class, ModSerializers.INT_LIST_SERIALIZER.get() as EntityDataSerializer)
      LOADED_AMMO = var10000
   }

   public companion object {
      @JvmField
      @NotNull
      public final val TARGET_PITCH: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val TARGET_YAW: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val BODY_YAW: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val SHOOT_PITCH: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val SHOOT_YAW: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val LOADED_AMMO: EntityDataAccessor<List<Int>>
   }
}
