package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.resource.model.ProjectileModelReloadListener
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.entity.EntityTypeTest
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.items.ItemHandlerHelper

public open class MedicalKitEntity(type: EntityType<MedicalKitEntity>, level: Level) : Entity(type, level) {
   public open val modelInstance: BakedModelInstance?

   init {
      val var10001: BakedBedrockModel = ProjectileModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
   }

   protected open fun defineSynchedData(builder: Builder) {
   }

   public open fun isPickable(): Boolean {
      return true
   }

   public open fun interact(player: Player, hand: InteractionHand): InteractionResult {
      if (player.isShiftKeyDown()) {
         if (!this.level().isClientSide()) {
            this.discard()
         }

         if (!player.getAbilities().instabuild) {
            ItemHandlerHelper.giveItemToPlayer(player, ItemStack(ModItems.MEDICAL_KIT.get() as ItemLike))
         }
      }

      val var10000: InteractionResult = InteractionResult.sidedSuccess(this.level().isClientSide())
      return var10000
   }

   public open fun tick() {
      super.tick()
      this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.05, 0.0))
      if (!this.level().noCollision(this.getBoundingBox())) {
         this.moveTowardsClosestSpace(this.getX(), (this.getBoundingBox().minY + this.getBoundingBox().maxY) / 2.0, this.getZ())
      }

      this.move(MoverType.SELF, this.getDeltaMovement())
      var f: Float = 0.98F
      if (this.onGround()) {
         this.setXRot(-90.0F)
         val pos: BlockPos = this.getBlockPosBelowThatAffectsMyMovement()
         f = this.level().getBlockState(pos).getFriction(this.level() as LevelReader, pos, this) * 0.98F
      } else {
         this.updateRotation()
      }

      this.setDeltaMovement(this.getDeltaMovement().multiply((double)f, 0.98, (double)f))
      if (this.onGround()) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, -0.9, 1.0))
      }

      if (this.isInFluidType()) {
         this.setDeltaMovement(this.getDeltaMovement().scale(0.75))
      }

      if (this.tickCount >= 10) {
         this.touchEntity()
      }

      this.refreshDimensions()
   }

   public fun touchEntity() {
      val level: Level = this.level()
      if (level is ServerLevel) {
         for (entity in (level as ServerLevel).getEntities(EntityTypeTest.forClass(LivingEntity.class), this.getBoundingBox().inflate(0.3), { p0: Any ->
            `$tmp0`(p0)
         })) {
            if (entity != null) {
               this.treat(entity)
               (level as ServerLevel)
                  .playSound(null, this.position().x, this.position().y, this.position().z, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.5F, 1.0F)
                  this.discard()
               break
            }
         }
      }
   }

   protected open fun readAdditionalSaveData(pCompound: CompoundTag) {
   }

   protected open fun addAdditionalSaveData(pCompound: CompoundTag) {
   }

   protected fun updateRotation() {
      if (this.getDeltaMovement().length() > 0.05) {
         val vec3: Vec3 = this.getDeltaMovement()
         this.setXRot(lerpRotation(this.xRotO, (float)(Mth.atan2(vec3.y, vec3.horizontalDistance()) * 180.0F / (float)Math.PI)))
         this.setYRot(lerpRotation(this.yRotO, (float)(Mth.atan2(vec3.x, vec3.z) * 180.0F / (float)Math.PI)))
      }
   }

   public open fun treat(living: LivingEntity) {
      living.heal(
         (float)(
            (MiscConfig.MEDICAL_KIT_ENTITY_HEAL_AMOUNT.get() as java.lang.Number).doubleValue()
               + (MiscConfig.MEDICAL_KIT_ENTITY_HEAL_PERCENTAGE.get() as java.lang.Number).doubleValue() * (double)living.getMaxHealth()
         )
      )
      living.addEffect(MobEffectInstance(MobEffects.REGENERATION, 100, 1, false, false), living as Entity)
   }

   public companion object {
      public final val MODEL: ResourceLocation

      protected fun lerpRotation(pCurrentRotation: Float, pTargetRotation: Float): Float {
         var pCurrentRotationx: Float = pCurrentRotation

         while (pTargetRotation - pCurrentRotationx < -180.0F) {
            pCurrentRotationx -= 360.0F
         }

         while (pTargetRotation - pCurrentRotationx >= 180.0F) {
            pCurrentRotationx += 360.0F
         }

         return Mth.lerp(0.2F, pCurrentRotationx, pTargetRotation)
      }
   }
}
