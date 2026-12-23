package com.raiiiden.doomsday_decoration.block;

import com.raiiiden.doomsday_decoration.block.entity.VehicleCollisionBlockEntity;
import com.raiiiden.doomsday_decoration.init.DoomsdayDecorationModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class VehicleDecoBlock extends FacingWaterDecoBlock {
   private static final double CELL_EPSILON = 1.0E-7;
   private static final int HELPER_UPDATE_FLAGS = 18;
   private final BlockPos[][] helperOffsets = new BlockPos[4][];

   public VehicleDecoBlock(Properties props, ShapeProvider shape, boolean transparent, int light, boolean fluidOverlay) {
      super(props, shape, transparent, light, fluidOverlay);

      for (Direction facing : Plane.HORIZONTAL) {
         this.helperOffsets[facing.get2DDataValue()] = occupiedCells(shape.get(facing));
      }
   }

   public VoxelShape getVehicleShape(BlockState state) {
      return this.shape.get((Direction)state.getValue(FACING));
   }

   private BlockPos[] helperOffsets(BlockState state) {
      return this.helperOffsets[((Direction)state.getValue(FACING)).get2DDataValue()];
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return this.getVehicleShape(state);
   }

   public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
      super.onPlace(state, level, pos, oldState, movedByPiston);
      if (!level.isClientSide && (oldState.getBlock() != this || oldState.getValue(FACING) != state.getValue(FACING))) {
         if (oldState.getBlock() instanceof VehicleDecoBlock) {
            removeCollisionHelpers(level, pos);
         }

         this.addCollisionHelpers(level, pos, state);
      }
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
      if (!level.isClientSide && state.getBlock() != newState.getBlock()) {
         removeCollisionHelpers(level, pos);

         for (BlockPos otherPos : BlockPos.betweenClosed(pos.offset(-2, -2, -2), pos.offset(2, 2, 2))) {
            if (!otherPos.equals(pos) && level.getBlockState(otherPos).getBlock() instanceof VehicleDecoBlock) {
               level.scheduleTick(otherPos, level.getBlockState(otherPos).getBlock(), 1);
            }
         }
      }

      super.onRemove(state, level, pos, newState, movedByPiston);
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      this.addCollisionHelpers(level, pos, state);
   }

   public boolean isRandomlyTicking(BlockState state) {
      return this.helperOffsets(state).length > 0;
   }

   public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      this.addCollisionHelpers(level, pos, state);
   }

   private void addCollisionHelpers(Level level, BlockPos owner, BlockState state) {
      for (BlockPos offset : this.helperOffsets(state)) {
         BlockPos helperPos = owner.offset(offset);
         if (level.isLoaded(helperPos)) {
            BlockState existing = level.getBlockState(helperPos);
            if (!existing.is(DoomsdayDecorationModBlocks.VEHICLE_COLLISION.get())) {
               if (!clearForHelper(level, helperPos, existing)) {
                  continue;
               }

               FluidState fluid = level.getFluidState(helperPos);
               BlockState helperState = (BlockState)DoomsdayDecorationModBlocks.VEHICLE_COLLISION
                  .get()
                  .defaultBlockState()
                  .setValue(VehicleCollisionBlock.WATERLOGGED, fluid.getType() == Fluids.WATER);
               level.setBlock(helperPos, helperState, 18);
            }

            if (level.getBlockEntity(helperPos) instanceof VehicleCollisionBlockEntity helper) {
               helper.addOwner(owner);
            }
         }
      }
   }

   private static boolean clearForHelper(Level level, BlockPos pos, BlockState existing) {
      FluidState fluid = existing.getFluidState();
      if (!fluid.isEmpty() && !fluid.is(FluidTags.WATER)) {
         return false;
      }

      if (existing.isAir() || existing.getBlock() instanceof LiquidBlock) {
         return true;
      }

      if (!existing.canBeReplaced()) {
         return false;
      }

      level.destroyBlock(pos, true);
      BlockState after = level.getBlockState(pos);
      return after.isAir() || after.getBlock() instanceof LiquidBlock && after.getFluidState().is(FluidTags.WATER);
   }

   private static void removeCollisionHelpers(Level level, BlockPos owner) {
      for (int dx = -2; dx <= 2; dx++) {
         for (int dy = -2; dy <= 2; dy++) {
            for (int dz = -2; dz <= 2; dz++) {
               BlockPos helperPos = owner.offset(dx, dy, dz);
               if (level.getBlockEntity(helperPos) instanceof VehicleCollisionBlockEntity helper && helper.removeOwner(owner) && !helper.hasOwners()) {
                  BlockState helperState = level.getBlockState(helperPos);
                  level.setBlock(
                     helperPos,
                     helperState.getValue(VehicleCollisionBlock.WATERLOGGED)
                        ? Fluids.WATER.defaultFluidState().createLegacyBlock()
                        : Blocks.AIR.defaultBlockState(),
                     18
                  );
               }
            }
         }
      }
   }

   private static BlockPos[] occupiedCells(VoxelShape shape) {
      List<BlockPos> cells = new ArrayList<>();
      if (shape.isEmpty()) {
         return new BlockPos[0];
      }

      AABB bounds = shape.bounds();
      int minX = (int)Math.floor(bounds.minX + 1.0E-7);
      int minY = (int)Math.floor(bounds.minY + 1.0E-7);
      int minZ = (int)Math.floor(bounds.minZ + 1.0E-7);
      int maxX = (int)Math.ceil(bounds.maxX - 1.0E-7) - 1;
      int maxY = (int)Math.ceil(bounds.maxY - 1.0E-7) - 1;
      int maxZ = (int)Math.ceil(bounds.maxZ - 1.0E-7) - 1;

      for (int x = minX; x <= maxX; x++) {
         for (int y = minY; y <= maxY; y++) {
            for (int z = minZ; z <= maxZ; z++) {
               if ((x != 0 || y != 0 || z != 0) && !clipToCell(shape, x, y, z).isEmpty()) {
                  cells.add(new BlockPos(x, y, z));
               }
            }
         }
      }

      return cells.toArray(BlockPos[]::new);
   }

   public static VoxelShape clipToCell(VoxelShape ownerShape, int dx, int dy, int dz) {
      return Shapes.join(ownerShape.move(-dx, -dy, -dz), Shapes.block(), BooleanOp.AND);
   }
}
