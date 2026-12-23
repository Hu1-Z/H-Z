package com.concorddeco.dugout;

import com.concorddeco.clutter.Cavity;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class DugoutGenerator {
   private static final double COLLAPSE_CHANCE = 0.06;

   private DugoutGenerator() {
   }

   public static boolean wholeFace(DugoutGenerator.Site site, BlockPos pos, Direction from) {
      return !site.open(pos) && !Shapes.joinIsNotEmpty(Shapes.block(), site.shape(pos).getFaceShape(from), BooleanOp.ONLY_FIRST);
   }

   public static List<Lining> generate(DugoutGenerator.Site site, Set<BlockPos> cells, RandomSource random, int wallStyle) {
      int minX = Integer.MAX_VALUE;
      int maxX = Integer.MIN_VALUE;
      int minZ = Integer.MAX_VALUE;
      int maxZ = Integer.MIN_VALUE;

      for (BlockPos cell : cells) {
         minX = Math.min(minX, cell.getX());
         maxX = Math.max(maxX, cell.getX());
         minZ = Math.min(minZ, cell.getZ());
         maxZ = Math.max(maxZ, cell.getZ());
      }

      boolean alongX = maxX - minX < maxZ - minZ;
      int style = Math.floorMod(wallStyle, 3) | (alongX ? 4 : 0);
      int seed = random.nextInt();
      double collapses = 0.06 * (0.5 + random.nextDouble());
      List<BlockPos> sorted = new ArrayList<>(cells);
      sorted.sort(null);
      List<Lining> linings = new ArrayList<>();

      for (BlockPos cell : sorted) {
         int walls = 0;
         int openings = 0;
         List<Direction> footings = new ArrayList<>();
         boolean floor = !cells.contains(cell.below()) && !site.open(cell.below());

         for (Direction face : Direction.values()) {
            BlockPos next = cell.relative(face);
            if (!cells.contains(next)) {
               if (site.open(next)) {
                  if (face.getAxis().isHorizontal()) {
                     openings |= 1 << face.get2DDataValue();
                  }
               } else if (wholeFace(site, next, face.getOpposite())) {
                  walls |= 1 << face.get3DDataValue();
                  if (floor && face.getAxis().isHorizontal()) {
                     footings.add(face);
                  }
               }
            }
         }

         int collapse = -1;
         if (!footings.isEmpty() && random.nextDouble() < collapses) {
            Direction wall = footings.get(random.nextInt(footings.size()));
            collapse = wall.get2DDataValue() + 4 * random.nextInt(4);
         }

         if (walls != 0) {
            linings.add(new Lining(cell.immutable(), walls, openings, collapse, style, seed));
         }
      }

      return linings;
   }

   public interface Site {
      BlockState state(BlockPos var1);

      VoxelShape shape(BlockPos var1);

      boolean open(BlockPos var1);

      static DugoutGenerator.Site of(final Level level) {
         return new DugoutGenerator.Site() {
            @Override
            public BlockState state(BlockPos pos) {
               return level.getBlockState(pos);
            }

            @Override
            public VoxelShape shape(BlockPos pos) {
               return level.getBlockState(pos).getShape(level, pos);
            }

            @Override
            public boolean open(BlockPos pos) {
               return Cavity.isOpen(level, pos, level.getBlockState(pos));
            }
         };
      }
   }
}
