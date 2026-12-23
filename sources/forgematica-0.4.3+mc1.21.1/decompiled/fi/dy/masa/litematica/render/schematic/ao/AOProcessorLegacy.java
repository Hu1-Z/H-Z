package fi.dy.masa.litematica.render.schematic.ao;

import java.util.BitSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

public class AOProcessorLegacy extends AOProcessor {
   @Override
   public void apply(BlockAndTintGetter world, BlockState state, BlockPos pos, Direction direction, float[] box, BitSet shapeState, boolean hasShade) {
      AOProcessorLegacy.EnumNeighborInfo neighborInfo = AOProcessorLegacy.EnumNeighborInfo.getNeighbourInfo(direction);
      AOProcessorLegacy.VertexTranslations vertexTranslations = AOProcessorLegacy.VertexTranslations.getVertexTranslations(direction);
      int l1 = 15728880;
      int k1 = 15728880;
      int j1 = 15728880;
      int i3 = 15728880;
      int i1 = 15728880;
      int l = 15728880;
      int k = 15728880;
      int j = 15728880;
      int i = 15728880;
      float b1 = 1.0F;
      float b2 = 1.0F;
      float b3 = 1.0F;
      float b4 = 1.0F;
      if (shapeState.get(1) && neighborInfo.doNonCubicWeight) {
         float f13 = box[neighborInfo.vert0Weights[0].shape] * box[neighborInfo.vert0Weights[1].shape];
         float f14 = box[neighborInfo.vert0Weights[2].shape] * box[neighborInfo.vert0Weights[3].shape];
         float f15 = box[neighborInfo.vert0Weights[4].shape] * box[neighborInfo.vert0Weights[5].shape];
         float f16 = box[neighborInfo.vert0Weights[6].shape] * box[neighborInfo.vert0Weights[7].shape];
         float f17 = box[neighborInfo.vert1Weights[0].shape] * box[neighborInfo.vert1Weights[1].shape];
         float f18 = box[neighborInfo.vert1Weights[2].shape] * box[neighborInfo.vert1Weights[3].shape];
         float f19 = box[neighborInfo.vert1Weights[4].shape] * box[neighborInfo.vert1Weights[5].shape];
         float f20 = box[neighborInfo.vert1Weights[6].shape] * box[neighborInfo.vert1Weights[7].shape];
         float f21 = box[neighborInfo.vert2Weights[0].shape] * box[neighborInfo.vert2Weights[1].shape];
         float f22 = box[neighborInfo.vert2Weights[2].shape] * box[neighborInfo.vert2Weights[3].shape];
         float f23 = box[neighborInfo.vert2Weights[4].shape] * box[neighborInfo.vert2Weights[5].shape];
         float f24 = box[neighborInfo.vert2Weights[6].shape] * box[neighborInfo.vert2Weights[7].shape];
         float f25 = box[neighborInfo.vert3Weights[0].shape] * box[neighborInfo.vert3Weights[1].shape];
         float f26 = box[neighborInfo.vert3Weights[2].shape] * box[neighborInfo.vert3Weights[3].shape];
         float f27 = box[neighborInfo.vert3Weights[4].shape] * box[neighborInfo.vert3Weights[5].shape];
         float f28 = box[neighborInfo.vert3Weights[6].shape] * box[neighborInfo.vert3Weights[7].shape];
         this.brightness[vertexTranslations.vert0] = b1 * f13 + b2 * f14 + b3 * f15 + b4 * f16;
         this.brightness[vertexTranslations.vert1] = b1 * f17 + b2 * f18 + b3 * f19 + b4 * f20;
         this.brightness[vertexTranslations.vert2] = b1 * f21 + b2 * f22 + b3 * f23 + b4 * f24;
         this.brightness[vertexTranslations.vert3] = b1 * f25 + b2 * f26 + b3 * f27 + b4 * f28;
         int i2 = this.getAoBrightness(l, i, j1, i3);
         int j2 = this.getAoBrightness(k, i, i1, i3);
         int k2 = this.getAoBrightness(k, j, k1, i3);
         int l2 = this.getAoBrightness(l, j, l1, i3);
         this.light[vertexTranslations.vert0] = this.getVertexBrightness(i2, j2, k2, l2, f13, f14, f15, f16);
         this.light[vertexTranslations.vert1] = this.getVertexBrightness(i2, j2, k2, l2, f17, f18, f19, f20);
         this.light[vertexTranslations.vert2] = this.getVertexBrightness(i2, j2, k2, l2, f21, f22, f23, f24);
         this.light[vertexTranslations.vert3] = this.getVertexBrightness(i2, j2, k2, l2, f25, f26, f27, f28);
      } else {
         this.light[vertexTranslations.vert0] = this.getAoBrightness(l, i, j1, i3);
         this.light[vertexTranslations.vert1] = this.getAoBrightness(k, i, i1, i3);
         this.light[vertexTranslations.vert2] = this.getAoBrightness(k, j, k1, i3);
         this.light[vertexTranslations.vert3] = this.getAoBrightness(l, j, l1, i3);
         this.brightness[vertexTranslations.vert0] = b1;
         this.brightness[vertexTranslations.vert1] = b2;
         this.brightness[vertexTranslations.vert2] = b3;
         this.brightness[vertexTranslations.vert3] = b4;
      }

      float b = world.getShade(direction, hasShade);

      for (int index = 0; index < this.brightness.length; index++) {
         this.brightness[index] = this.brightness[index] * b;
      }
   }

