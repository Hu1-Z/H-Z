package com.atsuishio.superbwarfare.block

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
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
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import org.jetbrains.annotations.NotNull

public open class BarbedWireBlock : Block(
      Properties.of()
         .ignitedByLava()
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .sound(SoundType.WOOD)
         .strength(10.0F, 2.0F)
         .noCollission()
         .speedFactor(0.01F)
         .noOcclusion()
         .isRedstoneConductor({ var0: BlockState, var1: BlockGetter, var2: BlockPos ->
            false
         })
   ) {
   protected open fun propagatesSkylightDown(state: BlockState, reader: BlockGetter, pos: BlockPos): Boolean {
      return true
   }

   protected open fun getVisualShape(state: BlockState, world: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
      val var10000: VoxelShape = Shapes.empty()
      return var10000
   }

   protected open fun createBlockStateDefinition(builder: Builder<Block?, BlockState?>) {
      builder.add(arrayOf(FACING, WATERLOGGED))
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

   protected open fun entityInside(blockstate: BlockState, world: Level, pos: BlockPos, entity: Entity) {
      super.entityInside(blockstate, world, pos, entity)
      if (entity is LivingEntity) {
         entity.makeStuckInBlock(Blocks.AIR.defaultBlockState(), Vec3(0.15, 0.04, 0.15))
         (entity as LivingEntity)
            .hurt(DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.CACTUS) as Holder), 2.0F)
         }
   }

   @JvmStatic
   fun {
      val var10000: BooleanProperty = BlockStateProperties.WATERLOGGED
      WATERLOGGED = var10000
      val var0: DirectionProperty = HorizontalDirectionalBlock.FACING
      FACING = var0
   }

   public companion object {
      @JvmField
      @NotNull
      public final val WATERLOGGED: BooleanProperty

      @JvmField
      @NotNull
      public final val FACING: DirectionProperty
   }
}
