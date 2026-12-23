package net.karto.mc2.mc2_interactivefoliage.gpu;

import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ByteOpenHashMap;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.karto.mc2.mc2_interactivefoliage.FoliageSettings;
import net.karto.mc2.mc2_interactivefoliage.WavingWhitelist;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

final class WindShelter {
   private static final int SKY_ROOF = 12;
   private static final int SKY_ENCLOSED = 6;
   private static final float ROOF_SHELTER = 0.5F;
   private static final float WALL_SHELTER = 0.5F;
   static final int SHADOW_PER_BLOCK = 1;
   static final int MAX_WALL_HEIGHT = 4;
   static final int REACH = 16;
   static final int MAX_CEILING_HEIGHT = 8;
   private static final int TALLEST_MASK = 7;
   private static final int SEALED_FLAG = 8;
   private static final float WALL_COVERAGE = 0.8F;
   private static final int FACE_CELLS = 16;
   private static final byte STOPS_WIND = 1;
   private static final byte COVERS = 2;
   private static final Reference2ByteOpenHashMap<BlockState> COVERAGE = new Reference2ByteOpenHashMap();
   private static final byte SOLID_ALONG_X = 1;
   private static final byte SOLID_ALONG_Z = 2;
   private static final Reference2ByteOpenHashMap<BlockState> SIDES = new Reference2ByteOpenHashMap();
   private static List<String> windWallIds = List.of();
   private static Set<Block> windWalls = Set.of();
   private final ClientLevel level;
   private final boolean field;
   private final int firstX;
   private final int width;
   private final Long2ObjectOpenHashMap<byte[]> rows = new Long2ObjectOpenHashMap();
   private final Long2FloatOpenHashMap corners = new Long2FloatOpenHashMap();
   private final MutableBlockPos cursor = new MutableBlockPos();

   WindShelter(ClientLevel level, BlockPos sectionOrigin) {
      this(level, sectionOrigin, false);
   }

   WindShelter(ClientLevel level, BlockPos sectionOrigin, boolean field) {
      this.level = level;
      this.field = field;
      this.firstX = sectionOrigin.getX() - (field ? 1 : 0);
      this.width = 16 + (field ? 2 : 0);
      refreshWindWalls();
   }

   float exposureAt(int x, int y, int z, int plantHeight) {
      this.cursor.set(x, y, z);
      int sky = this.level.getBrightness(LightLayer.SKY, this.cursor);
      boolean covered = this.isCovered(x, y, z);
      float bySky = sky >= 12 ? 0.5F * ease((15.0F - sky) / 3.0F) : 0.5F + 0.5F * ease((12 - sky) / 6.0F);
      float roof = Math.max(covered ? 0.5F : 0.0F, bySky);
      int wall = this.row(y, z)[x - this.firstX];
      boolean sheltered = (wall & 7) >= plantHeight || (wall & 8) != 0 && covered;
      float shelter = roof + (sheltered ? 0.5F : 0.0F);
      return 1.0F - Math.min(1.0F, shelter);
   }

   private static float ease(float t) {
      t = Mth.clamp(t, 0.0F, 1.0F);
      return t * t * (3.0F - 2.0F * t);
   }

   private byte[] row(int y, int z) {
      long key = (long)y << 32 | z & 4294967295L;
      byte[] row = (byte[])this.rows.get(key);
      if (row == null) {
         row = this.sweep(y, z);
         this.rows.put(key, row);
      }

      return row;
   }

   float cornerExposure(int x, int y, int z) {
      long key = BlockPos.asLong(x, y, z);
      if (this.corners.containsKey(key)) {
         return this.corners.get(key);
      }

      float sum = 0.0F;
      int counted = 0;

      for (int dy = -1; dy <= 0; dy++) {
         for (int dz = -1; dz <= 0; dz++) {
            for (int dx = -1; dx <= 0; dx++) {
               int bx = x + dx;
               int by = y + dy;
               int bz = z + dz;
               if (!this.stopsWind(bx, by, bz)) {
                  int wall = this.row(by, bz)[Mth.clamp(bx - this.firstX, 0, this.width - 1)];
                  boolean covered = this.isCovered(bx, by, bz);
                  boolean sheltered = (wall & 7) >= 1 || (wall & 8) != 0 && covered;
                  sum += 1.0F - Math.min(1.0F, (covered ? 0.5F : 0.0F) + (sheltered ? 0.5F : 0.0F));
                  counted++;
               }
            }
         }
      }

      float exposure = counted == 0 ? 1.0F : sum / counted;
      this.corners.put(key, exposure);
      return exposure;
   }

   private byte[] sweep(int y, int z) {
      byte[] row = new byte[this.width];
      int[] behind = new int[5];
      boolean[] sealed = new boolean[5];
      Arrays.fill(behind, 1073741823);

      for (int x = this.firstX + this.width - 1 + 16; x >= this.firstX; x--) {
         int height = this.wallHeight(x, y, z);
         if (height > 0) {
            behind[height] = 0;
            sealed[height] = this.sealedRun(x, y, z) >= this.ceilingHeight(x - 1, y, z);
         } else {
            boolean open = !this.isCovered(x, y, z);

            for (int h = 1; h <= 4; h++) {
               if (open || !sealed[h]) {
                  behind[h]++;
               }
            }

            if (x < this.firstX + this.width) {
               int entry = 0;

               for (int h = 4; h >= 1; h--) {
                  if (behind[h] <= h * 1) {
                     entry = Math.max(entry & 7, h) | entry & 8 | (sealed[h] ? 8 : 0);
                  }
               }

               row[x - this.firstX] = (byte)entry;
            }
         }
      }

      return row;
   }

