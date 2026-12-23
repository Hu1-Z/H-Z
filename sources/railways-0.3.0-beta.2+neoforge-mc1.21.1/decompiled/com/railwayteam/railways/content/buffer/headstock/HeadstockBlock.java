package com.railwayteam.railways.content.buffer.headstock;

import com.mojang.serialization.MapCodec;
import com.railwayteam.railways.content.buffer.BlockStateBlockItemGroup;
import com.railwayteam.railways.registry.CRBlockEntities;
import com.railwayteam.railways.registry.CRBlocks;
import com.railwayteam.railways.registry.CRShapes;
import com.railwayteam.railways.util.AdventureUtils;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class HeadstockBlock
   extends HorizontalDirectionalBlock
   implements IBE<HeadstockBlockEntity>,
   IWrenchable,
   ProperWaterloggedBlock,
   BlockStateBlockItemGroup.GroupedBlock {
   public static final MapCodec<HeadstockBlock> CODEC = simpleCodec(HeadstockBlock::new);
   public static final EnumProperty<HeadstockStyle> STYLE = EnumProperty.create("style", HeadstockStyle.class);
   public static final BooleanProperty UPSIDE_DOWN = BooleanProperty.create("upside_down");

   public HeadstockBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, Direction.NORTH)).setValue(WATERLOGGED, false))
               .setValue(STYLE, HeadstockStyle.BUFFER))
            .setValue(UPSIDE_DOWN, false)
      );
   }

   protected MapCodec<? extends HeadstockBlock> codec() {
      return CODEC;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder.add(new Property[]{FACING, WATERLOGGED, STYLE, UPSIDE_DOWN}));
   }

   public void onRemove(@NotNull BlockState state, @NotNull Level worldIn, @NotNull BlockPos pos, @NotNull BlockState newState, boolean isMoving) {
      IBE.onRemove(state, worldIn, pos, newState);
   }

   public FluidState getFluidState(BlockState state) {
      return this.fluidState(state);
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState state = super.getStateForPlacement(context);
      if (state != null) {
         if (context.getClickedFace().getAxis().isVertical()) {
            state = (BlockState)state.setValue(FACING, context.getHorizontalDirection().getOpposite());
         } else {
            state = (BlockState)state.setValue(FACING, context.getClickedFace());
            if (context.getClickLocation().y - context.getClickedPos().getY() < 0.5) {
               state = (BlockState)state.setValue(UPSIDE_DOWN, true);
            }
         }
      }

      return this.withWater(state, context);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      Direction dir = (Direction)state.getValue(FACING);

      VoxelShape shape = (switch ((HeadstockStyle)state.getValue(STYLE)) {
         case PLAIN -> CRShapes.HEADSTOCK_PLAIN;
         case BUFFER -> CRShapes.HEADSTOCK_BUFFER;
         case LINK, LINKLESS -> CRShapes.HEADSTOCK_LINK_PIN;
         case KNUCKLE, KNUCKLE_SPLIT -> CRShapes.HEADSTOCK_KNUCKLE;
         case SCREWLINK -> CRShapes.HEADSTOCK_SCREWLINK;
      }).get(dir);
      if ((Boolean)state.getValue(UPSIDE_DOWN)) {
         AABB toErase = (AABB)CRShapes.HEADSTOCK_PLAIN.get(dir).toAabbs().get(0);
         return new com.simibubi.create.AllShapes.Builder(shape)
            .erase(toErase.minX * 16.0, toErase.minY * 16.0, toErase.minZ * 16.0, toErase.maxX * 16.0, toErase.maxY * 16.0, toErase.maxZ * 16.0)
            .add(CRShapes.HEADSTOCK_PLAIN.get(dir).move(0.0, -0.25, 0.0))
            .build();
      } else {
         return shape;
      }
   }

   public BlockState updateShape(
      BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos currentPos, BlockPos neighborPos
   ) {
      this.updateWater(level, state, currentPos);
      return state;
   }

   public ItemInteractionResult useItemOn(
      ItemStack stack, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit
   ) {
      if (AdventureUtils.isAdventure(pPlayer)) {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }

      InteractionResult result = this.onBlockEntityUse(pLevel, pPos, be -> be.applyMaterialIfValid(stack));
      if (result.consumesAction()) {
         return ItemInteractionResult.sidedSuccess(pLevel.isClientSide);
      }

      result = this.onBlockEntityUse(pLevel, pPos, be -> be.applyDyeIfValid(stack));
      return result.consumesAction() ? ItemInteractionResult.sidedSuccess(pLevel.isClientSide) : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
   }

   public Class<HeadstockBlockEntity> getBlockEntityClass() {
      return HeadstockBlockEntity.class;
   }

   public BlockEntityType<? extends HeadstockBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends HeadstockBlockEntity>)CRBlockEntities.HEADSTOCK.get();
   }

   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
      return CRBlocks.HEADSTOCK_GROUP.get((HeadstockStyle)state.getValue(STYLE)).asStack();
   }
}
