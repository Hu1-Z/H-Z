package com.atsuishio.superbwarfare.block

import com.atsuishio.superbwarfare.block.entity.ChargingStationBlockEntity
import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.Container
import net.minecraft.world.Containers
import net.minecraft.world.InteractionResult
import net.minecraft.world.MenuProvider
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.BlockBehaviour.Properties
import net.minecraft.world.level.block.state.StateDefinition.Builder
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.block.state.properties.DirectionProperty
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult
import net.neoforged.neoforge.energy.IEnergyStorage

public open class ChargingStationBlock : BaseEntityBlock(Properties.of().sound(SoundType.METAL).strength(3.0F).requiresCorrectToolForDrops()) {
   protected open fun useWithoutItem(state: BlockState, level: Level, pos: BlockPos, player: Player, hitResult: BlockHitResult): InteractionResult {
      if (level.isClientSide) {
         return InteractionResult.SUCCESS
      } else {
         this.openContainer(level, pos, player)
         return InteractionResult.CONSUME
      }
   }

   protected fun openContainer(pLevel: Level, pPos: BlockPos, pPlayer: Player) {
      val blockEntity: BlockEntity = pLevel.getBlockEntity(pPos)
      if (blockEntity is ChargingStationBlockEntity) {
         pPlayer.openMenu(blockEntity as MenuProvider)
      }
   }

   protected open fun codec(): MapCodec<ChargingStationBlock> {
      return CODEC
   }

   public open fun getRenderShape(pState: BlockState): RenderShape {
      return RenderShape.MODEL
   }

   public open fun newBlockEntity(pPos: BlockPos, pState: BlockState): BlockEntity? {
      return ChargingStationBlockEntity(pPos, pState)
   }

   public open fun <T : BlockEntity> getTicker(pLevel: Level, pState: BlockState, pBlockEntityType: BlockEntityType<T>): BlockEntityTicker<T>? {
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
      // 01: ldc "pLevel"
      // 03: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 06: aload 2
      // 07: ldc "pState"
      // 09: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 0c: aload 3
      // 0d: ldc "pBlockEntityType"
      // 0f: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 12: aload 1
      // 13: getfield net/minecraft/world/level/Level.isClientSide Z
      // 16: ifne 38
      // 19: aload 3
      // 1a: getstatic com/atsuishio/superbwarfare/init/ModBlockEntities.CHARGING_STATION Lnet/neoforged/neoforge/registries/DeferredHolder;
      // 1d: invokevirtual net/neoforged/neoforge/registries/DeferredHolder.get ()Ljava/lang/Object;
      // 20: checkcast net/minecraft/world/level/block/entity/BlockEntityType
      // 23: getstatic com/atsuishio/superbwarfare/block/entity/ChargingStationBlockEntity.Companion Lcom/atsuishio/superbwarfare/block/entity/ChargingStationBlockEntity$Companion;
      // 26: astore 4
      // 28: new com/atsuishio/superbwarfare/block/ChargingStationBlock$getTicker$1
      // 2b: dup
      // 2c: aload 4
      // 2e: invokespecial com/atsuishio/superbwarfare/block/ChargingStationBlock$getTicker$1.<init> (Lcom/atsuishio/superbwarfare/block/entity/ChargingStationBlockEntity$Companion;)V
      // 31: checkcast net/minecraft/world/level/block/entity/BlockEntityTicker
      // 34: invokestatic net/minecraft/world/level/block/BaseEntityBlock.createTickerHelper (Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/block/entity/BlockEntityTicker;)Lnet/minecraft/world/level/block/entity/BlockEntityTicker;
      // 37: areturn
      // 38: aconst_null
      // 39: areturn
   }

   public open fun onRemove(pState: BlockState, pLevel: Level, pPos: BlockPos, pNewState: BlockState, pMovedByPiston: Boolean) {
      if (!pState.is(pNewState.getBlock())) {
         val blockentity: BlockEntity = pLevel.getBlockEntity(pPos)
         if (blockentity is ChargingStationBlockEntity) {
            if (pLevel is ServerLevel) {
               Containers.dropContents(pLevel, pPos, blockentity as Container)
            }

            pLevel.updateNeighbourForOutputSignal(pPos, this as Block)
         }
      }

      super.onRemove(pState, pLevel, pPos, pNewState, pMovedByPiston)
   }

   protected open fun createBlockStateDefinition(pBuilder: Builder<Block, BlockState>) {
      pBuilder.add(arrayOf(FACING)).add(arrayOf(SHOW_RANGE))
   }

   public open fun getStateForPlacement(pContext: BlockPlaceContext): BlockState {
      val var10000: Any = (this.defaultBlockState().setValue(FACING as Property, pContext.getHorizontalDirection().getOpposite() as java.lang.Comparable) as BlockState)
         .setValue(SHOW_RANGE as Property, false)
         return var10000 as BlockState
   }

   protected open fun hasAnalogOutputSignal(state: BlockState): Boolean {
      return true
   }

   protected open fun getAnalogOutputSignal(state: BlockState, level: Level, pos: BlockPos): Int {
      val blockEntity: BlockEntity = level.getBlockEntity(pos)
      if (blockEntity is ChargingStationBlockEntity) {
         val energy: IEnergyStorage = (blockEntity as ChargingStationBlockEntity).getEnergyStorage(null)
         return (int)(15 * ((double)energy.getEnergyStored() / energy.getMaxEnergyStored()))
      } else {
         return super.getAnalogOutputSignal(state, level, pos)
      }
   }

   public open fun getCloneItemStack(state: BlockState, target: HitResult, level: LevelReader, pos: BlockPos, player: Player): ItemStack {
      val itemstack: ItemStack = super.getCloneItemStack(state, target, level, pos, player)
      level.getBlockEntity(pos, ModBlockEntities.CHARGING_STATION.get() as BlockEntityType).ifPresent({ p0: Any ->
         `$tmp0`(p0)
      })
      return itemstack
   }

   @JvmStatic
   fun {
      val var10000: DirectionProperty = HorizontalDirectionalBlock.FACING
      FACING = var10000
      val var0: BooleanProperty = BooleanProperty.create("show_range")
      SHOW_RANGE = var0
      val var1: MapCodec = BaseEntityBlock.simpleCodec({ var0: Properties ->
         ChargingStationBlock()
      })
      CODEC = var1
   }

   public companion object {
      @JvmStatic
      public final val FACING: DirectionProperty

      @JvmStatic
      public final val SHOW_RANGE: BooleanProperty

      @JvmStatic
      public final val CODEC: MapCodec<ChargingStationBlock>
   }
}
