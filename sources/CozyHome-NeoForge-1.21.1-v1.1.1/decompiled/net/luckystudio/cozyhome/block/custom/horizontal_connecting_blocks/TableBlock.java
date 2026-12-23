package net.luckystudio.cozyhome.block.custom.horizontal_connecting_blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TableBlock extends AbstractHorizontalConnectingBlock implements SimpleWaterloggedBlock {
   public static final MapCodec<TableBlock> CODEC = simpleCodec(TableBlock::new);
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final VoxelShape TABLE_TOP = Block.box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0);
   public static final VoxelShape NORTH_WEST_LEG = Block.box(1.0, 0.0, 1.0, 3.0, 14.0, 3.0);
   public static final VoxelShape NORTH_EAST_LEG = Block.box(13.0, 0.0, 1.0, 15.0, 14.0, 3.0);
   public static final VoxelShape SOUTH_WEST_LEG = Block.box(1.0, 0.0, 13.0, 3.0, 14.0, 15.0);
   public static final VoxelShape SOUTH_EAST_LEG = Block.box(13.0, 0.0, 13.0, 15.0, 14.0, 15.0);

   public MapCodec<TableBlock> codec() {
      return CODEC;
   }

   public TableBlock(Properties settings) {
      super(settings);
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      VoxelShape shape = TABLE_TOP;
      shape = Shapes.or(
         shape,
         Block.box(
            state.getValue(WEST) ? 0.0 : 1.0,
            12.0,
            state.getValue(NORTH) ? 0.0 : 1.0,
            state.getValue(EAST) ? 16.0 : 15.0,
            14.0,
            state.getValue(SOUTH) ? 16.0 : 15.0
         )
      );
      if ((Boolean)state.getValue(NORTH) && (Boolean)state.getValue(WEST) && !(Boolean)state.getValue(NORTH_WEST)
         || !(Boolean)state.getValue(NORTH) && !(Boolean)state.getValue(WEST)) {
         shape = Shapes.or(shape, NORTH_WEST_LEG);
      }

      if ((Boolean)state.getValue(NORTH) && (Boolean)state.getValue(EAST) && !(Boolean)state.getValue(NORTH_EAST)
         || !(Boolean)state.getValue(NORTH) && !(Boolean)state.getValue(EAST)) {
         shape = Shapes.or(shape, NORTH_EAST_LEG);
      }

      if ((Boolean)state.getValue(SOUTH) && (Boolean)state.getValue(WEST) && !(Boolean)state.getValue(SOUTH_WEST)
         || !(Boolean)state.getValue(SOUTH) && !(Boolean)state.getValue(WEST)) {
         shape = Shapes.or(shape, SOUTH_WEST_LEG);
      }

      if ((Boolean)state.getValue(SOUTH) && (Boolean)state.getValue(EAST) && !(Boolean)state.getValue(SOUTH_EAST)
         || !(Boolean)state.getValue(SOUTH) && !(Boolean)state.getValue(EAST)) {
         shape = Shapes.or(shape, SOUTH_EAST_LEG);
      }

      return shape;
   }
}
