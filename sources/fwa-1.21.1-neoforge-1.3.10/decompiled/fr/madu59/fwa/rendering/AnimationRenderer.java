package fr.madu59.fwa.rendering;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import fr.madu59.fwa.compat.ModCompat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix3fc;
import org.joml.Vector3f;

public class AnimationRenderer {
   private static float bottomShade = 0.0F;
   private static float topShade = 0.0F;
   private static float ZShade = 0.0F;
   private static float XShade = 0.0F;
   private static boolean shouldShade = true;
   private static final Direction[] DIRECTIONS_WITH_NULL = new Direction[]{
      null, Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST
   };
   private static final Direction[] DIRECTIONS = Direction.values();
   private static final Map<RenderType, QuadBatch> buffers = new HashMap<>();
   private static MultiBufferSource bufferSource;
   private static ClientLevel level;
   private static final float INVISIBLE_SCALE_VALUE = 2.0E-4F;

   public static void prepareFrame(AnimationRenderingContext context) {
      if (!context.isShadow()) {
         ClientLevel level = Minecraft.getInstance().level;
         bottomShade = level.getShade(Direction.DOWN, true);
         topShade = level.getShade(Direction.UP, true);
         ZShade = level.getShade(Direction.NORTH, true);
         XShade = level.getShade(Direction.EAST, true);
      }

      shouldShade = !context.isShadow();
      bufferSource = context.getBufferSource();
      AnimationRenderer.level = Minecraft.getInstance().level;

      for (QuadBatch batch : buffers.values()) {
         batch.clear();
      }
   }

   public static void renderModel(
      Pose pose, BakedModel model, float a, float r, float g, float b, int light, AnimationBlockData blockData, RandomSource random, BlockState blockState
   ) {
      blockData.setRenderTypes(model.getRenderTypes(blockData.getBlockState(), level.random, ModelData.EMPTY));

      for (int j = 0; j < DIRECTIONS_WITH_NULL.length; j++) {
         List<BakedQuad> quads = model.getQuads(blockState, DIRECTIONS_WITH_NULL[j], random);
         int n = quads.size();
         if (n != 0) {
            for (int k = 0; k < n; k++) {
               renderQuad(pose, quads.get(k), a, r, g, b, light, blockData);
            }
         }
      }

      blockData.setRenderTypes(null);
   }

   public static void renderQuads(Pose pose, BakedQuad[] quads, float a, float r, float g, float b, int light, AnimationBlockData blockData) {
      blockData.setRenderTypes(
         Minecraft.getInstance()
            .getBlockRenderer()
            .getBlockModel(blockData.getBlockState())
            .getRenderTypes(blockData.getBlockState(), level.random, ModelData.EMPTY)
      );

      for (int i = 0; i < quads.length; i++) {
         renderQuad(pose, quads[i], a, r, g, b, light, blockData);
      }

      blockData.setRenderTypes(null);
   }

   public static void renderQuad(Pose pose, BakedQuad bakedQuad, float a, float r, float g, float b, int light, AnimationBlockData blockData) {
      if (!(a <= 0.0F)) {
         Vector3f dir = bakedQuad.getDirection().step();
         float shade = blockData.isShaded() ? getShade(dir.x(), dir.y(), dir.z(), pose) : 1.0F;
         int color = ARGB32.colorFromFloat(a, r * shade, g * shade, b * shade);
         RenderType renderType;
         if (a < 1.0F) {
            renderType = RenderType.translucentMovingBlock();
         } else {
            ChunkRenderTypeSet renderTypes = blockData.getRenderTypes();
            if (renderTypes == null) {
               renderTypes = Minecraft.getInstance()
                  .getBlockRenderer()
                  .getBlockModel(blockData.getBlockState())
                  .getRenderTypes(blockData.getBlockState(), level.random, ModelData.EMPTY);
            }

            if (renderTypes.contains(RenderType.translucent())) {
               renderType = RenderType.translucentMovingBlock();
            } else if (!renderTypes.contains(RenderType.cutoutMipped()) && !renderTypes.contains(RenderType.cutout())) {
               renderType = RenderType.solid();
            } else {
               renderType = RenderType.cutoutMipped();
            }
         }

         buffers.computeIfAbsent(renderType, k -> new QuadBatch()).add(pose, bakedQuad, light, color, blockData);
      }
   }

