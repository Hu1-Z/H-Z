package com.concorddeco.block;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class NakatBlock extends Block {
   public static final DirectionProperty FACING = BlockStateProperties.FACING;
   public static final int LAYERS_MAX = 3;
   public static final IntegerProperty LAYERS = IntegerProperty.create("layers", 1, 3);
   private static final double[] THICKNESS = new double[]{6.0, 11.0, 16.0};
   private final Map<Direction, VoxelShape[]> shapes = new EnumMap<>(Direction.class);

   public NakatBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.DOWN)).setValue(LAYERS, 3));

      for (Direction facing : Direction.values()) {
         VoxelShape[] byLayers = new VoxelShape[3];

         for (int i = 0; i < 3; i++) {
            double t = THICKNESS[i];

            byLayers[i] = switch (facing) {
               case DOWN -> Block.box(0.0, 0.0, 0.0, 16.0, t, 16.0);
               case UP -> Block.box(0.0, 16.0 - t, 0.0, 16.0, 16.0, 16.0);
               case NORTH -> Block.box(0.0, 0.0, 0.0, 16.0, 16.0, t);
               case SOUTH -> Block.box(0.0, 0.0, 16.0 - t, 16.0, 16.0, 16.0);
               case WEST -> Block.box(0.0, 0.0, 0.0, t, 16.0, 16.0);
               case EAST -> Block.box(16.0 - t, 0.0, 0.0, 16.0, 16.0, 16.0);
               default -> throw new MatchException(null, null);
            };
         }

         this.shapes.put(facing, byLayers);
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, LAYERS});
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)this.defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite());
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.shapes.get(state.getValue(FACING))[state.getValue(LAYERS) - 1];
   }

   public boolean useShapeForLightOcclusion(BlockState state) {
      return true;
   }

   public void onBlockExploded(BlockState state, Level level, BlockPos pos, Explosion explosion) {
      int layers = (Integer)state.getValue(LAYERS);
      if (layers > 1) {
         level.setBlock(pos, (BlockState)state.setValue(LAYERS, layers - 1), 3);
      } else {
         super.onBlockExploded(state, level, pos, explosion);
      }
   }

   public boolean canDropFromExplosion(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
      return false;
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
      return state.getValue(LAYERS) == 3 ? super.getDrops(state, params) : List.of();
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }
}
