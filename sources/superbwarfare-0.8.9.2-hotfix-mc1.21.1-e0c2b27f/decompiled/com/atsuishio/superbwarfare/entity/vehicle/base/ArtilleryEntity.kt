package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.item.IVehicleInteract
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.TrajectoryCalculator
import com.atsuishio.superbwarfare.tools.VectorToolKt
import java.util.UUID
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import org.jetbrains.annotations.NotNull
import org.joml.Vector3f

@SourceDebugExtension(["SMAP\nArtilleryEntity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ArtilleryEntity.kt\ncom/atsuishio/superbwarfare/entity/vehicle/base/ArtilleryEntity\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,272:1\n1#2:273\n*E\n"])
public open class ArtilleryEntity(type: EntityType<*>, world: Level) : VehicleEntity(type, world) {
   public open var shootVec: Vector3f
      public open get() {
         return EntityUtilKt.getValue(SHOOT_VEC, this, $$delegatedProperties[0])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(SHOOT_VEC, this, $$delegatedProperties[0], var1)
      }


   @JvmStatic
   fun `getShootVec$delegate`(var0: ArtilleryEntity) {
      SHOOT_VEC
   }

   public open var depressed: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(DEPRESSED, this, $$delegatedProperties[1])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(DEPRESSED, this, $$delegatedProperties[1], var1)
      }


   @JvmStatic
   fun `getDepressed$delegate`(var0: ArtilleryEntity) {
      DEPRESSED
   }

   public open var targetPos: BlockPos
      public open get() {
         return EntityUtilKt.getValue(TARGET_POS, this, $$delegatedProperties[2])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(TARGET_POS, this, $$delegatedProperties[2], var1)
      }


   @JvmStatic
   fun `getTargetPos$delegate`(var0: ArtilleryEntity) {
      TARGET_POS
   }

   public open var originPos: BlockPos
      public open get() {
         return EntityUtilKt.getValue(ORIGIN_POS, this, $$delegatedProperties[3])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(ORIGIN_POS, this, $$delegatedProperties[3], var1)
      }


   @JvmStatic
   fun `getOriginPos$delegate`(var0: ArtilleryEntity) {
      ORIGIN_POS
   }

   public open var radius: Int
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(RADIUS, this, $$delegatedProperties[4]).intValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(RADIUS, this, $$delegatedProperties[4], var1)
      }


   @JvmStatic
   fun `getRadius$delegate`(var0: ArtilleryEntity) {
      RADIUS
   }

   public open var lockTurret: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(LOCK_TURRET, this, $$delegatedProperties[5])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(LOCK_TURRET, this, $$delegatedProperties[5], var1)
      }


   @JvmStatic
   fun `getLockTurret$delegate`(var0: ArtilleryEntity) {
      LOCK_TURRET
   }

   public override fun interact(player: Player, hand: InteractionHand): InteractionResult {
      if (this.getGunData("Main") == null) {
         return InteractionResult.SUCCESS
      } else {
         val offStack: ItemStack = player.getOffhandItem()
         val offItem: Item = offStack.getItem()
         if (offItem is IVehicleInteract) {
            val var10000: IVehicleInteract = offItem as IVehicleInteract
            val var10001: VehicleEntity = this
            val res: InteractionResult = var10000.onInteractVehicle(var10001, offStack, player, hand)
            if (res != null) {
               return res
            }
         }

         return super.interact(player, hand)
      }
   }

   public override fun onCrowbarInteract(stack: ItemStack, player: Player, hand: InteractionHand): InteractionResult? {
      val res: InteractionResult = super.onCrowbarInteract(stack, player, hand)
      val var10000: GunData = this.getGunData("Main")
      if (var10000 == null) {
         return res
      } else if (!player.isShiftKeyDown() && !this.isWreck()) {
         if (var10000.ammo.get() > 0 && player.level() is ServerLevel) {
            this.vehicleShoot(player as LivingEntity, "Main", this.targetPos.getCenter())
         }

         return InteractionResult.SUCCESS
      } else {
         return res
      }
   }

   public open fun onAddedToLevel() {
      super.onAddedToLevel()
      val var10001: Vector3f = this.getForward().toVector3f()
      this.shootVec = var10001
   }

   protected override fun defineSynchedData(builder: Builder) {
      super.defineSynchedData(builder)
      builder.define(SHOOT_VEC, this.getForward().toVector3f())
      builder.define(DEPRESSED, false)
      builder.define(TARGET_POS, BlockPos(0, 0, 0))
      builder.define(ORIGIN_POS, BlockPos(0, 0, 0))
      builder.define(RADIUS, 0)
      builder.define(LOCK_TURRET, true)
   }

   public override fun addAdditionalSaveData(compound: CompoundTag) {
      super.addAdditionalSaveData(compound)
      compound.putFloat("ShootVecX", this.shootVec.x)
      compound.putFloat("ShootVecY", this.shootVec.y)
      compound.putFloat("ShootVecZ", this.shootVec.z)
      compound.putBoolean("Depressed", this.depressed)
      compound.putInt("Radius", this.radius)
      compound.putInt("TargetX", this.targetPos.getX())
      compound.putInt("TargetY", this.targetPos.getY())
      compound.putInt("TargetZ", this.targetPos.getZ())
      compound.putInt("OriginX", this.originPos.getX())
      compound.putInt("OriginY", this.originPos.getY())
      compound.putInt("OriginZ", this.originPos.getZ())
   }

   protected override fun readAdditionalSaveData(compound: CompoundTag) {
      super.readAdditionalSaveData(compound)
      if (compound.contains("ShootVecX") && compound.contains("ShootVecY") && compound.contains("ShootVecZ")) {
         this.shootVec = Vector3f(compound.getFloat("ShootVecX"), compound.getFloat("ShootVecY"), compound.getFloat("ShootVecZ"))
      }

      if (compound.contains("Depressed")) {
         this.depressed = compound.getBoolean("Depressed")
      }

      if (compound.contains("Radius")) {
         this.radius = compound.getInt("Radius")
      }

      if (compound.contains("TargetX") && compound.contains("TargetY") && compound.contains("TargetZ")) {
         this.targetPos = BlockPos(compound.getInt("TargetX"), compound.getInt("TargetX"), compound.getInt("TargetZ"))
      }

      if (compound.contains("OriginX") && compound.contains("OriginY") && compound.contains("OriginZ")) {
         this.originPos = BlockPos(compound.getInt("OriginX"), compound.getInt("OriginX"), compound.getInt("OriginZ"))
      }
   }

   public open fun setTarget(stack: ItemStack, entity: Entity?, weaponName: String) {
      if (!this.isWreck()) {
         val parameters: FiringParametersItem.Parameters = firingParameters
         var canAim: Boolean = true
         this.targetPos = parameters.pos
         this.depressed = !parameters.isDepressed
         this.radius = parameters.radius
         val distance: Double = this.targetPos.getCenter().distanceTo(this.getShootPos(weaponName, 1.0F))
         var var10000: Vec3 = this.targetPos.getCenter()
         val randomPos: Vec3 = VectorToolKt.randomPos(var10000, this.radius).add(0.0, -0.5 - 0.0015 * distance, 0.0)
         var10000 = this.getShootPos(weaponName, 1.0F)
         val launchVector: Vec3 = TrajectoryCalculator.calculateLaunchVector(
            var10000, randomPos, (double)this.getProjectileVelocity(weaponName), (double)this.getProjectileGravity(weaponName), this.depressed
         )
         val launchVector2: Vec3 = TrajectoryCalculator.calculateLaunchVector(
            this.getShootPos(weaponName, 1.0F),
            randomPos,
            (double)this.getProjectileVelocity(weaponName),
            (double)this.getProjectileGravity(weaponName),
            !this.depressed
         )
         var component: MutableComponent = Component.literal("")
         val location: MutableComponent = Component.translatable(
            "tips.superbwarfare.mortar.position",
            arrayOf(
               this.getDisplayName(),
               "[${FormatTool.format0D$default(this.getX(), null, 2, null)}, ${FormatTool.format0D$default(this.getY(), null, 2, null)}, ${FormatTool.format0D$default(
                  this.getZ(), null, 2, null
               )}]"
            )
         )
         if (launchVector == null) {
            canAim = false
            component = Component.translatable("tips.superbwarfare.mortar.out_of_range")
         } else {
            val var18: Float = -((float)VehicleVecUtils.getXRotFromVector(launchVector))
            val var21: java.lang.Float = if (launchVector2 != null) (float)VehicleVecUtils.getXRotFromVector(launchVector2) else null
            val angle2: Float = -var21
            if (var18 < -this.getTurretMaxPitch() || var18 > -this.getTurretMinPitch()) {
               if (!(angle2 > -this.getTurretMaxPitch()) || !(angle2 < -this.getTurretMinPitch())) {
                  if (entity is Player) {
                     (entity as Player).displayClientMessage(location.copy().append(component as Component).withStyle(ChatFormatting.RED) as Component, false)
                  }

                  return
               }

               component = Component.translatable("tips.superbwarfare.ballistics.warn2")
               canAim = false
            }

            if (var18 < -this.getTurretMaxPitch()) {
               component = Component.translatable("tips.superbwarfare.ballistics.warn")
               canAim = false
            }
         }

         if (canAim) {
            this.lockTurret = false
            if (launchVector != null) {
               val var22: Vector3f = launchVector.toVector3f()
               if (var22 != null) {
                  this.shootVec = var22
               }
            }
         } else if (entity is Player) {
            (entity as Player).displayClientMessage(location.copy().append(component as Component).withStyle(ChatFormatting.RED) as Component, false)
         }
      }
   }

   public open fun resetTarget(weaponName: String) {
      if (!this.isWreck()) {
         val distance: Double = this.targetPos.getCenter().distanceTo(this.getShootPos(weaponName, 1.0F))
         var var10000: Vec3 = this.targetPos.getCenter()
         val randomPos: Vec3 = VectorToolKt.randomPos(var10000, this.radius).add(0.0, -0.5 - 0.0015 * distance, 0.0)
         var10000 = this.getShootPos(weaponName, 1.0F)
         var10000 = TrajectoryCalculator.calculateLaunchVector(
            var10000, randomPos, (double)this.getProjectileVelocity(weaponName), (double)this.getProjectileGravity(weaponName), this.depressed
         )
         if (var10000 != null) {
            val angle: Float = -((float)VehicleVecUtils.getXRotFromVector(var10000))
            if (angle > -this.getTurretMaxPitch() && angle < -this.getTurretMinPitch()) {
               val var10001: Vector3f = var10000.toVector3f()
               this.shootVec = var10001
            }
         }
      }
   }

   public override fun baseTick() {
      super.baseTick()
      if (!this.isWreck()) {
         val controller: Entity = this.getNthEntity(this.getTurretControllerIndex())
         if (this.getDeltaMovement().horizontalDistanceSqr() > 0.007 && this !is SpArtilleryEntity) {
            this.lockTurret = true
         }

         if (controller != null) {
            val var10001: Vector3f = controller.getViewVector(1.0F).toVector3f()
            this.shootVec = var10001
         } else if (!this.lockTurret) {
            this.turretAutoAimFromVector(Vec3(this.shootVec))
         }
      }
   }

   public override fun vehicleShoot(living: LivingEntity?, weaponName: String, targetPos: Vec3?) {
      this.beforeShoot(living, weaponName)
      super.vehicleShoot(living, weaponName, targetPos)
   }

   public override fun vehicleShoot(living: LivingEntity?, uuid: UUID?, targetPos: Vec3?) {
      this.beforeShoot(living, this.getGunName(this.getSeatIndex(living as Entity)))
      super.vehicleShoot(living, uuid, targetPos)
   }

   public open fun beforeShoot(living: LivingEntity?, weaponName: String? = null) {
      val level: Level = if (living != null) living.level() else null
      if (level is ServerLevel) {
         ParticleTool.spawnBigCannonMuzzleParticles(this.getShootVec("Main", 1.0F), this.getShootPos("Main", 1.0F), level as ServerLevel, this)
      }
   }

   public open fun canBind(): Boolean {
      return false
   }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(ArtilleryEntity.class, EntityDataSerializers.VECTOR3)
      SHOOT_VEC = var10000
      var10000 = SynchedEntityData.defineId(ArtilleryEntity.class, EntityDataSerializers.BOOLEAN)
      DEPRESSED = var10000
      var10000 = SynchedEntityData.defineId(ArtilleryEntity.class, EntityDataSerializers.BLOCK_POS)
      TARGET_POS = var10000
      var10000 = SynchedEntityData.defineId(ArtilleryEntity.class, EntityDataSerializers.INT)
      RADIUS = var10000
      var10000 = SynchedEntityData.defineId(ArtilleryEntity.class, EntityDataSerializers.BOOLEAN)
      LOCK_TURRET = var10000
      var10000 = SynchedEntityData.defineId(ArtilleryEntity.class, EntityDataSerializers.BLOCK_POS)
      ORIGIN_POS = var10000
   }

   public companion object {
      @JvmField
      @NotNull
      public final val SHOOT_VEC: EntityDataAccessor<Vector3f>

      @JvmField
      @NotNull
      public final val DEPRESSED: EntityDataAccessor<Boolean>

      @JvmField
      @NotNull
      public final val TARGET_POS: EntityDataAccessor<BlockPos>

      @JvmField
      @NotNull
      public final val RADIUS: EntityDataAccessor<Int>

      @JvmField
      @NotNull
      public final val LOCK_TURRET: EntityDataAccessor<Boolean>

      @JvmField
      @NotNull
      public final val ORIGIN_POS: EntityDataAccessor<BlockPos>
   }
}
