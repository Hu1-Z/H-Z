package com.atsuishio.superbwarfare.entity.misc

import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleMotionUtils
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.resource.model.EntityModelReloadListener
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.Entity.RemovalReason
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import org.jetbrains.annotations.NotNull

public open class CatapultShuttleEntity(type: EntityType<out CatapultShuttleEntity>, world: Level) : Entity(type, world) {
   public open val modelInstance: BakedModelInstance?

   init {
      val var10001: BakedBedrockModel = EntityModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
   }

   public constructor(level: Level)  {
      val var10001: Any = ModEntities.CATAPULT_SHUTTLE.get()
      this(var10001 as EntityType<out CatapultShuttleEntity>, level)
   }

   public open fun canCollideWith(entity: Entity): Boolean {
      return entity is CatapultShuttleEntity
   }

   public open fun isPickable(): Boolean {
      return !this.isRemoved()
   }

   public open fun interact(player: Player, hand: InteractionHand): InteractionResult {
      if (player.isShiftKeyDown() && player.getMainHandItem().isEmpty()) {
         if (!this.level().isClientSide) {
            this.clearTowingInfo()
            this.discard()
            val stack: ItemStack = ItemStack(ModItems.CATAPULT_SHUTTLE.get() as ItemLike)
            if (!player.getInventory().add(stack)) {
               this.level().addFreshEntity(ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), stack) as Entity)
            }
         }

         val var5: InteractionResult = InteractionResult.sidedSuccess(this.level().isClientSide)
         return var5
      } else {
         val var10000: InteractionResult = super.interact(player, hand)
         return var10000
      }
   }

   protected open fun defineSynchedData(builder: Builder) {
      builder.define(TOWING_UUID, "")
   }

   public final var towingUUID: String
      public final get() {
         return EntityUtilKt.getValue(TOWING_UUID, this, $$delegatedProperties[0])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(TOWING_UUID, this, $$delegatedProperties[0], var1)
      }


   @JvmStatic
   fun `getTowingUUID$delegate`(var0: CatapultShuttleEntity) {
      TOWING_UUID
   }

   public final val towingEntity: Entity?
      public final get() {
         if (StringsKt.isBlank(this.towingUUID)) {
            return null
         } else {
            val var10000: Level = this.level()
            return EntityFindUtil.findEntity(var10000, this.towingUUID)
         }
      }


   public fun clearTowingInfo() {
      val towed: Entity = this.towingEntity
      if (towed is VehicleEntity) {
         (towed as VehicleEntity).towedByUUID = ""
      } else if (towed != null) {
         val var10000: CompoundTag = towed.getPersistentData()
         if (var10000 != null) {
            var10000.remove("TowedByShuttle")
         }
      }

      this.towingUUID = ""
   }

   public open fun tick() {
      super.tick()
      this.setDeltaMovement(this.getDeltaMovement().multiply(0.8, 0.0, 0.8))
      this.move(MoverType.SELF, this.getDeltaMovement())
      this.towingTick()
   }

   private fun towingTick() {
      val towed: Entity = this.towingEntity
      if (towed == null) {
         this.clearTowingInfo()
      } else {
         val shuttleWorldPos: Vec3 = this.position()
         val towedPos: Vec3 = towed.position()
         val dist: Double = shuttleWorldPos.distanceTo(towedPos)
         val maxDist: Double = (VehicleConfig.TOW_BAR_EXTRA_LENGTH.get() as java.lang.Number).intValue() + 1.5 + VehicleMotionUtils.calculateLongestSide(towed)
         if (shuttleWorldPos.vectorTo(towedPos).dot(this.getLookAngle()) > 0.0) {
            this.clearTowingInfo()
         } else if (dist > 16 + maxDist) {
            this.clearTowingInfo()
         } else if (!(dist <= maxDist)) {
            val overshoot: Double = dist - maxDist
            val dir: Vec3 = shuttleWorldPos.subtract(towedPos).reverse().normalize()
            val ropeForce: Double = -overshoot - towed.getDeltaMovement().subtract(this.getDeltaMovement()).dot(dir)
            val maxDeltaV: Double = Math.max(2.0, this.getDeltaMovement().length())
            val pullForce: Vec3 = dir.scale(RangesKt.coerceIn(ropeForce / 2.0, -maxDeltaV, maxDeltaV))
            if (towed is Player && (towed as Player).level().isClientSide) {
               (towed as Player).setDeltaMovement((towed as Player).getDeltaMovement().add(pullForce))
            } else {
               towed.setDeltaMovement(towed.getDeltaMovement().add(pullForce))
            }
         }
      }
   }

   public open fun addAdditionalSaveData(compound: CompoundTag) {
      compound.putString("TowingUUID", this.towingUUID)
   }

   public open fun readAdditionalSaveData(compound: CompoundTag) {
      val var10001: java.lang.String = compound.getString("TowingUUID")
      this.towingUUID = var10001
   }

   public open fun remove(reason: RemovalReason) {
      this.clearTowingInfo()
      super.remove(reason)
   }

   @JvmStatic
   fun {
      val var10000: EntityDataAccessor = SynchedEntityData.defineId(CatapultShuttleEntity.class, EntityDataSerializers.STRING)
      TOWING_UUID = var10000
   }

   public companion object {
      public const val TOWED_BY_SHUTTLE_TAG_KEY: String = "TowedByShuttle"
      public final val MODEL: ResourceLocation

      @JvmField
      @NotNull
      public final val TOWING_UUID: EntityDataAccessor<String>
   }
}
