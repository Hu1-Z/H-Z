package fi.dy.masa.litematica.render.schematic.ao;

import fi.dy.masa.litematica.render.schematic.BlockModelRendererSchematic;
import it.unimi.dsi.fastutil.longs.Long2FloatLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntLinkedOpenHashMap;
import java.util.BitSet;
import net.minecraft.Util;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

public class AOProcessorModern extends AOProcessor {
   private static final Direction[] DIRECTIONS = Direction.values();

   @Override
   public void apply(BlockAndTintGetter world, BlockState state, BlockPos pos, Direction direction, float[] box, BitSet shapeState, boolean hasShade) {
      BlockPos blockPos = shapeState.get(0) ? pos.relative(direction) : pos;
      AOProcessorModern.ND neighborData = AOProcessorModern.ND.getData(direction);
      MutableBlockPos mutable = new MutableBlockPos();
      AOProcessorModern.BC brightnessCache = BlockModelRendererSchematic.CACHE.get();
      mutable.setWithOffset(blockPos, neighborData.faces[0]);
      BlockState blockState = world.getBlockState(mutable);
      int i = brightnessCache.getInt(blockState, world, mutable);
      float f = brightnessCache.getFloat(blockState, world, mutable);
      mutable.setWithOffset(blockPos, neighborData.faces[1]);
      BlockState blockState2 = world.getBlockState(mutable);
      int j = brightnessCache.getInt(blockState2, world, mutable);
      float g = brightnessCache.getFloat(blockState2, world, mutable);
      mutable.setWithOffset(blockPos, neighborData.faces[2]);
      BlockState blockState3 = world.getBlockState(mutable);
      int k = brightnessCache.getInt(blockState3, world, mutable);
      float h = brightnessCache.getFloat(blockState3, world, mutable);
      mutable.setWithOffset(blockPos, neighborData.faces[3]);
      BlockState blockState4 = world.getBlockState(mutable);
      int l = brightnessCache.getInt(blockState4, world, mutable);
      float m = brightnessCache.getFloat(blockState4, world, mutable);
      BlockState blockState5 = world.getBlockState(mutable.setWithOffset(blockPos, neighborData.faces[0]).move(direction));
      boolean bl2 = !blockState5.isViewBlocking(world, mutable) || blockState5.getLightBlock(world, mutable) == 0;
      BlockState blockState6 = world.getBlockState(mutable.setWithOffset(blockPos, neighborData.faces[1]).move(direction));
      boolean bl3 = !blockState6.isViewBlocking(world, mutable) || blockState6.getLightBlock(world, mutable) == 0;
      BlockState blockState7 = world.getBlockState(mutable.setWithOffset(blockPos, neighborData.faces[2]).move(direction));
      boolean bl4 = !blockState7.isViewBlocking(world, mutable) || blockState7.getLightBlock(world, mutable) == 0;
      BlockState blockState8 = world.getBlockState(mutable.setWithOffset(blockPos, neighborData.faces[3]).move(direction));
      boolean bl5 = !blockState8.isViewBlocking(world, mutable) || blockState8.getLightBlock(world, mutable) == 0;
      float n;
      int o;
      if (!bl4 && !bl2) {
         n = f;
         o = i;
      } else {
         mutable.setWithOffset(blockPos, neighborData.faces[0]).move(neighborData.faces[2]);
         BlockState blockState9 = world.getBlockState(mutable);
         n = brightnessCache.getFloat(blockState9, world, mutable);
         o = brightnessCache.getInt(blockState9, world, mutable);
      }

      float p;
      int q;
      if (!bl5 && !bl2) {
         p = f;
         q = i;
      } else {
         mutable.setWithOffset(blockPos, neighborData.faces[0]).move(neighborData.faces[3]);
         BlockState blockState9 = world.getBlockState(mutable);
         p = brightnessCache.getFloat(blockState9, world, mutable);
         q = brightnessCache.getInt(blockState9, world, mutable);
      }

      float r;
      int s;
      if (!bl4 && !bl3) {
         r = f;
         s = i;
      } else {
         mutable.setWithOffset(blockPos, neighborData.faces[1]).move(neighborData.faces[2]);
         BlockState blockState9 = world.getBlockState(mutable);
         r = brightnessCache.getFloat(blockState9, world, mutable);
         s = brightnessCache.getInt(blockState9, world, mutable);
      }

      float t;
      int u;
      if (!bl5 && !bl3) {
         t = f;
         u = i;
      } else {
         mutable.setWithOffset(blockPos, neighborData.faces[1]).move(neighborData.faces[3]);
         BlockState blockState9 = world.getBlockState(mutable);
         t = brightnessCache.getFloat(blockState9, world, mutable);
         u = brightnessCache.getInt(blockState9, world, mutable);
      }

      int v = brightnessCache.getInt(state, world, pos);
      mutable.setWithOffset(pos, direction);
      BlockState blockState10 = world.getBlockState(mutable);
      if (shapeState.get(0) || !blockState10.isSolidRender(world, mutable)) {
         v = brightnessCache.getInt(blockState10, world, mutable);
      }

      float w = shapeState.get(0)
         ? brightnessCache.getFloat(world.getBlockState(blockPos), world, blockPos)
         : brightnessCache.getFloat(world.getBlockState(pos), world, pos);
      AOProcessorModern.Tl translation = AOProcessorModern.Tl.getTranslations(direction);
      if (shapeState.get(1) && neighborData.nonCubicWeight) {
         float x = (m + f + p + w) * 0.25F;
         float y = (h + f + n + w) * 0.25F;
         float z = (h + g + r + w) * 0.25F;
         float aa = (m + g + t + w) * 0.25F;
         float ab = box[neighborData.neighbor1[0].shape] * box[neighborData.neighbor1[1].shape];
         float ac = box[neighborData.neighbor1[2].shape] * box[neighborData.neighbor1[3].shape];
         float ad = box[neighborData.neighbor1[4].shape] * box[neighborData.neighbor1[5].shape];
         float ae = box[neighborData.neighbor1[6].shape] * box[neighborData.neighbor1[7].shape];
         float af = box[neighborData.neighbor2[0].shape] * box[neighborData.neighbor2[1].shape];
         float ag = box[neighborData.neighbor2[2].shape] * box[neighborData.neighbor2[3].shape];
         float ah = box[neighborData.neighbor2[4].shape] * box[neighborData.neighbor2[5].shape];
         float ai = box[neighborData.neighbor2[6].shape] * box[neighborData.neighbor2[7].shape];
         float aj = box[neighborData.neighbor3[0].shape] * box[neighborData.neighbor3[1].shape];
         float ak = box[neighborData.neighbor3[2].shape] * box[neighborData.neighbor3[3].shape];
         float al = box[neighborData.neighbor3[4].shape] * box[neighborData.neighbor3[5].shape];
         float am = box[neighborData.neighbor3[6].shape] * box[neighborData.neighbor3[7].shape];
         float an = box[neighborData.neighbor4[0].shape] * box[neighborData.neighbor4[1].shape];
         float ao = box[neighborData.neighbor4[2].shape] * box[neighborData.neighbor4[3].shape];
         float ap = box[neighborData.neighbor4[4].shape] * box[neighborData.neighbor4[5].shape];
         float aq = box[neighborData.neighbor4[6].shape] * box[neighborData.neighbor4[7].shape];
         this.brightness[translation.firstCorner] = Math.clamp(x * ab + y * ac + z * ad + aa * ae, 0.0F, 1.0F);
         this.brightness[translation.secondCorner] = Math.clamp(x * af + y * ag + z * ah + aa * ai, 0.0F, 1.0F);
         this.brightness[translation.thirdCorner] = Math.clamp(x * aj + y * ak + z * al + aa * am, 0.0F, 1.0F);
         this.brightness[translation.fourthCorner] = Math.clamp(x * an + y * ao + z * ap + aa * aq, 0.0F, 1.0F);
         int ar = this.getAmbientOcclusionBrightness(l, i, q, v);
         int as = this.getAmbientOcclusionBrightness(k, i, o, v);
         int at = this.getAmbientOcclusionBrightness(k, j, s, v);
         int au = this.getAmbientOcclusionBrightness(l, j, u, v);
         this.light[translation.firstCorner] = this.getBrightness(ar, as, at, au, ab, ac, ad, ae);
         this.light[translation.secondCorner] = this.getBrightness(ar, as, at, au, af, ag, ah, ai);
         this.light[translation.thirdCorner] = this.getBrightness(ar, as, at, au, aj, ak, al, am);
         this.light[translation.fourthCorner] = this.getBrightness(ar, as, at, au, an, ao, ap, aq);
      } else {
         float x = (m + f + p + w) * 0.25F;
         float y = (h + f + n + w) * 0.25F;
         float z = (h + g + r + w) * 0.25F;
         float aa = (m + g + t + w) * 0.25F;
         this.light[translation.firstCorner] = this.getAmbientOcclusionBrightness(l, i, q, v);
         this.light[translation.secondCorner] = this.getAmbientOcclusionBrightness(k, i, o, v);
         this.light[translation.thirdCorner] = this.getAmbientOcclusionBrightness(k, j, s, v);
         this.light[translation.fourthCorner] = this.getAmbientOcclusionBrightness(l, j, u, v);
         this.brightness[translation.firstCorner] = x;
         this.brightness[translation.secondCorner] = y;
         this.brightness[translation.thirdCorner] = z;
         this.brightness[translation.fourthCorner] = aa;
      }

      float var73 = world.getShade(direction, hasShade);

      for (int av = 0; av < this.brightness.length; av++) {
         this.brightness[av] = this.brightness[av] * var73;
      }
   }

