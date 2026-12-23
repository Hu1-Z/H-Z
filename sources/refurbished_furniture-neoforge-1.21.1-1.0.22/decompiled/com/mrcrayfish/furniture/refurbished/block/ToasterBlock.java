package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.furniture.refurbished.blockentity.ProcessingContainerBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.ToasterBlockEntity;
import com.mrcrayfish.furniture.refurbished.core.ModBlockEntities;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import com.mrcrayfish.furniture.refurbished.util.VoxelShapeHelper;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class ToasterBlock extends FurnitureHorizontalEntityBlock implements BlockTagSupplier {
   private static final MapCodec<ToasterBlock> CODEC = RecordCodecBuilder.mapCodec(
      builder -> builder.group(MetalType.CODEC.fieldOf("metal_type").forGetter(block -> block.type), propertiesCodec()).apply(builder, ToasterBlock::new)
   );
   private final MetalType type;

   public ToasterBlock(MetalType type, Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(DIRECTION, Direction.NORTH)).setValue(POWERED, false)
      );
      this.type = type;
   }

   public MetalType getMetalType() {
      return this.type;
   }

   protected MapCodec<ToasterBlock> codec() {
      return CODEC;
   }

   @Override
   protected Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      VoxelShape baseShape = Block.box(4.0, 0.0, 2.0, 12.0, 7.0, 14.0);
      return ImmutableMap.copyOf(
         states.stream()
            .collect(
               Collectors.toMap(state -> (BlockState)state, state -> VoxelShapeHelper.rotateHorizontally(baseShape, (Direction)state.getValue(DIRECTION)))
            )
      );
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockPos pos = context.getClickedPos();
      Vec3 clickVec = context.getClickLocation().subtract(Vec3.atLowerCornerOf(pos));
      Direction forward = context.getHorizontalDirection();
      Direction right = forward.getClockWise();
      double side = right.getAxis().choose(clickVec.x, 0.0, clickVec.z);
      side = Math.abs(Math.min(right.getAxisDirection().getStep(), 0) + side);
      forward = side < 0.5 ? forward : forward.getOpposite();
      return (BlockState)this.defaultBlockState().setValue(DIRECTION, forward);
   }

   public ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult result
   ) {
      if (!(level.getBlockEntity(pos) instanceof ToasterBlockEntity toaster)) {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      } else {
         if (!level.isClientSide()) {
            Direction facing = (Direction)state.getValue(DIRECTION);
            boolean hitLever = result.getDirection() == facing.getCounterClockWise();
            if (!player.isCrouching() && !hitLever) {
               if (toaster.insertItem(stack)) {
                  return ItemInteractionResult.CONSUME;
               }
            } else if (toaster.toggleHeating()) {
               return ItemInteractionResult.CONSUME;
            }
         }

         return ItemInteractionResult.SUCCESS;
      }
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos neighbourPos, boolean piston) {
      if (!level.isClientSide() && level.hasNeighborSignal(pos) && level.getBlockEntity(pos) instanceof ToasterBlockEntity toaster) {
         toaster.startHeating();
      }
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{POWERED});
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new ToasterBlockEntity(pos, state);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return level.isClientSide()
         ? createTicker(type, (BlockEntityType)ModBlockEntities.TOASTER.get(), ToasterBlockEntity::clientTick)
         : createTicker(type, (BlockEntityType)ModBlockEntities.TOASTER.get(), ProcessingContainerBlockEntity::serverTick);
   }

   @Override
   public List<TagKey<Block>> getTags() {
      return List.of(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL);
   }
}
