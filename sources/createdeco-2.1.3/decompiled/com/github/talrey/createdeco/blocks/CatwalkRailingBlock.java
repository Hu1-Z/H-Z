package com.github.talrey.createdeco.blocks;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.system.NonnullDefault;

@NonnullDefault
public class CatwalkRailingBlock extends Block implements IWrenchable, ProperWaterloggedBlock {
   private static final VoxelShape VOXEL_NORTH = Block.box(0.0, 0.0, 0.0, 16.0, 14.0, 2.0);
   private static final VoxelShape VOXEL_SOUTH = Block.box(0.0, 0.0, 14.0, 16.0, 14.0, 16.0);
   private static final VoxelShape VOXEL_EAST = Block.box(14.0, 0.0, 0.0, 16.0, 14.0, 16.0);
   private static final VoxelShape VOXEL_WEST = Block.box(0.0, 0.0, 0.0, 2.0, 14.0, 16.0);
   public static final BooleanProperty NORTH_FENCE = BlockStateProperties.NORTH;
   public static final BooleanProperty SOUTH_FENCE = BlockStateProperties.SOUTH;
   public static final BooleanProperty EAST_FENCE = BlockStateProperties.EAST;
   public static final BooleanProperty WEST_FENCE = BlockStateProperties.WEST;

