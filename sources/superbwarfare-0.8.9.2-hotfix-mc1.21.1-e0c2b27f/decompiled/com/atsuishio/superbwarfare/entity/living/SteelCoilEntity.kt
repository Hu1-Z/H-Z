package com.atsuishio.superbwarfare.entity.living

import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.atsuishio.superbwarfare.entity.vehicle.TurretWreckEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.resource.model.EntityModelReloadListener
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import java.util.EnumSet
import java.util.UUID
import java.util.function.Consumer
import net.minecraft.core.NonNullList
import net.minecraft.core.RegistryAccess
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.util.Mth
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.HumanoidArm
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.NeutralMob
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.Goal.Flag
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.vehicle.Boat
import net.minecraft.world.entity.vehicle.Minecart
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.entity.EntityTypeTest
import net.minecraft.world.phys.Vec3

public open class SteelCoilEntity(type: EntityType<SteelCoilEntity>, level: Level) : PathfinderMob(type, level), NeutralMob {
   public open val modelInstance: BakedModelInstance?

   public final var wheelRot: Float
      internal set

   public final var wheelRotO: Float
      internal set

   public open var targetPosition: Vec3
      internal final set

   public open var startCrush: Boolean
      internal final set

   public open var restartCrushTimer: Int
      internal final set

   private final var remainingPersistentAngerTime: Int
   private final var persistentAngerTarget: UUID?
   private final var wasMoving: Boolean

   init {
      val var10001: BakedBedrockModel = EntityModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
      this.targetPosition = Vec3(0.0, 0.0, 0.0)
   }

   public open fun addAdditionalSaveData(pCompound: CompoundTag) {
      super.addAdditionalSaveData(pCompound)
      this.addPersistentAngerSaveData(pCompound)
   }

   public open fun readAdditionalSaveData(pCompound: CompoundTag) {
      super.readAdditionalSaveData(pCompound)
      this.readPersistentAngerSaveData(this.level(), pCompound)
   }

   public open fun hurt(source: DamageSource, amount: Float): Boolean {
      return super.hurt(source, DAMAGE_MODIFIER.compute(this as Entity, source, amount))
   }

   protected open fun registerGoals() {
      this.goalSelector.addGoal(0, SteelCoilEntity.SteelCoilCrushGoal(this))
      this.targetSelector.addGoal(0, HurtByTargetGoal(this, arrayOf(SteelCoilEntity.class)).setAlertOthers(arrayOfNulls(0)) as Goal)
      this.targetSelector.addGoal(2, ResetUniversalAngerTargetGoal(this as Mob, true) as Goal)
   }

   @Deprecated(message = "Deprecated in Java")
   public open fun canBeAffected(pEffectInstance: MobEffectInstance): Boolean {
      return false
   }

   protected open fun getHurtSound(pDamageSource: DamageSource): SoundEvent {
      val var10000: Any = ModSounds.INDICATION_VEHICLE.get()
      return var10000 as SoundEvent
   }

   protected open fun getDeathSound(): SoundEvent {
      val var10000: Any = ModSounds.STEEL_PIPE_DROP.get()
      return var10000 as SoundEvent
   }

   public open fun aiStep() {
      super.aiStep()
      val level: Level = this.level()
      if (level is ServerLevel) {
         this.updatePersistentAnger(level as ServerLevel, true)
      }
   }

   public open fun canCollideWith(entity: Entity): Boolean {
      return entity is SteelCoilEntity
   }

   public open fun canBeCollidedWith(): Boolean {
      return true
   }

   public open fun isPushable(): Boolean {
      return false
   }

   public open fun getArmorSlots(): Iterable<ItemStack> {
      val var10000: NonNullList = NonNullList.withSize(1, ItemStack.EMPTY)
      return var10000 as MutableIterable<ItemStack>
   }

   public open fun getItemBySlot(pSlot: EquipmentSlot): ItemStack {
      val var10000: ItemStack = ItemStack.EMPTY
      return var10000
   }

   public open fun setItemSlot(pSlot: EquipmentSlot, pStack: ItemStack) {
   }

   public open fun causeFallDamage(l: Float, d: Float, source: DamageSource): Boolean {
      return false
   }

