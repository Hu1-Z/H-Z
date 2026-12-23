package com.atsuishio.superbwarfare.item.blockitem

import com.atsuishio.superbwarfare.block.VehicleAssemblingTableBlock
import com.atsuishio.superbwarfare.block.property.BlockPart
import com.atsuishio.superbwarfare.client.renderer.item.VehicleAssemblingTableBlockItemRenderer
import com.atsuishio.superbwarfare.init.ModBlocks
import com.atsuishio.superbwarfare.init.ModItems
import net.minecraft.client.model.geom.EntityModelSet
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.phys.shapes.CollisionContext
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent

public class VehicleAssemblingTableBlockItem : BlockItem(ModBlocks.VEHICLE_ASSEMBLING_TABLE.get() as Block, Properties()) {
   protected open fun canPlace(context: BlockPlaceContext, state: BlockState): Boolean {
      val facing: Direction = state.getValue(VehicleAssemblingTableBlock.FACING as Property) as Direction
      val var10000: VehicleAssemblingTableBlockItem.Companion = Companion
      val var10002: BlockPos = context.getClickedPos()
      val var10: BlockPos = var10000.findInitialPos(context, var10002, facing)
      if (var10 == null) {
         return false
      } else {
         val initialPos: BlockPos = var10
         val player: Player = context.getPlayer()
         val collisionContext: CollisionContext = if (player == null) CollisionContext.empty() else CollisionContext.of(player as Entity)

         for (blockPart in BlockPart.getEntries()) {
            if (!context.getLevel().isUnobstructed(state, blockPart.relative(initialPos, facing), collisionContext)) {
               return false
            }
         }

         return super.canPlace(context, state)
      }
   }

   @EventBusSubscriber(modid = "superbwarfare")
   public companion object {
      @SubscribeEvent
      private fun registerItemExtensions(event: RegisterClientExtensionsEvent) {
         event.registerItem(object : IClientItemExtensions {
            private final var renderer: BlockEntityWithoutLevelRenderer?

            public open fun getCustomRenderer(): BlockEntityWithoutLevelRenderer {
               if (this.renderer == null) {
                  val var10003: BlockEntityRenderDispatcher = mc.getBlockEntityRenderDispatcher()
                  val var10004: EntityModelSet = mc.getEntityModels()
                  this.renderer = VehicleAssemblingTableBlockItemRenderer(var10003, var10004)
               }

               val var10000: BlockEntityWithoutLevelRenderer = this.renderer
               return var10000
            }
         }, arrayOf(ModItems.VEHICLE_ASSEMBLING_TABLE))
      }

      public fun findInitialPos(context: BlockPlaceContext, currentPos: BlockPos, facing: Direction): BlockPos? {
         var availablePart: BlockPart = null

         for (part in BlockPart.getEntries()) {
            if (this.canPlace(context, part.relativeNegative(currentPos, facing), facing)) {
               availablePart = part
               break
            }
         }

         return if (availablePart == null) null else availablePart.relativeNegative(currentPos, facing)
      }

      public fun canPlace(context: BlockPlaceContext, pos: BlockPos, direction: Direction): Boolean {
         for (part in BlockPart.getEntries()) {
            if (!context.getLevel().getBlockState(part.relative(pos, direction)).canBeReplaced(context)) {
               return false
            }
         }

         return true
      }

      public fun canPlace(level: Level, pos: BlockPos, direction: Direction, skipPos: BlockPos?): Boolean {
         for (part in BlockPart.getEntries()) {
            val detectPos: BlockPos = part.relative(pos, direction)
            if (!(detectPos == skipPos) && !level.getBlockState(detectPos).canBeReplaced()) {
               return false
            }
         }

         return true
      }
   }
}
