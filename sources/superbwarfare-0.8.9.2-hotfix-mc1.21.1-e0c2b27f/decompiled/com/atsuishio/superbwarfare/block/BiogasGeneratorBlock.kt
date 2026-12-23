package com.atsuishio.superbwarfare.block

import com.atsuishio.superbwarfare.block.entity.BiogasGeneratorBlockEntity
import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.mojang.serialization.MapCodec
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.BlockBehaviour.Properties

public open class BiogasGeneratorBlock : BaseEntityBlock(Properties.of().sound(SoundType.METAL).strength(3.0F).requiresCorrectToolForDrops()) {
   public final val codec: MapCodec<BiogasGeneratorBlock>

   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.biogas_generator").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
   }

   protected open fun codec(): MapCodec<out BaseEntityBlock> {
      return this.codec
   }

   protected open fun getRenderShape(pState: BlockState): RenderShape {
      return RenderShape.MODEL
   }

   public open fun newBlockEntity(pPos: BlockPos, pState: BlockState): BlockEntity? {
      return BiogasGeneratorBlockEntity(pPos, pState)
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
      // 1a: getstatic com/atsuishio/superbwarfare/init/ModBlockEntities.BIOGAS_GENERATOR Lnet/neoforged/neoforge/registries/DeferredHolder;
      // 1d: invokevirtual net/neoforged/neoforge/registries/DeferredHolder.get ()Ljava/lang/Object;
      // 20: checkcast net/minecraft/world/level/block/entity/BlockEntityType
      // 23: getstatic com/atsuishio/superbwarfare/block/entity/BiogasGeneratorBlockEntity.Companion Lcom/atsuishio/superbwarfare/block/entity/BiogasGeneratorBlockEntity$Companion;
      // 26: astore 4
      // 28: new com/atsuishio/superbwarfare/block/BiogasGeneratorBlock$getTicker$1
      // 2b: dup
      // 2c: aload 4
      // 2e: invokespecial com/atsuishio/superbwarfare/block/BiogasGeneratorBlock$getTicker$1.<init> (Lcom/atsuishio/superbwarfare/block/entity/BiogasGeneratorBlockEntity$Companion;)V
      // 31: checkcast net/minecraft/world/level/block/entity/BlockEntityTicker
      // 34: invokestatic net/minecraft/world/level/block/BaseEntityBlock.createTickerHelper (Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/block/entity/BlockEntityTicker;)Lnet/minecraft/world/level/block/entity/BlockEntityTicker;
      // 37: areturn
      // 38: aconst_null
      // 39: areturn
   }
}
