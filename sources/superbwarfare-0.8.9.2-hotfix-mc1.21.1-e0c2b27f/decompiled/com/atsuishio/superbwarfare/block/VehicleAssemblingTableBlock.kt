package com.atsuishio.superbwarfare.block

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.block.entity.VehicleAssemblingTableBlockEntity
import com.atsuishio.superbwarfare.block.property.BlockPart
import com.atsuishio.superbwarfare.entity.vehicle.VehicleAssemblingTableVehicleEntity
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.item.blockitem.VehicleAssemblingTableBlockItem
import com.mojang.serialization.MapCodec
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.InteractionResult
import net.minecraft.world.MenuProvider
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.Rotation
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.BlockBehaviour.Properties
import net.minecraft.world.level.block.state.StateDefinition.Builder
import net.minecraft.world.level.block.state.properties.DirectionProperty
import net.minecraft.world.level.block.state.properties.EnumProperty
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.level.material.PushReaction
import net.minecraft.world.level.pathfinder.PathComputationType
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock
import org.jetbrains.annotations.NotNull

public open class VehicleAssemblingTableBlock : BaseEntityBlock(
      Properties.of().strength(2.0F).requiresCorrectToolForDrops().noOcclusion().pushReaction(PushReaction.DESTROY)
   ) {
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.vehicle_assembly_table").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
   }

   protected open fun isPathfindable(state: BlockState, pathComputationType: PathComputationType): Boolean {
      return false
   }

   protected open fun getShape(pState: BlockState, pLevel: BlockGetter, pPos: BlockPos, pContext: CollisionContext): VoxelShape {
      val var10000: VoxelShape
      if (pState.getValue(BLOCK_PART as Property) != BlockPart.FLU
         && pState.getValue(BLOCK_PART as Property) != BlockPart.FRU
         && pState.getValue(BLOCK_PART as Property) != BlockPart.BLU
         && pState.getValue(BLOCK_PART as Property) != BlockPart.BRU) {
         val var6: VoxelShape = super.getShape(pState, pLevel, pPos, pContext)
         var10000 = var6
      } else {
         val var5: VoxelShape = BaseEntityBlock.box(0.0, 0.0, 0.0, 16.0, 14.0, 16.0)
         var10000 = var5
      }

      return var10000
   }

   public open fun setPlacedBy(level: Level, pos: BlockPos, state: BlockState, placer: LivingEntity?, stack: ItemStack) {
      super.setPlacedBy(level, pos, state, placer, stack)
      val facing: Direction = state.getValue(FACING as Property) as Direction
      var initialPos: BlockPos = null

      for (part in BlockPart.getEntries()) {
         val blockPos: BlockPos = part.relativeNegative(pos, facing)
         if (VehicleAssemblingTableBlockItem.Companion.canPlace(level, blockPos, facing, pos)) {
            initialPos = blockPos
            break
         }
      }

      if (initialPos == null) {
         Mod.LOGGER.error("Unable to find valid position for vehicle assembling table at {}", pos)
      } else {
         for (var12 in BlockPart.getEntries()) {
            level.setBlock(var12.relative(initialPos, facing), state.setValue(BLOCK_PART as Property, var12) as BlockState, 3)
            level.blockUpdated(initialPos, Blocks.AIR)
            state.updateNeighbourShapes(level as LevelAccessor, initialPos, 3)
         }
      }
   }

   protected open fun updateShape(
      state: BlockState,
      direction: Direction,
      neighborState: BlockState,
      level: LevelAccessor,
      pos: BlockPos,
      neighborPos: BlockPos
   ): BlockState {
      val facing: Direction = state.getValue(FACING as Property) as Direction
      val var10000: BlockPart = state.getValue(BLOCK_PART as Property) as BlockPart
      val originalPos: BlockPos = var10000.relativeNegative(pos, facing)

      for (part in BlockPart.getEntries()) {
         if (part.relative(originalPos, facing) == neighborPos && (neighborState.getBlock() != this || neighborState.getValue(BLOCK_PART as Property) != part)) {
            val var12: BlockState = Blocks.AIR.defaultBlockState()
            return var12
         }
      }

      val var13: BlockState = super.updateShape(state, direction, neighborState, level, pos, neighborPos)
      return var13
   }

   public open fun playerWillDestroy(level: Level, pos: BlockPos, state: BlockState, player: Player): BlockState {
      if (!level.isClientSide && player.isCreative()) {
         val facing: Direction = state.getValue(FACING as Property) as Direction
         val part: BlockPart = state.getValue(BLOCK_PART as Property) as BlockPart
         val originalPos: BlockPos = part.relativeNegative(pos, facing)

         for (blockPart in BlockPart.getEntries()) {
            val blockPos: BlockPos = blockPart.relative(originalPos, facing)
            val blockState: BlockState = level.getBlockState(blockPos)
            level.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 35)
            level.levelEvent(player, 2001, blockPos, BaseEntityBlock.getId(blockState))
         }
      }

      val var10000: BlockState = super.playerWillDestroy(level, pos, state, player)
      return var10000
   }

   protected open fun useWithoutItem(state: BlockState, level: Level, pos: BlockPos, player: Player, hitResult: BlockHitResult): InteractionResult {
      if (level.isClientSide) {
         return InteractionResult.SUCCESS
      } else {
         val blockEntity: BlockEntity = level.getBlockEntity(pos)
         if (blockEntity is VehicleAssemblingTableBlockEntity) {
            player.openMenu(blockEntity as MenuProvider)
         }

         return InteractionResult.CONSUME
      }
   }

   protected open fun createBlockStateDefinition(pBuilder: Builder<Block?, BlockState?>) {
      pBuilder.add(arrayOf(FACING)).add(arrayOf(BLOCK_PART))
   }

   public open fun getStateForPlacement(pContext: BlockPlaceContext): BlockState? {
      return this.defaultBlockState().setValue(FACING as Property, pContext.getHorizontalDirection().getOpposite() as java.lang.Comparable) as BlockState
   }

   public open fun newBlockEntity(pPos: BlockPos, pState: BlockState): BlockEntity {
      return VehicleAssemblingTableBlockEntity(pPos, pState)
   }

   protected open fun getRenderShape(pState: BlockState): RenderShape {
      return RenderShape.ENTITYBLOCK_ANIMATED
   }

   protected open fun codec(): MapCodec<VehicleAssemblingTableBlock> {
      return CODEC
   }

   @JvmStatic
   fun {
      val var10000: DirectionProperty = HorizontalDirectionalBlock.FACING
      FACING = var10000
      val var0: EnumProperty = EnumProperty.create("block_part", BlockPart.class)
      BLOCK_PART = var0
      val var1: MapCodec = BaseEntityBlock.simpleCodec({ var0: Properties ->
         VehicleAssemblingTableBlock()
      })
      CODEC = var1
   }

   @EventBusSubscriber(modid = "superbwarfare")
   public companion object {
      @JvmField
      @NotNull
      public final val FACING: DirectionProperty

      @JvmField
      @NotNull
      public final val BLOCK_PART: EnumProperty<BlockPart>

      @JvmField
      @NotNull
      public final val CODEC: MapCodec<VehicleAssemblingTableBlock>

      @SubscribeEvent
      public fun onInteractVehicleBlock(event: RightClickBlock) {
         val level: Level = event.getLevel()
         if (level is ServerLevel && event.getEntity().getMainHandItem().is(ModTags.Items.TOOLS_CROWBAR)) {
            val pos: BlockPos = event.getHitVec().getBlockPos()
            val state: BlockState = (level as ServerLevel).getBlockState(pos)
            if (state.getBlock() is VehicleAssemblingTableBlock) {
               val facing: Direction = state.getValue(VehicleAssemblingTableBlock.FACING as Property) as Direction
               val part: BlockPart = state.getValue(VehicleAssemblingTableBlock.BLOCK_PART as Property) as BlockPart
               val originalPos: BlockPos = part.relativeNegative(pos, facing)
               (level as ServerLevel).addFreshEntity(this.createVehicle(level as ServerLevel, facing, originalPos))

               for (p in BlockPart.getEntries()) {
                  (level as ServerLevel).destroyBlock(p.relative(originalPos, facing), false)
               }

               event.setCancellationResult(InteractionResult.SUCCESS)
            }
         }
      }

      private fun createVehicle(server: ServerLevel, facing: Direction, originalPos: BlockPos): VehicleAssemblingTableVehicleEntity {
         val vehicle: VehicleAssemblingTableVehicleEntity = VehicleAssemblingTableVehicleEntity(server as Level)
var var10000: Int
         when (VehicleAssemblingTableBlock.Companion.WhenMappings.$EnumSwitchMapping$0[facing.ordinal()]) {
            1, 2, 3, 4 -> var10000 = 1
            5, 6 -> var10000 = 0
            else -> throw NoWhenBranchMatchedException()
         }

         when (VehicleAssemblingTableBlock.Companion.WhenMappings.$EnumSwitchMapping$0[facing.ordinal()]) {
            1, 5 -> var10000 = 1
            2, 3, 4, 6 -> var10000 = 0
            else -> throw NoWhenBranchMatchedException()
         }

         vehicle.setPos((double)(originalPos.getX() + var10000), (double)originalPos.getY(), (double)(originalPos.getZ() + var10000))
var var10001: Rotation
         when (VehicleAssemblingTableBlock.Companion.WhenMappings.$EnumSwitchMapping$0[facing.ordinal()]) {
            1 -> var10001 = Rotation.CLOCKWISE_90
            2, 3, 4 -> var10001 = Rotation.NONE
            5 -> var10001 = Rotation.CLOCKWISE_180
            6 -> var10001 = Rotation.COUNTERCLOCKWISE_90
            else -> throw NoWhenBranchMatchedException()
         }

         val deg: Float = vehicle.rotate(var10001)
         vehicle.yRotO = deg
         vehicle.setYRot(deg)
         vehicle.setServerYaw(deg)
         return vehicle
      }
   }
}
