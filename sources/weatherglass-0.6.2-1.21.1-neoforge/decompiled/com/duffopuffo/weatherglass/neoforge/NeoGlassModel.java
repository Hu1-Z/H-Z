package com.duffopuffo.weatherglass.neoforge;

import com.duffopuffo.weatherglass.client.FilmClip;
import com.duffopuffo.weatherglass.client.FilmLayout;
import com.duffopuffo.weatherglass.client.GlassBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.client.model.pipeline.QuadBakingVertexConsumer;
import net.neoforged.neoforge.common.util.TriState;

public final class NeoGlassModel extends BakedModelWrapper<BakedModel> {
   private static final ModelProperty<NeoGlassModel.FilmQuads> FILMS = new ModelProperty();
   private static final ChunkRenderTypeSet TRANSLUCENT = ChunkRenderTypeSet.of(new RenderType[]{RenderType.translucent()});
   private final FilmLayout.Films films;

   public NeoGlassModel(BakedModel original, FilmLayout.Films films) {
      super(original);
      this.films = films;
   }

   public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
      ModelData data = super.getModelData(level, pos, state, modelData);
      boolean pane = GlassBlocks.isPane(state);
      if (!GlassBlocks.is(state)) {
         return data;
      }

      List<List<BakedQuad>> bySide = new ArrayList<>(7);
      QuadBakingVertexConsumer baker = new QuadBakingVertexConsumer();
      List<FilmClip.Rect> glass = translucentRects(this.originalModel, state, data);
      FilmLayout.emit(
         level,
         pos,
         state,
         pane,
         side -> side != null && !Block.shouldRenderFace(state, level, pos, side, pos.relative(side)),
         this.films,
         (vertices, light, face, cull, film) -> {
            if (bySide.isEmpty()) {
               for (int i = 0; i < 7; i++) {
                  bySide.add(new ArrayList<>(2));
               }
            }

            FilmClip.clip(vertices, light, glass, (v, l) -> bySide.get(cull == null ? 6 : cull.ordinal()).add(quad(baker, v, l, face, film)));
         }
      );
      return bySide.isEmpty() ? data : data.derive().with(FILMS, new NeoGlassModel.FilmQuads(bySide)).build();
   }

   static List<FilmClip.Rect> translucentRects(BakedModel model, BlockState state, ModelData data) {
      RandomSource random = RandomSource.create(42L);
      if (!model.getRenderTypes(state, random, data).contains(RenderType.translucent())) {
         return List.of();
      }

      List<FilmClip.Rect> rects = new ArrayList<>();

      for (int i = 0; i <= 6; i++) {
         Direction side = i < 6 ? Direction.from3DDataValue(i) : null;
         random.setSeed(42L);

         for (BakedQuad quad : model.getQuads(state, side, random, data, RenderType.translucent())) {
            int[] vertices = quad.getVertices();
            int stride = vertices.length / 4;
            FilmClip.note(
               rects,
               v -> Float.intBitsToFloat(vertices[v * stride]),
               v -> Float.intBitsToFloat(vertices[v * stride + 1]),
               v -> Float.intBitsToFloat(vertices[v * stride + 2])
            );
         }
      }

      return rects;
   }

   private static BakedQuad quad(QuadBakingVertexConsumer baker, float[] vertices, int[] light, Direction face, TextureAtlasSprite sprite) {
      baker.setSprite(sprite);
      baker.setDirection(face);
      baker.setTintIndex(-1);
      baker.setShade(true);
      baker.setHasAmbientOcclusion(false);

      for (int i = 0; i < 4; i++) {
         int at = i * 5;
         baker.addVertex(vertices[at], vertices[at + 1], vertices[at + 2])
            .setColor(255, 255, 255, 255)
            .setUv(sprite.getU(vertices[at + 3]), sprite.getV(vertices[at + 4]))
            .setUv2(light[i] & 65535, light[i] >>> 16)
            .setNormal(face.getStepX(), face.getStepY(), face.getStepZ());
      }

      return baker.bakeQuad();
   }

   public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
      ChunkRenderTypeSet own = super.getRenderTypes(state, rand, data);
      return data.has(FILMS) ? ChunkRenderTypeSet.union(new ChunkRenderTypeSet[]{own, TRANSLUCENT}) : own;
   }

   public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand, ModelData data, RenderType renderType) {
      NeoGlassModel.FilmQuads films = (NeoGlassModel.FilmQuads)data.get(FILMS);
      if (films != null && renderType == RenderType.translucent()) {
         List<BakedQuad> mine = films.get(side);
         if (!super.getRenderTypes(state, rand, data).contains(RenderType.translucent())) {
            return mine;
         }

         List<BakedQuad> own = super.getQuads(state, side, rand, data, renderType);
         if (mine.isEmpty()) {
            return own;
         }

         List<BakedQuad> all = new ArrayList<>(own.size() + mine.size());
         all.addAll(own);
         all.addAll(mine);
         return all;
      } else {
         return super.getQuads(state, side, rand, data, renderType);
      }
   }

   public TriState useAmbientOcclusion(BlockState state, ModelData data, RenderType renderType) {
      return data.has(FILMS)
            && renderType == RenderType.translucent()
            && !super.getRenderTypes(state, RandomSource.create(), data).contains(RenderType.translucent())
         ? TriState.FALSE
         : super.useAmbientOcclusion(state, data, renderType);
   }

   private record FilmQuads(List<List<BakedQuad>> bySide) {
      List<BakedQuad> get(Direction side) {
         return this.bySide.get(side == null ? 6 : side.ordinal());
      }
   }
}