   private boolean isCovered(int x, int y, int z) {
      return this.ceilingHeight(x, y + 1, z) != Integer.MAX_VALUE;
   }

   private int ceilingHeight(int x, int y, int z) {
      int surface = this.level.getHeight(Types.WORLD_SURFACE, x, z);

      for (int up = 0; up <= 8 && y + up < surface; up++) {
         if (this.covers(x, y + up, z)) {
            return up;
         }
      }

      return Integer.MAX_VALUE;
   }

   private int wallHeight(int x, int y, int z) {
      return this.wallRun(x, y, z, 4);
   }

   private int wallRun(int x, int y, int z, int limit) {
      int height = 0;

      while (height < limit && this.stopsWind(x, y + height, z)) {
         height++;
      }

      return height;
   }

   private int sealedRun(int x, int y, int z) {
      int height = 0;

      while (height < 8 && (this.stopsWind(x, y + height, z) || this.covers(x, y + height, z))) {
         height++;
      }

      return height;
   }

   private boolean stopsWind(int x, int y, int z) {
      return (this.coverage(x, y, z) & 1) != 0;
   }

   private boolean covers(int x, int y, int z) {
      return (this.coverage(x, y, z) & 2) != 0;
   }

   private byte coverage(int x, int y, int z) {
      this.cursor.set(x, y, z);
      BlockState state = this.level.getBlockState(this.cursor);
      if (state.isAir()) {
         return 0;
      }

      if (this.field && WavingWhitelist.isLeaves(state.getBlock())) {
         return 0;
      }

      if (COVERAGE.containsKey(state)) {
         return COVERAGE.getByte(state);
      }

      byte found = state.getCollisionShape(this.level, this.cursor).isEmpty() ? 0 : measure(state, state.getShape(this.level, this.cursor));
      COVERAGE.put(state, found);
      return found;
   }

   static boolean isSolidSide(ClientLevel level, BlockPos pos, BlockState state, Axis axis) {
      byte sides;
      if (SIDES.containsKey(state)) {
         sides = SIDES.getByte(state);
      } else {
         sides = 0;
         if (!state.isAir() && !state.getCollisionShape(level, pos).isEmpty() && (!isOpenWork(state.getBlock()) || windWalls.contains(state.getBlock()))) {
            VoxelShape shape = state.getShape(level, pos);
            if (!shape.isEmpty()) {
               sides = (byte)((covered(shape, Axis.X) >= 0.8F ? 1 : 0) | (covered(shape, Axis.Z) >= 0.8F ? 2 : 0));
            }
         }

         SIDES.put(state, sides);
      }

      return (sides & (axis == Axis.X ? 1 : 2)) != 0;
   }

   private static byte measure(BlockState state, VoxelShape shape) {
      if (shape.isEmpty()) {
         return 0;
      }

      boolean eastFace = covered(shape, Axis.X) >= 0.8F;
      boolean topFace = covered(shape, Axis.Y) >= 0.8F;
      if (eastFace && isOpenWork(state.getBlock()) && !windWalls.contains(state.getBlock())) {
         eastFace = false;
      }

      return (byte)((eastFace ? 1 : 0) | (topFace ? 2 : 0));
   }

   private static boolean isOpenWork(Block block) {
      return !(block instanceof FenceBlock) && !(block instanceof FenceGateBlock)
         ? block instanceof IronBarsBlock && BuiltInRegistries.BLOCK.getKey(block).getPath().endsWith("bars")
         : true;
   }

   private static void refreshWindWalls() {
      List<String> ids = FoliageSettings.windWalls();
      if (!ids.equals(windWallIds)) {
         Set<Block> blocks = new HashSet<>();

         for (Block candidate : BuiltInRegistries.BLOCK) {
            if (ids.contains(BuiltInRegistries.BLOCK.getKey(candidate).toString())) {
               blocks.add(candidate);
            }
         }

         windWallIds = List.copyOf(ids);
         windWalls = blocks;
         COVERAGE.clear();
         SIDES.clear();
      }
   }

   private static float covered(VoxelShape shape, Axis axis) {
      boolean[] cells = new boolean[256];

      for (AABB box : shape.toAabbs()) {
         double minU = axis == Axis.X ? box.minY : box.minX;
         double maxU = axis == Axis.X ? box.maxY : box.maxX;
         double minV = axis == Axis.Z ? box.minY : box.minZ;
         double maxV = axis == Axis.Z ? box.maxY : box.maxZ;

         for (int u = cell(minU); u < cell(maxU); u++) {
            for (int v = cell(minV); v < cell(maxV); v++) {
               cells[u * 16 + v] = true;
            }
         }
      }

      int count = 0;

      for (boolean cell : cells) {
         if (cell) {
            count++;
         }
      }

      return (float)count / cells.length;
   }

   private static int cell(double coordinate) {
      return Mth.clamp((int)Math.round(coordinate * 16.0), 0, 16);
   }
}
