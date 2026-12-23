package com.atsuishio.superbwarfare.entity.living

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.animation.entity.SenpaiAnimationInstance
import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.resource.model.EntityModelReloadListener
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.DifficultyInstance
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.SpawnGroupData
import net.minecraft.world.entity.Entity.RemovalReason
import net.minecraft.world.entity.ai.attributes.AttributeInstance
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation
import net.minecraft.world.entity.ai.goal.FloatGoal
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal
import net.minecraft.world.entity.ai.goal.RandomStrollGoal
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.state.BlockState

public open class SenpaiEntity(type: EntityType<SenpaiEntity>, level: Level) : Monster(type, level) {
   public open val animationInstance: SenpaiAnimationInstance? = if (this.level().isClientSide) SenpaiAnimationInstance(this) else null
   public open val modelInstance: BakedModelInstance?

   init {
      val var10001: BakedBedrockModel = EntityModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
      this.xpReward = 40
      this.setNoAi(false)
   }

   public open var runner: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(RUNNER, this, $$delegatedProperties[0])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(RUNNER, this, $$delegatedProperties[0], var1)
      }


   @JvmStatic
   fun `getRunner$delegate`(var0: SenpaiEntity) {
      RUNNER
   }

   protected open fun defineSynchedData(builder: Builder) {
      super.defineSynchedData(builder)
      builder.define(RUNNER, false)
   }

   public open fun finalizeSpawn(level: ServerLevelAccessor, difficulty: DifficultyInstance, spawnType: MobSpawnType, spawnGroupData: SpawnGroupData?): SpawnGroupData? {
      this.runner = Math.random() < 0.3
      if (this.runner) {
         val var10000: AttributeInstance = this.getAttribute(Attributes.MOVEMENT_SPEED)
         if (var10000 != null) {
            var10000.addPermanentModifier(AttributeModifier(Mod.ATTRIBUTE_MODIFIER, 0.4, Operation.ADD_MULTIPLIED_BASE))
         }
      } else {
         val var5: AttributeInstance = this.getAttribute(Attributes.ATTACK_DAMAGE)
         if (var5 != null) {
            var5.addPermanentModifier(AttributeModifier(Mod.ATTRIBUTE_MODIFIER, 3.0, Operation.ADD_VALUE))
         }
      }

      return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData)
   }

   public open fun addAdditionalSaveData(compound: CompoundTag) {
      super.addAdditionalSaveData(compound)
      compound.putBoolean("Runner", this.runner)
   }

   public open fun readAdditionalSaveData(compound: CompoundTag) {
      super.readAdditionalSaveData(compound)
      this.runner = compound.getBoolean("Runner")
   }

   protected open fun registerGoals() {
      super.registerGoals()
      this.goalSelector.addGoal(1, MeleeAttackGoal(this as PathfinderMob, 1.4, false) as Goal)
      this.targetSelector.addGoal(2, HurtByTargetGoal(this as PathfinderMob, arrayOfNulls(0)).setAlertOthers(arrayOfNulls(0)) as Goal)
      this.goalSelector.addGoal(3, RandomLookAroundGoal(this as Mob) as Goal)
      this.goalSelector.addGoal(4, FloatGoal(this as Mob) as Goal)
      this.goalSelector.addGoal(5, RandomStrollGoal(this as PathfinderMob, 0.8) as Goal)
      this.targetSelector.addGoal(6, NearestAttackableTargetGoal(this as Mob, Player::class.java, false, false) as Goal)
   }

   public open fun getAmbientSound(): SoundEvent? {
      return ModSounds.IDLE.get() as SoundEvent
   }

   public open fun playStepSound(pos: BlockPos, blockIn: BlockState) {
      this.playSound(ModSounds.STEP.get() as SoundEvent, 0.25F, 1.0F)
   }

   public open fun getHurtSound(ds: DamageSource): SoundEvent {
      val var10000: Any = ModSounds.OUCH.get()
      return var10000 as SoundEvent
   }

   public open fun getDeathSound(): SoundEvent {
      val var10000: Any = ModSounds.GROWL.get()
      return var10000 as SoundEvent
   }

   public open fun baseTick() {
      super.baseTick()
      this.refreshDimensions()
   }

   public open fun aiStep() {
      super.aiStep()
      this.updateSwingTime()
   }

   protected open fun tickDeath() {
      this.deathTime++
      if (this.deathTime == 540) {
         this.remove(RemovalReason.KILLED)
         this.dropExperience(null)
      }
   }

   @JvmStatic
   fun {
      val var10000: EntityDataAccessor = SynchedEntityData.defineId(SenpaiEntity.class, EntityDataSerializers.BOOLEAN)
      RUNNER = var10000
   }

   public companion object {
      public final val RUNNER: EntityDataAccessor<Boolean>
      public final val MODEL: ResourceLocation

      public fun createAttributes(): net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder {
         val var10000: net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder = Monster.createMobAttributes()
            .add(Attributes.MOVEMENT_SPEED, 0.23)
            .add(Attributes.MAX_HEALTH, 24.0)
            .add(Attributes.ARMOR, 0.0)
            .add(Attributes.ATTACK_DAMAGE, 5.0)
            .add(Attributes.FOLLOW_RANGE, 64.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
            return var10000
      }
   }
}
