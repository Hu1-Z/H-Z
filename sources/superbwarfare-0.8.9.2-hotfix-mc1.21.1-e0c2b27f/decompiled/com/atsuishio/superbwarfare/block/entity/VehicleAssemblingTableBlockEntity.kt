package com.atsuishio.superbwarfare.block.entity

import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.atsuishio.superbwarfare.inventory.menu.VehicleAssemblingMenu
import com.atsuishio.superbwarfare.resource.model.BlockModelReloadListener
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.MenuProvider
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.ContainerLevelAccess
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState

public open class VehicleAssemblingTableBlockEntity(pPos: BlockPos, pBlockState: BlockState) : BlockEntity(
         ModBlockEntities.VEHICLE_ASSEMBLING_TABLE.get() as BlockEntityType, pPos, pBlockState
      ),
   MenuProvider {
   public open val modelInstance: BakedModelInstance?

   init {
      val var10001: BakedBedrockModel = BlockModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
   }

   public open fun getDisplayName(): Component {
      val var10000: MutableComponent = Component.empty()
      return var10000 as Component
   }

   public open fun createMenu(pContainerId: Int, pPlayerInventory: Inventory, pPlayer: Player): AbstractContainerMenu {
      val var10004: ContainerLevelAccess = ContainerLevelAccess.create(pPlayer.level(), this.worldPosition)
      return VehicleAssemblingMenu(pContainerId, pPlayerInventory, var10004, false, 8, null)
   }

   public companion object {
      public final val MODEL: ResourceLocation
   }
}
