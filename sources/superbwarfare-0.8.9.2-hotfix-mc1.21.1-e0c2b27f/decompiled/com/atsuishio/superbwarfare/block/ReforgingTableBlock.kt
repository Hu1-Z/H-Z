package com.atsuishio.superbwarfare.block

import com.atsuishio.superbwarfare.inventory.menu.ReforgingTableMenu
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.stats.Stats
import net.minecraft.world.InteractionResult
import net.minecraft.world.MenuProvider
import net.minecraft.world.SimpleMenuProvider
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.ContainerLevelAccess
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.Mirror
import net.minecraft.world.level.block.Rotation
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.BlockBehaviour.Properties
import net.minecraft.world.level.block.state.StateDefinition.Builder
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.block.state.properties.DirectionProperty
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.level.material.Fluid
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.level.material.Fluids
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import org.jetbrains.annotations.NotNull

public open class ReforgingTableBlock : Block(
      Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(2.0F).lightLevel({ var0: BlockState ->
         4
      }).hasPostProcess({ var0: BlockState, var1: BlockGetter, var2: BlockPos ->
         true
      }).emissiveRendering({ var0: BlockState, var1: BlockGetter, var2: BlockPos ->
         true
      })
   ) {
   protected open fun useWithoutItem(state: BlockState, level: Level, pos: BlockPos, player: Player, hitResult: BlockHitResult): InteractionResult {
      if (level.isClientSide) {
         return InteractionResult.SUCCESS
      } else {
         player.openMenu(state.getMenuProvider(level, pos))
         player.awardStat(Stats.INTERACT_WITH_ANVIL)
         return InteractionResult.CONSUME
      }
   }

   protected open fun createBlockStateDefinition(builder: Builder<Block?, BlockState?>) {
      builder.add(arrayOf(FACING, WATERLOGGED))
   }

   protected open fun propagatesSkylightDown(state: BlockState, reader: BlockGetter, pos: BlockPos): Boolean {
      return true
   }

   protected open fun getLightBlock(state: BlockState, worldIn: BlockGetter, pos: BlockPos): Int {
      return 0
   }

   protected open fun getVisualShape(state: BlockState, world: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
      val var10000: VoxelShape = Shapes.empty()
      return var10000
   }

   public open fun getStateForPlacement(context: BlockPlaceContext): BlockState? {
      val flag: Boolean = context.getLevel().getFluidState(context.getClickedPos()).getType() === Fluids.WATER
      return (this.defaultBlockState().setValue(FACING as Property, context.getHorizontalDirection().getOpposite() as java.lang.Comparable) as BlockState)
         .setValue(WATERLOGGED as Property, flag) as BlockState
   }

   protected open fun getFluidState(state: BlockState): FluidState {
      val var10000: FluidState
      if (state.getValue(WATERLOGGED as Property) as java.lang.Boolean) {
         var10000 = Fluids.WATER.getSource(false)
      } else {
         var10000 = super.getFluidState(state)
      }

      return var10000
   }

   protected open fun rotate(state: BlockState, rot: Rotation): BlockState {
      val var10000: Any = state.setValue(FACING as Property, rot.rotate(state.getValue(FACING as Property) as Direction) as java.lang.Comparable)
      return var10000 as BlockState
   }

   protected open fun mirror(state: BlockState, mirrorIn: Mirror): BlockState {
      val var10000: BlockState = state.rotate(mirrorIn.getRotation(state.getValue(FACING as Property) as Direction))
      return var10000
   }

   protected open fun getShape(state: BlockState, world: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
      val direction: Direction = state.getValue(FACING as Property) as Direction
      val var10: VoxelShape
      if (direction != Direction.NORTH && direction != Direction.SOUTH) {
         val var8: VoxelShape = Shapes.or(
            Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), arrayOf(Block.box(1.0, 1.0, 1.0, 15.0, 3.0, 15.0), Block.box(6.5, 4.0, 5.0, 9.5, 16.6, 11.0))
         )
         var10 = var8
      } else {
         val var6: VoxelShape = Shapes.or(
            Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), arrayOf(Block.box(1.0, 1.0, 1.0, 15.0, 3.0, 15.0), Block.box(5.0, 4.0, 6.5, 11.0, 16.6, 9.5))
         )
         var10 = var6
      }

      return var10
   }

   protected open fun updateShape(
      state: BlockState,
      facing: Direction,
      facingState: BlockState,
      world: LevelAccessor,
      currentPos: BlockPos,
      facingPos: BlockPos
   ): BlockState {
      if (state.getValue(WATERLOGGED as Property) as java.lang.Boolean) {
         world.scheduleTick(currentPos, Fluids.WATER as Fluid, Fluids.WATER.getTickDelay(world as LevelReader))
      }

      val var10000: BlockState = super.updateShape(state, facing, facingState, world, currentPos, facingPos)
      return var10000
   }

   protected open fun getMenuProvider(pState: BlockState, pLevel: Level, pPos: BlockPos): MenuProvider? {
      return SimpleMenuProvider({ i: Int, inventory: Inventory, var4: Player ->
         val var10004: ContainerLevelAccess = ContainerLevelAccess.create(`$pLevel`, `$pPos`)
         ReforgingTableMenu(i, inventory, var10004) as AbstractContainerMenu
      }, CONTAINER_TITLE) as MenuProvider
   }

   @JvmStatic
   fun {
      val var10000: BooleanProperty = BlockStateProperties.WATERLOGGED
      WATERLOGGED = var10000
      val var0: DirectionProperty = HorizontalDirectionalBlock.FACING
      FACING = var0
      val var1: MutableComponent = Component.translatable("container.superbwarfare.reforging_table")
      CONTAINER_TITLE = var1 as Component
   }

   public companion object {
      @JvmField
      @NotNull
      public final val WATERLOGGED: BooleanProperty

      @JvmField
      @NotNull
      public final val FACING: DirectionProperty

      private final val CONTAINER_TITLE: Component
   }
}
