package com.github.talrey.createdeco.blocks;

import com.github.talrey.createdeco.BlockRegistry;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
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

public class CatwalkStairBlock extends Block implements IWrenchable, ProperWaterloggedBlock {
   public static final BooleanProperty RAILING_LEFT = BooleanProperty.create("railing_left");
   public static final BooleanProperty RAILING_RIGHT = BooleanProperty.create("railing_right");
   public final String metal;
   private static final VoxelShape BOX_NORTH = Shapes.join(Block.box(0.0, 14.0, 8.0, 16.0, 16.0, 16.0), Block.box(0.0, 6.0, 0.0, 16.0, 8.0, 8.0), BooleanOp.OR);
   private static final VoxelShape RAILING_WEST = Shapes.or(
      Block.box(14.0, 0.0, 0.0, 16.0, 20.0, 4.0),
      new VoxelShape[]{Block.box(14.0, 4.0, 4.0, 16.0, 24.0, 8.0), Block.box(14.0, 8.0, 8.0, 16.0, 28.0, 12.0), Block.box(14.0, 12.0, 12.0, 16.0, 32.0, 16.0)}
   );
   private static final VoxelShape RAILING_EAST = Shapes.or(
      Block.box(0.0, 0.0, 0.0, 2.0, 20.0, 4.0),
      new VoxelShape[]{Block.box(0.0, 4.0, 4.0, 2.0, 24.0, 8.0), Block.box(0.0, 8.0, 8.0, 2.0, 28.0, 12.0), Block.box(0.0, 12.0, 12.0, 2.0, 32.0, 16.0)}
   );
   private static final VoxelShape NORTH_LEFT = Shapes.or(BOX_NORTH, RAILING_WEST);
   private static final VoxelShape NORTH_RIGHT = Shapes.or(BOX_NORTH, RAILING_EAST);
   private static final VoxelShape NORTH_BOTH = Shapes.or(BOX_NORTH, new VoxelShape[]{RAILING_WEST, RAILING_EAST});
   private static final VoxelShape[] SHAPES = new VoxelShape[]{
      BOX_NORTH,
      NORTH_LEFT,
      NORTH_RIGHT,
      NORTH_BOTH,
      rotate(BOX_NORTH, Direction.SOUTH),
      rotate(NORTH_LEFT, Direction.SOUTH),
      rotate(NORTH_RIGHT, Direction.SOUTH),
      rotate(NORTH_BOTH, Direction.SOUTH),
      rotate(BOX_NORTH, Direction.EAST),
      rotate(NORTH_LEFT, Direction.EAST),
      rotate(NORTH_RIGHT, Direction.EAST),
      rotate(NORTH_BOTH, Direction.EAST),
      rotate(BOX_NORTH, Direction.WEST),
      rotate(NORTH_LEFT, Direction.WEST),
      rotate(NORTH_RIGHT, Direction.WEST),
      rotate(NORTH_BOTH, Direction.WEST)
   };
   private static final int LOOKUP_NORTH = 0;
   private static final int LOOKUP_SOUTH = 4;
   private static final int LOOKUP_EAST = 8;
   private static final int LOOKUP_WEST = 12;
   private static final int ADJ_LEFT = 1;
   private static final int ADJ_RIGHT = 2;

   public CatwalkStairBlock(Properties props, String metal) {
      super(props);
      this.metal = metal;
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH))
                  .setValue(BlockStateProperties.WATERLOGGED, false))
               .setValue(RAILING_LEFT, false))
            .setValue(RAILING_RIGHT, false)
      );
   }

   public static boolean isCatwalkStair(ItemStack test) {
      return test.getItem() instanceof BlockItem be && be.getBlock() instanceof CatwalkStairBlock;
   }

   public static boolean isCatwalkStair(Block test) {
      return test instanceof CatwalkBlock || test instanceof CatwalkStairBlock;
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      Direction facing = ctx.getHorizontalDirection();
      FluidState fluid = ctx.getLevel().getFluidState(ctx.getClickedPos());
      return (BlockState)((BlockState)this.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing.getOpposite()))
         .setValue(BlockStateProperties.WATERLOGGED, fluid.getType() == Fluids.WATER);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{BlockStateProperties.HORIZONTAL_FACING});
      builder.add(new Property[]{BlockStateProperties.WATERLOGGED});
      builder.add(new Property[]{RAILING_LEFT});
      builder.add(new Property[]{RAILING_RIGHT});
   }

   public boolean canPlaceLiquid(@Nullable Player playerEntity, BlockGetter world, BlockPos pos, BlockState state, Fluid fluid) {
      return !(Boolean)state.getValue(BlockStateProperties.WATERLOGGED) && fluid == Fluids.WATER;
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : Fluids.EMPTY.defaultFluidState();
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext ctx) {
      int index = switch ((Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING)) {
         case SOUTH -> 4;
         case EAST -> 8;
         case WEST -> 12;
         default -> 0;
      };
      if ((Boolean)state.getValue(RAILING_LEFT)) {
         index++;
      }

      if ((Boolean)state.getValue(RAILING_RIGHT)) {
         index += 2;
      }

      return SHAPES[index];
   }

   private static VoxelShape rotate(VoxelShape input, Direction to) {
      VoxelShape[] temp = new VoxelShape[]{input, Shapes.empty()};
      int iterations = (to.get2DDataValue() - Direction.NORTH.get2DDataValue() + 4) % 4;

      for (int count = 0; count < iterations; count++) {
         temp[0]
            .forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> temp[1] = Shapes.or(temp[1], Shapes.create(1.0 - maxZ, minY, minX, 1.0 - minZ, maxY, maxX)));
         temp[0] = temp[1];
         temp[1] = Shapes.empty();
      }

      return temp[0];
   }

   public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
      BlockPos pos = context.getClickedPos();
      Vec3 subbox = context.getClickLocation().subtract(pos.getCenter());
      Level level = context.getLevel();
      Player player = context.getPlayer();
      if (!(Boolean)state.getValue(RAILING_RIGHT) && !(Boolean)state.getValue(RAILING_LEFT)) {
         level.removeBlock(pos, false);
         if (!player.getAbilities().instabuild) {
            player.addItem(new ItemStack(state.getBlock().asItem()));
         }

         IWrenchable.playRemoveSound(level, pos);
         return InteractionResult.SUCCESS;
      } else {
         double xPos = subbox.x;
         double zPos = subbox.z;
         Direction dir = (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING);
         boolean left = false;
         if (dir == Direction.NORTH) {
            left = xPos > 0.0;
         }

         if (dir == Direction.SOUTH) {
            left = xPos < 0.0;
         }

         if (dir == Direction.EAST) {
            left = zPos > 0.0;
         }

         if (dir == Direction.WEST) {
            left = zPos < 0.0;
         }

         if (!level.isClientSide() && (Boolean)state.getValue(left ? RAILING_LEFT : RAILING_RIGHT)) {
            level.setBlock(pos, (BlockState)state.setValue(left ? RAILING_LEFT : RAILING_RIGHT, false), 3);
            if (!player.getAbilities().instabuild) {
               player.addItem(new ItemStack((ItemLike)BlockRegistry.CATWALK_RAILINGS.get(this.metal)));
            }

            IWrenchable.playRemoveSound(level, pos);
            return InteractionResult.SUCCESS;
         } else {
            return InteractionResult.PASS;
         }
      }
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(
         BlockStateProperties.HORIZONTAL_FACING, rotation.rotate((Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING))
      );
   }
}
