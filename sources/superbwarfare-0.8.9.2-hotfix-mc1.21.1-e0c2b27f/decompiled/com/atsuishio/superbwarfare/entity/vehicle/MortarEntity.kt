package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.SoundInfo
import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.projectile.MortarShellEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.ArtilleryEntity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.item.misc.ArtilleryIndicatorItem
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem
import com.atsuishio.superbwarfare.item.misc.MonitorItem
import com.atsuishio.superbwarfare.item.projectile.MortarShellItem
import com.atsuishio.superbwarfare.network.message.receive.VehicleShootClientMessage
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.SoundTool
import com.atsuishio.superbwarfare.tools.TrajectoryCalculator
import com.atsuishio.superbwarfare.tools.VectorToolKt
import java.util.ArrayList
import java.util.UUID
import net.minecraft.ChatFormatting
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.Level.ExplosionInteraction
import net.minecraft.world.phys.Vec3
import org.jetbrains.annotations.NotNull

public open class MortarEntity(type: EntityType<MortarEntity>, level: Level) : ArtilleryEntity(type, level) {
   private final var shooter: LivingEntity?

   public open var maxStackSize: Int = 1
      internal final set

   public final var intelligent: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(INTELLIGENT, this, $$delegatedProperties[0])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(INTELLIGENT, this, $$delegatedProperties[0], var1)
      }


   @JvmStatic
   fun `getIntelligent$delegate`(var0: MortarEntity) {
      INTELLIGENT
   }

   public constructor(level: Level, yRot: Float)  {
      val var10001: Any = ModEntities.MORTAR.get()
      this(var10001 as EntityType<MortarEntity>, level)
      this.setYRot(yRot)
      this.entityData.set(TARGET_YAW, yRot)
   }

   protected override fun defineSynchedData(builder: Builder) {
      super.defineSynchedData(builder)
      builder.define(INTELLIGENT, false).define(TARGET_PITCH, -70.0F).define(TARGET_YAW, this.getYRot()).define(FIRE_TIME, 0).define(NEED_RESET_TARGET, true)
   }

   public override fun addAdditionalSaveData(compound: CompoundTag) {
      super.addAdditionalSaveData(compound)
      var var10002: Any = this.entityData.get(TARGET_PITCH)
      compound.putFloat("TargetPitch", (var10002 as java.lang.Number).floatValue())
      var10002 = this.entityData.get(TARGET_YAW)
      compound.putFloat("TargetYaw", (var10002 as java.lang.Number).floatValue())
      var10002 = this.entityData.get(INTELLIGENT)
      compound.putBoolean("Intelligent", var10002 as java.lang.Boolean)
   }

   public override fun readAdditionalSaveData(compound: CompoundTag) {
      super.readAdditionalSaveData(compound)
      if (compound.contains("TargetPitch")) {
         this.entityData.set(TARGET_PITCH, compound.getFloat("TargetPitch"))
      }

      if (compound.contains("TargetYaw")) {
         this.entityData.set(TARGET_YAW, compound.getFloat("TargetYaw"))
      }

      if (compound.contains("Intelligent")) {
         this.entityData.set(INTELLIGENT, compound.getBoolean("Intelligent"))
      }
   }

   public override fun vehicleShoot(living: LivingEntity?, weaponName: String, targetPos: Vec3?) {
      if ((CollectionsKt.first(this.getItems() as java.util.List) as ItemStack).getItem() is MortarShellItem) {
         val var10000: GunData = this.getGunData(weaponName)
         if (var10000 != null) {
            val var7: Int = this.entityData.get(FIRE_TIME) as Int
            if (var7 != null && var7 == 0) {
               val soundInfo: SoundInfo = var10000.get(GunProp.SOUND_INFO)
               this.shooter = living
               this.entityData.set(FIRE_TIME, 25)
               if (!this.level().isClientSide()) {
                  this.level().playSound(null, this.getX(), this.getY(), this.getZ(), soundInfo.vehicleReload, SoundSource.PLAYERS, 1.0F, 1.0F)
               }

               val level: Level = this.level()
               if (level is ServerLevel) {
                  if (soundInfo.fire3P != null) {
                     val var8: ServerLevel = level as ServerLevel
                     val var10001: SoundEvent = soundInfo.fire3P
                     val var10002: Vec3 = this.position()
                     SoundTool.playDistantSound(
                        var8,
                        var10001,
                        var10002,
                        (float)((double)0.25F * var10000.get(GunProp.SOUND_RADIUS).doubleValue()),
                        this.random.nextFloat() * 0.1F + (float)1,
                        null
                     )
                  }

                  if (soundInfo.fire3PFar != null) {
                     val var9: ServerLevel = level as ServerLevel
                     val var10: SoundEvent = soundInfo.fire3PFar
                     val var11: Vec3 = this.position()
                     SoundTool.playDistantSound(
                        var9, var10, var11, (float)var10000.get(GunProp.SOUND_RADIUS).doubleValue(), this.random.nextFloat() * 0.1F + (float)1, null
                     )
                  }
               }

               if (this.shooter != null && !level.isClientSide) {
                  val var12: LivingEntity = this.shooter
                  val var13: UUID = var12.getUUID()
                  val var10003: UUID = this.getUUID()
                  MinecraftUtil.sendPacketToAll(VehicleShootClientMessage(var13, var10003, 0, weaponName))
               }
            }
         }
      }
   }

   public override fun interact(player: Player, hand: InteractionHand): InteractionResult {
      val result: InteractionResult = super.interact(player, hand)
      if (result != InteractionResult.PASS) {
         return result
      } else {
         val stack: ItemStack = player.getMainHandItem()
         val mainHandItem: Item = stack.getItem()
         if (mainHandItem is ArtilleryIndicatorItem && this.entityData.get(INTELLIGENT) as java.lang.Boolean) {
            val var7: ArtilleryIndicatorItem = mainHandItem as ArtilleryIndicatorItem
            return var7.bind(stack, player, this)
         } else if (mainHandItem is MonitorItem && !this.entityData.get(INTELLIGENT) as java.lang.Boolean) {
            this.entityData.set(INTELLIGENT, true)
            if (player is ServerPlayer) {
               player.level().playSound(null, (player as ServerPlayer).getOnPos(), SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 0.5F, 1.0F)
            }

            if (!player.isCreative()) {
               stack.shrink(1)
            }

            return InteractionResult.SUCCESS
         } else if (stack.is(ModTags.Items.TOOLS_CROWBAR)) {
            if ((CollectionsKt.first(this.getItems() as java.util.List) as ItemStack).getItem() is MortarShellItem) {
               val var6: Int = this.entityData.get(FIRE_TIME) as Int
               if (var6 != null && var6 == 0 && this.level() is ServerLevel) {
                  this.vehicleShoot(player as LivingEntity, "Main", this.getTargetPos().getCenter())
               }
            }

            return InteractionResult.SUCCESS
         } else {
            if (mainHandItem is MortarShellItem && !player.isShiftKeyDown()) {
               val var10000: Int = this.entityData.get(FIRE_TIME) as Int
               if (var10000 != null && var10000 == 0 && (CollectionsKt.first(this.getItems() as java.util.List) as ItemStack).isEmpty()) {
                  this.getItems().set(0, stack.copyWithCount(1))
                  if (!player.isCreative()) {
                     stack.shrink(1)
                  }

                  this.vehicleShoot(player as LivingEntity, "Main", this.getTargetPos().getCenter())
                  this.entityData.set(NEED_RESET_TARGET, false)
                  return InteractionResult.SUCCESS
               }
            }

            if (player.getMainHandItem().getItem() === ModItems.FIRING_PARAMETERS.get()) {
               val var10001: ItemStack = player.getMainHandItem()
               this.setTarget(var10001, player as Entity, "Main")
            }

            if (player.getOffhandItem().getItem() === ModItems.FIRING_PARAMETERS.get()) {
               val var8: ItemStack = player.getOffhandItem()
               this.setTarget(var8, player as Entity, "Main")
            }

            if (player.isShiftKeyDown()) {
               this.entityData.set(TARGET_YAW, player.getYRot())
            }

            return InteractionResult.FAIL
         }
      }
   }

   public override fun getRetrieveItems(): MutableList<ItemStack> {
      val list: java.util.List = ArrayList()
      list.add(ItemStack(ModItems.MORTAR_DEPLOYER.get() as ItemLike))
      if (this.entityData.get(INTELLIGENT) as java.lang.Boolean) {
         list.add(ItemStack(ModItems.MONITOR.get() as ItemLike))
      }

      if (!(CollectionsKt.first(this.getItems() as java.util.List) == ItemStack.EMPTY)) {
         val var10001: Any = CollectionsKt.first(this.getItems() as java.util.List)
         list.add(var10001)
      }

      return list
   }

   public override fun baseTick() {
      super.baseTick()
      if ((this.entityData.get(FIRE_TIME) as java.lang.Number).intValue() > 0) {
         this.entityData.set(FIRE_TIME, (this.entityData.get(FIRE_TIME) as java.lang.Number).intValue() - 1)
      }

      val var10000: Int = this.entityData.get(FIRE_TIME) as Int
      if (var10000 != null && var10000 == 5 && (CollectionsKt.first(this.getItems() as java.util.List) as ItemStack).getItem() is MortarShellItem) {
         val var4: Level = this.level()
         val pos: GunData = this.getGunData("Main")
         if (var4 is ServerLevel && pos != null) {
            val var7: MortarShellItem.Companion = MortarShellItem.Companion
            val var10001: LivingEntity = this.shooter
            val var10003: Any = CollectionsKt.first(this.getItems() as java.util.List)
            val entityToSpawn: MortarShellEntity = var7.createShell(
               var10001,
               var4,
               var10003 as ItemStack,
               this.getProjectileGravity("Main"),
               (float)pos.get(GunProp.DAMAGE).doubleValue(),
               (float)pos.get(GunProp.EXPLOSION_DAMAGE).doubleValue(),
               (float)pos.get(GunProp.EXPLOSION_RADIUS).doubleValue()
            )
            entityToSpawn.setPos(this.getX(), this.getEyeY(), this.getZ())
            entityToSpawn.shoot(
               this.getLookAngle().x, this.getLookAngle().y, this.getLookAngle().z, this.getProjectileVelocity("Main"), this.getProjectileSpread("Main")
            )
            entityToSpawn.setLife(pos.get(GunProp.PROJECTILE_LIFE).intValue())
            (var4 as ServerLevel).addFreshEntity(entityToSpawn as Entity)
            val var8: Vec3 = this.getLookAngle()
            val var9: Vec3 = Vec3(this.getX(), this.getEyeY(), this.getZ()).add(this.getLookAngle().scale(1.5))
            ParticleTool.spawnMediumCannonMuzzleParticles(var8, var9, var4 as ServerLevel, this)
            this.clearContent()
            if (this.entityData.get(INTELLIGENT) as java.lang.Boolean && this.entityData.get(NEED_RESET_TARGET) as java.lang.Boolean) {
               this.resetTarget("Main")
            }

            this.entityData.set(NEED_RESET_TARGET, true)
            pos.shakePlayers(this)
         }
      }

      var var5: Float = 0.98F
      if (this.onGround()) {
         val var6: BlockPos = this.getBlockPosBelowThatAffectsMyMovement()
         var5 = this.level().getBlockState(var6).getFriction(this.level() as LevelReader, var6, this) * 0.98F
      }

      this.setDeltaMovement(this.getDeltaMovement().multiply((double)var5, 0.98, (double)var5))
      if (this.onGround()) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, -0.9, 1.0))
      }
   }

   public override fun setTarget(stack: ItemStack, entity: Entity?, weaponName: String) {
      val parameters: FiringParametersItem.Parameters = firingParameters
      var canAim: Boolean = true
      this.setTargetPos(parameters.pos)
      this.setDepressed(!parameters.isDepressed)
      this.setRadius(parameters.radius)
      var var10000: Vec3 = this.getTargetPos().getCenter()
      val randomPos: Vec3 = VectorToolKt.randomPos(var10000, this.getRadius()).add(0.0, -1.0, 0.0)
      var10000 = this.getEyePosition()
      val flatTrajectory: Vec3 = TrajectoryCalculator.calculateLaunchVector(
         var10000, randomPos, (double)this.getProjectileVelocity(weaponName), (double)this.getProjectileGravity(weaponName), this.getDepressed()
      )
      var10000 = this.getEyePosition()
      val highTrajectory: Vec3 = TrajectoryCalculator.calculateLaunchVector(
         var10000, randomPos, (double)this.getProjectileVelocity(weaponName), (double)this.getProjectileGravity(weaponName), !this.getDepressed()
      )
      val var16: MutableComponent = Component.literal("")
      var component: Component = var16 as Component
      val var17: MutableComponent = Component.translatable(
         "tips.superbwarfare.mortar.position",
         arrayOf(
            this.getDisplayName(),
            "[${FormatTool.format0D$default(this.getX(), null, 2, null)}, ${FormatTool.format0D$default(this.getY(), null, 2, null)}, ${FormatTool.format0D$default(
               this.getZ(), null, 2, null
            )}]"
         )
      )
      val location: Component = var17 as Component
      var angle: Float = this.getXRot()
      if (flatTrajectory != null && highTrajectory != null) {
         angle = -((float)VehicleVecUtils.getXRotFromVector(flatTrajectory))
         val var13: Float = -((float)VehicleVecUtils.getXRotFromVector(highTrajectory))
         if (angle < -this.getTurretMaxPitch() || angle > -this.getTurretMinPitch()) {
            if (!(var13 > -this.getTurretMaxPitch()) || !(var13 < -this.getTurretMinPitch())) {
               if (entity is Player) {
                  (entity as Player).displayClientMessage(location.copy().append(component).withStyle(ChatFormatting.RED) as Component, false)
               }

               return
            }

            val var19: MutableComponent = Component.translatable("tips.superbwarfare.ballistics.warn2")
            component = var19 as Component
            canAim = false
         }

         if (angle < -this.getTurretMaxPitch()) {
            val var20: MutableComponent = Component.translatable("tips.superbwarfare.ballistics.warn")
            component = var20 as Component
            canAim = false
         }
      } else {
         canAim = false
         val var18: MutableComponent = Component.translatable("tips.superbwarfare.mortar.out_of_range")
         component = var18 as Component
      }

      if (canAim) {
         this.look(randomPos)
         this.entityData.set(TARGET_PITCH, angle)
      } else if (entity is Player) {
         (entity as Player).displayClientMessage(location.copy().append(component).withStyle(ChatFormatting.RED) as Component, false)
      }
   }

   public override fun resetTarget(weaponName: String) {
      var var10000: Vec3 = this.getTargetPos().getCenter()
      val randomPos: Vec3 = VectorToolKt.randomPos(var10000, this.getRadius()).add(0.0, -1.0, 0.0)
      var10000 = this.getEyePosition()
      val launchVector: Vec3 = TrajectoryCalculator.calculateLaunchVector(
         var10000, randomPos, (double)this.getProjectileVelocity(weaponName), (double)this.getProjectileGravity(weaponName), this.getDepressed()
      )
      this.look(randomPos)
      if (launchVector != null) {
         val angle: Float = -((float)VehicleVecUtils.getXRotFromVector(launchVector))
         if (angle > -this.getTurretMaxPitch() && angle < -this.getTurretMinPitch()) {
            this.entityData.set(TARGET_PITCH, angle)
         }
      }
   }

   public fun look(pTarget: Vec3) {
      val vec3: Vec3 = Anchor.EYES.apply(this)
      this.entityData
         .set(TARGET_YAW, Mth.wrapDegrees((float)(Mth.atan2((pTarget.z - vec3.z) * 0.2, (pTarget.x - vec3.x) * 0.2) * 180.0F / (float)Math.PI) - 90.0F))
      }

   public override fun travel() {
      val diffY: Float = Mth.wrapDegrees((this.entityData.get(TARGET_YAW) as java.lang.Number).floatValue() - this.getYRot())
      val diffX: Float = Mth.wrapDegrees((this.entityData.get(TARGET_PITCH) as java.lang.Number).floatValue() - this.getXRot())
      this.setYRot(this.getYRot() + Mth.clamp(0.5F * diffY, -20.0F, 20.0F))
      this.setXRot(Mth.clamp(this.getXRot() + Mth.clamp(0.5F * diffX, -20.0F, 20.0F), -this.getTurretMaxPitch(), -this.getTurretMinPitch()))
   }

   public override fun destroy() {
      val level: Level = this.level()
      if (level is ServerLevel) {
         val x: Double = this.getX()
         val y: Double = this.getY()
         val z: Double = this.getZ()
         (level as ServerLevel).explode(null, x, y, z, 0.0F, ExplosionInteraction.NONE)
         val mortar: ItemEntity = ItemEntity(level, x, y + 1, z, ItemStack(ModItems.MORTAR_DEPLOYER.get() as ItemLike))
         mortar.setPickUpDelay(10)
         (level as ServerLevel).addFreshEntity(mortar as Entity)
         if (this.entityData.get(INTELLIGENT) as java.lang.Boolean) {
            val monitor: ItemEntity = ItemEntity(level, x, y + 1, z, ItemStack(ModItems.MONITOR.get() as ItemLike))
            monitor.setPickUpDelay(10)
            (level as ServerLevel).addFreshEntity(monitor as Entity)
         }
      }

      super.destroy()
      this.discard()
   }

   public override fun setChanged() {
      super.setChanged()
      if (!this.entityData.get(INTELLIGENT) as java.lang.Boolean) {
         this.vehicleShoot(null, "Main", this.getTargetPos().getCenter())
      }
   }

   public override fun getPickResult(): ItemStack? {
      return ItemStack(ModItems.MORTAR_DEPLOYER.get() as ItemLike)
   }

   public override fun canPlaceItem(slot: Int, stack: ItemStack): Boolean {
      if (super.canPlaceItem(slot, stack)) {
         val var10000: Int = this.entityData.get(FIRE_TIME) as Int
         if (var10000 != null && var10000 == 0 && stack.getItem() is MortarShellItem) {
            return true
         }
      }

      return false
   }

   public override fun canBind(): Boolean {
      val var10000: Any = this.entityData.get(INTELLIGENT)
      return var10000 as java.lang.Boolean
   }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(MortarEntity.class, EntityDataSerializers.INT)
      FIRE_TIME = var10000
      var10000 = SynchedEntityData.defineId(MortarEntity.class, EntityDataSerializers.FLOAT)
      TARGET_PITCH = var10000
      var10000 = SynchedEntityData.defineId(MortarEntity.class, EntityDataSerializers.FLOAT)
      TARGET_YAW = var10000
      var10000 = SynchedEntityData.defineId(MortarEntity.class, EntityDataSerializers.BOOLEAN)
      INTELLIGENT = var10000
      var10000 = SynchedEntityData.defineId(MortarEntity.class, EntityDataSerializers.BOOLEAN)
      NEED_RESET_TARGET = var10000
   }

   public companion object {
      @JvmField
      @NotNull
      public final val FIRE_TIME: EntityDataAccessor<Int>

      @JvmField
      @NotNull
      public final val TARGET_PITCH: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val TARGET_YAW: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val INTELLIGENT: EntityDataAccessor<Boolean>

      @JvmField
      @NotNull
      public final val NEED_RESET_TARGET: EntityDataAccessor<Boolean>
   }
}
