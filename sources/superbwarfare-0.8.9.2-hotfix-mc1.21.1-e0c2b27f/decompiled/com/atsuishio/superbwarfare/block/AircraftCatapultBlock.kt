package com.atsuishio.superbwarfare.block

import com.atsuishio.superbwarfare.entity.misc.CatapultShuttleEntity
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.BlockBehaviour.Properties
import net.minecraft.world.level.block.state.StateDefinition.Builder
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.block.state.properties.DirectionProperty
import net.minecraft.world.level.block.state.properties.IntegerProperty
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.phys.Vec3
import org.jetbrains.annotations.NotNull

public open class AircraftCatapultBlock : Block(Properties.of().sound(SoundType.METAL).strength(3.0F).requiresCorrectToolForDrops().friction(0.989F)) {
   protected open fun onPlace(state: BlockState, level: Level, pos: BlockPos, pOldState: BlockState, pMovedByPiston: Boolean) {
      if (level is ServerLevel) {
         val behind: BlockPos = pos.relative((state.getValue(FACING as Property) as Direction).getOpposite())
         if ((level as ServerLevel).getBlockState(behind).getBlock() is CatapultControllerBlock) {
            val var8: BlockState = (level as ServerLevel).getBlockState(behind)
            (level as ServerLevel)
               .setBlock(
                  pos,
                  ((state.setValue(LAUNCH_POWER as Property, var8.getValue(CatapultControllerBlock.LAUNCH_POWER as Property)) as BlockState)
                        .setValue(CONTROLLED as Property, true) as BlockState)
                     .setValue(REVERSED as Property, !var8.getValue(CatapultControllerBlock.POWERED as Property) as java.lang.Boolean) as BlockState,
                  3
               )
               return
         }

         val neighborPower: Int = this.getFacingPower(level, pos, state)
         if (neighborPower > 0) {
            (level as ServerLevel).setBlock(pos, state.setValue(LAUNCH_POWER as Property, neighborPower) as BlockState, 3)
         }
      }
   }

   protected open fun createBlockStateDefinition(builder: Builder<Block?, BlockState?>) {
      builder.add(arrayOf(FACING)).add(arrayOf(LAUNCH_POWER)).add(arrayOf(UPDATING)).add(arrayOf(CONTROLLED)).add(arrayOf(REVERSED))
   }

   protected open fun getRenderShape(pState: BlockState): RenderShape {
      return RenderShape.MODEL
   }

   public open fun getStateForPlacement(context: BlockPlaceContext): BlockState? {
      return this.defaultBlockState().setValue(FACING as Property, context.getHorizontalDirection().getOpposite() as java.lang.Comparable) as BlockState
   }

   protected open fun neighborChanged(pState: BlockState, pLevel: Level, pPos: BlockPos, pBlock: Block, pFromPos: BlockPos, pIsMoving: Boolean) {
      if (!pLevel.isClientSide && !pState.getValue(UPDATING as Property) as java.lang.Boolean) {
         pLevel.scheduleTick(pPos, this, 1)
      }
   }

   protected open fun tick(state: BlockState, level: ServerLevel, pos: BlockPos, pRandom: RandomSource) {
      val currentState: BlockState = level.getBlockState(pos)
      if (currentState.getValue(CONTROLLED as Property) as java.lang.Boolean) {
         if (level.getBlockState(pos.relative((currentState.getValue(FACING as Property) as Direction).getOpposite())).getBlock() !is CatapultControllerBlock) {
            level.setBlock(pos, currentState.setValue(CONTROLLED as Property, false) as BlockState, 3)
         }
      } else {
         this.updateSignal(currentState, level, pos)
      }
   }

   private fun updateSignal(state: BlockState, level: ServerLevel, pos: BlockPos) {
      if (!state.getValue(UPDATING as Property) as java.lang.Boolean && !state.getValue(CONTROLLED as Property) as java.lang.Boolean) {
         level.setBlock(pos, state.setValue(UPDATING as Property, true) as BlockState, 2)
         val neighborPower: Int = this.getFacingPower(level as Level, pos, state)
         val var10001: Int = state.getValue(LAUNCH_POWER as Property) as Int
         if (var10001 == null || neighborPower != var10001) {
            level.setBlock(pos, level.getBlockState(pos).setValue(LAUNCH_POWER as Property, neighborPower) as BlockState, 3)
         }

         level.setBlock(pos, level.getBlockState(pos).setValue(UPDATING as Property, false) as BlockState, 2)
      }
   }

   private fun getFacingPower(level: Level, pos: BlockPos, state: BlockState): Int {
      var max: Int = 0
      val blockState: BlockState = level.getBlockState(pos.relative(state.getValue(FACING as Property) as Direction))
      if (blockState.getBlock() is AircraftCatapultBlock) {
         val var10000: java.lang.Comparable = blockState.getValue(LAUNCH_POWER as Property)
         max = Math.max(0, (var10000 as java.lang.Number).intValue())
      }

      return max
   }

   protected open fun entityInside(pState: BlockState, pLevel: Level, pPos: BlockPos, pEntity: Entity) {
      super.entityInside(pState, pLevel, pPos, pEntity)
      if (pEntity is CatapultShuttleEntity) {
         val diffY: Float = Mth.wrapDegrees(-this.getWorldYRot(pState) - (pEntity as CatapultShuttleEntity).getYRot())
         (pEntity as CatapultShuttleEntity).setYRot((pEntity as CatapultShuttleEntity).getYRot() + 0.9F * diffY)
         pEntity.yRotO += 0.9F * diffY
         val var12: BlockState = pLevel.getBlockState(pPos)
         val power: Int = var12.getValue(LAUNCH_POWER as Property) as Int
         if (power == null || power != 0) {
            val direction: Direction = var12.getValue(FACING as Property) as Direction
            val rate: Float = power.intValue() / 50.0F
            val localDir: Vec3 = Vec3(direction.getStepX(), 0.0, direction.getStepZ())
            val moveDir: Vec3 = if (var12.getValue(REVERSED as Property)) localDir.scale(-1.0) else localDir
            val var10000: Double = (pEntity as CatapultShuttleEntity).getDeltaMovement().dot(moveDir)
            if (var10000 < 0.6 * power.intValue()) {
               pEntity.addDeltaMovement(Vec3(moveDir.x * (double)rate, moveDir.y * (double)rate, moveDir.z * (double)rate))
            }
         }
      }
   }

   private fun getWorldYRot(blockstate: BlockState): Float {
      val facing: Direction = blockstate.getValue(FACING as Property) as Direction
      val localDir: Vec3 = Vec3(facing.getStepX(), 0.0, facing.getStepZ())
      return (float)Math.toDegrees(Math.atan2(localDir.x, localDir.z))
   }

   @JvmStatic
   fun {
      val var10000: DirectionProperty = HorizontalDirectionalBlock.FACING
      FACING = var10000
      val var0: IntegerProperty = IntegerProperty.create("launch_power", 0, 15)
      LAUNCH_POWER = var0
      val var1: BooleanProperty = BooleanProperty.create("updating")
      UPDATING = var1
      val var2: BooleanProperty = BooleanProperty.create("controlled")
      CONTROLLED = var2
      val var3: BooleanProperty = BooleanProperty.create("reversed")
      REVERSED = var3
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
      public final val UPDATING: BooleanProperty

      @JvmField
      @NotNull
      public final val CONTROLLED: BooleanProperty

      @JvmField
      @NotNull
      public final val REVERSED: BooleanProperty
   }
}
