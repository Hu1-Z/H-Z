package com.atsuishio.superbwarfare.entity.living

import com.atsuishio.superbwarfare.capability.energy.SyncedEntityEnergyStorage
import com.atsuishio.superbwarfare.client.animation.entity.DPSGeneratorAnimationInstance
import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.resource.model.EntityModelReloadListener
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.SoundToolKt
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import kotlin.math.MathKt
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.NonNullList
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.HumanoidArm
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.Entity.RemovalReason
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.energy.IEnergyStorage
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent
import org.jetbrains.annotations.NotNull

public open class DPSGeneratorEntity(type: EntityType<DPSGeneratorEntity>, level: Level) : LivingEntity(type, level) {
   public final val animationInstance: DPSGeneratorAnimationInstance? = if (this.level().isClientSide) DPSGeneratorAnimationInstance(this) else null
   public open val modelInstance: BakedModelInstance?
   private final var damageDealt: Float
   public final val energyStorage: SyncedEntityEnergyStorage

   init {
      val var10001: BakedBedrockModel = EntityModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
      val var10006: SynchedEntityData = this.entityData
      this.energyStorage = SyncedEntityEnergyStorage(5120, 0, 2560, var10006, ENERGY)
      this.noCulling = true
   }

   public open var downTime: Int
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(DOWN_TIME, this, $$delegatedProperties[0]).intValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(DOWN_TIME, this, $$delegatedProperties[0], var1)
      }


   @JvmStatic
   fun `getDownTime$delegate`(var0: DPSGeneratorEntity) {
      DOWN_TIME
   }

   public open var energy: Int
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(ENERGY, this, $$delegatedProperties[1]).intValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(ENERGY, this, $$delegatedProperties[1], var1)
      }


   @JvmStatic
   fun `getEnergy$delegate`(var0: DPSGeneratorEntity) {
      ENERGY
   }

   public open var generatorLevel: Int
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(LEVEL, this, $$delegatedProperties[2]).intValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(LEVEL, this, $$delegatedProperties[2], var1)
      }


   @JvmStatic
   fun `getGeneratorLevel$delegate`(var0: DPSGeneratorEntity) {
      LEVEL
   }

   protected open fun defineSynchedData(builder: Builder) {
      super.defineSynchedData(builder)
      builder.define(DOWN_TIME, 0).define(ENERGY, 0).define(LEVEL, 0)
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

   public open fun shouldRenderAtSqrDistance(pDistance: Double): Boolean {
      return true
   }

   public open fun addAdditionalSaveData(compound: CompoundTag) {
      super.addAdditionalSaveData(compound)
      compound.putInt("Level", this.generatorLevel)
      val var10000: IEnergyStorage = this.getCapability(EnergyStorage.ENTITY, Direction.DOWN) as IEnergyStorage
      if (var10000 != null) {
         compound.putInt("Energy", var10000.getEnergyStored())
      }
   }

   public open fun readAdditionalSaveData(compound: CompoundTag) {
      super.readAdditionalSaveData(compound)
      this.generatorLevel = compound.getInt("Level")
      val var10000: IEnergyStorage = this.getCapability(EnergyStorage.ENTITY, Direction.DOWN) as IEnergyStorage
      if (var10000 != null) {
         (var10000 as SyncedEntityEnergyStorage).setEnergy(compound.getInt("Energy"))
         (var10000 as SyncedEntityEnergyStorage).setCapacity(this.maxEnergy)
         (var10000 as SyncedEntityEnergyStorage).setMaxExtract(this.maxTransfer)
      }
   }

   public open fun hurt(source: DamageSource, amount: Float): Boolean {
      var amountx: Float = DAMAGE_MODIFIER.compute(this as Entity, source, amount)
      if (source.is(DamageTypes.GENERIC_KILL)) {
         this.remove(RemovalReason.KILLED)
         return super.hurt(source, amountx)
      } else {
         this.damageDealt += amountx
         if (this.getHealth() < 0.01) {
            amountx = 0.0F
         }

         if (!this.level().isClientSide()) {
            this.level()
               .playSound(null, BlockPos.containing(this.getX(), this.getY(), this.getZ()), ModSounds.HIT.get() as SoundEvent, SoundSource.BLOCKS, 1.0F, 1.0F)
            } else {
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), ModSounds.HIT.get() as SoundEvent, SoundSource.BLOCKS, 1.0F, 1.0F, false)
         }

         return super.hurt(source, (float)((double)amountx / Math.pow(2.0, (double)this.generatorLevel)))
      }
   }

   public open fun isPickable(): Boolean {
      return this.downTime == 0
   }

   public fun faceTowards(x: Double, z: Double) {
      this.lookAt(Anchor.EYES, Vec3(x, this.getY(), z))
      this.setXRot(0.0F)
      this.xRotO = this.getXRot()
      this.yHeadRotO = this.getYRot()
      this.yBodyRotO = this.getYRot()
   }

   public fun facePlayer(player: Player) {
      this.faceTowards(player.getX(), player.getZ())
   }

   public open fun interact(player: Player, hand: InteractionHand): InteractionResult {
      if (!player.getMainHandItem().isEmpty() && !player.getMainHandItem().is(ModTags.Items.TOOLS_CROWBAR)) {
         return InteractionResult.PASS
      } else {
         if (player.isShiftKeyDown()) {
            if (!this.level().isClientSide()) {
               this.discard()
            }

            if (!player.getAbilities().instabuild) {
               player.addItem(ItemStack(ModItems.DPS_GENERATOR_DEPLOYER.get() as ItemLike))
            }
         } else {
            this.facePlayer(player)
            this.downTime = 0
         }

         val var10000: InteractionResult = InteractionResult.sidedSuccess(this.level().isClientSide())
         return var10000
      }
   }

   public open fun tick() {
      super.tick()
      if (this.yHeadRot != this.getYRot() || this.yBodyRot != this.getYRot()) {
         this.yHeadRot = this.getYRot()
         this.yBodyRot = this.getYRot()
         this.yHeadRotO = this.getYRot()
         this.yBodyRotO = this.getYRot()
      }

      if (this.downTime > 0) {
         this.downTime = this.downTime - 1
      }

      if (this.tickCount % 20 == 0) {
         val damage: Float = this.getMaxHealth() - this.getHealth()
         val var10000: IEnergyStorage = this.getCapability(EnergyStorage.ENTITY, Direction.DOWN) as IEnergyStorage
         if (var10000 == null) {
            return
         }

         if (damage > 0.0F) {
            if (this.getLastDamageSource() != null) {
               val var6: DamageSource = this.getLastDamageSource()
               val attacker: Entity = var6.getEntity()
               if (attacker is Player && !this.level().isClientSide) {
                  val var7: DamageSource = this.getLastDamageSource()
                  (attacker as Player)
                     .displayClientMessage(
                        Component.translatable(
                           "tips.superbwarfare.dps_generator.dps",
                           arrayOf(
                              FormatTool.format1DZ$default(
                                 (double)(if (var7.is(ModDamageTypes.BEAST)) java.lang.Float.POSITIVE_INFINITY else this.damageDealt), null, 2, null
                              )
                           )
                        ) as Component,
                        true
                     )
                  }
            }

            (var10000 as SyncedEntityEnergyStorage).setMaxReceive((var10000 as SyncedEntityEnergyStorage).getMaxEnergyStored())
            (var10000 as SyncedEntityEnergyStorage)
               .receiveEnergy(
                  MathKt.roundToInt(128.0 * (double)Math.max(this.generatorLevel, 1) * Math.pow(2.0, (double)this.generatorLevel) * (double)damage), false
               )
               (var10000 as SyncedEntityEnergyStorage).setMaxReceive(0)
         }

         this.chargeBlockBelow()
         if (this.getHealth() < 0.01) {
            this.generatorLevel = Math.min(this.generatorLevel + 1, 7)
            (var10000 as SyncedEntityEnergyStorage).setCapacity(this.maxEnergy)
            (var10000 as SyncedEntityEnergyStorage).setMaxExtract(this.maxTransfer)
            if (!this.level().isClientSide()) {
               this.level()
                  .playSound(
                     null,
                     BlockPos.containing(this.getX(), this.getY(), this.getZ()),
                     ModSounds.DPS_GENERATOR_EVOLVE.get() as SoundEvent,
                     SoundSource.BLOCKS,
                     0.5F,
                     1.0F
                  )
               } else {
               this.level()
                  .playLocalSound(
                     this.getX(), this.getY(), this.getZ(), ModSounds.DPS_GENERATOR_EVOLVE.get() as SoundEvent, SoundSource.BLOCKS, 0.5F, 1.0F, false
                  )
               }
         }

         this.setHealth(this.getMaxHealth())
         this.damageDealt = 0.0F
      }
   }

   public open fun getDeltaMovement(): Vec3 {
      return Vec3(0.0, 0.0, 0.0)
   }

   public open fun isPushable(): Boolean {
      return false
   }

   public open fun getMainArm(): HumanoidArm {
      return HumanoidArm.RIGHT
   }

   protected open fun doPush(entityIn: Entity) {
   }

   protected open fun pushEntities() {
   }

   public open fun setNoGravity(ignored: Boolean) {
      super.setNoGravity(true)
   }

   public open fun aiStep() {
      super.aiStep()
      this.updateSwingTime()
      this.setNoGravity(true)
   }

   protected open fun tickDeath() {
      this.deathTime++
      if (this.deathTime >= 100) {
         this.spawnAtLocation(ItemStack(ModItems.DPS_GENERATOR_DEPLOYER.get() as ItemLike))
         this.remove(RemovalReason.KILLED)
      }
   }

   protected fun chargeBlockBelow() {
      val var10000: IEnergyStorage = this.getCapability(EnergyStorage.ENTITY, Direction.DOWN) as IEnergyStorage
      if (var10000 != null) {
         if (var10000.canExtract() && var10000.getEnergyStored() > 0) {
            val blockPos: BlockPos = this.blockPosition().below()
            val cap: IEnergyStorage = this.level().getCapability(EnergyStorage.BLOCK, blockPos, Direction.UP) as IEnergyStorage
            if (cap != null && cap.canReceive()) {
               val extracted: Int = cap.receiveEnergy(var10000.extractEnergy(var10000.getEnergyStored(), true), false)
               if (extracted > 0) {
                  this.level().blockEntityChanged(blockPos)
                  var10000.extractEnergy(extracted, false)
               }
            }
         }
      }
   }

   public final val maxEnergy: Int
      public final get() {
         var var10000: Int
         when (this.generatorLevel) {
            1 -> var10000 = 25600
            2 -> var10000 = 102400
            3 -> var10000 = 409600
            4 -> var10000 = 1638400
            5 -> var10000 = 6553600
            6 -> var10000 = 26214400
            7 -> var10000 = 104857600
            else -> var10000 = 5120
         }

         return var10000
      }


   public final val maxTransfer: Int
      public final get() {
         return this.maxEnergy / 2
      }


   public fun beastCharge() {
      if (this.generatorLevel < 7) {
         this.generatorLevel = 7
         val storage: IEnergyStorage = this.getCapability(EnergyStorage.ENTITY, Direction.DOWN) as IEnergyStorage
         if (storage is SyncedEntityEnergyStorage) {
            (storage as SyncedEntityEnergyStorage).setCapacity(this.maxEnergy)
            (storage as SyncedEntityEnergyStorage).setMaxExtract(this.maxTransfer)
            (storage as SyncedEntityEnergyStorage).setEnergy(this.maxEnergy)
         }
      }
   }

   public open fun getPickResult(): ItemStack {
      return ItemStack(ModItems.DPS_GENERATOR_DEPLOYER.get() as ItemLike)
   }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(DPSGeneratorEntity.class, EntityDataSerializers.INT)
      DOWN_TIME = var10000
      var10000 = SynchedEntityData.defineId(DPSGeneratorEntity.class, EntityDataSerializers.INT)
      ENERGY = var10000
      var10000 = SynchedEntityData.defineId(DPSGeneratorEntity.class, EntityDataSerializers.INT)
      LEVEL = var10000
      val var3: DamageModifier = DamageModifier.Companion.createDefaultModifier()
      var var10001: ResourceKey = DamageTypes.IN_WALL
      val var4: DamageModifier = var3.immuneTo(var10001)
      var10001 = DamageTypes.DROWN
      val var5: DamageModifier = var4.immuneTo(var10001)
      var10001 = DamageTypes.LAVA
      val var6: DamageModifier = var5.immuneTo(var10001)
      var10001 = DamageTypes.CACTUS
      val var7: DamageModifier = var6.immuneTo(var10001)
      var10001 = DamageTypes.FALL
      val var8: DamageModifier = var7.immuneTo(var10001)
      var10001 = DamageTypes.SWEET_BERRY_BUSH
      val var9: DamageModifier = var8.immuneTo(var10001)
      var10001 = DamageTypes.BAD_RESPAWN_POINT
      DAMAGE_MODIFIER = var9.immuneTo(var10001)
   }

   @EventBusSubscriber
   public companion object {
      @JvmField
      @NotNull
      public final val DOWN_TIME: EntityDataAccessor<Int>

      @JvmField
      @NotNull
      public final val ENERGY: EntityDataAccessor<Int>

      @JvmField
      @NotNull
      public final val LEVEL: EntityDataAccessor<Int>

      public final val MODEL: ResourceLocation
      private final val DAMAGE_MODIFIER: DamageModifier

      @SubscribeEvent
      public fun onDPSGeneratorDown(event: LivingDeathEvent) {
         val var4: LivingEntity = event.getEntity()
         val var10000: DPSGeneratorEntity = var4 as? DPSGeneratorEntity
         if ((var4 as? DPSGeneratorEntity) != null) {
            if (!event.getSource().is(DamageTypes.GENERIC_KILL)) {
               val sourceEntity: Entity = event.getSource().getEntity()
               event.setCanceled(true)
               var10000.setHealth(1.0E-5F)
               if (sourceEntity is Player) {
                  val var5: Player = sourceEntity as Player
                  val var10001: Any = ModSounds.TARGET_DOWN.get()
                  SoundToolKt.playLocalSound(var5, var10001 as SoundEvent, 1.0F, 1.0F)
                  var10000.downTime = 40
               }
            }
         }
      }

      public fun createAttributes(): net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder {
         val var10000: net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder = Mob.createMobAttributes()
            .add(Attributes.MOVEMENT_SPEED, 0.0)
            .add(Attributes.MAX_HEALTH, 40.0)
            .add(Attributes.ARMOR, 0.0)
            .add(Attributes.ATTACK_DAMAGE, 0.0)
            .add(Attributes.FOLLOW_RANGE, 16.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 10.0)
            .add(Attributes.FLYING_SPEED, 0.0)
            return var10000
      }
   }
}
