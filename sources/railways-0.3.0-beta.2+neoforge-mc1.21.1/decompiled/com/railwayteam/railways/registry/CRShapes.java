package com.railwayteam.railways.registry;

import com.railwayteam.railways.content.custom_tracks.monorail.MonorailTrackVoxelShapes;
import com.simibubi.create.AllShapes;
import com.simibubi.create.AllShapes.Builder;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CRShapes {
   public static final VoxelShaper SEMAPHORE = shape(4.0, 0.0, 4.0, 12.0, 16.0, 12.0).forDirectional(Direction.NORTH);
   public static final VoxelShaper ANDESITE_SWITCH_PROJECTILE = shape(0.0, 0.0, 0.0, 16.0, 28.0, 16.0).forDirectional(Direction.NORTH);
   public static final VoxelShaper BRASS_SWITCH_PROJECTILE = shape(0.0, 0.0, 0.0, 16.0, 19.0, 16.0).forDirectional(Direction.NORTH);
   public static final VoxelShaper ANDESITE_SWITCH = shape(0.0, 0.0, 0.0, 16.0, 5.0, 16.0)
      .add(3.0, 0.0, 7.0, 13.0, 15.0, 9.0)
      .add(6.0, 13.0, 6.0, 10.0, 15.0, 10.0)
      .forDirectional(Direction.NORTH);
   public static final VoxelShaper BRASS_SWITCH = shape(0.0, 0.0, 0.0, 16.0, 5.0, 16.0).forDirectional(Direction.NORTH);
   public static final VoxelShape MONORAIL_COLLISION = shape(0.0, 0.0, 0.0, 16.0, 15.0, 16.0).build();
   public static final VoxelShaper MONORAIL_TRACK_ORTHO = shape(MonorailTrackVoxelShapes.orthogonal()).forHorizontal(Direction.NORTH);
   public static final VoxelShaper MONORAIL_TRACK_ASC = shape(MonorailTrackVoxelShapes.ascending()).forHorizontal(Direction.SOUTH);
   public static final VoxelShaper MONORAIL_TRACK_DIAG = shape(MonorailTrackVoxelShapes.diagonal()).forHorizontal(Direction.SOUTH);
   public static final VoxelShaper MONORAIL_TRACK_ORTHO_LONG = shape(MonorailTrackVoxelShapes.longOrthogonalZOffset()).forHorizontal(Direction.SOUTH);
   public static final VoxelShaper MONORAIL_TRACK_CROSS_ORTHO_DIAG = shape(MONORAIL_TRACK_DIAG.get(Direction.SOUTH))
      .add(MONORAIL_TRACK_ORTHO.get(Direction.EAST))
      .forHorizontal(Direction.SOUTH);
   public static final VoxelShaper MONORAIL_TRACK_CROSS_DIAG_ORTHO = shape(MONORAIL_TRACK_DIAG.get(Direction.SOUTH))
      .add(MONORAIL_TRACK_ORTHO.get(Direction.SOUTH))
      .forHorizontal(Direction.SOUTH);
   public static final VoxelShape MONORAIL_TRACK_CROSS = shape(MONORAIL_TRACK_ORTHO.get(Direction.SOUTH)).add(MONORAIL_TRACK_ORTHO.get(Direction.EAST)).build();
   public static final VoxelShape MONORAIL_TRACK_CROSS_DIAG = shape(MONORAIL_TRACK_DIAG.get(Direction.SOUTH))
      .add(MONORAIL_TRACK_DIAG.get(Direction.EAST))
      .build();
   public static final VoxelShape MONORAIL_TRACK_FALLBACK = shape(0.0, 0.0, 0.0, 16.0, 16.0, 16.0).build();
   public static VoxelShaper HEADSTOCK_LINK_PIN = shape(3.0, 5.0, 3.0, 13.0, 11.0, 4.0)
      .add(5.0, 5.0, 4.0, 11.0, 11.0, 7.0)
      .add(6.0, 6.0, 7.0, 10.0, 10.0, 9.0)
      .add(5.0, 6.0, 9.0, 11.0, 10.0, 12.0)
      .add(4.0, 5.0, 12.0, 12.0, 11.0, 13.0)
      .add(0.0, 4.0, 0.0, 16.0, 16.0, 3.0)
      .forHorizontal(Direction.SOUTH);
   public static VoxelShaper HEADSTOCK_BUFFER = shape(3.0, 5.0, 3.0, 13.0, 11.0, 4.0)
      .add(5.0, 5.0, 4.0, 11.0, 11.0, 8.0)
      .add(6.0, 6.0, 8.0, 10.0, 10.0, 12.0)
      .add(4.0, 4.0, 12.0, 12.0, 12.0, 13.0)
      .add(0.0, 4.0, 0.0, 16.0, 16.0, 3.0)
      .forHorizontal(Direction.SOUTH);
   public static VoxelShaper HEADSTOCK_PLAIN = shape(0.0, 4.0, 0.0, 16.0, 16.0, 3.0).forHorizontal(Direction.SOUTH);
   public static VoxelShaper HEADSTOCK_KNUCKLE = shape(3.0, 5.0, 3.0, 13.0, 11.0, 4.0)
      .add(4.0, 5.0, 4.0, 12.0, 11.0, 7.0)
      .add(6.0, 6.0, 7.0, 10.0, 10.0, 9.0)
      .add(4.0, 5.0, 9.0, 12.0, 11.0, 12.0)
      .add(4.0, 5.0, 12.0, 6.0, 11.0, 15.0)
      .add(5.0, 5.5, 14.0, 9.0, 10.5, 16.0)
      .add(0.0, 4.0, 0.0, 16.0, 16.0, 3.0)
      .forHorizontal(Direction.SOUTH);
   public static VoxelShaper HEADSTOCK_SCREWLINK = shape(4.0, 6.0, 3.0, 12.0, 10.0, 4.0)
      .add(5.0, 6.0, 4.0, 11.0, 10.0, 6.0)
      .add(7.0, 7.0, 6.0, 9.0, 9.0, 8.0)
      .add(7.0, 6.5, 7.0, 9.0, 9.5, 11.0)
      .add(0.0, 4.0, 0.0, 16.0, 16.0, 3.0)
      .forHorizontal(Direction.SOUTH);
   public static final VoxelShaper LINK_PIN = shape(3.0, 5.0, 0.0, 13.0, 11.0, 1.0)
      .add(5.0, 5.0, 1.0, 11.0, 11.0, 4.0)
      .add(6.0, 6.0, 4.0, 10.0, 10.0, 6.0)
      .add(5.0, 6.0, 6.0, 11.0, 10.0, 9.0)
      .add(4.0, 5.0, 9.0, 12.0, 11.0, 10.0)
      .forHorizontal(Direction.SOUTH);
   public static final VoxelShaper SMALL_BUFFER = shape(3.0, 5.0, 0.0, 13.0, 11.0, 1.0)
      .add(5.0, 5.0, 1.0, 11.0, 11.0, 5.0)
      .add(6.0, 6.0, 5.0, 10.0, 10.0, 9.0)
      .add(4.0, 4.0, 9.0, 12.0, 12.0, 10.0)
      .forHorizontal(Direction.SOUTH);
   public static final VoxelShaper BIG_BUFFER = shape(0.0, 4.0, 0.0, 16.0, 12.0, 2.0)
      .add(4.0, 4.0, 2.0, 12.0, 12.0, 8.0)
      .add(5.0, 5.0, 8.0, 11.0, 11.0, 14.0)
      .add(2.0, 2.0, 14.0, 16.0, 14.0, 14.0)
      .forHorizontal(Direction.SOUTH);
   public static final VoxelShaper KNUCKLE = shape(3.0, 5.0, 0.0, 13.0, 11.0, 1.0)
      .add(4.0, 5.0, 1.0, 12.0, 11.0, 4.0)
      .add(6.0, 6.0, 4.0, 10.0, 10.0, 6.0)
      .add(4.0, 5.0, 6.0, 12.0, 11.0, 9.0)
      .add(4.0, 5.0, 9.0, 6.0, 11.0, 12.0)
      .add(5.0, 5.5, 11.0, 9.0, 10.5, 13.0)
      .forHorizontal(Direction.SOUTH);
   public static final VoxelShaper SCREWLINK = shape(4.0, 6.0, 0.0, 12.0, 10.0, 1.0)
      .add(5.0, 6.0, 1.0, 11.0, 10.0, 3.0)
      .add(7.0, 7.0, 3.0, 9.0, 9.0, 5.0)
      .add(7.0, 6.5, 4.0, 9.0, 9.5, 8.0)
      .forHorizontal(Direction.SOUTH);
   public static final VoxelShaper BOILER = shape(boiler(0.0)).forHorizontal(Direction.EAST);
   public static final VoxelShaper BOILER_RAISED = shape(boiler(8.0)).forHorizontal(Direction.EAST);
   public static final VoxelShaper NARROW_TRACK_ORTHO = shape(-7.0, 0.0, 0.0, 23.0, 4.0, 16.0).forHorizontal(Direction.NORTH);
   public static final VoxelShaper NARROW_TRACK_ASC = shape(narrowAscending()).forHorizontal(Direction.SOUTH);
   public static final VoxelShaper NARROW_TRACK_DIAG = shape(narrowDiagonal()).forHorizontal(Direction.SOUTH);
   public static final VoxelShaper NARROW_TRACK_ORTHO_LONG = shape(-7.0, 0.0, 0.0, 23.0, 4.0, 24.0).forHorizontal(Direction.SOUTH);
   public static final VoxelShaper NARROW_TRACK_CROSS_ORTHO_DIAG = shape(NARROW_TRACK_DIAG.get(Direction.SOUTH))
      .add(NARROW_TRACK_ORTHO.get(Direction.EAST))
      .forHorizontal(Direction.SOUTH);
   public static final VoxelShaper NARROW_TRACK_CROSS_DIAG_ORTHO = shape(NARROW_TRACK_DIAG.get(Direction.SOUTH))
      .add(NARROW_TRACK_ORTHO.get(Direction.SOUTH))
      .forHorizontal(Direction.SOUTH);
   public static final VoxelShape NARROW_TRACK_CROSS = shape(NARROW_TRACK_ORTHO.get(Direction.SOUTH)).add(NARROW_TRACK_ORTHO.get(Direction.EAST)).build();
   public static final VoxelShape NARROW_TRACK_CROSS_DIAG = shape(NARROW_TRACK_DIAG.get(Direction.SOUTH)).add(NARROW_TRACK_DIAG.get(Direction.EAST)).build();
   public static final VoxelShape INVISIBLE_BOGEY = shape(0.0, 7.0, 0.0, 16.0, 16.0, 16.0).build();
   public static final VoxelShape CONDUCTOR_WHISTLE_FLAG = shape(7.0, 0.0, 7.0, 9.0, 14.0, 9.0).add(9.0, 8.0, 7.99, 16.0, 14.0, 8.01).build();
   public static final VoxelShape COAL_STACK = shape(4.0, 0.0, 4.0, 12.0, 16.0, 12.0).add(3.0, 12.0, 3.0, 13.0, 15.0, 13.0).build();
   public static final VoxelShape COAL_STACK_SINGLE = shape(4.0, 0.0, 4.0, 12.0, 8.0, 12.0).add(3.0, 4.0, 3.0, 13.0, 7.0, 13.0).build();
   public static final VoxelShape COAL_STACK_DOUBLE = shape(4.0, 0.0, 4.0, 12.0, 16.0, 12.0).add(3.0, 12.0, 3.0, 13.0, 15.0, 13.0).build();
   public static final VoxelShape COAL_STACK_SEGMENT = cuboid(4.0, 0.0, 4.0, 12.0, 16.0, 12.0);
   public static final VoxelShape OIL_STACK = shape(2.0, 0.0, 2.0, 14.0, 16.0, 14.0).add(0.0, 11.0, 0.0, 16.0, 14.0, 16.0).build();
   public static final VoxelShape OIL_STACK_SINGLE = shape(2.0, 0.0, 2.0, 14.0, 8.0, 14.0).add(0.0, 3.0, 0.0, 16.0, 6.0, 16.0).build();
   public static final VoxelShape OIL_STACK_DOUBLE = shape(2.0, 0.0, 2.0, 14.0, 16.0, 14.0).add(0.0, 11.0, 0.0, 16.0, 14.0, 16.0).build();
   public static final VoxelShape OIL_STACK_SEGMENT = cuboid(2.0, 0.0, 2.0, 14.0, 16.0, 14.0);
   public static final VoxelShape WOOD_STACK = shape(4.0, 0.0, 4.0, 12.0, 4.0, 12.0)
      .add(2.0, 4.0, 2.0, 14.0, 9.0, 14.0)
      .add(0.0, 9.0, 0.0, 16.0, 14.0, 16.0)
      .add(2.0, 14.0, 2.0, 14.0, 16.0, 14.0)
      .build();
   public static final VoxelShaper CABOOSE_STACK = shape(4.0, 0.0, 4.0, 12.0, 2.0, 12.0)
      .add(5.0, 2.0, 5.0, 11.0, 3.0, 11.0)
      .add(6.0, 3.0, 6.0, 10.0, 10.0, 10.0)
      .add(5.0, 10.0, 4.0, 11.0, 13.0, 12.0)
      .forHorizontalAxis();
   public static final VoxelShaper LONG_STACK = shape(1.0, 0.0, 3.0, 15.0, 5.0, 13.0).add(0.0, 2.0, 2.0, 16.0, 4.0, 14.0).forHorizontal(Direction.WEST);
   public static final VoxelShaper LONG_STACK_SINGLE = shape(1.0, 0.0, 3.0, 15.0, 8.0, 13.0).add(0.0, 5.0, 2.0, 16.0, 7.0, 14.0).forHorizontal(Direction.WEST);
   public static final VoxelShaper LONG_STACK_DOUBLE = shape(1.0, 0.0, 3.0, 15.0, 16.0, 13.0)
      .add(0.0, 13.0, 2.0, 16.0, 15.0, 14.0)
      .forHorizontal(Direction.WEST);
   public static final VoxelShaper LONG_STACK_SEGMENT = shape(1.0, 0.0, 3.0, 15.0, 16.0, 13.0).forHorizontal(Direction.WEST);
   public static final VoxelShaper STREAMLINED_STACK = shape(1.0, 0.0, 3.0, 15.0, 2.0, 13.0).forHorizontal(Direction.EAST);
   public static final VoxelShaper STREAMLINED_STACK_SINGLE = shape(1.0, 0.0, 3.0, 15.0, 2.0, 13.0).forHorizontal(Direction.EAST);
   public static final VoxelShaper STREAMLINED_STACK_DOUBLE = shape(1.0, 0.0, 3.0, 15.0, 10.0, 13.0).forHorizontal(Direction.EAST);
   public static final VoxelShaper STREAMLINED_STACK_SEGMENT = shape(1.0, 0.0, 3.0, 15.0, 16.0, 13.0).forHorizontal(Direction.EAST);
   public static final VoxelShaper DIESEL_STACK = shape(0.0, 0.0, 0.0, 16.0, 4.0, 16.0).forDirectional(Direction.UP);
   public static final VoxelShape BLOCK = Shapes.block();
   public static final VoxelShape BOTTOM_SLAB = shape(0.0, 0.0, 0.0, 16.0, 8.0, 16.0).build();
   public static final VoxelShape TOP_SLAB = shape(0.0, 8.0, 0.0, 16.0, 16.0, 16.0).build();
   public static final VoxelShape HANDCAR = shape(AllShapes.SEAT_COLLISION).add(-16.0, 0.0, 0.0, 16.0, 4.0, 16.0).build();

   private static VoxelShape narrowAscending() {
      VoxelShape shape = Block.box(-7.0, 0.0, 0.0, 23.0, 4.0, 4.0);
      VoxelShape[] shapes = new VoxelShape[6];

      for (int i = 0; i < 6; i++) {
         int off = (i + 1) * 2;
         shapes[i] = Block.box(-7.0, off, off, 23.0, 4 + off, 4 + off);
      }

      return Shapes.or(shape, shapes);
   }

   public static VoxelShape narrowDiagonal() {
      VoxelShape shape = Block.box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0);
      VoxelShape[] shapes = new VoxelShape[6];

      for (int i = 0; i < 3; i++) {
         int off = (i + 1) * 2;
         shapes[i * 2] = Block.box(off, 0.0, off, 16 + off, 4.0, 16 + off);
         shapes[i * 2 + 1] = Block.box(-off, 0.0, -off, 16 - off, 4.0, 16 - off);
      }

      shape = Shapes.or(shape, shapes);
      int off = 16;
      shape = Shapes.join(shape, Block.box(off, 0.0, off, 16 + off, 4.0, 16 + off), BooleanOp.ONLY_FIRST);
      shape = Shapes.join(shape, Block.box(-off, 0.0, -off, 16 - off, 4.0, 16 - off), BooleanOp.ONLY_FIRST);
      int var10 = 4;
      shape = Shapes.or(shape, Block.box(var10, 0.0, var10, 16 + var10, 4.0, 16 + var10));
      shape = Shapes.or(shape, Block.box(-var10, 0.0, -var10, 16 - var10, 4.0, 16 - var10));
      return shape.optimize();
   }

   public static VoxelShape boiler(double offset) {
      VoxelShape shape = Shapes.empty();

      for (double i = 0.0; i < 10.0; i++) {
         shape = Shapes.or(shape, Block.box(0.0, -8.0 + offset + i, 1.0 - i, 16.0, 24.0 + offset - i, 15.0 + i));
      }

      return shape.optimize();
   }

   private static Builder shape(VoxelShape shape) {
      return new Builder(shape);
   }

   public static Builder shape(double x1, double y1, double z1, double x2, double y2, double z2) {
      return shape(cuboid(x1, y1, z1, x2, y2, z2));
   }

   private static VoxelShape cuboid(double x1, double y1, double z1, double x2, double y2, double z2) {
      return Block.box(x1, y1, z1, x2, y2, z2);
   }
}
