package com.atsuishio.superbwarfare.block

import com.atsuishio.superbwarfare.block.entity.SuperbItemInterfaceBlockEntity
import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.atsuishio.superbwarfare.init.ModTags
import com.mojang.serialization.MapCodec
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.Container
import net.minecraft.world.Containers
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.MenuProvider
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.item.context.BlockPlaceContext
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.block.state.properties.DirectionProperty
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.level.pathfinder.PathComputationType
import net.minecraft.world.phys.BlockHitResult
import org.jetbrains.annotations.NotNull

public open class SuperbItemInterfaceBlock : BaseEntityBlock(
      Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(3.0F, 4.8F).sound(SoundType.METAL)
   ) {
   public open fun newBlockEntity(pPos: BlockPos, pState: BlockState): BlockEntity {
      val var10002: Any = ModBlockEntities.SUPERB_ITEM_INTERFACE.get()
      return SuperbItemInterfaceBlockEntity(var10002 as BlockEntityType<*>, pPos, pState) as BlockEntity
   }

   protected open fun useWithoutItem(state: BlockState, level: Level, pos: BlockPos, player: Player, hitResult: BlockHitResult): InteractionResult {
      if (level.isClientSide) {
         return InteractionResult.SUCCESS
      } else {
         val blockEntity: BlockEntity = level.getBlockEntity(pos)
         if (blockEntity is SuperbItemInterfaceBlockEntity) {
            player.openMenu(blockEntity as MenuProvider)
         }

         return InteractionResult.CONSUME
      }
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
      // 16: ifeq 1d
      // 19: aconst_null
      // 1a: goto 3b
      // 1d: aload 3
      // 1e: getstatic com/atsuishio/superbwarfare/init/ModBlockEntities.SUPERB_ITEM_INTERFACE Lnet/neoforged/neoforge/registries/DeferredHolder;
      // 21: invokevirtual net/neoforged/neoforge/registries/DeferredHolder.get ()Ljava/lang/Object;
      // 24: checkcast net/minecraft/world/level/block/entity/BlockEntityType
      // 27: getstatic com/atsuishio/superbwarfare/block/entity/SuperbItemInterfaceBlockEntity.Companion Lcom/atsuishio/superbwarfare/block/entity/SuperbItemInterfaceBlockEntity$Companion;
      // 2a: astore 4
      // 2c: new com/atsuishio/superbwarfare/block/SuperbItemInterfaceBlock$getTicker$1
      // 2f: dup
      // 30: aload 4
      // 32: invokespecial com/atsuishio/superbwarfare/block/SuperbItemInterfaceBlock$getTicker$1.<init> (Lcom/atsuishio/superbwarfare/block/entity/SuperbItemInterfaceBlockEntity$Companion;)V
      // 35: checkcast net/minecraft/world/level/block/entity/BlockEntityTicker
      // 38: invokestatic net/minecraft/world/level/block/BaseEntityBlock.createTickerHelper (Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/block/entity/BlockEntityTicker;)Lnet/minecraft/world/level/block/entity/BlockEntityTicker;
      // 3b: areturn
   }

   public open fun getStateForPlacement(context: BlockPlaceContext): BlockState? {
      return (this.defaultBlockState().setValue(FACING as Property, context.getClickedFace().getOpposite() as java.lang.Comparable) as BlockState)
         .setValue(ENABLED as Property, true) as BlockState
   }

   protected open fun onPlace(pState: BlockState, pLevel: Level, pPos: BlockPos, pOldState: BlockState, pIsMoving: Boolean) {
      if (!pOldState.is(pState.getBlock())) {
         this.checkPoweredState(pLevel, pPos, pState, 2)
      }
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
      if (!stack.is(ModTags.Items.TOOLS_CROWBAR) && !stack.is(ModTags.Items.WRENCHES) && !stack.is(ModTags.Items.TOOLS_WRENCH)) {
         val var10000: ItemInteractionResult = super.useItemOn(stack, state, level, pos, player, hand, hitResult)
         return var10000
      } else {
         var facing: Direction = hitResult.getDirection()
         if (state.getValue(FACING as Property) === facing) {
            facing = facing.getOpposite()
         }

         level.setBlockAndUpdate(pos, state.setValue(FACING as Property, facing as java.lang.Comparable) as BlockState)
         return ItemInteractionResult.SUCCESS
      }
   }

   protected open fun neighborChanged(pState: BlockState, pLevel: Level, pPos: BlockPos, pBlock: Block, pFromPos: BlockPos, pIsMoving: Boolean) {
      this.checkPoweredState(pLevel, pPos, pState, 4)
   }

   private fun checkPoweredState(pLevel: Level, pPos: BlockPos, pState: BlockState, pFlags: Int) {
      val flag: Boolean = !pLevel.hasNeighborSignal(pPos)
      if (!(flag == pState.getValue(ENABLED as Property))) {
         pLevel.setBlock(pPos, pState.setValue(ENABLED as Property, flag) as BlockState, pFlags)
      }
   }

   protected open fun onRemove(pState: BlockState, pLevel: Level, pPos: BlockPos, pNewState: BlockState, pIsMoving: Boolean) {
      if (!pState.is(pNewState.getBlock())) {
         val blockEntity: BlockEntity = pLevel.getBlockEntity(pPos)
         if (blockEntity is SuperbItemInterfaceBlockEntity) {
            Containers.dropContents(pLevel, pPos, blockEntity as Container)
            pLevel.updateNeighbourForOutputSignal(pPos, this as Block)
         }

         super.onRemove(pState, pLevel, pPos, pNewState, pIsMoving)
      }
   }

   protected open fun getRenderShape(pState: BlockState): RenderShape {
      return RenderShape.MODEL
   }

   protected open fun hasAnalogOutputSignal(pState: BlockState): Boolean {
      return true
   }

   protected open fun getAnalogOutputSignal(pBlockState: BlockState, pLevel: Level, pPos: BlockPos): Int {
      return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(pLevel.getBlockEntity(pPos))
   }

   protected open fun createBlockStateDefinition(pBuilder: Builder<Block?, BlockState?>) {
      pBuilder.add(arrayOf(ENABLED)).add(arrayOf(FACING))
   }

   protected open fun isPathfindable(state: BlockState, pathComputationType: PathComputationType): Boolean {
      return false
   }

   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.superb_item_interface").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
   }

   protected open fun codec(): MapCodec<out BaseEntityBlock> {
      return CODEC
   }

   @JvmStatic
   fun {
      val var10000: BooleanProperty = BlockStateProperties.ENABLED
      ENABLED = var10000
      val var0: DirectionProperty = BlockStateProperties.FACING
      FACING = var0
      val var1: MapCodec = BaseEntityBlock.simpleCodec({ var0: Properties ->
         SuperbItemInterfaceBlock()
      })
      CODEC = var1
   }

   public companion object {
      @JvmField
      @NotNull
      public final val ENABLED: BooleanProperty

      @JvmField
      @NotNull
      public final val FACING: DirectionProperty

      @JvmField
      @NotNull
      public final val CODEC: MapCodec<SuperbItemInterfaceBlock>
   }
}