   private int getAmbientOcclusionBrightness(int i, int j, int k, int l) {
      if (i == 0) {
         i = l;
      }

      if (j == 0) {
         j = l;
      }

      if (k == 0) {
         k = l;
      }

      return i + j + k + l >> 2 & 16711935;
   }

   private int getBrightness(int i, int j, int k, int l, float f, float g, float h, float m) {
      int n = (int)((i >> 16 & 0xFF) * f + (j >> 16 & 0xFF) * g + (k >> 16 & 0xFF) * h + (l >> 16 & 0xFF) * m) & 0xFF;
      int o = (int)((i & 0xFF) * f + (j & 0xFF) * g + (k & 0xFF) * h + (l & 0xFF) * m) & 0xFF;
      return n << 16 | o;
   }

   public static class BC {
      private boolean enabled;
      private final Long2IntLinkedOpenHashMap intCache = (Long2IntLinkedOpenHashMap)Util.make(() -> {
         Long2IntLinkedOpenHashMap long2IntLinkedOpenHashMap = new Long2IntLinkedOpenHashMap(100, 0.25F) {
            protected void rehash(int newN) {
            }
         };
         long2IntLinkedOpenHashMap.defaultReturnValue(Integer.MAX_VALUE);
         return long2IntLinkedOpenHashMap;
      });
      private final Long2FloatLinkedOpenHashMap floatCache = (Long2FloatLinkedOpenHashMap)Util.make(() -> {
         Long2FloatLinkedOpenHashMap long2FloatLinkedOpenHashMap = new Long2FloatLinkedOpenHashMap(100, 0.25F) {
            protected void rehash(int newN) {
            }
         };
         long2FloatLinkedOpenHashMap.defaultReturnValue(Float.NaN);
         return long2FloatLinkedOpenHashMap;
      });

