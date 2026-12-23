package com.atsuishio.superbwarfare.block

import com.atsuishio.superbwarfare.block.entity.BlueprintResearchTableBlockEntity
import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.mojang.serialization.MapCodec
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.Container
import net.minecraft.world.Containers
import net.minecraft.world.InteractionResult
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
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.BlockBehaviour.Properties
import net.minecraft.world.level.block.state.StateDefinition.Builder
import net.minecraft.world.level.block.state.properties.BedPart
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.block.state.properties.DirectionProperty
import net.minecraft.world.level.block.state.properties.EnumProperty
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.level.material.PushReaction
import net.minecraft.world.level.pathfinder.PathComputationType
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape
import org.jetbrains.annotations.NotNull

public class BlueprintResearchTableBlock : BaseEntityBlock(Properties.of().strength(2.0F).pushReaction(PushReaction.BLOCK)) {
   public final val codec: MapCodec<BlueprintResearchTableBlock>

   protected open fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
      var var8: VoxelShape
      if (state.getValue(PART as Property) === BedPart.FOOT) {
         val var10000: Direction = state.getValue(FACING as Property) as Direction
         when (if (var10000 == null) -1 else BlueprintResearchTableBlock.WhenMappings.$EnumSwitchMapping$0[var10000.ordinal()]) {
            1 -> var8 = BaseEntityBlock.box(0.0, 0.0, 1.0, 16.0, 16.0, 16.0)
            2 -> var8 = BaseEntityBlock.box(1.0, 0.0, 0.0, 16.0, 16.0, 16.0)
            3 -> var8 = BaseEntityBlock.box(0.0, 0.0, 0.0, 15.0, 16.0, 16.0)
            else -> var8 = BaseEntityBlock.box(0.0, 0.0, 0.0, 16.0, 16.0, 15.0)
         }

         var8 = var8
      } else {
         val var9: Direction = state.getValue(FACING as Property) as Direction
         when (if (var9 == null) -1 else BlueprintResearchTableBlock.WhenMappings.$EnumSwitchMapping$0[var9.ordinal()]) {
            1 -> var8 = BaseEntityBlock.box(0.0, 0.0, 0.0, 16.0, 16.0, 15.0)
            2 -> var8 = BaseEntityBlock.box(0.0, 0.0, 0.0, 15.0, 16.0, 16.0)
            3 -> var8 = BaseEntityBlock.box(1.0, 0.0, 0.0, 16.0, 16.0, 16.0)
            else -> var8 = BaseEntityBlock.box(0.0, 0.0, 1.0, 16.0, 16.0, 16.0)
         }

         var8 = var8
      }

