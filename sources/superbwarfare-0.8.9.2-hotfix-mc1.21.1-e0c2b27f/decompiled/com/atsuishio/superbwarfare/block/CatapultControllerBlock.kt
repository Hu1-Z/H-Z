package com.atsuishio.superbwarfare.block

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.RandomSource
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.BlockBehaviour.Properties
import net.minecraft.world.level.block.state.StateDefinition.Builder
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.block.state.properties.DirectionProperty
import net.minecraft.world.level.block.state.properties.IntegerProperty
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.phys.BlockHitResult
import org.jetbrains.annotations.NotNull

public class CatapultControllerBlock : Block(Properties.of().sound(SoundType.METAL).strength(3.0F)) {
   protected open fun createBlockStateDefinition(builder: Builder<Block, BlockState>) {
      builder.add(arrayOf(FACING)).add(arrayOf(LAUNCH_POWER)).add(arrayOf(POWERED))
   }

   public open fun getStateForPlacement(context: BlockPlaceContext): BlockState? {
      return this.defaultBlockState().setValue(FACING as Property, context.getHorizontalDirection().getOpposite() as java.lang.Comparable) as BlockState
   }

   protected open fun useWithoutItem(state: BlockState, level: Level, pos: BlockPos, player: Player, hitResult: BlockHitResult): InteractionResult {
      if (level.isClientSide) {
         return InteractionResult.SUCCESS
      } else if (player.isShiftKeyDown()) {
         val newPower: Int = ((state.getValue(LAUNCH_POWER as Property) as java.lang.Number).intValue() + 1) % 16
         level.setBlock(pos, state.setValue(LAUNCH_POWER as Property, newPower) as BlockState, 3)
         val var10003: java.lang.Comparable = state.getValue(FACING as Property)
         this.updateConnectedCatapults(level, pos, var10003 as Direction, newPower, true)
         player.displayClientMessage(Component.translatable("message.superbwarfare.catapult_power", arrayOf(newPower)) as Component, true)
         level.playSound(null, pos, SoundEvents.NOTE_BLOCK_HAT.value() as SoundEvent, SoundSource.BLOCKS, 0.5F, 1.0F)
         return InteractionResult.SUCCESS
      } else {
         val var10000: InteractionResult = super.useWithoutItem(state, level, pos, player, hitResult)
         return var10000
      }
   }

   protected open fun neighborChanged(state: BlockState, level: Level, pos: BlockPos, block: Block, fromPos: BlockPos, isMoving: Boolean) {
      if (!level.isClientSide) {
         val currentState: BlockState = level.getBlockState(pos)
         val hasPower: Boolean = level.hasNeighborSignal(pos)
         if (!(hasPower == currentState.getValue(POWERED as Property))) {
            level.setBlock(pos, currentState.setValue(POWERED as Property, hasPower) as BlockState, 3)
            val var10003: java.lang.Comparable = currentState.getValue(FACING as Property)
            this.propagateDirection(level, pos, var10003 as Direction, hasPower)
         }
      }
   }

   protected open fun onPlace(state: BlockState, level: Level, pos: BlockPos, oldState: BlockState, movedByPiston: Boolean) {
      if (level is ServerLevel) {
         val hasPower: Boolean = level.hasNeighborSignal(pos)
         if (hasPower) {
            (level as ServerLevel).setBlock(pos, state.setValue(POWERED as Property, true) as BlockState, 3)
         }

         var var10003: java.lang.Comparable = state.getValue(FACING as Property)
         val var7: Direction = var10003 as Direction
         val var10004: java.lang.Comparable = state.getValue(LAUNCH_POWER as Property)
         this.updateConnectedCatapults(level, pos, var7, (var10004 as java.lang.Number).intValue(), true)
         var10003 = state.getValue(FACING as Property)
         this.propagateDirection(level, pos, var10003 as Direction, hasPower)
         level.scheduleTick(pos, this, 2)
      }
   }