   public open fun getMainArm(): HumanoidArm {
      return HumanoidArm.RIGHT
   }

   public open fun baseTick() {
      if (this.level().isClientSide && !this.wasMoving && this.moving()) {
         playMoveSound.accept(this)
      }

      this.wasMoving = this.moving()
      this.wheelRotO = this.wheelRot
      super.baseTick()
      val speed: Float = (float)this.getDeltaMovement().dot(this.getForward())
      if (speed > 0.0F) {
         this.wheelRot += (float) Math.PI * (360.0F / ((float) (Math.PI * 4) / speed))
      }

      if (this.getTarget() != null && this.tickCount % 20 == 0) {
         val var10000: LivingEntity = this.getTarget()
         val var6: Vec3 = var10000.position()
         var var10001: Vec3 = this.position()
         val var10002: LivingEntity = this.getTarget()
         var10001 = var10001.vectorTo(var10002.position()).normalize()
         val var8: Vec3 = this.position()
         val var10003: LivingEntity = this.getTarget()
         val var5: Vec3 = var6.add(var10001.scale(RangesKt.coerceAtLeast(var8.distanceTo(var10003.position()), 1.0)))
         this.targetPosition = var5
      }

      this.crushEntities()
   }

   public open fun moving(): Boolean {
      return this.getDeltaMovement().lengthSqr() > 1.0E-4 && this.onGround()
   }

   public fun isAttackableEntity(entity: Entity): Boolean {
      return entity.isAlive() || entity is Player && !(entity as Player).isCreative() && !(entity as Player).isSpectator()
   }

   protected fun lerpRot(pSourceAngle: Float, pTargetAngle: Float, pMaximumChange: Float): Float {
      var f: Float = Mth.wrapDegrees(pTargetAngle - pSourceAngle)
      if (f > pMaximumChange) {
         f = pMaximumChange
      }

      if (f < -pMaximumChange) {
         f = -pMaximumChange
      }

      var f1: Float = pSourceAngle + f
      if (pSourceAngle + f < 0.0F) {
         f1 += 360.0F
      } else if (f1 > 360.0F) {
         f1 -= 360.0F
      }

      return f1
   }

   public fun getRotation(ticks: Float): Float {
      return Mth.lerp(ticks, this.wheelRotO, this.wheelRot)
   }