   private int getAoBrightness(int br1, int br2, int br3, int br4) {
      if (br1 == 0) {
         br1 = br4;
      }

      if (br2 == 0) {
         br2 = br4;
      }

      if (br3 == 0) {
         br3 = br4;
      }

      return br1 + br2 + br3 + br4 >> 2 & 16711935;
   }

   private int getVertexBrightness(
      int p_178203_1_, int p_178203_2_, int p_178203_3_, int p_178203_4_, float p_178203_5_, float p_178203_6_, float p_178203_7_, float p_178203_8_
   ) {
      int i = (int)(
            (p_178203_1_ >> 16 & 0xFF) * p_178203_5_
               + (p_178203_2_ >> 16 & 0xFF) * p_178203_6_
               + (p_178203_3_ >> 16 & 0xFF) * p_178203_7_
               + (p_178203_4_ >> 16 & 0xFF) * p_178203_8_
         )
         & 0xFF;
      int j = (int)(
            (p_178203_1_ & 0xFF) * p_178203_5_ + (p_178203_2_ & 0xFF) * p_178203_6_ + (p_178203_3_ & 0xFF) * p_178203_7_ + (p_178203_4_ & 0xFF) * p_178203_8_
         )
         & 0xFF;
      return i << 16 | j;
   }

   public enum EnumNeighborInfo {
      DOWN(
         new Direction[]{Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH},
         0.5F,
         true,
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.FLIP_WEST,
            AOProcessorLegacy.Orientation.SOUTH,
            AOProcessorLegacy.Orientation.FLIP_WEST,
            AOProcessorLegacy.Orientation.FLIP_SOUTH,
            AOProcessorLegacy.Orientation.WEST,
            AOProcessorLegacy.Orientation.FLIP_SOUTH,
            AOProcessorLegacy.Orientation.WEST,
            AOProcessorLegacy.Orientation.SOUTH
         },
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.FLIP_WEST,
            AOProcessorLegacy.Orientation.NORTH,
            AOProcessorLegacy.Orientation.FLIP_WEST,
            AOProcessorLegacy.Orientation.FLIP_NORTH,
            AOProcessorLegacy.Orientation.WEST,
            AOProcessorLegacy.Orientation.FLIP_NORTH,
            AOProcessorLegacy.Orientation.WEST,
            AOProcessorLegacy.Orientation.NORTH
         },
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.FLIP_EAST,
            AOProcessorLegacy.Orientation.NORTH,
            AOProcessorLegacy.Orientation.FLIP_EAST,
            AOProcessorLegacy.Orientation.FLIP_NORTH,
            AOProcessorLegacy.Orientation.EAST,
            AOProcessorLegacy.Orientation.FLIP_NORTH,
            AOProcessorLegacy.Orientation.EAST,
            AOProcessorLegacy.Orientation.NORTH
         },
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.FLIP_EAST,
            AOProcessorLegacy.Orientation.SOUTH,
            AOProcessorLegacy.Orientation.FLIP_EAST,
            AOProcessorLegacy.Orientation.FLIP_SOUTH,
            AOProcessorLegacy.Orientation.EAST,
            AOProcessorLegacy.Orientation.FLIP_SOUTH,
            AOProcessorLegacy.Orientation.EAST,
            AOProcessorLegacy.Orientation.SOUTH
         }
      ),
      UP(
         new Direction[]{Direction.EAST, Direction.WEST, Direction.NORTH, Direction.SOUTH},
         1.0F,
         true,
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.EAST,
            AOProcessorLegacy.Orientation.SOUTH,
            AOProcessorLegacy.Orientation.EAST,
            AOProcessorLegacy.Orientation.FLIP_SOUTH,
            AOProcessorLegacy.Orientation.FLIP_EAST,
            AOProcessorLegacy.Orientation.FLIP_SOUTH,
            AOProcessorLegacy.Orientation.FLIP_EAST,
            AOProcessorLegacy.Orientation.SOUTH
         },
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.EAST,
            AOProcessorLegacy.Orientation.NORTH,
            AOProcessorLegacy.Orientation.EAST,
            AOProcessorLegacy.Orientation.FLIP_NORTH,
            AOProcessorLegacy.Orientation.FLIP_EAST,
            AOProcessorLegacy.Orientation.FLIP_NORTH,
            AOProcessorLegacy.Orientation.FLIP_EAST,
            AOProcessorLegacy.Orientation.NORTH
         },
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.WEST,
            AOProcessorLegacy.Orientation.NORTH,
            AOProcessorLegacy.Orientation.WEST,
            AOProcessorLegacy.Orientation.FLIP_NORTH,
            AOProcessorLegacy.Orientation.FLIP_WEST,
            AOProcessorLegacy.Orientation.FLIP_NORTH,
            AOProcessorLegacy.Orientation.FLIP_WEST,
            AOProcessorLegacy.Orientation.NORTH
         },
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.WEST,
            AOProcessorLegacy.Orientation.SOUTH,
            AOProcessorLegacy.Orientation.WEST,
            AOProcessorLegacy.Orientation.FLIP_SOUTH,
            AOProcessorLegacy.Orientation.FLIP_WEST,
            AOProcessorLegacy.Orientation.FLIP_SOUTH,
            AOProcessorLegacy.Orientation.FLIP_WEST,
            AOProcessorLegacy.Orientation.SOUTH
         }
      ),
      NORTH(
         new Direction[]{Direction.UP, Direction.DOWN, Direction.EAST, Direction.WEST},
         0.8F,
         true,
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.UP,
            AOProcessorLegacy.Orientation.FLIP_WEST,
            AOProcessorLegacy.Orientation.UP,
            AOProcessorLegacy.Orientation.WEST,
            AOProcessorLegacy.Orientation.FLIP_UP,
            AOProcessorLegacy.Orientation.WEST,
            AOProcessorLegacy.Orientation.FLIP_UP,
            AOProcessorLegacy.Orientation.FLIP_WEST
         },
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.UP,
            AOProcessorLegacy.Orientation.FLIP_EAST,
            AOProcessorLegacy.Orientation.UP,
            AOProcessorLegacy.Orientation.EAST,
            AOProcessorLegacy.Orientation.FLIP_UP,
            AOProcessorLegacy.Orientation.EAST,
            AOProcessorLegacy.Orientation.FLIP_UP,
            AOProcessorLegacy.Orientation.FLIP_EAST
         },
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.DOWN,
            AOProcessorLegacy.Orientation.FLIP_EAST,
            AOProcessorLegacy.Orientation.DOWN,
            AOProcessorLegacy.Orientation.EAST,
            AOProcessorLegacy.Orientation.FLIP_DOWN,
            AOProcessorLegacy.Orientation.EAST,
            AOProcessorLegacy.Orientation.FLIP_DOWN,
            AOProcessorLegacy.Orientation.FLIP_EAST
         },
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.DOWN,
            AOProcessorLegacy.Orientation.FLIP_WEST,
            AOProcessorLegacy.Orientation.DOWN,
            AOProcessorLegacy.Orientation.WEST,
            AOProcessorLegacy.Orientation.FLIP_DOWN,
            AOProcessorLegacy.Orientation.WEST,
            AOProcessorLegacy.Orientation.FLIP_DOWN,
            AOProcessorLegacy.Orientation.FLIP_WEST
         }
      ),
      SOUTH(
         new Direction[]{Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP},
         0.8F,
         true,
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.UP,
            AOProcessorLegacy.Orientation.FLIP_WEST,
            AOProcessorLegacy.Orientation.FLIP_UP,
            AOProcessorLegacy.Orientation.FLIP_WEST,
            AOProcessorLegacy.Orientation.FLIP_UP,
            AOProcessorLegacy.Orientation.WEST,
            AOProcessorLegacy.Orientation.UP,
            AOProcessorLegacy.Orientation.WEST
         },
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.DOWN,
            AOProcessorLegacy.Orientation.FLIP_WEST,
            AOProcessorLegacy.Orientation.FLIP_DOWN,
            AOProcessorLegacy.Orientation.FLIP_WEST,
            AOProcessorLegacy.Orientation.FLIP_DOWN,
            AOProcessorLegacy.Orientation.WEST,
            AOProcessorLegacy.Orientation.DOWN,
            AOProcessorLegacy.Orientation.WEST
         },
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.DOWN,
            AOProcessorLegacy.Orientation.FLIP_EAST,
            AOProcessorLegacy.Orientation.FLIP_DOWN,
            AOProcessorLegacy.Orientation.FLIP_EAST,
            AOProcessorLegacy.Orientation.FLIP_DOWN,
            AOProcessorLegacy.Orientation.EAST,
            AOProcessorLegacy.Orientation.DOWN,
            AOProcessorLegacy.Orientation.EAST
         },
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.UP,
            AOProcessorLegacy.Orientation.FLIP_EAST,
            AOProcessorLegacy.Orientation.FLIP_UP,
            AOProcessorLegacy.Orientation.FLIP_EAST,
            AOProcessorLegacy.Orientation.FLIP_UP,
            AOProcessorLegacy.Orientation.EAST,
            AOProcessorLegacy.Orientation.UP,
            AOProcessorLegacy.Orientation.EAST
         }
      ),
      WEST(
         new Direction[]{Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH},
         0.6F,
         true,
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.UP,
            AOProcessorLegacy.Orientation.SOUTH,
            AOProcessorLegacy.Orientation.UP,
            AOProcessorLegacy.Orientation.FLIP_SOUTH,
            AOProcessorLegacy.Orientation.FLIP_UP,
            AOProcessorLegacy.Orientation.FLIP_SOUTH,
            AOProcessorLegacy.Orientation.FLIP_UP,
            AOProcessorLegacy.Orientation.SOUTH
         },
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.UP,
            AOProcessorLegacy.Orientation.NORTH,
            AOProcessorLegacy.Orientation.UP,
            AOProcessorLegacy.Orientation.FLIP_NORTH,
            AOProcessorLegacy.Orientation.FLIP_UP,
            AOProcessorLegacy.Orientation.FLIP_NORTH,
            AOProcessorLegacy.Orientation.FLIP_UP,
            AOProcessorLegacy.Orientation.NORTH
         },
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.DOWN,
            AOProcessorLegacy.Orientation.NORTH,
            AOProcessorLegacy.Orientation.DOWN,
            AOProcessorLegacy.Orientation.FLIP_NORTH,
            AOProcessorLegacy.Orientation.FLIP_DOWN,
            AOProcessorLegacy.Orientation.FLIP_NORTH,
            AOProcessorLegacy.Orientation.FLIP_DOWN,
            AOProcessorLegacy.Orientation.NORTH
         },
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.DOWN,
            AOProcessorLegacy.Orientation.SOUTH,
            AOProcessorLegacy.Orientation.DOWN,
            AOProcessorLegacy.Orientation.FLIP_SOUTH,
            AOProcessorLegacy.Orientation.FLIP_DOWN,
            AOProcessorLegacy.Orientation.FLIP_SOUTH,
            AOProcessorLegacy.Orientation.FLIP_DOWN,
            AOProcessorLegacy.Orientation.SOUTH
         }
      ),
      EAST(
         new Direction[]{Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH},
         0.6F,
         true,
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.FLIP_DOWN,
            AOProcessorLegacy.Orientation.SOUTH,
            AOProcessorLegacy.Orientation.FLIP_DOWN,
            AOProcessorLegacy.Orientation.FLIP_SOUTH,
            AOProcessorLegacy.Orientation.DOWN,
            AOProcessorLegacy.Orientation.FLIP_SOUTH,
            AOProcessorLegacy.Orientation.DOWN,
            AOProcessorLegacy.Orientation.SOUTH
         },
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.FLIP_DOWN,
            AOProcessorLegacy.Orientation.NORTH,
            AOProcessorLegacy.Orientation.FLIP_DOWN,
            AOProcessorLegacy.Orientation.FLIP_NORTH,
            AOProcessorLegacy.Orientation.DOWN,
            AOProcessorLegacy.Orientation.FLIP_NORTH,
            AOProcessorLegacy.Orientation.DOWN,
            AOProcessorLegacy.Orientation.NORTH
         },
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.FLIP_UP,
            AOProcessorLegacy.Orientation.NORTH,
            AOProcessorLegacy.Orientation.FLIP_UP,
            AOProcessorLegacy.Orientation.FLIP_NORTH,
            AOProcessorLegacy.Orientation.UP,
            AOProcessorLegacy.Orientation.FLIP_NORTH,
            AOProcessorLegacy.Orientation.UP,
            AOProcessorLegacy.Orientation.NORTH
         },
         new AOProcessorLegacy.Orientation[]{
            AOProcessorLegacy.Orientation.FLIP_UP,
            AOProcessorLegacy.Orientation.SOUTH,
            AOProcessorLegacy.Orientation.FLIP_UP,
            AOProcessorLegacy.Orientation.FLIP_SOUTH,
            AOProcessorLegacy.Orientation.UP,
            AOProcessorLegacy.Orientation.FLIP_SOUTH,
            AOProcessorLegacy.Orientation.UP,
            AOProcessorLegacy.Orientation.SOUTH
         }
      );

      private final boolean doNonCubicWeight;
      private final AOProcessorLegacy.Orientation[] vert0Weights;
      private final AOProcessorLegacy.Orientation[] vert1Weights;
      private final AOProcessorLegacy.Orientation[] vert2Weights;
      private final AOProcessorLegacy.Orientation[] vert3Weights;
      private static final AOProcessorLegacy.EnumNeighborInfo[] VALUES = new AOProcessorLegacy.EnumNeighborInfo[6];

      EnumNeighborInfo(
         Direction[] p_i46236_3_,
         float p_i46236_4_,
         boolean p_i46236_5_,
         AOProcessorLegacy.Orientation[] p_i46236_6_,
         AOProcessorLegacy.Orientation[] p_i46236_7_,
         AOProcessorLegacy.Orientation[] p_i46236_8_,
         AOProcessorLegacy.Orientation[] p_i46236_9_
      ) {
         this.doNonCubicWeight = p_i46236_5_;
         this.vert0Weights = p_i46236_6_;
         this.vert1Weights = p_i46236_7_;
         this.vert2Weights = p_i46236_8_;
         this.vert3Weights = p_i46236_9_;
      }

      public static AOProcessorLegacy.EnumNeighborInfo getNeighbourInfo(Direction p_178273_0_) {
         return VALUES[p_178273_0_.get3DDataValue()];
      }

      static {
         VALUES[Direction.DOWN.get3DDataValue()] = DOWN;
         VALUES[Direction.UP.get3DDataValue()] = UP;
         VALUES[Direction.NORTH.get3DDataValue()] = NORTH;
         VALUES[Direction.SOUTH.get3DDataValue()] = SOUTH;
         VALUES[Direction.WEST.get3DDataValue()] = WEST;
         VALUES[Direction.EAST.get3DDataValue()] = EAST;
      }
   }

   public enum Orientation {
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

      private final int shape;

      Orientation(Direction p_i46233_3_, boolean p_i46233_4_) {
         this.shape = p_i46233_3_.get3DDataValue() + (p_i46233_4_ ? Direction.values().length : 0);
      }
   }

   enum VertexTranslations {
      DOWN(0, 1, 2, 3),
      UP(2, 3, 0, 1),
      NORTH(3, 0, 1, 2),
      SOUTH(0, 1, 2, 3),
      WEST(3, 0, 1, 2),
      EAST(1, 2, 3, 0);

      private final int vert0;
      private final int vert1;
      private final int vert2;
      private final int vert3;
      private static final AOProcessorLegacy.VertexTranslations[] VALUES = new AOProcessorLegacy.VertexTranslations[6];

      VertexTranslations(int p_i46234_3_, int p_i46234_4_, int p_i46234_5_, int p_i46234_6_) {
         this.vert0 = p_i46234_3_;
         this.vert1 = p_i46234_4_;
         this.vert2 = p_i46234_5_;
         this.vert3 = p_i46234_6_;
      }

      public static AOProcessorLegacy.VertexTranslations getVertexTranslations(Direction p_178184_0_) {
         return VALUES[p_178184_0_.get3DDataValue()];
      }

      static {
         VALUES[Direction.DOWN.get3DDataValue()] = DOWN;
         VALUES[Direction.UP.get3DDataValue()] = UP;
         VALUES[Direction.NORTH.get3DDataValue()] = NORTH;
         VALUES[Direction.SOUTH.get3DDataValue()] = SOUTH;
         VALUES[Direction.WEST.get3DDataValue()] = WEST;
         VALUES[Direction.EAST.get3DDataValue()] = EAST;
      }
   }
}