      public void enable() {
         this.enabled = true;
      }

      public void disable() {
         this.enabled = false;
         this.intCache.clear();
         this.floatCache.clear();
      }

      public int getInt(BlockState state, BlockAndTintGetter world, BlockPos pos) {
         long l = pos.asLong();
         if (this.enabled) {
            int i = this.intCache.get(l);
            if (i != Integer.MAX_VALUE) {
               return i;
            }
         }

         int i = LevelRenderer.getLightColor(world, state, pos);
         if (this.enabled) {
            if (this.intCache.size() == 100) {
               this.intCache.removeFirstInt();
            }

            this.intCache.put(l, i);
         }

         return i;
      }

      public float getFloat(BlockState state, BlockAndTintGetter blockView, BlockPos pos) {
         long l = pos.asLong();
         if (this.enabled) {
            float f = this.floatCache.get(l);
            if (!Float.isNaN(f)) {
               return f;
            }
         }

         float f = state.getShadeBrightness(blockView, pos);
         if (this.enabled) {
            if (this.floatCache.size() == 100) {
               this.floatCache.removeFirstFloat();
            }

            this.floatCache.put(l, f);
         }

         return f;
      }
   }

   protected enum ND {
      DOWN(
         new Direction[]{Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH},
         0.5F,
         true,
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.FLIP_WEST,
            AOProcessorModern.NO.SOUTH,
            AOProcessorModern.NO.FLIP_WEST,
            AOProcessorModern.NO.FLIP_SOUTH,
            AOProcessorModern.NO.WEST,
            AOProcessorModern.NO.FLIP_SOUTH,
            AOProcessorModern.NO.WEST,
            AOProcessorModern.NO.SOUTH
         },
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.FLIP_WEST,
            AOProcessorModern.NO.NORTH,
            AOProcessorModern.NO.FLIP_WEST,
            AOProcessorModern.NO.FLIP_NORTH,
            AOProcessorModern.NO.WEST,
            AOProcessorModern.NO.FLIP_NORTH,
            AOProcessorModern.NO.WEST,
            AOProcessorModern.NO.NORTH
         },
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.FLIP_EAST,
            AOProcessorModern.NO.NORTH,
            AOProcessorModern.NO.FLIP_EAST,
            AOProcessorModern.NO.FLIP_NORTH,
            AOProcessorModern.NO.EAST,
            AOProcessorModern.NO.FLIP_NORTH,
            AOProcessorModern.NO.EAST,
            AOProcessorModern.NO.NORTH
         },
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.FLIP_EAST,
            AOProcessorModern.NO.SOUTH,
            AOProcessorModern.NO.FLIP_EAST,
            AOProcessorModern.NO.FLIP_SOUTH,
            AOProcessorModern.NO.EAST,
            AOProcessorModern.NO.FLIP_SOUTH,
            AOProcessorModern.NO.EAST,
            AOProcessorModern.NO.SOUTH
         }
      ),
      UP(
         new Direction[]{Direction.EAST, Direction.WEST, Direction.NORTH, Direction.SOUTH},
         1.0F,
         true,
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.EAST,
            AOProcessorModern.NO.SOUTH,
            AOProcessorModern.NO.EAST,
            AOProcessorModern.NO.FLIP_SOUTH,
            AOProcessorModern.NO.FLIP_EAST,
            AOProcessorModern.NO.FLIP_SOUTH,
            AOProcessorModern.NO.FLIP_EAST,
            AOProcessorModern.NO.SOUTH
         },
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.EAST,
            AOProcessorModern.NO.NORTH,
            AOProcessorModern.NO.EAST,
            AOProcessorModern.NO.FLIP_NORTH,
            AOProcessorModern.NO.FLIP_EAST,
            AOProcessorModern.NO.FLIP_NORTH,
            AOProcessorModern.NO.FLIP_EAST,
            AOProcessorModern.NO.NORTH
         },
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.WEST,
            AOProcessorModern.NO.NORTH,
            AOProcessorModern.NO.WEST,
            AOProcessorModern.NO.FLIP_NORTH,
            AOProcessorModern.NO.FLIP_WEST,
            AOProcessorModern.NO.FLIP_NORTH,
            AOProcessorModern.NO.FLIP_WEST,
            AOProcessorModern.NO.NORTH
         },
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.WEST,
            AOProcessorModern.NO.SOUTH,
            AOProcessorModern.NO.WEST,
            AOProcessorModern.NO.FLIP_SOUTH,
            AOProcessorModern.NO.FLIP_WEST,
            AOProcessorModern.NO.FLIP_SOUTH,
            AOProcessorModern.NO.FLIP_WEST,
            AOProcessorModern.NO.SOUTH
         }
      ),
      NORTH(
         new Direction[]{Direction.UP, Direction.DOWN, Direction.EAST, Direction.WEST},
         0.8F,
         true,
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.UP,
            AOProcessorModern.NO.FLIP_WEST,
            AOProcessorModern.NO.UP,
            AOProcessorModern.NO.WEST,
            AOProcessorModern.NO.FLIP_UP,
            AOProcessorModern.NO.WEST,
            AOProcessorModern.NO.FLIP_UP,
            AOProcessorModern.NO.FLIP_WEST
         },
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.UP,
            AOProcessorModern.NO.FLIP_EAST,
            AOProcessorModern.NO.UP,
            AOProcessorModern.NO.EAST,
            AOProcessorModern.NO.FLIP_UP,
            AOProcessorModern.NO.EAST,
            AOProcessorModern.NO.FLIP_UP,
            AOProcessorModern.NO.FLIP_EAST
         },
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.DOWN,
            AOProcessorModern.NO.FLIP_EAST,
            AOProcessorModern.NO.DOWN,
            AOProcessorModern.NO.EAST,
            AOProcessorModern.NO.FLIP_DOWN,
            AOProcessorModern.NO.EAST,
            AOProcessorModern.NO.FLIP_DOWN,
            AOProcessorModern.NO.FLIP_EAST
         },
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.DOWN,
            AOProcessorModern.NO.FLIP_WEST,
            AOProcessorModern.NO.DOWN,
            AOProcessorModern.NO.WEST,
            AOProcessorModern.NO.FLIP_DOWN,
            AOProcessorModern.NO.WEST,
            AOProcessorModern.NO.FLIP_DOWN,
            AOProcessorModern.NO.FLIP_WEST
         }
      ),
      SOUTH(
         new Direction[]{Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP},
         0.8F,
         true,
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.UP,
            AOProcessorModern.NO.FLIP_WEST,
            AOProcessorModern.NO.FLIP_UP,
            AOProcessorModern.NO.FLIP_WEST,
            AOProcessorModern.NO.FLIP_UP,
            AOProcessorModern.NO.WEST,
            AOProcessorModern.NO.UP,
            AOProcessorModern.NO.WEST
         },
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.DOWN,
            AOProcessorModern.NO.FLIP_WEST,
            AOProcessorModern.NO.FLIP_DOWN,
            AOProcessorModern.NO.FLIP_WEST,
            AOProcessorModern.NO.FLIP_DOWN,
            AOProcessorModern.NO.WEST,
            AOProcessorModern.NO.DOWN,
            AOProcessorModern.NO.WEST
         },
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.DOWN,
            AOProcessorModern.NO.FLIP_EAST,
            AOProcessorModern.NO.FLIP_DOWN,
            AOProcessorModern.NO.FLIP_EAST,
            AOProcessorModern.NO.FLIP_DOWN,
            AOProcessorModern.NO.EAST,
            AOProcessorModern.NO.DOWN,
            AOProcessorModern.NO.EAST
         },
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.UP,
            AOProcessorModern.NO.FLIP_EAST,
            AOProcessorModern.NO.FLIP_UP,
            AOProcessorModern.NO.FLIP_EAST,
            AOProcessorModern.NO.FLIP_UP,
            AOProcessorModern.NO.EAST,
            AOProcessorModern.NO.UP,
            AOProcessorModern.NO.EAST
         }
      ),
      WEST(
         new Direction[]{Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH},
         0.6F,
         true,
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.UP,
            AOProcessorModern.NO.SOUTH,
            AOProcessorModern.NO.UP,
            AOProcessorModern.NO.FLIP_SOUTH,
            AOProcessorModern.NO.FLIP_UP,
            AOProcessorModern.NO.FLIP_SOUTH,
            AOProcessorModern.NO.FLIP_UP,
            AOProcessorModern.NO.SOUTH
         },
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.UP,
            AOProcessorModern.NO.NORTH,
            AOProcessorModern.NO.UP,
            AOProcessorModern.NO.FLIP_NORTH,
            AOProcessorModern.NO.FLIP_UP,
            AOProcessorModern.NO.FLIP_NORTH,
            AOProcessorModern.NO.FLIP_UP,
            AOProcessorModern.NO.NORTH
         },
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.DOWN,
            AOProcessorModern.NO.NORTH,
            AOProcessorModern.NO.DOWN,
            AOProcessorModern.NO.FLIP_NORTH,
            AOProcessorModern.NO.FLIP_DOWN,
            AOProcessorModern.NO.FLIP_NORTH,
            AOProcessorModern.NO.FLIP_DOWN,
            AOProcessorModern.NO.NORTH
         },
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.DOWN,
            AOProcessorModern.NO.SOUTH,
            AOProcessorModern.NO.DOWN,
            AOProcessorModern.NO.FLIP_SOUTH,
            AOProcessorModern.NO.FLIP_DOWN,
            AOProcessorModern.NO.FLIP_SOUTH,
            AOProcessorModern.NO.FLIP_DOWN,
            AOProcessorModern.NO.SOUTH
         }
      ),
      EAST(
         new Direction[]{Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH},
         0.6F,
         true,
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.FLIP_DOWN,
            AOProcessorModern.NO.SOUTH,
            AOProcessorModern.NO.FLIP_DOWN,
            AOProcessorModern.NO.FLIP_SOUTH,
            AOProcessorModern.NO.DOWN,
            AOProcessorModern.NO.FLIP_SOUTH,
            AOProcessorModern.NO.DOWN,
            AOProcessorModern.NO.SOUTH
         },
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.FLIP_DOWN,
            AOProcessorModern.NO.NORTH,
            AOProcessorModern.NO.FLIP_DOWN,
            AOProcessorModern.NO.FLIP_NORTH,
            AOProcessorModern.NO.DOWN,
            AOProcessorModern.NO.FLIP_NORTH,
            AOProcessorModern.NO.DOWN,
            AOProcessorModern.NO.NORTH
         },
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.FLIP_UP,
            AOProcessorModern.NO.NORTH,
            AOProcessorModern.NO.FLIP_UP,
            AOProcessorModern.NO.FLIP_NORTH,
            AOProcessorModern.NO.UP,
            AOProcessorModern.NO.FLIP_NORTH,
            AOProcessorModern.NO.UP,
            AOProcessorModern.NO.NORTH
         },
         new AOProcessorModern.NO[]{
            AOProcessorModern.NO.FLIP_UP,
            AOProcessorModern.NO.SOUTH,
            AOProcessorModern.NO.FLIP_UP,
            AOProcessorModern.NO.FLIP_SOUTH,
            AOProcessorModern.NO.UP,
            AOProcessorModern.NO.FLIP_SOUTH,
            AOProcessorModern.NO.UP,
            AOProcessorModern.NO.SOUTH
         }
      );

      final Direction[] faces;
      final boolean nonCubicWeight;
      final AOProcessorModern.NO[] neighbor1;
      final AOProcessorModern.NO[] neighbor2;
      final AOProcessorModern.NO[] neighbor3;
      final AOProcessorModern.NO[] neighbor4;
      private static final AOProcessorModern.ND[] VALUES = (AOProcessorModern.ND[])Util.make(new AOProcessorModern.ND[6], values -> {
         values[Direction.DOWN.get3DDataValue()] = DOWN;
         values[Direction.UP.get3DDataValue()] = UP;
         values[Direction.NORTH.get3DDataValue()] = NORTH;
         values[Direction.SOUTH.get3DDataValue()] = SOUTH;
         values[Direction.WEST.get3DDataValue()] = WEST;
         values[Direction.EAST.get3DDataValue()] = EAST;
      });

      ND(
         final Direction[] faces,
         final float f,
         final boolean nonCubicWeight,
         final AOProcessorModern.NO[] neighbor1,
         final AOProcessorModern.NO[] neighbor2,
         final AOProcessorModern.NO[] neighbor3,
         final AOProcessorModern.NO[] neighbor4
      ) {
         this.faces = faces;
         this.nonCubicWeight = nonCubicWeight;
         this.neighbor1 = neighbor1;
         this.neighbor2 = neighbor2;
         this.neighbor3 = neighbor3;
         this.neighbor4 = neighbor4;
      }

      public static AOProcessorModern.ND getData(Direction direction) {
         return VALUES[direction.get3DDataValue()];
      }
   }

   protected enum NO {
      DOWN(Direction.DOWN, false),
      UP(Direction.UP, false),
      NORTH(Direction.NORTH, false),
      SOUTH(Direction.SOUTH, false),
      WEST(Direction.WEST, false),
      EAST(Direction.EAST, false),
      FLIP_DOWN(Direction.DOWN, true),
      FLIP_UP(Direction.UP, true),
      FLIP_NORTH(Direction.NORTH, true),
      FLIP_SOUTH(Direction.SOUTH, true),
      FLIP_WEST(Direction.WEST, true),
      FLIP_EAST(Direction.EAST, true);

      final int shape;

      NO(final Direction direction, final boolean flip) {
         this.shape = direction.get3DDataValue() + (flip ? AOProcessorModern.DIRECTIONS.length : 0);
      }
   }

   private enum Tl {
      DOWN(0, 1, 2, 3),
      UP(2, 3, 0, 1),
      NORTH(3, 0, 1, 2),
      SOUTH(0, 1, 2, 3),
      WEST(3, 0, 1, 2),
      EAST(1, 2, 3, 0);

      final int firstCorner;
      final int secondCorner;
      final int thirdCorner;
      final int fourthCorner;
      private static final AOProcessorModern.Tl[] VALUES = (AOProcessorModern.Tl[])Util.make(new AOProcessorModern.Tl[6], values -> {
         values[Direction.DOWN.get3DDataValue()] = DOWN;
         values[Direction.UP.get3DDataValue()] = UP;
         values[Direction.NORTH.get3DDataValue()] = NORTH;
         values[Direction.SOUTH.get3DDataValue()] = SOUTH;
         values[Direction.WEST.get3DDataValue()] = WEST;
         values[Direction.EAST.get3DDataValue()] = EAST;
      });

      Tl(final int firstCorner, final int secondCorner, final int thirdCorner, final int fourthCorner) {
         this.firstCorner = firstCorner;
         this.secondCorner = secondCorner;
         this.thirdCorner = thirdCorner;
         this.fourthCorner = fourthCorner;
      }

      public static AOProcessorModern.Tl getTranslations(Direction direction) {
         return VALUES[direction.get3DDataValue()];
      }
   }
}
