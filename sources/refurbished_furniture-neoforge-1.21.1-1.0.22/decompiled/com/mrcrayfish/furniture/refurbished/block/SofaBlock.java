package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import com.mrcrayfish.furniture.refurbished.entity.Seat;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import com.mrcrayfish.furniture.refurbished.util.VoxelShapeHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SofaBlock extends FurnitureHorizontalBlock implements BlockTagSupplier {
   private static final MapCodec<SofaBlock> CODEC = RecordCodecBuilder.mapCodec(
      builder -> builder.group(DyeColor.CODEC.fieldOf("color").forGetter(block -> block.color), propertiesCodec()).apply(builder, SofaBlock::new)
   );
   public static final EnumProperty<SofaBlock.Shape> SHAPE = EnumProperty.create("shape", SofaBlock.Shape.class);
   private final DyeColor color;

   public SofaBlock(DyeColor color, Properties properties) {
      super(properties);
      this.color = color;
   }

   public DyeColor getDyeColor() {
      return this.color;
   }

   protected MapCodec<SofaBlock> codec() {
      return CODEC;
   }

   @Override
   protected Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      VoxelShape baseShape = Block.box(0.0, 3.0, 0.0, 16.0, 10.0, 16.0);
      VoxelShape frontLeftLegShape = Block.box(0.0, 0.0, 0.0, 3.0, 3.0, 3.0);
      VoxelShape frontRightLegShape = Block.box(0.0, 0.0, 13.0, 3.0, 3.0, 16.0);
      VoxelShape backLeftLegShape = Block.box(13.0, 0.0, 0.0, 16.0, 3.0, 3.0);
      VoxelShape backRightLegShape = Block.box(13.0, 0.0, 13.0, 16.0, 3.0, 16.0);
      VoxelShape leftArmShape = Block.box(0.0, 6.0, -2.0, 16.0, 14.0, 2.0);
      VoxelShape rightArmShape = Block.box(0.0, 6.0, 14.0, 16.0, 14.0, 18.0);
      VoxelShape backRestShape = Block.box(12.0, 10.0, 0.0, 16.0, 20.0, 16.0);
      return ImmutableMap.copyOf(states.stream().collect(Collectors.toMap(state -> (BlockState)state, state -> {
         List<VoxelShape> shapes = new ArrayList<>();
         shapes.add(baseShape);
         shapes.add(backRestShape);
         switch ((SofaBlock.Shape)state.getValue(SHAPE)) {
            case DEFAULT:
               shapes.add(frontLeftLegShape);
               shapes.add(frontRightLegShape);
               shapes.add(backLeftLegShape);
               shapes.add(backRightLegShape);
               shapes.add(leftArmShape);
               shapes.add(rightArmShape);
               break;
            case LEFT:
               shapes.add(frontLeftLegShape);
               shapes.add(backLeftLegShape);
               shapes.add(leftArmShape);
               break;
            case RIGHT:
               shapes.add(frontRightLegShape);
               shapes.add(backRightLegShape);
               shapes.add(rightArmShape);
            case MIDDLE:
            default:
               break;
            case CORNER_LEFT:
               shapes.add(backLeftLegShape);
               shapes.add(VoxelShapeHelper.rotateHorizontally(backRestShape, Direction.NORTH));
               break;
            case CORNER_RIGHT:
               shapes.add(backRightLegShape);
               shapes.add(VoxelShapeHelper.rotateHorizontally(backRestShape, Direction.SOUTH));
         }

         return VoxelShapeHelper.rotateHorizontally(VoxelShapeHelper.combine(shapes), (Direction)state.getValue(DIRECTION));
      })));
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState state = super.getStateForPlacement(context);
      return state != null ? (BlockState)state.setValue(SHAPE, this.getShape(state, context.getLevel(), context.getClickedPos())) : null;
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult result) {
      return Seat.sit(player, pos, Utils.pixels(10.0), ((Direction)state.getValue(DIRECTION)).getOpposite())
         ? InteractionResult.CONSUME
         : InteractionResult.SUCCESS;
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState newState, LevelAccessor level, BlockPos pos, BlockPos newPos) {
      return (BlockState)state.setValue(SHAPE, this.getShape(state, level, pos));
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{SHAPE});
   }

   public SofaBlock.Shape getShape(BlockState state, LevelAccessor level, BlockPos pos) {
      Direction facing = (Direction)state.getValue(DIRECTION);
      Direction front = this.getSofaDirection(level, pos, facing.getOpposite());
      if (front != null) {
         if (front == facing.getClockWise()) {
            return SofaBlock.Shape.CORNER_RIGHT;
         }

         if (front == facing.getCounterClockWise()) {
            return SofaBlock.Shape.CORNER_LEFT;
         }
      }

      boolean left = this.isConnectable(level, pos, facing, facing.getCounterClockWise());
      boolean right = this.isConnectable(level, pos, facing, facing.getClockWise());
      if (left && right) {
         return SofaBlock.Shape.MIDDLE;
      } else if (left) {
         return SofaBlock.Shape.RIGHT;
      } else {
         return right ? SofaBlock.Shape.LEFT : SofaBlock.Shape.DEFAULT;
      }
   }

   private Direction getSofaDirection(LevelAccessor level, BlockPos pos, Direction side) {
      BlockState relativeState = level.getBlockState(pos.relative(side));
      return relativeState.getBlock() instanceof SofaBlock ? (Direction)relativeState.getValue(DIRECTION) : null;
   }

   private boolean isConnectable(LevelAccessor level, BlockPos pos, Direction facing, Direction offset) {
      BlockPos relativePos = pos.relative(offset);
      BlockState relativeState = level.getBlockState(pos.relative(offset));
      if (!(relativeState.getBlock() instanceof SofaBlock)) {
         return relativeState.isFaceSturdy(level, relativePos, offset.getOpposite());
      }

      Direction other = (Direction)relativeState.getValue(DIRECTION);
      return other == facing || other == offset;
   }

   @Override
   public List<TagKey<Block>> getTags() {
      return List.of(BlockTags.MINEABLE_WITH_AXE);
   }

   public enum Shape implements StringRepresentable {
      DEFAULT("default"),
      LEFT("left"),
      RIGHT("right"),
      MIDDLE("middle"),
      CORNER_LEFT("corner_left"),
      CORNER_RIGHT("corner_right");

      private final String name;

      Shape(String name) {
         this.name = name;
      }

      public String getSerializedName() {
         return this.name;
      }
   }
}