   public fun crushEntities() {
      if (!this.isRemoved()) {
         val vec3: Vec3 = this.getDeltaMovement()
         if (!(vec3.lengthSqr() <= 1.0E-4)) {
            val var4: java.util.List = this.level().getEntities(EntityTypeTest.forClass(Entity.class), this.getBoundingBox().move(vec3), { p0: Any ->
               `$tmp0`(p0)
            })

            for (entity in SequencesKt.toList(
               SequencesKt.filter(
                  CollectionsKt.asSequence(var4),
                  lambda_2@{ entity: Entity ->
                     if (!entity.isAlive()) {
                        return@lambda_2 false
                     } else {
                        var var10000: ResourceLocation = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType())
                        if (entity !is VehicleEntity
                           && entity !is Boat
                           && entity !is Minecart
                           && (entity !is TurretWreckEntity || (entity as TurretWreckEntity).tickCount <= 5)
                           && (entity !is LivingEntity || entity is Player && (entity as Player).isSpectator())) {
                           var10000 = (ResourceLocation)VehicleConfig.COLLISION_ENTITY_WHITELIST.get()
                           if (!CollectionsKt.contains(var10000 as java.lang.Iterable, var10000.toString())) {
                              return@lambda_2 false
                           }
                        }

                        return@lambda_2 true
                     }
                  }
               )
            )) {
               val entitySize: Double = entity.getBoundingBox().getSize()
               val thisSize: Double = this.getBoundingBox().getSize()
               var f: Double = 0.0
               var f1: Double = 0.0
               val v0: Vec3 = vec3.subtract(entity.getDeltaMovement())
               val var10001: Vec3 = this.position().vectorTo(entity.position())
               if (VectorToolKt.angleTo(v0, var10001) > 90.0) {
                  return
               }

               if (this.getDeltaMovement().lengthSqr() < 0.04) {
                  return
               }

               if (entity !is LivingEntity || !(entity as LivingEntity).hasEffect(ModMobEffects.STRIKE_PROTECTION)) {
                  if (entity is VehicleEntity) {
                     f = RangesKt.coerceIn((double)((entity as VehicleEntity).mass / (float)30), 0.25, 4.0)
                     f1 = RangesKt.coerceIn((double)((float)30 / (entity as VehicleEntity).mass), 0.25, 4.0)
                  } else {
                     f = RangesKt.coerceIn((double)2 * entitySize / thisSize, 0.25, 4.0)
                     f1 = RangesKt.coerceIn(thisSize / (double)2 * entitySize, 0.25, 4.0)
                  }

                  val length: Float = (float)v0.length()
                  val velAdd: Vec3 = v0.normalize().scale(0.8 * (double)length)
                  if (!(length <= 0.01)) {
                     this.level().playSound(null, this as Entity, ModSounds.VEHICLE_STRIKE.get() as SoundEvent, this.getSoundSource(), 1.0F, 1.0F)
                     val var22: RegistryAccess = this.level().registryAccess()
                     DamageHandlerKt.forceHurt(
                        entity,
                        ModDamageTypes.causeVehicleStrikeDamage(var22, this as Entity, this as Entity),
                        (float)(
                           this.getAttributes().getValue(Attributes.ATTACK_DAMAGE)
                              + f1 * (double)240 * ((double)Mth.abs(length) - 0.01) * ((double)Mth.abs(length) - 0.01)
                        )
                     )
                     this.pushNew((double)-0.3F * f * velAdd.x, (double)-0.3F * f * velAdd.y, (double)-0.3F * f * velAdd.z)
                     if (entity is VehicleEntity) {
                        val vec31: Vec3 = this.getDeltaMovement().normalize().scale(velAdd.length())
                        (entity as VehicleEntity).pushNew(f1 * vec31.x, f1 * vec31.y, f1 * vec31.z)
                     } else {
                        val var21: Vec3 = this.getDeltaMovement().normalize().scale(velAdd.length())
                        entity.push(f1 * var21.x, f1 * var21.y, f1 * var21.z)
                     }
                  }
               }
            }
         }
      }
   }

   public open fun pushNew(pX: Double, pY: Double, pZ: Double) {
      this.setDeltaMovement(this.getDeltaMovement().add(pX, pY, pZ))
   }

   public open fun getRemainingPersistentAngerTime(): Int {
      return this.remainingPersistentAngerTime
   }

   public open fun setRemainingPersistentAngerTime(pRemainingPersistentAngerTime: Int) {
      this.remainingPersistentAngerTime = pRemainingPersistentAngerTime
   }

   public open fun getPersistentAngerTarget(): UUID? {
      return this.persistentAngerTarget
   }

   public open fun setPersistentAngerTarget(pPersistentAngerTarget: UUID?) {
      this.persistentAngerTarget = pPersistentAngerTarget
   }

   public open fun startPersistentAngerTimer() {
      this.remainingPersistentAngerTime = this.random.nextIntBetweenInclusive(20, 30)
   }

   @JvmStatic
   fun {
      var var10000: DamageModifier = DamageModifier.Companion.createDefaultModifier()
      var var10001: ResourceKey = DamageTypes.IN_WALL
      var10000 = var10000.immuneTo(var10001)
      var10001 = DamageTypes.DROWN
      var10000 = var10000.immuneTo(var10001)
      var10001 = DamageTypes.FALL
      var10000 = var10000.immuneTo(var10001)
      var10001 = DamageTypes.IN_FIRE
      var10000 = var10000.immuneTo(var10001)
      var10001 = DamageTypes.ON_FIRE
      var10000 = var10000.immuneTo(var10001)
      var10001 = DamageTypes.CACTUS
      var10000 = var10000.immuneTo(var10001)
      var10001 = DamageTypes.MAGIC
      var10000 = var10000.immuneTo(var10001)
      var var10002: ResourceKey = DamageTypes.EXPLOSION
      var10000 = var10000.multiply(0.5F, var10002)
      var10002 = DamageTypes.PLAYER_EXPLOSION
      var10000 = var10000.multiply(0.5F, var10002).multiply(0.25F, ModTags.DamageTypes.PROJECTILE)
      var10002 = DamageTypes.PLAYER_ATTACK
      DAMAGE_MODIFIER = var10000.multiply(0.5F, var10002).multiply(2.0F, ModDamageTypes.REPAIR_TOOL)
   }

   public companion object {
      public final val MODEL: ResourceLocation
      private final val DAMAGE_MODIFIER: DamageModifier

      public final var playMoveSound: Consumer<SteelCoilEntity>
         internal set

      public fun createAttributes(): Builder {
         val var10000: Builder = PathfinderMob.createMobAttributes()
            .add(Attributes.MOVEMENT_SPEED, 0.25)
            .add(Attributes.MAX_HEALTH, 200.0)
            .add(Attributes.ARMOR, 30.0)
            .add(Attributes.ARMOR_TOUGHNESS, 20.0)
            .add(Attributes.ATTACK_DAMAGE, 5.0)
            .add(Attributes.FOLLOW_RANGE, 64.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
            .add(Attributes.STEP_HEIGHT, 2.0)
            return var10000
      }
   }

   public class SteelCoilCrushGoal(entity: SteelCoilEntity) : Goal {
      public final val entity: SteelCoilEntity

      init {
         this.entity = entity
         this.setFlags(EnumSet.of(Flag.MOVE as java.lang.Enum))
      }

      public open fun canUse(): Boolean {
         return !(this.entity.getHealth() / this.entity.getMaxHealth() > (MiscConfig.STEEL_COIL_AWAKE_PERCENTAGE.get() as java.lang.Number).doubleValue())
            && this.entity.getTarget() != null
         }

      public fun refresh() {
         if (!this.entity.startCrush) {
            this.entity.startCrush = true
            this.entity.restartCrushTimer = 0
         }

         if (this.entity.getTarget() != null) {
            val var10000: SteelCoilEntity = this.entity
            val var10001: LivingEntity = this.entity.getTarget()
            if (!var10000.isAttackableEntity(var10001 as Entity)) {
               this.entity.setTarget(null)
            }
         }
      }

      public open fun start() {
         super.start()
         this.refresh()
      }

      public open fun stop() {
         super.stop()
         this.entity.moveControl.setWantedPosition(this.entity.getX(), this.entity.getY(), this.entity.getZ(), 0.0)
         this.entity.startCrush = false
         this.entity.restartCrushTimer = 0
         this.entity.setTarget(null)
      }

      public open fun canContinueToUse(): Boolean {
         val var10000: LivingEntity = this.entity.getTarget()
         return var10000 != null && var10000.isAlive()
      }

      public open fun tick() {
         super.tick()
         val var10000: LivingEntity = this.entity.getTarget()
         if (var10000 != null) {
            if (this.entity.startCrush) {
               this.entity.restartCrushTimer = this.entity.restartCrushTimer + 1
               val var9: Double = var10000.position().x - this.entity.getX()
               val d1: Double = var10000.position().z - this.entity.getZ()
               if (this.entity.isAttackableEntity(var10000 as Entity)) {
                  this.entity.setYRot(this.entity.lerpRot(this.entity.getYRot(), (float)(Mth.atan2(d1, var9) * 180.0F / (float)Math.PI) - 90.0F, 3.0F))
               }

               this.entity
                  .moveControl
                  .setWantedPosition(
                     this.entity.targetPosition.x,
                     this.entity.targetPosition.y,
                     this.entity.targetPosition.z,
                     RangesKt.coerceIn((double)((float)1 - RangesKt.coerceAtLeast(this.entity.getHealth() / this.entity.getMaxHealth(), 0.0F)) * 5.0, 2.0, 5.0)
                  )
                  if (this.entity.position().distanceToSqr(this.entity.targetPosition) < 2.0 || this.entity.restartCrushTimer > 100) {
                  this.refresh()
                  if (this.entity.getTarget() == null) {
                     this.stop()
                  }
               }
            }
         }
      }
   }
}
