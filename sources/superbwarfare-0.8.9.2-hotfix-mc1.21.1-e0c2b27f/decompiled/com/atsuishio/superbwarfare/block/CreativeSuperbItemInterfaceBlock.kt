package com.atsuishio.superbwarfare.block

import com.atsuishio.superbwarfare.block.entity.CreativeSuperbItemInterfaceBlockEntity
import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.mojang.serialization.MapCodec
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.Container
import net.minecraft.world.Containers
import net.minecraft.world.InteractionResult
import net.minecraft.world.MenuProvider
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.BlockBehaviour.Properties
import net.minecraft.world.phys.BlockHitResult

public class CreativeSuperbItemInterfaceBlock : SuperbItemInterfaceBlock {
   public override fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.creative_superb_item_interface").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
   }

   public override fun newBlockEntity(pPos: BlockPos, pState: BlockState): BlockEntity {
      return CreativeSuperbItemInterfaceBlockEntity(pPos, pState) as BlockEntity
   }

   public override fun <T : BlockEntity> getTicker(pLevel: Level, pState: BlockState, pBlockEntityType: BlockEntityType<T>): BlockEntityTicker<T>? {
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
      // 1e: getstatic com/atsuishio/superbwarfare/init/ModBlockEntities.CREATIVE_SUPERB_ITEM_INTERFACE Lnet/neoforged/neoforge/registries/DeferredHolder;
      // 21: invokevirtual net/neoforged/neoforge/registries/DeferredHolder.get ()Ljava/lang/Object;
      // 24: checkcast net/minecraft/world/level/block/entity/BlockEntityType
      // 27: getstatic com/atsuishio/superbwarfare/block/entity/CreativeSuperbItemInterfaceBlockEntity.Companion Lcom/atsuishio/superbwarfare/block/entity/CreativeSuperbItemInterfaceBlockEntity$Companion;
      // 2a: astore 4
      // 2c: new com/atsuishio/superbwarfare/block/CreativeSuperbItemInterfaceBlock$getTicker$1
      // 2f: dup
      // 30: aload 4
      // 32: invokespecial com/atsuishio/superbwarfare/block/CreativeSuperbItemInterfaceBlock$getTicker$1.<init> (Lcom/atsuishio/superbwarfare/block/entity/CreativeSuperbItemInterfaceBlockEntity$Companion;)V
      // 35: checkcast net/minecraft/world/level/block/entity/BlockEntityTicker
      // 38: invokestatic net/minecraft/world/level/block/BaseEntityBlock.createTickerHelper (Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/block/entity/BlockEntityTicker;)Lnet/minecraft/world/level/block/entity/BlockEntityTicker;
      // 3b: areturn
   }

   protected override fun useWithoutItem(state: BlockState, level: Level, pos: BlockPos, player: Player, hitResult: BlockHitResult): InteractionResult {
      if (level.isClientSide) {
         return InteractionResult.SUCCESS
      } else {
         val blockEntity: BlockEntity = level.getBlockEntity(pos)
         if (blockEntity is CreativeSuperbItemInterfaceBlockEntity) {
            player.openMenu(blockEntity as MenuProvider)
         }

         return InteractionResult.CONSUME
      }
   }

   protected override fun onRemove(pState: BlockState, pLevel: Level, pPos: BlockPos, pNewState: BlockState, pIsMoving: Boolean) {
      if (!pState.is(pNewState.getBlock())) {
         val blockEntity: BlockEntity = pLevel.getBlockEntity(pPos)
         if (blockEntity is CreativeSuperbItemInterfaceBlockEntity) {
            Containers.dropContents(pLevel, pPos, blockEntity as Container)
            pLevel.updateNeighbourForOutputSignal(pPos, this as Block)
         }

         super.onRemove(pState, pLevel, pPos, pNewState, pIsMoving)
      }
   }

   protected override fun codec(): MapCodec<out BaseEntityBlock> {
      return CODEC
   }

   @JvmStatic
   fun {
      val var10000: MapCodec = BaseEntityBlock.simpleCodec({ var0: Properties ->
         CreativeSuperbItemInterfaceBlock()
      })
      CODEC = var10000
   }

   public companion object {
      @JvmStatic
      public final val CODEC: MapCodec<CreativeSuperbItemInterfaceBlock>
   }
}
