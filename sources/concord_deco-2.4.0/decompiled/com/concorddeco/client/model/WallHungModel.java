package com.concorddeco.client.model;

import com.concorddeco.block.DecoStructureBlock;
import com.concorddeco.client.dugout.DugoutClient;
import com.concorddeco.clutter.Cavity;
import com.concorddeco.dugout.DugoutLayout;
import com.concorddeco.dugout.Lining;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.core.Direction.Plane;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

public class WallHungModel extends BakedModelWrapper<BakedModel> {
   private static final double FLAT = 0.1875;
   private static final int STRIDE = 8;
   private static final ModelProperty<Vec3> SHIFT = new ModelProperty();
   private final DecoStructureBlock block;
   private final Direction wall;
   private final double distance;

   private WallHungModel(BakedModel model, DecoStructureBlock block, Direction wall, double distance) {
      super(model);
      this.block = block;
      this.wall = wall;
      this.distance = distance;
   }

   @Nullable
   public static BakedModel wrap(BakedModel model, DecoStructureBlock block, BlockState state) {
      RandomSource random = RandomSource.create(42L);
      double[] min = new double[]{Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
      double[] max = new double[]{-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
      boolean any = false;
      List<Direction> sides = new ArrayList<>(List.of(Direction.values()));
      sides.add(null);

      for (Direction side : sides) {
         for (BakedQuad quad : model.getQuads(state, side, random, ModelData.EMPTY, null)) {
            int[] vertices = quad.getVertices();

            for (int v = 0; v < 4; v++) {
               for (int axis = 0; axis < 3; axis++) {
                  double value = Float.intBitsToFloat(vertices[v * 8 + axis]);
                  min[axis] = Math.min(min[axis], value);
                  max[axis] = Math.max(max[axis], value);
               }

               any = true;
            }
         }
      }

      if (!any) {
         return null;
      }

      Direction best = null;
      double bestFar = 0.1876;
      double near = 0.0;

      for (Direction wall : Plane.HORIZONTAL) {
         int axis = wall.getAxis() == Axis.X ? 0 : 2;
         boolean positive = wall.getAxisDirection() == AxisDirection.POSITIVE;
         double far = positive ? 1.0 - min[axis] : max[axis];
         if (far <= bestFar) {
            best = wall;
            bestFar = far;
            near = positive ? 1.0 - max[axis] : min[axis];
         }
      }

      return best == null ? null : new WallHungModel(model, block, best, Math.max(0.0, near));
   }

   public ModelData getModelData(final BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
      ModelData base = super.getModelData(level, pos, state, data);
      if (!DugoutClient.empty() && state.is(this.block)) {
         DugoutLayout.View view = new DugoutLayout.View() {
            @Nullable
            @Override
            public Lining at(BlockPos cell) {
               return DugoutClient.at(cell);
            }

            @Override
            public boolean open(BlockPos at) {
               return Cavity.isOpen(level, at, level.getBlockState(at));
            }
         };
         Direction facing = (Direction)state.getValue(DecoStructureBlock.FACING);
         BlockPos anchor = this.block.anchorOf(state, pos);
         List<BlockPos> cells = new ArrayList<>();

         for (int i = 0; i < this.block.decoShape().cellCount(); i++) {
            cells.add(this.block.cellPos(anchor, facing, i));
         }

         double offset = DugoutLayout.hungOffset(view, cells, this.wall, this.distance);
         return offset <= 0.0 ? base : base.derive().with(SHIFT, Vec3.atLowerCornerOf(this.wall.getOpposite().getNormal()).scale(offset)).build();
      } else {
         return base;
      }
   }

   public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random, ModelData data, @Nullable RenderType type) {
      List<BakedQuad> quads = super.getQuads(state, side, random, data, type);
      Vec3 shift = (Vec3)data.get(SHIFT);
      if (shift != null && !quads.isEmpty()) {
         List<BakedQuad> moved = new ArrayList<>(quads.size());

         for (BakedQuad quad : quads) {
            int[] vertices = (int[])quad.getVertices().clone();

            for (int v = 0; v < vertices.length / 8; v++) {
               int at = v * 8;
               vertices[at] = Float.floatToRawIntBits(Float.intBitsToFloat(vertices[at]) + (float)shift.x);
               vertices[at + 1] = Float.floatToRawIntBits(Float.intBitsToFloat(vertices[at + 1]) + (float)shift.y);
               vertices[at + 2] = Float.floatToRawIntBits(Float.intBitsToFloat(vertices[at + 2]) + (float)shift.z);
            }

            moved.add(new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion()));
         }

         return moved;
      } else {
         return quads;
      }
   }
}