      return var8
   }

   protected open fun isPathfindable(state: BlockState, pathComputationType: PathComputationType): Boolean {
      return false
   }

   protected open fun createBlockStateDefinition(pBuilder: Builder<Block, BlockState>) {
      pBuilder.add(arrayOf(PART, FACING, ENABLED))
   }

   protected open fun useWithoutItem(state: BlockState, level: Level, pos: BlockPos, player: Player, hitResult: BlockHitResult): InteractionResult {
      if (level.isClientSide) {
         return InteractionResult.SUCCESS
      } else {
         this.openContainer(level, pos, state, player)
         return InteractionResult.CONSUME
      }
   }

   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      var var10001: MutableComponent = Component.translatable("des.superbwarfare.blueprint_research_table_1").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
      var10001 = Component.translatable("des.superbwarfare.blueprint_research_table_2").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
   }

   private fun openContainer(level: Level, pos: BlockPos, state: BlockState, player: Player) {
      val var6: BlockEntity = level.getBlockEntity(this.getRootPos(pos, state))
      val var10000: BlueprintResearchTableBlockEntity = var6 as? BlueprintResearchTableBlockEntity
      if ((var6 as? BlueprintResearchTableBlockEntity) != null) {
         player.openMenu(var10000)
      }
   }

   protected open fun onPlace(pState: BlockState, pLevel: Level, pPos: BlockPos, pOldState: BlockState, pIsMoving: Boolean) {
      if (!pOldState.is(pState.getBlock())) {
         this.checkPoweredState(pLevel, pPos, pState, 2)
      }
   }

   public open fun newBlockEntity(pPos: BlockPos, pState: BlockState): BlockEntity {
      return BlueprintResearchTableBlockEntity(pPos, pState)
   }

   public open fun <T : BlockEntity?> getTicker(pLevel: Level, pState: BlockState, pBlockEntityType: BlockEntityType<T>): BlockEntityTicker<T>? {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.IllegalStateException: Anonymous class does not have Class Kotlin metadata
      //   at org.vineflower.kotlin.KotlinWriter.writeClassDefinition(KotlinWriter.java:742)
      //   at org.vineflower.kotlin.KotlinWriter.writeClass(KotlinWriter.java:309)
      //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:178)
      //   at org.vineflower.kotlin.expr.KFunctionExprent.toJava(KFunctionExprent.java:196)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.appendParamList(InvocationExprent.java:1151)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.toJava(InvocationExprent.java:921)
      //
      // Bytecode:
      // 00: aload 1
      // 01: ldc_w "pLevel"
      // 04: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 07: aload 2
      // 08: ldc_w "pState"
      // 0b: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 0e: aload 3
      // 0f: ldc_w "pBlockEntityType"
      // 12: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 15: aload 1
      // 16: getfield net/minecraft/world/level/Level.isClientSide Z
      // 19: ifne 3b
      // 1c: aload 3
      // 1d: getstatic com/atsuishio/superbwarfare/init/ModBlockEntities.BLUEPRINT_RESEARCH_TABLE Lnet/neoforged/neoforge/registries/DeferredHolder;
      // 20: invokevirtual net/neoforged/neoforge/registries/DeferredHolder.get ()Ljava/lang/Object;
      // 23: checkcast net/minecraft/world/level/block/entity/BlockEntityType
      // 26: getstatic com/atsuishio/superbwarfare/block/entity/BlueprintResearchTableBlockEntity.Companion Lcom/atsuishio/superbwarfare/block/entity/BlueprintResearchTableBlockEntity$Companion;
      // 29: astore 4
      // 2b: new com/atsuishio/superbwarfare/block/BlueprintResearchTableBlock$getTicker$1
      // 2e: dup
      // 2f: aload 4
      // 31: invokespecial com/atsuishio/superbwarfare/block/BlueprintResearchTableBlock$getTicker$1.<init> (Lcom/atsuishio/superbwarfare/block/entity/BlueprintResearchTableBlockEntity$Companion;)V
      // 34: checkcast net/minecraft/world/level/block/entity/BlockEntityTicker
      // 37: invokestatic net/minecraft/world/level/block/BaseEntityBlock.createTickerHelper (Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/block/entity/BlockEntityTicker;)Lnet/minecraft/world/level/block/entity/BlockEntityTicker;
      // 3a: areturn
      // 3b: aconst_null
      // 3c: areturn
   }

   protected open fun onRemove(pState: BlockState, pLevel: Level, pPos: BlockPos, pNewState: BlockState, pMovedByPiston: Boolean) {
      if (!pState.is(pNewState.getBlock())) {
         val entity: BlockEntity = pLevel.getBlockEntity(pPos)
         if (entity is BlueprintResearchTableBlockEntity) {
            if (pLevel is ServerLevel) {
               Containers.dropContents(pLevel, pPos, entity as Container)
            }

            pLevel.updateNeighbourForOutputSignal(pPos, this as Block)
         }
      }

      super.onRemove(pState, pLevel, pPos, pNewState, pMovedByPiston)
   }

   public fun getRootPos(pos: BlockPos, state: BlockState): BlockPos {
      val var10000: BlockPos
      if (state.getValue(PART as Property) === BedPart.FOOT) {
         var10000 = pos
      } else {
         val var10001: BlueprintResearchTableBlock.Companion = Companion
         val var10002: BedPart = BedPart.HEAD
         val var10003: java.lang.Comparable = state.getValue(FACING as Property)
         val var3: BlockPos = pos.relative(var10001.oppositeDirection(var10002, var10003 as Direction))
         var10000 = var3
      }

      return var10000
   }

   public open fun getStateForPlacement(context: BlockPlaceContext): BlockState? {
      val direction: Direction = context.getHorizontalDirection().getClockWise()
      val relative: BlockPos = context.getClickedPos().relative(direction)
      val level: Level = context.getLevel()
      return if (level.getBlockState(relative).canBeReplaced(context) && level.getWorldBorder().isWithinBounds(relative))
         this.defaultBlockState().setValue(FACING as Property, direction as java.lang.Comparable) as BlockState
         else
         null
      }

   public open fun setPlacedBy(worldIn: Level, pos: BlockPos, state: BlockState, placer: LivingEntity?, stack: ItemStack) {
      super.setPlacedBy(worldIn, pos, state, placer, stack)
      if (!worldIn.isClientSide) {
         worldIn.setBlock(
            pos.relative(state.getValue(FACING as Property) as Direction),
            state.setValue(PART as Property, BedPart.HEAD as java.lang.Comparable) as BlockState,
            3
         )
         worldIn.blockUpdated(pos, Blocks.AIR)
         state.updateNeighbourShapes(worldIn as LevelAccessor, pos, 3)
      }
   }

   public open fun playerWillDestroy(level: Level, pos: BlockPos, blockState: BlockState, player: Player): BlockState {
      if (!level.isClientSide && player.isCreative()) {
         val bedPart: BedPart = blockState.getValue(PART as Property) as BedPart
         if (bedPart === BedPart.FOOT) {
            val var10001: BlueprintResearchTableBlock.Companion = Companion
            val var10003: java.lang.Comparable = blockState.getValue(FACING as Property)
            val targetPos: BlockPos = pos.relative(var10001.oppositeDirection(bedPart, var10003 as Direction))
            val targetState: BlockState = level.getBlockState(targetPos)
            if (targetState.is(this as Block) && targetState.getValue(PART as Property) === BedPart.HEAD) {
               level.setBlock(targetPos, Blocks.AIR.defaultBlockState(), 35)
               level.levelEvent(player, 2001, targetPos, BaseEntityBlock.getId(targetState))
            }
         }
      }

      val var10000: BlockState = super.playerWillDestroy(level, pos, blockState, player)
      return var10000
   }

   protected open fun updateShape(state: BlockState, direction: Direction, facingState: BlockState, level: LevelAccessor, pos: BlockPos, neighborPos: BlockPos): BlockState {
      val var10001: BlueprintResearchTableBlock.Companion = Companion
      val var10002: java.lang.Comparable = state.getValue(PART as Property)
      val var8: BedPart = var10002 as BedPart
      val var10003: java.lang.Comparable = state.getValue(FACING as Property)
      val var10000: BlockState
      if (direction != var10001.oppositeDirection(var8, var10003 as Direction)) {
         val var7: BlockState = super.updateShape(state, direction, facingState, level, pos, neighborPos)
         var10000 = var7
      } else if (facingState.is(this as Block) && facingState.getValue(PART as Property) != state.getValue(PART as Property)) {
         var10000 = state
      } else {
         var10000 = Blocks.AIR.defaultBlockState()
      }

      return var10000
   }

   protected open fun neighborChanged(state: BlockState, level: Level, pos: BlockPos, block: Block, fromPos: BlockPos, isMoving: Boolean) {
      super.neighborChanged(state, level, pos, block, fromPos, isMoving)
      val part: BedPart = state.getValue(PART as Property) as BedPart
      if (part != BedPart.FOOT) {
         val hasSignal: Boolean = level.getBestNeighborSignal(pos) > 0
         if (!(hasSignal == state.getValue(ENABLED as Property) as java.lang.Boolean)) {
            level.setBlock(pos, state.setValue(ENABLED as Property, hasSignal) as BlockState, 3)
            val var10001: BlueprintResearchTableBlock.Companion = Companion
            val var10003: java.lang.Comparable = state.getValue(FACING as Property)
            val otherPos: BlockPos = pos.relative(var10001.oppositeDirection(part, var10003 as Direction))
            val otherState: BlockState = level.getBlockState(otherPos)
            if (otherState.is(this as Block)) {
               level.setBlock(otherPos, otherState.setValue(ENABLED as Property, hasSignal) as BlockState, 3)
            }
         }
      }
   }

   private fun checkPoweredState(level: Level, pos: BlockPos, state: BlockState, flags: Int) {
      val flag: Boolean = !level.hasNeighborSignal(pos)
      if (!(flag == state.getValue(ENABLED as Property))) {
         level.setBlock(pos, state.setValue(ENABLED as Property, flag) as BlockState, flags)
         if (state.getValue(PART as Property) === BedPart.HEAD) {
            val neighborPos: BlockPos = this.getRootPos(pos, state)
            level.setBlock(neighborPos, level.getBlockState(neighborPos).setValue(ENABLED as Property, flag) as BlockState, flags)
         }
      }
   }

   protected open fun codec(): MapCodec<out BaseEntityBlock> {
      return this.codec
   }

   @JvmStatic
   fun {
      val var10000: EnumProperty = BlockStateProperties.BED_PART
      PART = var10000
      val var0: DirectionProperty = BlockStateProperties.HORIZONTAL_FACING
      FACING = var0
      val var1: BooleanProperty = BlockStateProperties.ENABLED
      ENABLED = var1
   }

   public companion object {
      @JvmField
      @NotNull
      public final val PART: EnumProperty<BedPart>

      @JvmField
      @NotNull
      public final val FACING: DirectionProperty

      @JvmField
      @NotNull
      public final val ENABLED: BooleanProperty

      public fun oppositeDirection(part: BedPart, direction: Direction): Direction {
         val var10000: Direction
         if (part === BedPart.FOOT) {
            var10000 = direction
         } else {
            var10000 = direction.getOpposite()
         }

         return var10000
      }
   }
}
