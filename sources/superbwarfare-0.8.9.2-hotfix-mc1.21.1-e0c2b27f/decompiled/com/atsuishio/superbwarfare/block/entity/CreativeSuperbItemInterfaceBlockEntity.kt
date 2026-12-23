package com.atsuishio.superbwarfare.block.entity

import com.atsuishio.superbwarfare.init.ModBlockEntities
import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState

public open class CreativeSuperbItemInterfaceBlockEntity(pos: BlockPos, blockState: BlockState) : SuperbItemInterfaceBlockEntity {
   init {
      val var10001: Any = ModBlockEntities.CREATIVE_SUPERB_ITEM_INTERFACE.get()
      super(var10001 as BlockEntityType<*>, pos, blockState)
   }

   protected open val isCreative: Boolean
      protected open get() {
         return true
      }


   public companion object {
      public fun serverTick(level: Level, pos: BlockPos, state: BlockState, blockEntity: CreativeSuperbItemInterfaceBlockEntity) {
         SuperbItemInterfaceBlockEntity.Companion.serverTick(level, pos, state, blockEntity)
      }
   }
}
