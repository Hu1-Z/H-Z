package com.atsuishio.superbwarfare.block

import com.atsuishio.superbwarfare.block.entity.SmallContainerBlockEntity
import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTags
import com.mojang.serialization.MapCodec
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.item.component.SeededContainerLoot
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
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
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nSmallContainerBlock.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SmallContainerBlock.kt\ncom/atsuishio/superbwarfare/block/SmallContainerBlock\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 ArraysJVM.kt\nkotlin/collections/ArraysKt__ArraysJVMKt\n*L\n1#1,199:1\n739#2,9:200\n37#3,2:209\n*S KotlinDebug\n*F\n+ 1 SmallContainerBlock.kt\ncom/atsuishio/superbwarfare/block/SmallContainerBlock\n*L\n110#1:200,9\n111#1:209,2\n*E\n"])
public open class SmallContainerBlock : BaseEntityBlock(Properties.of().sound(SoundType.METAL).strength(3.0F).noOcclusion().requiresCorrectToolForDrops()) {
   protected open fun useItemOn(
      stack: ItemStack,
      state: BlockState,
      level: Level,
      pos: BlockPos,
      player: Player,
      hand: InteractionHand,
      hitResult: BlockHitResult
   ): ItemInteractionResult {
      val blockEntity: BlockEntity = level.getBlockEntity(pos)
      if (level.isClientSide
         || state.getValue(OPENED as Property) as java.lang.Boolean
         || blockEntity !is SmallContainerBlockEntity
         || hand === InteractionHand.OFF_HAND) {
         return ItemInteractionResult.FAIL
      } else if (!stack.is(ModTags.Items.TOOLS_CROWBAR)) {
         player.displayClientMessage(Component.translatable("des.superbwarfare.container.fail.crowbar") as Component, true)
         return ItemInteractionResult.FAIL
      } else {
         (blockEntity as SmallContainerBlockEntity).player = player
         level.setBlockAndUpdate(pos, state.setValue(OPENED as Property, true) as BlockState)
         level.playSound(
            null,
            BlockPos.containing((double)pos.getX(), (double)pos.getY(), (double)pos.getZ()),
            ModSounds.OPEN.get() as SoundEvent,
            SoundSource.BLOCKS,
            1.0F,
            1.0F
         )
         return ItemInteractionResult.SUCCESS
      }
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
      // 1a: getstatic com/atsuishio/superbwarfare/init/ModBlockEntities.SMALL_CONTAINER Lnet/neoforged/neoforge/registries/DeferredHolder;
      // 1d: invokevirtual net/neoforged/neoforge/registries/DeferredHolder.get ()Ljava/lang/Object;
      // 20: checkcast net/minecraft/world/level/block/entity/BlockEntityType
      // 23: getstatic com/atsuishio/superbwarfare/block/entity/SmallContainerBlockEntity.Companion Lcom/atsuishio/superbwarfare/block/entity/SmallContainerBlockEntity$Companion;
      // 26: astore 4
      // 28: new com/atsuishio/superbwarfare/block/SmallContainerBlock$getTicker$1
      // 2b: dup
      // 2c: aload 4
      // 2e: invokespecial com/atsuishio/superbwarfare/block/SmallContainerBlock$getTicker$1.<init> (Lcom/atsuishio/superbwarfare/block/entity/SmallContainerBlockEntity$Companion;)V
      // 31: checkcast net/minecraft/world/level/block/entity/BlockEntityTicker
      // 34: invokestatic net/minecraft/world/level/block/BaseEntityBlock.createTickerHelper (Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/block/entity/BlockEntityTicker;)Lnet/minecraft/world/level/block/entity/BlockEntityTicker;
      // 37: areturn
      // 38: aconst_null
      // 39: areturn
   }

   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
      val data: SeededContainerLoot = stack.get(DataComponents.CONTAINER_LOOT) as SeededContainerLoot
      if (data != null) {
         var var10000: java.util.Collection = data.lootTable().location().toString()
         var lootTable: java.lang.String = var10000
         if (StringsKt.startsWith$default(var10000, "superbwarfare:containers/", false, 2, null)) {
            run label52@{
               val var14: java.util.List = Regex("superbwarfare:containers/").split(var10000 as java.lang.CharSequence, 0)
               if (!var14.isEmpty()) {
                  val var18: java.util.ListIterator = var14.listIterator(var14.size())

                  while (var18.hasPrevious()) {
                     if ((var18.previous() as java.lang.String).length() != 0) {
                        var10000 = CollectionsKt.take(var14, var18.nextIndex() + 1)
                        return@label52
                     }
                  }
               }

               var10000 = CollectionsKt.emptyList()
            }

            val seed: Array<java.lang.String> = var10000.toArray(arrayOfNulls(0))
            if (seed.length == 2) {
               lootTable = "loot.${seed[1]}"
            }

            val var10001: MutableComponent = Component.translatable("des.superbwarfare.small_container.$lootTable").withStyle(ChatFormatting.GRAY)
            tooltipComponents.add(var10001)
         } else {
            val var13: Long = data.seed()
            if (var13 != 0L && var13 % 205 == 0L) {
               val var22: MutableComponent = Component.translatable("des.superbwarfare.small_container.special").withStyle(ChatFormatting.GRAY)
               tooltipComponents.add(var22)
            } else {
               val var21: MutableComponent = Component.translatable("des.superbwarfare.small_container.random").withStyle(ChatFormatting.GRAY)
               tooltipComponents.add(var21)
            }
         }
      } else {
         val var23: MutableComponent = Component.translatable("des.superbwarfare.small_container").withStyle(ChatFormatting.GRAY)
         tooltipComponents.add(var23)
      }
   }

   protected open fun getShape(state: BlockState, world: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
      val var10000: VoxelShape
      if (state.getValue(FACING as Property) === Direction.NORTH || state.getValue(FACING as Property) === Direction.SOUTH) {
         val var5: VoxelShape = if (state.getValue(OPENED as Property))
            BaseEntityBlock.box(1.0, 0.0, 2.0, 15.0, 12.0, 14.0)
            else
            BaseEntityBlock.box(0.0, 0.0, 1.0, 16.0, 13.5, 15.0)
            var10000 = var5
      } else if (state.getValue(OPENED as Property) as java.lang.Boolean) {
         var10000 = BaseEntityBlock.box(2.0, 0.0, 1.0, 14.0, 12.0, 15.0)
      } else {
         var10000 = BaseEntityBlock.box(1.0, 0.0, 0.0, 15.0, 13.5, 16.0)
      }

      return var10000
   }

   protected open fun getRenderShape(state: BlockState): RenderShape {
      return RenderShape.ENTITYBLOCK_ANIMATED
   }

   public open fun newBlockEntity(blockPos: BlockPos, blockState: BlockState): BlockEntity? {
      return SmallContainerBlockEntity(blockPos, blockState)
   }

   protected open fun createBlockStateDefinition(builder: Builder<Block?, BlockState?>) {
      builder.add(arrayOf(FACING)).add(arrayOf(OPENED))
   }

   public open fun getStateForPlacement(context: BlockPlaceContext): BlockState? {
      return (this.defaultBlockState().setValue(FACING as Property, context.getHorizontalDirection().getOpposite() as java.lang.Comparable) as BlockState)
         .setValue(OPENED as Property, false) as BlockState
   }

   public open fun getCloneItemStack(state: BlockState, target: HitResult, level: LevelReader, pos: BlockPos, player: Player): ItemStack {
      val stack: ItemStack = super.getCloneItemStack(state, target, level, pos, player)
      level.getBlockEntity(pos, ModBlockEntities.SMALL_CONTAINER.get() as BlockEntityType).ifPresent({ p0: Any ->
         `$tmp0`(p0)
      })
      return stack
   }

   protected open fun codec(): MapCodec<out BaseEntityBlock?> {
      return CODEC
   }

   @JvmStatic
   fun {
      val var10000: DirectionProperty = HorizontalDirectionalBlock.FACING
      FACING = var10000
      val var0: BooleanProperty = BooleanProperty.create("opened")
      OPENED = var0
      val var1: MapCodec = BaseEntityBlock.simpleCodec({ var0: Properties ->
         SmallContainerBlock()
      })
      CODEC = var1
   }

   public companion object {
      @JvmField
      @NotNull
      public final val FACING: DirectionProperty

      @JvmField
      @NotNull
      public final val OPENED: BooleanProperty

      @JvmField
      @NotNull
      public final val CODEC: MapCodec<SmallContainerBlock>
   }
}
