package com.atsuishio.superbwarfare.block.entity

import com.atsuishio.superbwarfare.block.VehicleDeployerBlock
import com.atsuishio.superbwarfare.init.ModBlockEntities
import java.util.UUID
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.Property
import org.jetbrains.annotations.NotNull
import org.joml.Math

public open class VehicleDeployerBlockEntity(pPos: BlockPos, pBlockState: BlockState) : BlockEntity(
      ModBlockEntities.VEHICLE_DEPLOYER.get() as BlockEntityType, pPos, pBlockState
   ) {
   @JvmField
   @NotNull
   public final var entityData: CompoundTag = CompoundTag()
      private set

   protected open fun saveAdditional(tag: CompoundTag, registries: Provider) {
      super.saveAdditional(tag, registries)
      if (this.entityData.contains("EntityType")) {
         tag.putString("EntityType", this.entityData.getString("EntityType"))
      }

      if (this.entityData.contains("Entity")) {
         tag.put("Entity", this.entityData.getCompound("Entity") as Tag)
      }
   }

   protected open fun loadAdditional(tag: CompoundTag, registries: Provider) {
      super.loadAdditional(tag, registries)
      val var10001: CompoundTag = tag.copy()
      this.entityData = var10001
   }

   public fun deploy(state: BlockState) {
      if (this.level != null) {
         val level: Level = this.level
         if (this.entityData.contains("EntityType")) {
            val var10000: EntityType = EntityType.byString(this.entityData.getString("EntityType")).orElse(null) as EntityType
            if (var10000 == null) {
               return
            }

            val var7: Entity = var10000.create(level)
            if (var7 == null) {
               return
            }

            if (this.entityData.contains("Entity")) {
               val direction: CompoundTag = this.entityData.getCompound("Entity").copy()
               direction.remove("UUID")
               var7.load(direction)
            }

            val var6: Direction = state.getValue(VehicleDeployerBlock.FACING as Property) as Direction
            var7.setUUID(UUID.randomUUID())
            var7.setPos(
               (double)this.getBlockPos().getX() + 0.5 + ((double)2 * Math.random() - (double)1) * (double)0.1F,
               (double)this.getBlockPos().getY() + 1.5 + ((double)2 * Math.random() - (double)1) * (double)0.1F,
               (double)this.getBlockPos().getZ() + 0.5 + ((double)2 * Math.random() - (double)1) * (double)0.1F
            )
            var7.setYRot(var6.toYRot())
            level.addFreshEntity(var7)
         }
      }
   }

   public fun writeEntityInfo(stack: ItemStack) {
      val var10000: CustomData = stack.get(DataComponents.BLOCK_ENTITY_DATA) as CustomData
      if (var10000 != null) {
         val var10001: CompoundTag = var10000.copyTag()
         this.entityData = var10001
      }
   }
}
