package com.atsuishio.superbwarfare.block

import com.atsuishio.superbwarfare.block.entity.VehicleDeployerBlockEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.mojang.serialization.MapCodec
import javax.annotation.ParametersAreNonnullByDefault
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.BlockBehaviour.Properties
import net.minecraft.world.level.block.state.StateDefinition.Builder
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.block.state.properties.DirectionProperty
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.phys.BlockHitResult
import org.jetbrains.annotations.NotNull

public open class VehicleDeployerBlock : BaseEntityBlock(Properties.of().sound(SoundType.METAL).strength(3.0F).requiresCorrectToolForDrops()) {
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.vehicle_deployer").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
   }

   protected open fun createBlockStateDefinition(builder: Builder<Block?, BlockState?>) {
      builder.add(arrayOf(FACING)).add(arrayOf(TRIGGERED))
   }

   @ParametersAreNonnullByDefault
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
      if (level.isClientSide || blockEntity !is VehicleDeployerBlockEntity) {
         return ItemInteractionResult.SUCCESS
      } else if (!player.isCreative()) {
         return ItemInteractionResult.FAIL
      } else if (stack.getItem() != ModItems.CONTAINER.get()) {
         player.displayClientMessage(Component.translatable("des.superbwarfare.vehicle_deployer.fail").withStyle(ChatFormatting.RED) as Component, true)
         return ItemInteractionResult.FAIL
      } else {
         (blockEntity as VehicleDeployerBlockEntity).writeEntityInfo(stack)
         player.displayClientMessage(Component.translatable("des.superbwarfare.vehicle_deployer.success").withStyle(ChatFormatting.GREEN) as Component, true)
         return ItemInteractionResult.SUCCESS
      }
   }

   protected open fun neighborChanged(state: BlockState, level: Level, pos: BlockPos, neighborBlock: Block, neighborPos: BlockPos, pMovedByPiston: Boolean) {
      val charged: Boolean = level.hasNeighborSignal(pos) || level.hasNeighborSignal(pos.above())
      val triggered: java.lang.Boolean = state.getValue(TRIGGERED as Property) as java.lang.Boolean
      if (charged && !triggered) {
         level.setBlock(pos, state.setValue(TRIGGERED as Property, true) as BlockState, 4)
         val blockEntity: BlockEntity = level.getBlockEntity(pos)
         if (blockEntity is VehicleDeployerBlockEntity) {
            (blockEntity as VehicleDeployerBlockEntity).deploy(state)
         }
      } else if (!charged && triggered) {
         level.setBlock(pos, state.setValue(TRIGGERED as Property, false) as BlockState, 4)
      }
   }

   public open fun newBlockEntity(pos: BlockPos, state: BlockState): BlockEntity? {
      return VehicleDeployerBlockEntity(pos, state)
   }

   protected open fun codec(): MapCodec<VehicleDeployerBlock> {
      return CODEC
   }

   protected open fun getRenderShape(pState: BlockState): RenderShape {
      return RenderShape.MODEL
   }

   public open fun getStateForPlacement(context: BlockPlaceContext): BlockState? {
      return this.defaultBlockState().setValue(FACING as Property, context.getHorizontalDirection().getOpposite() as java.lang.Comparable) as BlockState
   }

   @JvmStatic
   fun {
      val var10000: DirectionProperty = HorizontalDirectionalBlock.FACING
      FACING = var10000
      val var0: BooleanProperty = BlockStateProperties.TRIGGERED
      TRIGGERED = var0
      val var1: MapCodec = BaseEntityBlock.simpleCodec({ var0: Properties ->
         VehicleDeployerBlock()
      })
      CODEC = var1
   }

   public companion object {
      @JvmField
      @NotNull
      public final val FACING: DirectionProperty

      @JvmField
      @NotNull
      public final val TRIGGERED: BooleanProperty

      @JvmField
      @NotNull
      public final val CODEC: MapCodec<VehicleDeployerBlock>
   }
}