   public static void renderBuffers() {
      for (Entry<RenderType, QuadBatch> entry : buffers.entrySet()) {
         QuadBatch batch = entry.getValue();
         if (batch.size() != 0) {
            RenderType renderType = entry.getKey();
            VertexConsumer consumer = bufferSource.getBuffer(renderType);
            AnimationBlockData lastBlockData = null;

            for (int i = 0; i < batch.size(); i++) {
               AnimationBlockData blockData = batch.blockData(i);
               if (blockData != lastBlockData) {
                  if (lastBlockData != null) {
                     ModCompat.endBlock(consumer);
                  }

                  lastBlockData = blockData;
                  ModCompat.beginBlock(consumer, lastBlockData);
               }

               consumer.putBulkData(
                  batch.pose(i),
                  batch.bakedQuad(i),
                  ARGB32.red(batch.color(i)) / 255.0F,
                  ARGB32.green(batch.color(i)) / 255.0F,
                  ARGB32.blue(batch.color(i)) / 255.0F,
                  ARGB32.alpha(batch.color(i)) / 255.0F,
                  batch.light(i),
                  OverlayTexture.NO_OVERLAY
               );
            }

            ModCompat.endBlock(consumer);
         }
      }
   }

   public static BakedQuad[] flattenModel(BakedModel model, BlockState state, RandomSource random) {
      List<BakedQuad> quads = new ArrayList<>();

      for (int j = 0; j < DIRECTIONS_WITH_NULL.length; j++) {
         quads.addAll(model.getQuads(state, DIRECTIONS_WITH_NULL[j], random));
      }

      return quads.toArray(new BakedQuad[0]);
   }

   public static float getShade(float nx, float ny, float nz, Pose pose) {
      if (!shouldShade) {
         return 1.0F;
      }

      Matrix3fc m = pose.normal();
      float x = m.m00() * nx + m.m10() * ny + m.m20() * nz;
      float y = m.m01() * nx + m.m11() * ny + m.m21() * nz;
      float z = m.m02() * nx + m.m12() * ny + m.m22() * nz;
      float x2 = x * x;
      float y2 = y * y;
      float z2 = z * z;
      float yShade = y > 0.0F ? topShade : bottomShade;
      return (x2 * XShade + y2 * yShade + z2 * ZShade) / (x2 + y2 + z2);
   }

   public static void endBatch(MultiBufferSource bufferSource) {
      if (bufferSource instanceof BufferSource bs) {
         bs.endBatch();
      }
   }

   public static BakedModel getInvisibleModel(BakedModel originalModel, BlockState state) {
      return originalModel != null && originalModel instanceof AnimationRenderer.InvisibleModel
         ? originalModel
         : new AnimationRenderer.InvisibleModel(originalModel);
   }

   private static float scaleCoordinate(float value) {
      return 0.5F + (value - 0.5F) * 2.0E-4F;
   }

   private static int[] scaleVertices(int[] vertices) {
      int[] scaledVertices = (int[])vertices.clone();

      for (int i = 0; i < vertices.length; i += 8) {
         float x = Float.intBitsToFloat(vertices[i]);
         float y = Float.intBitsToFloat(vertices[i + 1]);
         float z = Float.intBitsToFloat(vertices[i + 2]);
         scaledVertices[i] = Float.floatToIntBits(scaleCoordinate(x));
         scaledVertices[i + 1] = Float.floatToIntBits(scaleCoordinate(y));
         scaledVertices[i + 2] = Float.floatToIntBits(scaleCoordinate(z));
      }

      return scaledVertices;
   }

   private static BakedQuad scaleQuad(BakedQuad quad) {
      return new BakedQuad(scaleVertices(quad.getVertices()), quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade());
   }

   private static List<BakedQuad> scaleQuads(List<BakedQuad> quads) {
      if (quads.isEmpty()) {
         return quads;
      }

      List<BakedQuad> scaled = new ArrayList<>(quads.size());

      for (BakedQuad quad : quads) {
         scaled.add(scaleQuad(quad));
      }

      return List.copyOf(scaled);
   }

   private static final class InvisibleModel implements BakedModel {
      private final BakedModel model;

      private InvisibleModel(BakedModel originalModel) {
         this.model = originalModel;
      }

      public TextureAtlasSprite getParticleIcon() {
         return this.model.getParticleIcon();
      }

      public List<BakedQuad> getQuads(BlockState state, Direction direction, RandomSource randomSource) {
         return AnimationRenderer.scaleQuads(this.model.getQuads(state, direction, randomSource));
      }

      public ItemTransforms getTransforms() {
         return this.model.getTransforms();
      }

      public boolean isGui3d() {
         return false;
      }

      public boolean useAmbientOcclusion() {
         return false;
      }

      public boolean usesBlockLight() {
         return false;
      }

      public boolean isCustomRenderer() {
         return this.model.isCustomRenderer();
      }

      public ItemOverrides getOverrides() {
         return this.model.getOverrides();
      }
   }
}
