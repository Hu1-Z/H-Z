package dev.lopyluna.dndesires.content.blocks.logistics.fluid_hatch;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllShapes;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.fluids.tank.CreativeFluidTankBlockEntity;
import com.simibubi.create.content.fluids.transfer.GenericItemEmptying;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;
import dev.lopyluna.dndesires.register.DesiresBETypes;
import dev.lopyluna.dndesires.register.DesiresSoundEvents;
import javax.annotation.ParametersAreNonnullByDefault;
import net.createmod.catnip.data.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.common.Tags.Items;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import org.jetbrains.annotations.NotNull;

@ParametersAreNonnullByDefault
public class FluidHatchBlock extends HorizontalDirectionalBlock implements IBE<FluidHatchBE>, IWrenchable, ProperWaterloggedBlock {
   public static final MapCodec<FluidHatchBlock> CODEC = simpleCodec(FluidHatchBlock::new);
   public static final BooleanProperty OPEN = BooleanProperty.create("open");

   public FluidHatchBlock(Properties pProperties) {
      super(pProperties);
      this.registerDefaultState((BlockState)((BlockState)this.defaultBlockState().setValue(OPEN, false)).setValue(WATERLOGGED, false));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
      super.createBlockStateDefinition(pBuilder.add(new Property[]{OPEN, FACING, WATERLOGGED}));
   }

   public BlockState getStateForPlacement(BlockPlaceContext pContext) {
      BlockState state = super.getStateForPlacement(pContext);
      if (state == null) {
         return null;
      } else {
         return pContext.getClickedFace().getAxis().isVertical()
            ? null
            : this.withWater((BlockState)((BlockState)state.setValue(FACING, pContext.getClickedFace().getOpposite())).setValue(OPEN, false), pContext);
      }
   }

   @NotNull
   public FluidState getFluidState(BlockState pState) {
      return this.fluidState(pState);
   }

   @NotNull
   public BlockState updateShape(BlockState pState, Direction pDirection, BlockState pNeighborState, LevelAccessor pLevel, BlockPos pPos, BlockPos pNeighborPos) {
      this.updateWater(pLevel, pState, pPos);
      return pState;
   }

   @NotNull
   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (level.isClientSide()) {
         return ItemInteractionResult.SUCCESS;
      }

      if (player instanceof FakePlayer) {
         return ItemInteractionResult.SUCCESS;
      }

      Direction facing = (Direction)state.getValue(FACING);
      BlockPos blockPos = pos.relative(facing);
      BlockEntity blockEntity = level.getBlockEntity(blockPos);
      if (blockEntity == null) {
         return ItemInteractionResult.FAIL;
      }

      IFluidHandler targetInv = (IFluidHandler)level.getCapability(FluidHandler.BLOCK, blockPos, facing);
      if (targetInv == null) {
         return ItemInteractionResult.FAIL;
      }

      FilteringBehaviour filter = (FilteringBehaviour)BlockEntityBehaviour.get(level, pos, FilteringBehaviour.TYPE);
      if (filter == null) {
         return ItemInteractionResult.FAIL;
      }

      Inventory inventory = player.getInventory();
      boolean anyInserted = false;
      boolean depositItemInHand = !player.isShiftKeyDown();
      if (!depositItemInHand && stack.is(Items.TOOLS_WRENCH)) {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }

      for (int i = 0; i < inventory.items.size(); i++) {
         if (Inventory.isHotbarSlot(i) == depositItemInHand && (!depositItemInHand || i == inventory.selected)) {
            ItemStack item = inventory.getItem(i);
            if (!item.isEmpty() && GenericItemEmptying.canItemBeEmptied(level, item)) {
               Pair<FluidStack, ItemStack> emptyingResult = GenericItemEmptying.emptyItem(level, item, true);
               FluidStack fluidStack = (FluidStack)emptyingResult.getFirst();
               if (!fluidStack.isEmpty()
                  && filter.test(fluidStack)
                  && fluidStack.getAmount() == targetInv.fill(fluidStack, FluidAction.SIMULATE)
                  && !level.isClientSide) {
                  ItemStack copyOfItem = item.copy();
                  emptyingResult = GenericItemEmptying.emptyItem(level, copyOfItem, false);
                  targetInv.fill(fluidStack, FluidAction.EXECUTE);
                  if (!player.isCreative() && !(blockEntity instanceof CreativeFluidTankBlockEntity)) {
                     if (copyOfItem.isEmpty()) {
                        inventory.setItem(i, (ItemStack)emptyingResult.getSecond());
                     } else {
                        inventory.setItem(i, copyOfItem);
                        inventory.placeItemBackInInventory((ItemStack)emptyingResult.getSecond());
                     }
                  }

                  anyInserted = true;
               }
            }
         }
      }

      if (!anyInserted) {
         return ItemInteractionResult.SUCCESS;
      }

      DesiresSoundEvents.FLUID_HATCH.playOnServer(level, pos);
      level.setBlockAndUpdate(pos, (BlockState)state.setValue(OPEN, true));
      level.scheduleTick(pos, this, 10);
      CreateLang.translate(depositItemInHand ? "item_hatch.deposit_item" : "item_hatch.deposit_inventory", new Object[0]).sendStatus(player);
      return ItemInteractionResult.SUCCESS;
   }

   @NotNull
   public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
      return AllShapes.ITEM_HATCH.get(((Direction)pState.getValue(FACING)).getOpposite());
   }

   public void tick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom) {
      if ((Boolean)pState.getValue(OPEN)) {
         pLevel.setBlockAndUpdate(pPos, (BlockState)pState.setValue(OPEN, false));
      }
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
      IBE.onRemove(state, level, pos, newState);
   }

   public Class<FluidHatchBE> getBlockEntityClass() {
      return FluidHatchBE.class;
   }

   public BlockEntityType<? extends FluidHatchBE> getBlockEntityType() {
      return (BlockEntityType<? extends FluidHatchBE>)DesiresBETypes.FLUID_HATCH.get();
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   @NotNull
   protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
      return CODEC;
   }
}
