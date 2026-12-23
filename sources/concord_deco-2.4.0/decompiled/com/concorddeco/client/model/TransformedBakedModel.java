package com.concorddeco.client.model;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class TransformedBakedModel extends BakedModelWrapper<BakedModel> {
   private static final Direction[] SIDES = Direction.values();
   private static final int STRIDE = 8;
   private static final int NORMAL = 7;
   private final BlockState state;
   private final List<Matrix4f> copies;
   @Nullable
   private volatile TransformedBakedModel.Baked baked;

   public TransformedBakedModel(BakedModel whole, BlockState state, List<Matrix4f> copies) {
      super(whole);
      this.state = state;
      this.copies = List.copyOf(copies);
   }

   private TransformedBakedModel.Baked baked() {
      TransformedBakedModel.Baked result = this.baked;
      if (result == null) {
         synchronized (this) {
            result = this.baked;
            if (result == null) {
               result = this.bake();
               this.baked = result;
            }
         }
      }

      return result;
   }

   private TransformedBakedModel.Baked bake() {
      List<BakedQuad> unculled = new ArrayList<>();
      Map<Direction, List<BakedQuad>> culled = new EnumMap<>(Direction.class);
      RandomSource random = RandomSource.create(42L);

      for (Direction side : SIDES) {
         culled.put(side, new ArrayList<>());
      }

      for (Matrix4f copy : this.copies) {
         Matrix3f normals = new Matrix3f(copy).invert().transpose();

         for (Direction side : sidesAndNull()) {
            for (BakedQuad quad : this.originalModel.getQuads(this.state, side, random, ModelData.EMPTY, null)) {
               BakedQuad moved = transform(quad, copy, normals);
               if (side != null && QuadSlicer.faceOf(moved) == side) {
                  culled.get(side).add(moved);
               } else {
                  unculled.add(moved);
               }
            }
         }
      }

      return new TransformedBakedModel.Baked(unculled, culled);
   }

   private static BakedQuad transform(BakedQuad quad, Matrix4f matrix, Matrix3f normals) {
      int[] vertices = (int[])quad.getVertices().clone();
      Vector3f position = new Vector3f();
      Vector3f normal = new Vector3f();

      for (int i = 0; i < 4; i++) {
         int base = i * 8;
         position.set(Float.intBitsToFloat(vertices[base]), Float.intBitsToFloat(vertices[base + 1]), Float.intBitsToFloat(vertices[base + 2]));
         matrix.transformPosition(position);
         vertices[base] = Float.floatToRawIntBits(position.x());
         vertices[base + 1] = Float.floatToRawIntBits(position.y());
         vertices[base + 2] = Float.floatToRawIntBits(position.z());
         int packed = vertices[base + 7];
         normal.set((byte)packed / 127.0F, (byte)(packed >> 8) / 127.0F, (byte)(packed >> 16) / 127.0F);
         normals.transform(normal);
         if (normal.lengthSquared() > 0.0F) {
            normal.normalize();
         }

         vertices[base + 7] = packed & 0xFF000000
            | ((byte)Math.round(normal.z() * 127.0F) & 255) << 16
            | ((byte)Math.round(normal.y() * 127.0F) & 255) << 8
            | (byte)Math.round(normal.x() * 127.0F) & 255;
      }

      Vector3f facing = normals.transform(new Vector3f(quad.getDirection().step()));
      Direction direction = Direction.getNearest(facing.x(), facing.y(), facing.z());
      return new BakedQuad(vertices, quad.getTintIndex(), direction, quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion());
   }

   private static Direction[] sidesAndNull() {
      Direction[] all = new Direction[SIDES.length + 1];
      System.arraycopy(SIDES, 0, all, 1, SIDES.length);
      return all;
   }

   public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
      TransformedBakedModel.Baked result = this.baked();
      return side == null ? result.unculled() : result.culled().get(side);
   }

   public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random, ModelData data, @Nullable RenderType renderType) {
      return this.getQuads(state, side, random);
   }

   private record Baked(List<BakedQuad> unculled, Map<Direction, List<BakedQuad>> culled) {
   }
}