   protected open fun tick(state: BlockState, level: ServerLevel, pos: BlockPos, random: RandomSource) {
      val currentState: BlockState = level.getBlockState(pos)
      var var10001: Level = level as Level
      var var10003: java.lang.Comparable = currentState.getValue(FACING as Property)
      val var7: Direction = var10003 as Direction
      var var10004: java.lang.Comparable = currentState.getValue(LAUNCH_POWER as Property)
      this.updateConnectedCatapults(var10001, pos, var7, (var10004 as java.lang.Number).intValue(), true)
      var10001 = level as Level
      var10003 = currentState.getValue(FACING as Property)
      val var9: Direction = var10003 as Direction
      var10004 = currentState.getValue(POWERED as Property)
      this.propagateDirection(var10001, pos, var9, var10004 as java.lang.Boolean)
      level.scheduleTick(pos, this, 1)
   }

   protected open fun onRemove(state: BlockState, level: Level, pos: BlockPos, newState: BlockState, movedByPiston: Boolean) {
      if (!state.is(newState.getBlock())) {
         val var10003: java.lang.Comparable = state.getValue(FACING as Property)
         this.releaseConnectedCatapults(level, pos, var10003 as Direction)
      }

      super.onRemove(state, level, pos, newState, movedByPiston)
   }

   private fun updateConnectedCatapults(level: Level, controllerPos: BlockPos, facing: Direction, power: Int, controlled: Boolean) {
      // $VF: Unable to resugar Kotlin loop from Java for loop
      var checkPos: BlockPos = controllerPos.relative(facing)
      while (true) {
         if (level.getBlockState(checkPos).getBlock() is AircraftCatapultBlock) break
         level.setBlock(
            checkPos,
            (level.getBlockState(checkPos).setValue(AircraftCatapultBlock.LAUNCH_POWER as Property, power) as BlockState)
               .setValue(AircraftCatapultBlock.CONTROLLED as Property, controlled) as BlockState,
            3
         )

         checkPos = checkPos.relative(facing)
      }
   }

   private fun releaseConnectedCatapults(level: Level, controllerPos: BlockPos, facing: Direction) {
      if (level is ServerLevel) {
         // $VF: Unable to resugar Kotlin loop from Java for loop
         var checkPos: BlockPos = controllerPos.relative(facing)
         while (true) {
            if ((level as ServerLevel).getBlockState(checkPos).getBlock() is AircraftCatapultBlock) break
            val catapultState: BlockState = (level as ServerLevel).getBlockState(checkPos)
            if (catapultState.getValue(AircraftCatapultBlock.CONTROLLED as Property) as java.lang.Boolean) {
               (level as ServerLevel).setBlock(checkPos, catapultState.setValue(AircraftCatapultBlock.CONTROLLED as Property, false) as BlockState, 3)
               level.scheduleTick(checkPos, catapultState.getBlock(), 1)
            }

            checkPos = checkPos.relative(facing)
         }
      }
   }

   private fun propagateDirection(level: Level, controllerPos: BlockPos, facing: Direction, powered: Boolean) {
      if (level is ServerLevel) {
         // $VF: Unable to resugar Kotlin loop from Java for loop
         var checkPos: BlockPos = controllerPos.relative(facing)
         while (true) {
            if ((level as ServerLevel).getBlockState(checkPos).getBlock() is AircraftCatapultBlock) break
            val catapultState: BlockState = (level as ServerLevel).getBlockState(checkPos)
            if (catapultState.getValue(AircraftCatapultBlock.CONTROLLED as Property) as java.lang.Boolean) {
               (level as ServerLevel).setBlock(checkPos, catapultState.setValue(AircraftCatapultBlock.REVERSED as Property, !powered) as BlockState, 3)
            }

            checkPos = checkPos.relative(facing)
         }
      }
   }

   @JvmStatic
   fun {
      val var10000: DirectionProperty = HorizontalDirectionalBlock.FACING
      FACING = var10000
      val var0: IntegerProperty = IntegerProperty.create("launch_power", 0, 15)
      LAUNCH_POWER = var0
      val var1: BooleanProperty = BlockStateProperties.POWERED
      POWERED = var1
   }

   public companion object {
      @JvmField
      @NotNull
      public final val FACING: DirectionProperty

      @JvmField
      @NotNull
      public final val LAUNCH_POWER: IntegerProperty

      @JvmField
      @NotNull
      public final val POWERED: BooleanProperty
   }
}
