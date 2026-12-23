package com.atsuishio.superbwarfare.block

import com.atsuishio.superbwarfare.block.entity.CreativeChargingStationBlockEntity
import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.mojang.serialization.MapCodec
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.Level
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
import net.minecraft.world.level.block.state.properties.DirectionProperty
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.phys.BlockHitResult
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.energy.IEnergyStorage

public class CreativeChargingStationBlock(properties: Properties) : BaseEntityBlock(properties) {
   init {
      this.registerDefaultState((this.stateDefinition.any() as BlockState).setValue(FACING as Property, Direction.NORTH as java.lang.Comparable) as BlockState)
   }

   public constructor()  {
      val var10001: Properties = Properties.of().sound(SoundType.METAL).strength(3.0F).requiresCorrectToolForDrops()
      this(var10001)
      this.registerDefaultState((this.stateDefinition.any() as BlockState).setValue(FACING as Property, Direction.NORTH as java.lang.Comparable) as BlockState)
   }

   protected open fun codec(): MapCodec<out BaseEntityBlock> {
      return CODEC
   }

   public open fun getRenderShape(pState: BlockState): RenderShape {
      return RenderShape.MODEL
   }

   public open fun newBlockEntity(pPos: BlockPos, pState: BlockState): BlockEntity {
      return CreativeChargingStationBlockEntity(pPos, pState)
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
      // 1a: getstatic com/atsuishio/superbwarfare/init/ModBlockEntities.CREATIVE_CHARGING_STATION Lnet/neoforged/neoforge/registries/DeferredHolder;
      // 1d: invokevirtual net/neoforged/neoforge/registries/DeferredHolder.get ()Ljava/lang/Object;
      // 20: checkcast net/minecraft/world/level/block/entity/BlockEntityType
      // 23: getstatic com/atsuishio/superbwarfare/block/entity/CreativeChargingStationBlockEntity.Companion Lcom/atsuishio/superbwarfare/block/entity/CreativeChargingStationBlockEntity$Companion;
      // 26: astore 4
      // 28: new com/atsuishio/superbwarfare/block/CreativeChargingStationBlock$getTicker$1
      // 2b: dup
      // 2c: aload 4
      // 2e: invokespecial com/atsuishio/superbwarfare/block/CreativeChargingStationBlock$getTicker$1.<init> (Lcom/atsuishio/superbwarfare/block/entity/CreativeChargingStationBlockEntity$Companion;)V
      // 31: checkcast net/minecraft/world/level/block/entity/BlockEntityTicker
      // 34: invokestatic net/minecraft/world/level/block/BaseEntityBlock.createTickerHelper (Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/block/entity/BlockEntityTicker;)Lnet/minecraft/world/level/block/entity/BlockEntityTicker;
      // 37: areturn
      // 38: aconst_null
      // 39: areturn
   }

   public open fun onRemove(pState: BlockState, pLevel: Level, pPos: BlockPos, pNewState: BlockState, pMovedByPiston: Boolean) {
      if (!pState.is(pNewState.getBlock()) && pLevel.getBlockEntity(pPos) is CreativeChargingStationBlockEntity) {
         pLevel.updateNeighbourForOutputSignal(pPos, this as Block)
      }

      super.onRemove(pState, pLevel, pPos, pNewState, pMovedByPiston)
   }

   protected open fun useItemOn(
      stack: ItemStack,
      state: BlockState,
      level: Level,
      pos: BlockPos,
      player: Player,
      hand: InteractionHand,
      hitResult: BlockHitResult
   ): ItemInteractionResult {
      if (stack.isEmpty()) {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
      } else {
         val var10000: IEnergyStorage = stack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
         if (var10000 == null) {
            return ItemInteractionResult.FAIL
         } else {
            if (var10000.canReceive() && var10000.getEnergyStored() < var10000.getMaxEnergyStored()) {
               var10000.receiveEnergy(Integer.MAX_VALUE, false)
               if (!level.isClientSide) {
                  player.displayClientMessage(
                     Component.translatable("des.superbwarfare.creative_charging_station.charge.success").withStyle(ChatFormatting.GREEN) as Component, true
                  )
               }
            } else {
               if (!var10000.canExtract()) {
                  if (!level.isClientSide) {
                     player.displayClientMessage(
                        Component.translatable("des.superbwarfare.creative_charging_station.fail").withStyle(ChatFormatting.RED) as Component, true
                     )
                  }

                  return ItemInteractionResult.FAIL
               }

               var10000.extractEnergy(Integer.MAX_VALUE, false)
               if (!level.isClientSide) {
                  player.displayClientMessage(
                     Component.translatable("des.superbwarfare.creative_charging_station.extract.success").withStyle(ChatFormatting.GREEN) as Component, true
                  )
               }
            }

            return ItemInteractionResult.SUCCESS
         }
      }
   }

   protected open fun useWithoutItem(state: BlockState, level: Level, pos: BlockPos, player: Player, hitResult: BlockHitResult): InteractionResult {
      val blockEntity: BlockEntity = level.getBlockEntity(pos)
      if (blockEntity is CreativeChargingStationBlockEntity) {
         if (level.isClientSide) {
            return InteractionResult.SUCCESS
         } else {
            (blockEntity as CreativeChargingStationBlockEntity).showRange = !(blockEntity as CreativeChargingStationBlockEntity).showRange
            level.sendBlockUpdated(pos, state, state, 2)
            return InteractionResult.SUCCESS
         }
      } else {
         val var10000: InteractionResult = InteractionResult.sidedSuccess(level.isClientSide)
         return var10000
      }
   }

   protected open fun createBlockStateDefinition(pBuilder: Builder<Block, BlockState>) {
      pBuilder.add(arrayOf(FACING))
   }

   public open fun getStateForPlacement(pContext: BlockPlaceContext): BlockState? {
      return this.defaultBlockState().setValue(FACING as Property, pContext.getHorizontalDirection().getOpposite() as java.lang.Comparable) as BlockState
   }

   protected open fun hasAnalogOutputSignal(state: BlockState): Boolean {
      return true
   }

   protected open fun getAnalogOutputSignal(state: BlockState, level: Level, pos: BlockPos): Int {
      return 15
   }

   @JvmStatic
   fun {
      val var10000: DirectionProperty = HorizontalDirectionalBlock.FACING
      FACING = var10000
      val var0: MapCodec = BaseEntityBlock.simpleCodec(com/atsuishio/superbwarfare/block/CreativeChargingStationBlock##Lambda_0_385())
      CODEC = var0
   }

   public companion object {
      public final val FACING: DirectionProperty
      private final val CODEC: MapCodec<CreativeChargingStationBlock>
   }
}
