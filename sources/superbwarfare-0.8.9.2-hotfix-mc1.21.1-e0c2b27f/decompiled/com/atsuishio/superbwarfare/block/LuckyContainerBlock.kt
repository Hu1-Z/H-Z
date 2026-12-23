package com.atsuishio.superbwarfare.block

import com.atsuishio.superbwarfare.block.entity.LuckyContainerBlockEntity
import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTags
import com.mojang.serialization.MapCodec
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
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
import net.minecraft.world.item.component.CustomData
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
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nLuckyContainerBlock.kt\nKotlin\n*S Kotlin\n*F\n+ 1 LuckyContainerBlock.kt\ncom/atsuishio/superbwarfare/block/LuckyContainerBlock\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 ArraysJVM.kt\nkotlin/collections/ArraysKt__ArraysJVMKt\n*L\n1#1,171:1\n739#2,9:172\n37#3,2:181\n*S KotlinDebug\n*F\n+ 1 LuckyContainerBlock.kt\ncom/atsuishio/superbwarfare/block/LuckyContainerBlock\n*L\n116#1:172,9\n116#1:181,2\n*E\n"])
public open class LuckyContainerBlock : BaseEntityBlock(Properties.of().sound(SoundType.METAL).strength(3.0F).noOcclusion().requiresCorrectToolForDrops()) {
   protected open fun useItemOn(
      stack: ItemStack,
      state: BlockState,
      level: Level,
      pos: BlockPos,
      player: Player,
      hand: InteractionHand,
      hitResult: BlockHitResult
   ): ItemInteractionResult {
      if (level.isClientSide
         || state.getValue(OPENED as Property) as java.lang.Boolean
         || level.getBlockEntity(pos) !is LuckyContainerBlockEntity
         || hand === InteractionHand.OFF_HAND) {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
      } else if (!stack.is(ModTags.Items.TOOLS_CROWBAR)) {
         player.displayClientMessage(Component.translatable("des.superbwarfare.container.fail.crowbar") as Component, true)
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
      } else {
         level.setBlockAndUpdate(pos, state.setValue(OPENED as Property, true) as BlockState)
         level.playSound(
            null,
            BlockPos.containing((double)pos.getX(), (double)pos.getY(), (double)pos.getZ()),
            ModSounds.OPEN.get() as SoundEvent,
            SoundSource.BLOCKS,
            1.0F,
            1.0F
         )
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
      }
   }

   public open fun <T : BlockEntity?> getTicker(pLevel: Level, pState: BlockState, pBlockEntityType: BlockEntityType<T?>): BlockEntityTicker<T?>? {
      return if (!pLevel.isClientSide)
         BaseEntityBlock.createTickerHelper(pBlockEntityType, ModBlockEntities.LUCKY_CONTAINER.get() as BlockEntityType, <unrepresentable>.INSTANCE)
         else
         null
      }

   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
      val component: CustomData = stack.get(DataComponents.BLOCK_ENTITY_DATA) as CustomData
      var location: java.lang.String = (if (component == null) CompoundTag() else component.copyTag()).getString("Location")
      if (StringsKt.startsWith$default(location, "superbwarfare", false, 2, null)) {
         var var10000: java.util.List
         run label48@{
            val var16: java.util.List = Regex("superbwarfare:").split(location, 0)
            if (!var16.isEmpty()) {
               val var20: java.util.ListIterator = var16.listIterator(var16.size())

               while (var20.hasPrevious()) {
                  if ((var20.previous() as java.lang.String).length() != 0) {
                     var10000 = CollectionsKt.take(var16, var20.nextIndex() + 1)
                     return@label48
                  }
               }
            }

            var10000 = CollectionsKt.emptyList()
         }

         val var14: Array<java.lang.String> = var10000.toArray(arrayOfNulls(0))
         if (var14.length == 2) {
            location = "location.${var14[1]}"
         }

         val var10001: MutableComponent = Component.translatable("des.superbwarfare.lucky_container.$location").withStyle(ChatFormatting.GRAY)
         tooltipComponents.add(var10001)
      }
   }

   protected open fun getShape(state: BlockState, world: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
      val var10000: VoxelShape
      if (state.getValue(OPENED as Property) as java.lang.Boolean) {
         var10000 = BaseEntityBlock.box(1.0, 0.0, 1.0, 15.0, 14.0, 15.0)
      } else {
         var10000 = BaseEntityBlock.box(0.0, 0.0, 0.0, 16.0, 15.0, 16.0)
      }

      return var10000
   }

   protected open fun getRenderShape(state: BlockState): RenderShape {
      return RenderShape.ENTITYBLOCK_ANIMATED
   }

   public open fun newBlockEntity(blockPos: BlockPos, blockState: BlockState): BlockEntity {
      return LuckyContainerBlockEntity(blockPos, blockState)
   }

   protected open fun createBlockStateDefinition(builder: Builder<Block?, BlockState?>) {
      builder.add(arrayOf(FACING)).add(arrayOf(OPENED))
   }

   public open fun getStateForPlacement(context: BlockPlaceContext): BlockState? {
      return (this.defaultBlockState().setValue(FACING as Property, context.getHorizontalDirection().getOpposite() as java.lang.Comparable) as BlockState)
         .setValue(OPENED as Property, false) as BlockState
   }

   public open fun getCloneItemStack(level: LevelReader, pos: BlockPos, state: BlockState): ItemStack {
      val itemstack: ItemStack = super.getCloneItemStack(level, pos, state)
      level.getBlockEntity(pos, ModBlockEntities.LUCKY_CONTAINER.get() as BlockEntityType).ifPresent({ p0: Any ->
         `$tmp0`(p0)
      })
      return itemstack
   }

   protected open fun codec(): MapCodec<LuckyContainerBlock> {
      return CODEC
   }

   @JvmStatic
   fun {
      val var10000: DirectionProperty = HorizontalDirectionalBlock.FACING
      FACING = var10000
      val var0: BooleanProperty = BooleanProperty.create("opened")
      OPENED = var0
      val var1: MapCodec = BaseEntityBlock.simpleCodec({ var0: Properties ->
         LuckyContainerBlock()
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
      public final val CODEC: MapCodec<LuckyContainerBlock>
   }
}