   public CatwalkRailingBlock(Properties props) {
      super(props);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(NORTH_FENCE, true)).setValue(SOUTH_FENCE, false))
                  .setValue(EAST_FENCE, false))
               .setValue(WEST_FENCE, false))
            .setValue(BlockStateProperties.WATERLOGGED, false)
      );
   }

   public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
      BlockPos pos = context.getClickedPos();
      Vec3 subbox = context.getClickLocation().subtract(pos.getCenter());
      Direction face = context.getClickedFace();
      Level level = context.getLevel();
      Player player = context.getPlayer();
      double x = subbox.x;
      double z = subbox.z;
      if (!level.isClientSide() && face != Direction.DOWN) {
         if (this.getSideCount(state) == 1) {
            return super.onSneakWrenched(state, context);
         }

         if (face == Direction.UP) {
            boolean bottomleft = x < -z;
            boolean topleft = x < z;
            Direction dir = Direction.WEST;
            if (!bottomleft && topleft) {
               dir = Direction.SOUTH;
            }

            if (!bottomleft && !topleft) {
               dir = Direction.EAST;
            }

            if (bottomleft && !topleft) {
               dir = Direction.NORTH;
            }

            if ((Boolean)state.getValue(fromDirection(dir))) {
               state = (BlockState)state.setValue(fromDirection(dir), false);
               level.setBlock(pos, state, 3);
               IWrenchable.playRemoveSound(level, pos);
               if (player != null && !player.getAbilities().instabuild) {
                  player.addItem(new ItemStack(state.getBlock().asItem()));
               }

               return InteractionResult.SUCCESS;
            } else {
               return InteractionResult.PASS;
            }
         } else {
            if (x == 0.375 || x == -0.375 || z == 0.375 || z == -0.375) {
               state = (BlockState)state.setValue(fromDirection(face.getOpposite()), false);
            }

            if (x == 0.5 || x == -0.5 || z == 0.5 || z == -0.5) {
               if (!(Boolean)state.getValue(fromDirection(face))) {
                  if (x >= 0.375) {
                     state = (BlockState)state.setValue(EAST_FENCE, false);
                  }

                  if (x <= -0.375) {
                     state = (BlockState)state.setValue(WEST_FENCE, false);
                  }

                  if (z <= -0.375) {
                     state = (BlockState)state.setValue(NORTH_FENCE, false);
                  }

                  if (z >= 0.375) {
                     state = (BlockState)state.setValue(SOUTH_FENCE, false);
                  }
               } else {
                  state = (BlockState)state.setValue(fromDirection(face), false);
               }
            }

            level.setBlock(pos, state, 3);
            IWrenchable.playRemoveSound(level, pos);
            if (player != null && !player.getAbilities().instabuild) {
               player.addItem(new ItemStack(state.getBlock().asItem()));
            }

            return InteractionResult.SUCCESS;
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      Direction facing = ctx.getHorizontalDirection();
      FluidState fluid = ctx.getLevel().getFluidState(ctx.getClickedPos());
      return (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(NORTH_FENCE, facing == Direction.NORTH))
                  .setValue(SOUTH_FENCE, facing == Direction.SOUTH))
               .setValue(EAST_FENCE, facing == Direction.EAST))
            .setValue(WEST_FENCE, facing == Direction.WEST))
         .setValue(BlockStateProperties.WATERLOGGED, fluid.getType() == Fluids.WATER);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{NORTH_FENCE});
      builder.add(new Property[]{SOUTH_FENCE});
      builder.add(new Property[]{EAST_FENCE});
      builder.add(new Property[]{WEST_FENCE});
      builder.add(new Property[]{BlockStateProperties.WATERLOGGED});
   }

   public BlockState getRotatedBlockState(BlockState originalState, Direction targetedFace) {
      if (targetedFace.getAxis() == Axis.Y) {
         int state = (originalState.getValue(NORTH_FENCE) ? 8 : 0)
            + (originalState.getValue(EAST_FENCE) ? 4 : 0)
            + (originalState.getValue(SOUTH_FENCE) ? 2 : 0)
            + (originalState.getValue(WEST_FENCE) ? 1 : 0);
         return (BlockState)((BlockState)((BlockState)((BlockState)originalState.setValue(NORTH_FENCE, (state & 1) == 1))
                  .setValue(EAST_FENCE, (state & 8) == 8))
               .setValue(SOUTH_FENCE, (state & 4) == 4))
            .setValue(WEST_FENCE, (state & 2) == 2);
      } else {
         return originalState;
      }
   }

   public VoxelShape getShape(BlockState state, BlockGetter reader, BlockPos pos, CollisionContext ctx) {
      return this.getInteractionShape(state, reader, pos);
   }

   public VoxelShape getInteractionShape(BlockState state, BlockGetter world, BlockPos pos) {
      VoxelShape shape = Shapes.empty();
      if ((Boolean)state.getValue(NORTH_FENCE)) {
         shape = Shapes.join(shape, VOXEL_NORTH, BooleanOp.OR);
      }

      if ((Boolean)state.getValue(SOUTH_FENCE)) {
         shape = Shapes.join(shape, VOXEL_SOUTH, BooleanOp.OR);
      }

      if ((Boolean)state.getValue(EAST_FENCE)) {
         shape = Shapes.join(shape, VOXEL_EAST, BooleanOp.OR);
      }

      if ((Boolean)state.getValue(WEST_FENCE)) {
         shape = Shapes.join(shape, VOXEL_WEST, BooleanOp.OR);
      }

      return shape;
   }

   public boolean canPlaceLiquid(@Nullable Player playerEntity, BlockGetter world, BlockPos pos, BlockState state, Fluid fluid) {
      return !(Boolean)state.getValue(BlockStateProperties.WATERLOGGED) && fluid == Fluids.WATER;
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
      if (this.isEmpty(state)) {
         level.setBlock(pos, Blocks.AIR.defaultBlockState(), 0);
      }

      super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
   }

   public static boolean isRailing(ItemStack test) {
      return test.getItem() instanceof BlockItem && isRailing(((BlockItem)test.getItem()).getBlock());
   }

   public static boolean isRailing(Block test) {
      return test instanceof CatwalkRailingBlock;
   }

   public static BooleanProperty fromDirection(Direction face) {
      return switch (face) {
         case SOUTH -> SOUTH_FENCE;
         case EAST -> EAST_FENCE;
         case WEST -> WEST_FENCE;
         default -> NORTH_FENCE;
      };
   }

   public int getSideCount(BlockState state) {
      int c = 0;
      if ((Boolean)state.getValue(NORTH_FENCE)) {
         c++;
      }

      if ((Boolean)state.getValue(SOUTH_FENCE)) {
         c++;
      }

      if ((Boolean)state.getValue(WEST_FENCE)) {
         c++;
      }

      if ((Boolean)state.getValue(EAST_FENCE)) {
         c++;
      }

      return c;
   }

   public boolean isEmpty(BlockState state) {
      return this.getSideCount(state) == 0;
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : Fluids.EMPTY.defaultFluidState();
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      boolean north = (Boolean)state.getValue(NORTH_FENCE);
      boolean south = (Boolean)state.getValue(SOUTH_FENCE);
      boolean east = (Boolean)state.getValue(EAST_FENCE);
      boolean west = (Boolean)state.getValue(WEST_FENCE);
      switch (rotation) {
         case CLOCKWISE_90:
            north = (Boolean)state.getValue(WEST_FENCE);
            south = (Boolean)state.getValue(EAST_FENCE);
            east = (Boolean)state.getValue(NORTH_FENCE);
            west = (Boolean)state.getValue(SOUTH_FENCE);
            break;
         case CLOCKWISE_180:
            north = (Boolean)state.getValue(SOUTH_FENCE);
            south = (Boolean)state.getValue(NORTH_FENCE);
            east = (Boolean)state.getValue(WEST_FENCE);
            west = (Boolean)state.getValue(EAST_FENCE);
            break;
         case COUNTERCLOCKWISE_90:
            north = (Boolean)state.getValue(EAST_FENCE);
            south = (Boolean)state.getValue(WEST_FENCE);
            east = (Boolean)state.getValue(SOUTH_FENCE);
            west = (Boolean)state.getValue(NORTH_FENCE);
            break;
         case NONE:
            north = (Boolean)state.getValue(NORTH_FENCE);
            south = (Boolean)state.getValue(SOUTH_FENCE);
            east = (Boolean)state.getValue(EAST_FENCE);
            west = (Boolean)state.getValue(WEST_FENCE);
      }

      return (BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(NORTH_FENCE, north)).setValue(SOUTH_FENCE, south))
            .setValue(EAST_FENCE, east))
         .setValue(WEST_FENCE, west);
   }
}
