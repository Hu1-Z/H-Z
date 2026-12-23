package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.DyeItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import org.jetbrains.annotations.NotNull

public open class TinySpeedboatEntity(type: EntityType<TinySpeedboatEntity>, world: Level) : VehicleEntity(type, world) {
   protected override fun defineSynchedData(builder: Builder) {
      super.defineSynchedData(builder)
      builder.define(COLOR_ID, 0)
   }

   public final var colorId: Int
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(COLOR_ID, this, $$delegatedProperties[0]).intValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(COLOR_ID, this, $$delegatedProperties[0], var1)
      }


   @JvmStatic
   fun `getColorId$delegate`(var0: TinySpeedboatEntity) {
      COLOR_ID
   }

   public override fun addAdditionalSaveData(compound: CompoundTag) {
      super.addAdditionalSaveData(compound)
      compound.putInt("ColorId", this.colorId)
   }

   public override fun readAdditionalSaveData(compound: CompoundTag) {
      super.readAdditionalSaveData(compound)
      this.colorId = compound.getInt("ColorId")
   }

   public override fun interact(player: Player, hand: InteractionHand): InteractionResult {
      val stack: ItemStack = player.getMainHandItem()
      if (stack.getItem() is DyeItem) {
         if (this.getCustomName() != null) {
            val var10000: Component = this.getCustomName()
            if (var10000.getString() == "jeb_") {
               return InteractionResult.PASS
            }
         }

         val var5: Item = stack.getItem()
         val stackColor: Int = (var5 as DyeItem).getDyeColor().getId()
         if (this.colorId == stackColor) {
            return super.interact(player, hand)
         } else {
            this.colorId = stackColor
            if (!player.isCreative()) {
               stack.shrink(1)
            }

            this.level().playSound(null, this, SoundEvents.BONE_MEAL_USE, this.getSoundSource(), 1.0F, 1.0F)
            val var6: InteractionResult = InteractionResult.sidedSuccess(this.level().isClientSide())
            return var6
         }
      } else {
         return super.interact(player, hand)
      }
   }

   @JvmStatic
   fun {
      val var10000: EntityDataAccessor = SynchedEntityData.defineId(TinySpeedboatEntity.class, EntityDataSerializers.INT)
      COLOR_ID = var10000
   }

   public companion object {
      @JvmField
      @NotNull
      public final val COLOR_ID: EntityDataAccessor<Int>
   }
}
