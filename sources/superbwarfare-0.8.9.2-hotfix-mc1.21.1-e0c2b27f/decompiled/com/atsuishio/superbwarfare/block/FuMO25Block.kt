package com.atsuishio.superbwarfare.block

import com.atsuishio.superbwarfare.block.entity.FuMO25BlockEntity
import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.atsuishio.superbwarfare.tools.SeekTool
import com.mojang.serialization.MapCodec
import java.util.UUID
import net.minecraft.core.BlockPos
import net.minecraft.world.InteractionResult
import net.minecraft.world.MenuProvider
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.BlockBehaviour.Properties
import net.minecraft.world.level.block.state.StateDefinition.Builder
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import org.jetbrains.annotations.NotNull

public open class FuMO25Block : BaseEntityBlock(Properties.of().sound(SoundType.METAL).strength(3.0F).requiresCorrectToolForDrops()) {
   protected open fun useWithoutItem(state: BlockState, level: Level, pos: BlockPos, player: Player, hitResult: BlockHitResult): InteractionResult {
      if (level.isClientSide) {
         return InteractionResult.SUCCESS
      } else {
         val blockEntity: BlockEntity = level.getBlockEntity(pos)
         if (blockEntity is FuMO25BlockEntity) {
            val uuid: UUID = (blockEntity as FuMO25BlockEntity).ownerUUID
            if (uuid != null && !(uuid == player.getUUID())) {
               val owner: Player = level.getPlayerByUUID(uuid)
               if (owner != null && !SeekTool.IS_FRIENDLY.test(owner, player)) {
                  return InteractionResult.FAIL
               }
            }

            player.openMenu(blockEntity as MenuProvider)
         }

         return InteractionResult.CONSUME
      }
   }

   protected open fun getShape(pState: BlockState, pLevel: BlockGetter, pPos: BlockPos, pContext: CollisionContext): VoxelShape {
      val var10000: VoxelShape = Shapes.or(BaseEntityBlock.box(1.0, 0.0, 1.0, 15.0, 6.0, 15.0), BaseEntityBlock.box(6.0, 6.0, 6.0, 10.0, 58.0, 10.0))
      return var10000
   }

   protected open fun getRenderShape(pState: BlockState): RenderShape {
      return RenderShape.ENTITYBLOCK_ANIMATED
   }

   public open fun newBlockEntity(pPos: BlockPos, pState: BlockState): BlockEntity? {
      return FuMO25BlockEntity(pPos, pState)
   }

   public open fun <T : BlockEntity?> getTicker(pLevel: Level, pState: BlockState, pBlockEntityType: BlockEntityType<T?>): BlockEntityTicker<T?>? {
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
      // 1a: getstatic com/atsuishio/superbwarfare/init/ModBlockEntities.FUMO_25 Lnet/neoforged/neoforge/registries/DeferredHolder;
      // 1d: invokevirtual net/neoforged/neoforge/registries/DeferredHolder.get ()Ljava/lang/Object;
      // 20: checkcast net/minecraft/world/level/block/entity/BlockEntityType
      // 23: getstatic com/atsuishio/superbwarfare/block/entity/FuMO25BlockEntity.Companion Lcom/atsuishio/superbwarfare/block/entity/FuMO25BlockEntity$Companion;
      // 26: astore 4
      // 28: new com/atsuishio/superbwarfare/block/FuMO25Block$getTicker$1
      // 2b: dup
      // 2c: aload 4
      // 2e: invokespecial com/atsuishio/superbwarfare/block/FuMO25Block$getTicker$1.<init> (Lcom/atsuishio/superbwarfare/block/entity/FuMO25BlockEntity$Companion;)V
      // 31: checkcast net/minecraft/world/level/block/entity/BlockEntityTicker
      // 34: invokestatic net/minecraft/world/level/block/BaseEntityBlock.createTickerHelper (Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/block/entity/BlockEntityTicker;)Lnet/minecraft/world/level/block/entity/BlockEntityTicker;
      // 37: areturn
      // 38: aconst_null
      // 39: areturn
   }

   public open fun setPlacedBy(level: Level, pos: BlockPos, state: BlockState, placer: LivingEntity?, stack: ItemStack) {
      super.setPlacedBy(level, pos, state, placer, stack)
      if (placer != null) {
         val var7: BlockEntity = level.getBlockEntity(pos)
         val var10000: FuMO25BlockEntity = var7 as? FuMO25BlockEntity
         if ((var7 as? FuMO25BlockEntity) != null) {
            var10000.ownerUUID = placer.getUUID()
         }
      }
   }

   protected open fun onRemove(pState: BlockState, pLevel: Level, pPos: BlockPos, pNewState: BlockState, pMovedByPiston: Boolean) {
      if (!pState.is(pNewState.getBlock()) && pLevel.getBlockEntity(pPos) is FuMO25BlockEntity) {
         pLevel.updateNeighbourForOutputSignal(pPos, this as Block)
      }

      super.onRemove(pState, pLevel, pPos, pNewState, pMovedByPiston)
   }

   protected open fun createBlockStateDefinition(pBuilder: Builder<Block?, BlockState?>) {
      pBuilder.add(arrayOf(POWERED))
   }

   public open fun getStateForPlacement(pContext: BlockPlaceContext): BlockState? {
      return this.defaultBlockState().setValue(POWERED as Property, false) as BlockState
   }

   protected open fun codec(): MapCodec<FuMO25Block> {
      return CODEC
   }

   @JvmStatic
   fun {
      val var10000: BooleanProperty = BooleanProperty.create("powered")
      POWERED = var10000
      val var0: MapCodec = BaseEntityBlock.simpleCodec({ var0: Properties ->
         FuMO25Block()
      })
      CODEC = var0
   }

   public companion object {
      @JvmField
      @NotNull
      public final val POWERED: BooleanProperty

      @JvmStatic
      public final val CODEC: MapCodec<FuMO25Block>
   }
}
