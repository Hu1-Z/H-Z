package com.github.razorplay01.sway.platform.neoforge.util;

import com.github.razorplay01.sway.api.SwayAPI;
import com.github.razorplay01.sway.api.behavior.BehaviorPipeline;
import com.github.razorplay01.sway.client.SwayData;
import com.github.razorplay01.sway.client.SwayEngine;
import com.github.razorplay01.sway.client.behavior.multiblock.GrowingVineMultiblockBehavior;
import com.github.razorplay01.sway.client.behavior.multiblock.HangingVineMultiblockBehavior;
import com.github.razorplay01.sway.client.render.SwayBehaviorDeformer;
import com.github.razorplay01.sway.platform.neoforge.render.NeoForgePartVertexMutator;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

public class SwayModel implements BakedModel {
   private final BakedModel parent;
   public static final ModelProperty<SwayData> SWAY_DATA = new ModelProperty();
   public static final ModelProperty<BlockPos> SWAY_POS = new ModelProperty();

   public SwayModel(BakedModel parent) {
      this.parent = parent;
   }

   private static BlockPos resolveSwayPos(BlockPos pos, BlockState state) {
      if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) {
         return pos.below();
      }

      if (HangingVineMultiblockBehavior.isHangingVine(state)) {
         ClientLevel level = Minecraft.getInstance().level;
         if (level != null) {
            BlockPos anchor = pos;

            while (HangingVineMultiblockBehavior.isHangingVine(level.getBlockState(anchor.above()))) {
               anchor = anchor.above();
            }

            return anchor;
         }
      }

      if (GrowingVineMultiblockBehavior.isGrowingVine(state)) {
         ClientLevel level = Minecraft.getInstance().level;
         if (level != null) {
            BlockPos anchor = pos;

            while (GrowingVineMultiblockBehavior.isGrowingVine(level.getBlockState(anchor.below()))) {
               anchor = anchor.below();
            }

            return anchor;
         }
      }

      return pos;
   }

   private static BehaviorPipeline pipeline(BlockState state) {
      return SwayAPI.getBehaviorPipeline(state.getBlock());
   }

   private List<BakedQuad> transformQuads(List<BakedQuad> quads, BlockState state, SwayData data, BlockPos pos) {
      if (!quads.isEmpty() && data != null && !(data.intensity < 0.01F)) {
         SwayData interpolated = data.getInterpolated(SwayEngine.getSmoothness());
         BehaviorPipeline pipeline = pipeline(state);
         List<BakedQuad> transformed = new ArrayList<>(quads.size());

         for (BakedQuad quad : quads) {
            transformed.add(this.transformQuadLegacy(quad, interpolated, state, pos, pipeline));
         }

         return transformed;
      } else {
         return quads;
      }
   }

   private BakedQuad transformQuadLegacy(BakedQuad original, SwayData interpolated, BlockState state, BlockPos pos, BehaviorPipeline pipeline) {
      int[] vertexData = original.getVertices();
      int stride = vertexData.length / 4;
      NeoForgePartVertexMutator mutator = new NeoForgePartVertexMutator(vertexData, stride);
      SwayBehaviorDeformer.deform(mutator, interpolated, state, pos, pipeline);
      return !mutator.isModified()
         ? original
         : new BakedQuad(
            mutator.getTransformedVertexData(),
            original.getTintIndex(),
            original.getDirection(),
            original.getSprite(),
            original.isShade(),
            original.hasAmbientOcclusion()
         );
   }

   public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand) {
      return this.getQuads(state, side, rand, ModelData.EMPTY, null);
   }

   public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand, ModelData extraData, RenderType renderType) {
      if (state == null) {
         return this.parent.getQuads(state, side, rand, extraData, renderType);
      } else {
         SwayData data = (SwayData)extraData.get(SWAY_DATA);
         if (data != null && !(data.intensity < 0.01F)) {
            BlockPos pos = (BlockPos)extraData.get(SWAY_POS);
            List<BakedQuad> original = this.parent.getQuads(state, side, rand, extraData, renderType);
            return this.transformQuads(original, state, data, pos);
         } else {
            return this.parent.getQuads(state, side, rand, extraData, renderType);
         }
      }
   }

   public boolean useAmbientOcclusion() {
      return this.parent.useAmbientOcclusion();
   }

   public boolean isGui3d() {
      return this.parent.isGui3d();
   }

   public boolean usesBlockLight() {
      return this.parent.usesBlockLight();
   }

   public boolean isCustomRenderer() {
      return this.parent.isCustomRenderer();
   }

   public TextureAtlasSprite getParticleIcon() {
      return this.parent.getParticleIcon();
   }

   public ItemTransforms getTransforms() {
      return this.parent.getTransforms();
   }

   public ItemOverrides getOverrides() {
      return this.parent.getOverrides();
   }

   public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
      BlockPos swayPos = resolveSwayPos(pos, state);
      SwayData data = SwayEngine.get(swayPos);
      return data != null && !(data.intensity < 0.01F) ? modelData.derive().with(SWAY_DATA, data).with(SWAY_POS, pos.immutable()).build() : modelData;
   }
}
