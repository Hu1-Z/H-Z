package dev.rilith.swinginglanterns.client.util;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.rilith.swinginglanterns.util.LanternChainHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

public final class ClientLanternRenderHelper {
   public static final float STATIC_LANTERN_MICRO_SCALE = 1.0E-4F;
   private static final float MODEL_CENTER = 0.5F;
   private static final ThreadLocal<Integer> FULL_SIZE_RENDER_DEPTH = ThreadLocal.withInitial(() -> 0);

   private ClientLanternRenderHelper() {
   }

   public static boolean shouldRenderStaticLanternMicroscopically(BlockState state) {
      return FULL_SIZE_RENDER_DEPTH.get() == 0 && LanternChainHelper.isSupportedHangingLantern(state);
   }

   public static boolean shouldRenderStaticLanternMicroscopically(BlockAndTintGetter view, BlockState state) {
      if (view == null) {
         return false;
      } else {
         return isMovingRenderStateView(view) ? false : shouldRenderStaticLanternMicroscopically(state);
      }
   }

   private static boolean isMovingRenderStateView(BlockAndTintGetter view) {
      if (view == null) {
         return false;
      }

      Class<?> viewClass = view.getClass();
      return "MovingBlockRenderState".equals(viewClass.getSimpleName());
   }

   public static void pushStaticLanternMicroScale(PoseStack matrices) {
      matrices.pushPose();
      matrices.translate(0.5F, 0.5F, 0.5F);
      matrices.scale(1.0E-4F, 1.0E-4F, 1.0E-4F);
      matrices.translate(-0.5F, -0.5F, -0.5F);
   }

   public static BakedModel wrapMicroscopic(BakedModel model) {
      return model instanceof ClientLanternRenderHelper.MicroscopicBakedModel ? model : new ClientLanternRenderHelper.MicroscopicBakedModel(model);
   }

   public static boolean isMicroscopic(BakedModel model) {
      return model instanceof ClientLanternRenderHelper.MicroscopicBakedModel;
   }

   public static boolean isMicroscopicIfSupported(Object model) {
      return model instanceof ClientLanternRenderHelper.MicroscopicBakedModel;
   }

   public static Object wrapMicroscopicIfSupported(Object model) {
      return model instanceof BakedModel bakedModel ? wrapMicroscopic(bakedModel) : model;
   }

   public static boolean isFullSizeRenderActive() {
      return FULL_SIZE_RENDER_DEPTH.get() > 0;
   }

   public static void withFullSizeLanternRender(Runnable render) {
      int depth = FULL_SIZE_RENDER_DEPTH.get();
      FULL_SIZE_RENDER_DEPTH.set(depth + 1);

      try {
         render.run();
      } finally {
         if (depth == 0) {
            FULL_SIZE_RENDER_DEPTH.remove();
         } else {
            FULL_SIZE_RENDER_DEPTH.set(depth);
         }
      }
   }

   private static float scaleCoordinate(float coordinate) {
      return 0.5F + (coordinate - 0.5F) * 1.0E-4F;
   }

   private static BakedQuad scaleQuad(BakedQuad quad) {
      int[] vertexData = (int[])quad.getVertices().clone();
      int stride = vertexData.length / 4;
      if (stride < 3) {
         return quad;
      }

      for (int vertex = 0; vertex < 4; vertex++) {
         int base = vertex * stride;
         float x = Float.intBitsToFloat(vertexData[base]);
         float y = Float.intBitsToFloat(vertexData[base + 1]);
         float z = Float.intBitsToFloat(vertexData[base + 2]);
         vertexData[base] = Float.floatToRawIntBits(scaleCoordinate(x));
         vertexData[base + 1] = Float.floatToRawIntBits(scaleCoordinate(y));
         vertexData[base + 2] = Float.floatToRawIntBits(scaleCoordinate(z));
      }

      return new BakedQuad(vertexData, quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade());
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

   private static final class MicroscopicBakedModel implements BakedModel {
      private final BakedModel delegate;

      private MicroscopicBakedModel(BakedModel delegate) {
         this.delegate = delegate;
      }

      public List<BakedQuad> getQuads(BlockState state, Direction face, RandomSource random) {
         return ClientLanternRenderHelper.scaleQuads(this.delegate.getQuads(state, face, random));
      }

      public boolean useAmbientOcclusion() {
         return this.delegate.useAmbientOcclusion();
      }

      public boolean isGui3d() {
         return this.delegate.isGui3d();
      }

      public boolean usesBlockLight() {
         return this.delegate.usesBlockLight();
      }

      public boolean isCustomRenderer() {
         return this.delegate.isCustomRenderer();
      }

      public TextureAtlasSprite getParticleIcon() {
         return this.delegate.getParticleIcon();
      }

      public ItemTransforms getTransforms() {
         return this.delegate.getTransforms();
      }

      public ItemOverrides getOverrides() {
         return this.delegate.getOverrides();
      }
   }
}
