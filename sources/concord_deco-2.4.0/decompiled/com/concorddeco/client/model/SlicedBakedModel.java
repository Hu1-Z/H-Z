package com.concorddeco.client.model;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;

public class SlicedBakedModel extends BakedModelWrapper<BakedModel> {
   private static final Direction[] SIDES = Direction.values();
   private final List<BakedQuad> unculled = new ArrayList<>();
   private final Map<Direction, List<BakedQuad>> culled = new EnumMap<>(Direction.class);

   public SlicedBakedModel(BakedModel whole, BlockState state, BlockPos offset, AABB region) {
      super(whole);

      for (Direction side : SIDES) {
         this.culled.put(side, new ArrayList<>());
      }

      AABB inAnchor = region.move(offset.getX(), offset.getY(), offset.getZ());
      RandomSource random = RandomSource.create(42L);

      for (Direction side : sidesAndNull()) {
         for (BakedQuad quad : whole.getQuads(state, side, random, ModelData.EMPTY, null)) {
            for (BakedQuad piece : QuadSlicer.slice(quad, inAnchor, -offset.getX(), -offset.getY(), -offset.getZ())) {
               Direction face = side == null ? null : QuadSlicer.faceOf(piece);
               if (face == side && side != null) {
                  this.culled.get(side).add(piece);
               } else {
                  this.unculled.add(piece);
               }
            }
         }
      }
   }

   private static Direction[] sidesAndNull() {
      Direction[] all = new Direction[SIDES.length + 1];
      System.arraycopy(SIDES, 0, all, 1, SIDES.length);
      return all;
   }

   public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
      return side == null ? this.unculled : this.culled.get(side);
   }

   public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random, ModelData data, @Nullable RenderType renderType) {
      return this.getQuads(state, side, random);
   }
}
