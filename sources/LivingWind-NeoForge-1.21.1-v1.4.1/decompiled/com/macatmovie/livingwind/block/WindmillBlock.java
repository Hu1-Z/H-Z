package com.macatmovie.livingwind.block;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.block.entity.WindmillBlockEntity;
import com.macatmovie.livingwind.compat.InstrumentSpatialContext;
import com.macatmovie.livingwind.registry.ModBlockEntities;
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

public final class WindmillBlock extends Block implements EntityBlock {
   public static final IntegerProperty POWER = IntegerProperty.create("power", 0, 15);
   public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 4);
   private static final VoxelShape SHAPE = Shapes.or(box(3.0, 0.0, 3.0, 13.0, 6.0, 13.0), box(5.0, 6.0, 5.0, 11.0, 21.0, 11.0));
   private static final VoxelShape REDSTONE_SHAPE = Shapes.or(
      box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0), new VoxelShape[]{box(3.0, 2.0, 3.0, 13.0, 6.0, 13.0), box(5.0, 6.0, 5.0, 11.0, 21.0, 11.0)}
   );
   private final boolean redstone;

   public WindmillBlock(Properties properties, boolean redstone) {
      super(properties);
      this.redstone = redstone;
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(POWER, 0)).setValue(STAGE, 0));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{POWER, STAGE});
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new WindmillBlockEntity(pos, state);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.redstone ? REDSTONE_SHAPE : SHAPE;
   }

   public boolean isSignalSource(BlockState state) {
      return this.redstone;
   }

   public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
      return this.redstone && direction.getAxis().isHorizontal() ? (Integer)state.getValue(POWER) : 0;
   }

   public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, @Nullable Direction direction) {
      return this.redstone && direction != null && direction.getAxis().isHorizontal();
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return this.redstone && !level.isClientSide && type == ModBlockEntities.WINDMILL.get() ? (world, blockPos, blockState, be) -> {
         if (be instanceof WindmillBlockEntity) {
            tickRedstone(world, blockPos, blockState);
         }
      } : null;
   }

   private static void tickRedstone(Level world, BlockPos pos, BlockState state) {
      if (world instanceof ServerLevel level) {
         if (Math.floorMod(level.getGameTime() + pos.hashCode(), 10L) == 0L) {
            BlockPos actualPosition = InstrumentSpatialContext.at(level, pos, 0.0F).worldPosition();
            float strength = WindApi.getAt(level, actualPosition).strength() * shelter(level, actualPosition);
            float raw = Mth.clamp(strength / 2.0F, 0.0F, 1.0F) * 15.0F;
            int oldPower = (Integer)state.getValue(POWER);
            int newPower = Mth.clamp(Math.round(raw), 0, 15);
            if (newPower != oldPower && Math.abs(raw - oldPower) < 0.62F) {
               newPower = oldPower;
            }

            int newStage = stageForStrength(strength);
            if (newPower != oldPower || newStage != (Integer)state.getValue(STAGE)) {
               BlockState nextState = (BlockState)((BlockState)state.setValue(POWER, newPower)).setValue(STAGE, newStage);
               level.setBlock(pos, nextState, 3);
               if (newPower != oldPower) {
                  for (Direction dir : Plane.HORIZONTAL) {
                     level.updateNeighborsAt(pos.relative(dir), state.getBlock());
                  }
               }
            }
         }
      }
   }

   public static int stageForStrength(float strength) {
      if (strength < 0.1F) {
         return 0;
      } else if (strength < 0.5F) {
         return 1;
      } else if (strength < 1.0F) {
         return 2;
      } else {
         return strength < 1.5F ? 3 : 4;
      }
   }

   private static float shelter(ServerLevel level, BlockPos pos) {
      BlockPos center = pos.above(1);
      if (level.canSeeSky(center)) {
         return 1.0F;
      }

      int exposed = 0;

      for (Direction dir : Plane.HORIZONTAL) {
         for (int distance = 1; distance <= 3; distance++) {
            BlockPos candidate = center.relative(dir, distance);
            if (!level.hasChunkAt(candidate) || !level.getBlockState(candidate).getCollisionShape(level, candidate).isEmpty()) {
               break;
            }

            if (level.canSeeSky(candidate)) {
               exposed++;
               break;
            }
         }
      }

      return exposed >= 3 ? 0.6F : (exposed > 0 ? 0.25F : 0.0F);
   }
}
