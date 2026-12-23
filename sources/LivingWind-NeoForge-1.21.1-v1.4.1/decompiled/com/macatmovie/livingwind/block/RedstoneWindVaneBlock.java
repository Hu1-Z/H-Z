package com.macatmovie.livingwind.block;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.block.entity.WindVaneBlockEntity;
import com.macatmovie.livingwind.compat.InstrumentSpatialContext;
import com.macatmovie.livingwind.registry.ModBlockEntities;
import com.macatmovie.livingwind.wind.WindSnapshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public final class RedstoneWindVaneBlock extends Block implements EntityBlock {
   public static final IntegerProperty DIRECTION = IntegerProperty.create("direction", 0, 7);
   private static final VoxelShape SHAPE = Shapes.or(box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0), box(7.0, 2.0, 7.0, 9.0, 16.0, 9.0));

   public RedstoneWindVaneBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(DIRECTION, 0));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{DIRECTION});
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new WindVaneBlockEntity(pos, state);
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   public boolean isSignalSource(BlockState state) {
      return true;
   }

   public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction dir) {
      int mask = switch (state.getValue(DIRECTION)) {
         case 0 -> 4;
         case 1 -> 12;
         case 2 -> 8;
         case 3 -> 9;
         case 4 -> 1;
         case 5 -> 3;
         case 6 -> 2;
         default -> 6;
      };

      int bit = switch (dir.getOpposite()) {
         case NORTH -> 1;
         case EAST -> 2;
         case SOUTH -> 4;
         case WEST -> 8;
         default -> 0;
      };
      return (mask & bit) != 0 ? 15 : 0;
   }

   public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, @Nullable Direction direction) {
      return direction != null && direction.getAxis().isHorizontal();
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return !level.isClientSide && type == ModBlockEntities.WIND_VANE.get() ? (world, pos, blockState, be) -> {
         if (be instanceof WindVaneBlockEntity vane) {
            serverTick(world, pos, blockState, vane);
         }
      } : null;
   }

   private static void serverTick(Level world, BlockPos pos, BlockState state, WindVaneBlockEntity vane) {
      if (world instanceof ServerLevel level && state.getBlock() instanceof RedstoneWindVaneBlock) {
         if (level.getGameTime() % 10L == 0L) {
            InstrumentSpatialContext.Frame frame = InstrumentSpatialContext.at(level, pos, 0.0F);
            WindSnapshot wind = WindApi.getAt(level, frame.worldPosition());
            if (!(wind.strength() <= 0.025F) && !(shelterExposure(level, frame.worldPosition()) <= 0.05F)) {
               float bearing = frame.localBearing(wind.directionDegrees());
               int old = (Integer)state.getValue(DIRECTION);
               int next = Mth.floor((bearing + 22.5F) / 45.0F) & 7;
               if (next != old) {
                  float oldBearing = old * 45.0F;
                  if (!(Math.abs(Mth.wrapDegrees(bearing - oldBearing)) <= 26.5F)) {
                     world.setBlock(pos, (BlockState)state.setValue(DIRECTION, next), 3);

                     for (Direction side : Plane.HORIZONTAL) {
                        world.updateNeighborsAt(pos.relative(side), state.getBlock());
                     }
                  }
               }
            }
         }
      }
   }

   private static float shelterExposure(ServerLevel level, BlockPos pos) {
      BlockPos center = pos.above();
      if (level.canSeeSky(center)) {
         return 1.0F;
      }

      int exposed = 0;

      for (Direction direction : Plane.HORIZONTAL) {
         boolean clear = true;

         for (int step = 1; step <= 3; step++) {
            BlockPos check = center.relative(direction, step);
            if (!level.hasChunkAt(check)) {
               clear = false;
               break;
            }

            BlockState block = level.getBlockState(check);
            if (!block.getCollisionShape(level, check).isEmpty()) {
               clear = false;
               break;
            }

            if (level.canSeeSky(check)) {
               exposed++;
               break;
            }
         }
      }

      return exposed >= 3 ? 0.55F : (exposed >= 1 ? 0.25F : 0.0F);
   }
}
