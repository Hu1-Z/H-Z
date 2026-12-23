package com.atsuishio.superbwarfare.block

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.Mob
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.BlockBehaviour.Properties
import net.minecraft.world.level.block.state.StateDefinition.Builder
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.level.material.Fluid
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.level.material.Fluids
import net.minecraft.world.level.material.PushReaction
import net.minecraft.world.level.pathfinder.PathType
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import org.jetbrains.annotations.NotNull

public open class DragonTeethBlock : Block(
      Properties.of()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .sound(SoundType.STONE)
         .strength(25.0F, 500.0F)
         .requiresCorrectToolForDrops()
         .pushReaction(PushReaction.BLOCK)
         .noOcclusion()
         .isRedstoneConductor({ var0: BlockState, var1: BlockGetter, var2: BlockPos ->
            false
         })
   ) {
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

   protected open fun getShape(state: BlockState, world: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
      val var10000: VoxelShape = Shapes.or(Block.box(2.0, 0.0, 2.0, 14.0, 25.0, 14.0), arrayOfNulls(0))
      return var10000
   }

   public open fun getAdjacentBlockPathType(state: BlockState, level: BlockGetter, pos: BlockPos, mob: Mob?, originalType: PathType): PathType? {
      return PathType.LAVA
   }

   protected open fun createBlockStateDefinition(builder: Builder<Block?, BlockState?>) {
      builder.add(arrayOf(WATERLOGGED))
   }

   public open fun getStateForPlacement(context: BlockPlaceContext): BlockState? {
      val flag: Boolean = context.getLevel().getFluidState(context.getClickedPos()).getType() === Fluids.WATER
      return this.defaultBlockState().setValue(WATERLOGGED as Property, flag) as BlockState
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

   public open fun stepOn(pLevel: Level, pPos: BlockPos, pState: BlockState, pEntity: Entity) {
      super.stepOn(pLevel, pPos, pState, pEntity)
      if (pEntity is VehicleEntity) {
         val var10000: VehicleEntity = pEntity as VehicleEntity
         val var10001: Vec3 = (pEntity as VehicleEntity).getDeltaMovement().multiply(0.05, 0.05, 0.05)
         var10000.setDeltaMovement(var10001)
      }
   }

   @JvmStatic
   fun {
      val var10000: BooleanProperty = BlockStateProperties.WATERLOGGED
      WATERLOGGED = var10000
   }

   public companion object {
      @JvmField
      @NotNull
      public final val WATERLOGGED: BooleanProperty
   }
}
