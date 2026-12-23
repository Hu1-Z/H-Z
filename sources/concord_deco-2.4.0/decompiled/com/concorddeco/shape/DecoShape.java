package com.concorddeco.shape;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class DecoShape {
   public static final int MIN_PENETRATION = 6;
   private static final double INF = Double.POSITIVE_INFINITY;
   private final List<AABB> boxes;
   private final AABB bounds;
   private final AABB extent;
   private final Vec3i min;
   private final Vec3i max;
   private final List<Vec3i> cells;
   private final VoxelShape[][] shapes;

   private DecoShape(List<AABB> boxes, AABB extent) {
      this(boxes, extent, null);
   }

   private DecoShape(List<AABB> boxes, AABB extent, @Nullable DecoShape layout) {
      this.boxes = List.copyOf(boxes);
      this.bounds = this.boxes.stream().reduce(AABB::minmax).orElseThrow();
      this.extent = extent;
      if (layout != null) {
         this.min = layout.min;
         this.max = layout.max;
         this.cells = layout.cells;
         this.shapes = this.buildShapes();
      } else {
         int[] lo = new int[]{0, 0, 0};
         int[] hi = new int[]{0, 0, 0};

         for (AABB box : this.boxes) {
            for (int axis = 0; axis < 3; axis++) {
               lo[axis] = Math.min(lo[axis], reach(min(box, axis), -1));
               hi[axis] = Math.max(hi[axis], reach(max(box, axis), 1));
            }
         }

         this.min = new Vec3i(lo[0], lo[1], lo[2]);
         this.max = new Vec3i(hi[0], hi[1], hi[2]);
         List<Vec3i> list = new ArrayList<>();
         list.add(Vec3i.ZERO);

         for (int x = lo[0]; x <= hi[0]; x++) {
            for (int y = lo[1]; y <= hi[1]; y++) {
               for (int z = lo[2]; z <= hi[2]; z++) {
                  if (x != 0 || y != 0 || z != 0) {
                     list.add(new Vec3i(x, y, z));
                  }
               }
            }
         }

         this.cells = List.copyOf(list);
         this.shapes = this.buildShapes();
      }
   }

   private VoxelShape[][] buildShapes() {
      VoxelShape[][] shapes = new VoxelShape[4][this.cells.size()];

      for (int turns = 0; turns < 4; turns++) {
         for (int cell = 0; cell < this.cells.size(); cell++) {
            shapes[turns][cell] = this.buildShape(turns, cell);
         }
      }

      return shapes;
   }

   public DecoShape withCellsOf(DecoShape layout) {
      return new DecoShape(this.boxes, this.extent, layout);
   }

   public DecoShape with(List<AABB> pixels) {
      List<AABB> all = new ArrayList<>(this.boxes);
      all.addAll(pixels);
      return ofBoxes(all);
   }

   public static DecoShape ofBoxes(List<AABB> pixels) {
      return new DecoShape(pixels, pixels.stream().reduce(AABB::minmax).orElseThrow());
   }

   public static DecoShape ofGeoModel(String path, Set<String> only, Set<String> without) {
      return ofGeoModel(path, only, without, Map.of());
   }

   public static DecoShape ofGeoModel(String path, Set<String> only, Set<String> without, Map<String, Vector3f> turned) {
      return fromElements(ModelVoxelizer.geoModel(path, only, without, turned));
   }

   public static DecoShape ofBlockModel(String path) {
      return of(List.of(new DecoShape.Part(path, false, Vec3i.ZERO, 0)));
   }

   public static DecoShape ofGeoModel(String path) {
      return of(List.of(new DecoShape.Part(path, true, Vec3i.ZERO, 0)));
   }

   public static DecoShape of(List<DecoShape.Part> parts) {
      return of(parts, 0.0F);
   }

   public static DecoShape of(List<DecoShape.Part> parts, float yaw) {
      List<ModelVoxelizer.Element> elements = new ArrayList<>();
      Matrix4f turn = new Matrix4f().translate(8.0F, 0.0F, 8.0F).rotateY((float)Math.toRadians(-yaw)).translate(-8.0F, 0.0F, -8.0F);

      for (DecoShape.Part part : parts) {
         Matrix4f place = new Matrix4f(turn)
            .translate(part.cell().getX() * 16.0F, part.cell().getY() * 16.0F, part.cell().getZ() * 16.0F)
            .translate(8.0F, 0.0F, 8.0F)
            .rotateY((float)Math.toRadians(-90.0 * part.quarterTurns()))
            .translate(-8.0F, 0.0F, -8.0F);

         for (ModelVoxelizer.Element element : part.geo() ? ModelVoxelizer.geoModel(part.path()) : ModelVoxelizer.blockModel(part.path())) {
            elements.add(new ModelVoxelizer.Element(element.from(), element.to(), new Matrix4f(place).mul(element.toModel())));
         }
      }

      return fromElements(elements);
   }

   private static DecoShape fromElements(List<ModelVoxelizer.Element> elements) {
      VoxelSet voxels = ModelVoxelizer.voxelize(elements);
      List<AABB> boxes = voxels.isEmpty() ? List.of(new AABB(0.0, 0.0, 0.0, 16.0, 16.0, 16.0)) : voxels.toBoxes();
      return new DecoShape(boxes, elements.isEmpty() ? boxes.get(0) : extentOf(elements));
   }

   private static AABB extentOf(List<ModelVoxelizer.Element> elements) {
      float[] lo = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
      float[] hi = new float[]{-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
      Vector3f corner = new Vector3f();

      for (ModelVoxelizer.Element element : elements) {
         for (int i = 0; i < 8; i++) {
            corner.set(
               (i & 1) == 0 ? element.from().x() : element.to().x(),
               (i & 2) == 0 ? element.from().y() : element.to().y(),
               (i & 4) == 0 ? element.from().z() : element.to().z()
            );
            element.toModel().transformPosition(corner);

            for (int axis = 0; axis < 3; axis++) {
               lo[axis] = Math.min(lo[axis], corner.get(axis));
               hi[axis] = Math.max(hi[axis], corner.get(axis));
            }
         }
      }

      return new AABB(lo[0], lo[1], lo[2], hi[0], hi[1], hi[2]);
   }

   public int cellCount() {
      return this.cells.size();
   }

   public List<Vec3i> cells() {
      return this.cells;
   }

   public int cellIndex(Vec3i cell) {
      return this.cells.indexOf(cell);
   }

   public BlockPos offset(Direction facing, int cell) {
      Vec3i c = this.cells.get(cell);
      int x = c.getX();
      int z = c.getZ();

      for (int i = 0; i < turns(facing); i++) {
         int nx = -z;
         z = x;
         x = nx;
      }

      return new BlockPos(x, c.getY(), z);
   }

   public VoxelShape shape(Direction facing, int cell) {
      return this.shapes[turns(facing)][cell];
   }

   public AABB region(Direction facing, int cell) {
      AABB local = this.localRegion(cell);
      return scale(rotate(local, turns(facing)), 0.0625);
   }

   public AABB bounds(Direction facing) {
      return scale(rotate(this.bounds, turns(facing)), 0.0625);
   }

   public static Vec3 point(double x, double y, double z, Direction facing) {
      AABB turned = scale(rotate(new AABB(x, y, z, x, y, z), turns(facing)), 0.0625);
      return new Vec3(turned.minX, turned.minY, turned.minZ);
   }

   public List<AABB> boxes(Direction facing) {
      return this.boxes.stream().map(box -> scale(rotate(box, turns(facing)), 0.0625)).toList();
   }

   public AABB extent(Direction facing) {
      return scale(rotate(this.extent, turns(facing)), 0.0625);
   }

   private VoxelShape buildShape(int turns, int cell) {
      AABB region = this.localRegion(cell);
      Vec3i c = this.cells.get(cell);
      VoxelShape shape = Shapes.empty();

      for (AABB box : this.boxes) {
         AABB moved = box.move(-c.getX() * 16.0, -c.getY() * 16.0, -c.getZ() * 16.0);
         if (moved.intersects(region)) {
            AABB clipped = scale(rotate(moved.intersect(region), turns), 0.0625);
            shape = Shapes.joinUnoptimized(shape, Shapes.create(clipped), BooleanOp.OR);
         }
      }

      return shape.optimize();
   }

   private AABB localRegion(int cell) {
      Vec3i c = this.cells.get(cell);
      return new AABB(
         c.getX() == this.min.getX() ? Double.NEGATIVE_INFINITY : 0.0,
         c.getY() == this.min.getY() ? Double.NEGATIVE_INFINITY : 0.0,
         c.getZ() == this.min.getZ() ? Double.NEGATIVE_INFINITY : 0.0,
         c.getX() == this.max.getX() ? Double.POSITIVE_INFINITY : 16.0,
         c.getY() == this.max.getY() ? Double.POSITIVE_INFINITY : 16.0,
         c.getZ() == this.max.getZ() ? Double.POSITIVE_INFINITY : 16.0
      );
   }

   private static int reach(double edge, int direction) {
      if (direction > 0) {
         int cell = (int)Math.floor((edge - 6.0) / 16.0);
         return Math.max(cell, 0);
      } else {
         int cell = (int)Math.ceil((edge + 6.0) / 16.0) - 1;
         return Math.min(cell, 0);
      }
   }

   private static int turns(Direction facing) {
      return (facing.get2DDataValue() + 2) % 4;
   }

   private static AABB rotate(AABB box, int turns) {
      AABB result = box;

      for (int i = 0; i < turns; i++) {
         result = new AABB(16.0 - result.maxZ, result.minY, result.minX, 16.0 - result.minZ, result.maxY, result.maxX);
      }

      return result;
   }

   private static AABB scale(AABB box, double factor) {
      return new AABB(box.minX * factor, box.minY * factor, box.minZ * factor, box.maxX * factor, box.maxY * factor, box.maxZ * factor);
   }

   private static double min(AABB box, int axis) {
      return axis == 0 ? box.minX : (axis == 1 ? box.minY : box.minZ);
   }

   private static double max(AABB box, int axis) {
      return axis == 0 ? box.maxX : (axis == 1 ? box.maxY : box.maxZ);
   }

   public record Part(String path, boolean geo, Vec3i cell, int quarterTurns) {
   }
}
