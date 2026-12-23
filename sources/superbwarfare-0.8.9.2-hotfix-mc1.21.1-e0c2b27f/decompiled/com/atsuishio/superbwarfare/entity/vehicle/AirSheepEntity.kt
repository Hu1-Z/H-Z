package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.DyeItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.level.Level.ExplosionInteraction
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nAirSheepEntity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 AirSheepEntity.kt\ncom/atsuishio/superbwarfare/entity/vehicle/AirSheepEntity\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,102:1\n1#2:103\n*E\n"])
public open class AirSheepEntity(type: EntityType<AirSheepEntity>, world: Level) : VehicleEntity(type, world) {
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
   fun `getColorId$delegate`(var0: AirSheepEntity) {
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

   public override fun destroy() {
      val level: Level = this.level()
      if (level is ServerLevel) {
         val x: Double = this.getX()
         val y: Double = this.getY()
         val z: Double = this.getZ()
         (level as ServerLevel).explode(null, x, y, z, 0.0F, ExplosionInteraction.NONE)
         val mutton: Array<Item> = WOOL_BY_DYE_COLOR
         val wool: Int = this.colorId
         val woolItem: Item = if (0 <= wool && wool < mutton.length) mutton[wool] else Items.WHITE_WOOL
         val var13: ItemEntity = ItemEntity(level, x, y + 1, z, ItemStack(Items.MUTTON as ItemLike))
         val var14: ItemEntity = ItemEntity(level, x, y + 1, z, ItemStack(woolItem as ItemLike))
         val boat: ItemEntity = ItemEntity(level, x, y + 1, z, ItemStack(Items.OAK_BOAT as ItemLike))
         var13.setPickUpDelay(10)
         var14.setPickUpDelay(10)
         boat.setPickUpDelay(10)
         (level as ServerLevel).addFreshEntity(var13 as Entity)
         (level as ServerLevel).addFreshEntity(var14 as Entity)
         (level as ServerLevel).addFreshEntity(boat as Entity)
      }

      super.destroy()
      this.discard()
   }

   @JvmStatic
   fun {
      val var10000: EntityDataAccessor = SynchedEntityData.defineId(AirSheepEntity.class, EntityDataSerializers.INT)
      COLOR_ID = var10000
   }

   public companion object {
      @JvmField
      @NotNull
      public final val COLOR_ID: EntityDataAccessor<Int>

      private final val WOOL_BY_DYE_COLOR: Array<Item>
   }
}
