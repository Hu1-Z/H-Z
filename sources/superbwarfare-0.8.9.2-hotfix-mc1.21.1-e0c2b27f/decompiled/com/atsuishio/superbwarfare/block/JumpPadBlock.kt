package com.atsuishio.superbwarfare.block

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.entity.living.TargetEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.init.ModSounds
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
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
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import org.jetbrains.annotations.NotNull

public open class JumpPadBlock : Block(
      Properties.of()
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .sound(SoundType.STONE)
         .strength(3.0F, 8.0F)
         .noCollission()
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

   protected open fun getShape(state: BlockState, world: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
      val var10000: Direction = state.getValue(FACING as Property) as Direction
var var17: VoxelShape
      when (if (var10000 == null) -1 else JumpPadBlock.WhenMappings.$EnumSwitchMapping$0[var10000.ordinal()]) {
         1 -> var17 = Shapes.or(
               Block.box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0),
               arrayOf(
                  Block.box(14.0, -0.1, 14.0, 16.25, 3.25, 16.25),
                  Block.box(-0.25, -0.1, 14.0, 2.0, 3.25, 16.25),
                  Block.box(-0.25, -0.1, -0.25, 2.0, 3.25, 2.0),
                  Block.box(14.0, -0.1, -0.25, 16.25, 3.25, 2.0),
                  Block.box(1.0, 3.0, 1.0, 15.0, 4.0, 15.0)
               )
            )
         2 -> var17 = Shapes.or(
               Block.box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0),
               arrayOf(
                  Block.box(-0.25, -0.1, 14.0, 2.0, 3.25, 16.25),
                  Block.box(-0.25, -0.1, -0.25, 2.0, 3.25, 2.0),
                  Block.box(14.0, -0.1, -0.25, 16.25, 3.25, 2.0),
                  Block.box(14.0, -0.1, 14.0, 16.25, 3.25, 16.25),
                  Block.box(1.0, 3.0, 1.0, 15.0, 4.0, 15.0)
               )
            )
         3 -> var17 = Shapes.or(
               Block.box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0),
               arrayOf(
                  Block.box(14.0, -0.1, -0.25, 16.25, 3.25, 2.0),
                  Block.box(14.0, -0.1, 14.0, 16.25, 3.25, 16.25),
                  Block.box(-0.25, -0.1, 14.0, 2.0, 3.25, 16.25),
                  Block.box(-0.25, -0.1, -0.25, 2.0, 3.25, 2.0),
                  Block.box(1.0, 3.0, 1.0, 15.0, 4.0, 15.0)
               )
            )
         else -> {
            Shapes.or(
               Block.box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0),
               arrayOf(
                  Block.box(-0.25, -0.1, -0.25, 2.0, 3.25, 2.0),
                  Block.box(14.0, -0.1, -0.25, 16.25, 3.25, 2.0),
                  Block.box(14.0, -0.1, 14.0, 16.25, 3.25, 16.25),
                  Block.box(-0.25, -0.1, 14.0, 2.0, 3.25, 16.25),
                  Block.box(1.0, 3.0, 1.0, 15.0, 4.0, 15.0)
               )
            )
            Shapes.or(
               Block.box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0),
               arrayOf(
                  Block.box(14.0, -0.1, 14.0, 16.25, 3.25, 16.25),
                  Block.box(-0.25, -0.1, 14.0, 2.0, 3.25, 16.25),
                  Block.box(-0.25, -0.1, -0.25, 2.0, 3.25, 2.0),
                  Block.box(14.0, -0.1, -0.25, 16.25, 3.25, 2.0),
                  Block.box(1.0, 3.0, 1.0, 15.0, 4.0, 15.0)
               )
            )
            Shapes.or(
               Block.box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0),
               arrayOf(
                  Block.box(-0.25, -0.1, 14.0, 2.0, 3.25, 16.25),
                  Block.box(-0.25, -0.1, -0.25, 2.0, 3.25, 2.0),
                  Block.box(14.0, -0.1, -0.25, 16.25, 3.25, 2.0),
                  Block.box(14.0, -0.1, 14.0, 16.25, 3.25, 16.25),
                  Block.box(1.0, 3.0, 1.0, 15.0, 4.0, 15.0)
               )
            )
            val var5: VoxelShape = Shapes.or(
               Block.box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0),
               arrayOf(
                  Block.box(14.0, -0.1, -0.25, 16.25, 3.25, 2.0),
                  Block.box(14.0, -0.1, 14.0, 16.25, 3.25, 16.25),
                  Block.box(-0.25, -0.1, 14.0, 2.0, 3.25, 16.25),
                  Block.box(-0.25, -0.1, -0.25, 2.0, 3.25, 2.0),
                  Block.box(1.0, 3.0, 1.0, 15.0, 4.0, 15.0)
               )
            )
            var17 = var5
         }
      }

      return var17
   }

   protected open fun createBlockStateDefinition(builder: Builder<Block?, BlockState?>) {
      builder.add(arrayOf(FACING, WATERLOGGED, ACTIVATED))
   }

   public open fun getStateForPlacement(context: BlockPlaceContext): BlockState? {
      val flag: Boolean = context.getLevel().getFluidState(context.getClickedPos()).getType() === Fluids.WATER
      return ((this.defaultBlockState().setValue(FACING as Property, context.getHorizontalDirection().getOpposite() as java.lang.Comparable) as BlockState)
            .setValue(WATERLOGGED as Property, flag) as BlockState)
         .setValue(ACTIVATED as Property, false) as BlockState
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

   protected open fun entityInside(state: BlockState, level: Level, pos: BlockPos, entity: Entity) {
      super.entityInside(state, level, pos, entity)
      if (entity !is TargetEntity) {
         if (entity.isShiftKeyDown()) {
            if (entity.onGround()) {
               entity.setDeltaMovement(Vec3((double)5 * entity.getLookAngle().x, 1.5, (double)5 * entity.getLookAngle().z))
            } else {
               entity.setDeltaMovement(Vec3(1.8 * entity.getLookAngle().x, 1.5, 1.8 * entity.getLookAngle().z))
            }
         } else {
            entity.setDeltaMovement(Vec3(0.7 * entity.getDeltaMovement().x(), 1.7, 0.7 * entity.getDeltaMovement().z()))
         }

         if (!level.getBlockTicks().hasScheduledTick(pos, state.getBlock())) {
            Companion.setOutputPower(level as LevelAccessor, state, pos, 4)
         }

         if (!level.isClientSide()) {
            level.playSound(
               null,
               BlockPos.containing((double)pos.getX(), (double)pos.getY(), (double)pos.getZ()),
               ModSounds.JUMP.get() as SoundEvent,
               SoundSource.BLOCKS,
               1.0F,
               1.0F
            )
         } else {
            level.playLocalSound(
               (double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), ModSounds.JUMP.get() as SoundEvent, SoundSource.BLOCKS, 1.0F, 1.0F, false
            )
         }

         entity.passengers.stream().filter({ p0: Any ->
            `$tmp0`(p0)
         }).findFirst().ifPresent({ p0: Any ->
            `$tmp0`(p0)
         })
         if (entity is Player && entity.level().isClientSide) {
            Mod.Companion.queueClientWork(2, { 
               ClientEventHandler.canDoubleJump = true
            })
         }
      }
   }

   protected open fun isSignalSource(pState: BlockState): Boolean {
      return true
   }

   protected open fun getSignal(pState: BlockState, pLevel: BlockGetter, pPos: BlockPos, pDirection: Direction): Int {
      return if (pState.getValue(ACTIVATED as Property)) 15 else 0
   }

   protected open fun tick(pState: BlockState, pLevel: ServerLevel, pPos: BlockPos, pRandom: RandomSource) {
      if (pState.getValue(ACTIVATED as Property) as java.lang.Boolean) {
         pLevel.setBlock(pPos, pState.setValue(ACTIVATED as Property, false) as BlockState, 3)
      }
   }

   @JvmStatic
   fun {
      var var10000: BooleanProperty = BlockStateProperties.WATERLOGGED
      WATERLOGGED = var10000
      val var0: DirectionProperty = HorizontalDirectionalBlock.FACING
      FACING = var0
      var10000 = BooleanProperty.create("activated")
      ACTIVATED = var10000
   }

   public companion object {
      @JvmField
      @NotNull
      public final val WATERLOGGED: BooleanProperty

      @JvmField
      @NotNull
      public final val FACING: DirectionProperty

      @JvmField
      @NotNull
      public final val ACTIVATED: BooleanProperty

      private const val ACTIVATION_TICKS: Int = 4

      private fun setOutputPower(pLevel: LevelAccessor, pState: BlockState, pPos: BlockPos, pWaitTime: Int) {
         pLevel.setBlock(pPos, pState.setValue(JumpPadBlock.ACTIVATED as Property, true) as BlockState, 3)
         pLevel.scheduleTick(pPos, pState.getBlock(), pWaitTime)
      }
   }
}
