package com.duffopuffo.weatherglass.neoforge;

import com.duffopuffo.weatherglass.client.FilmClip;
import com.duffopuffo.weatherglass.client.FilmLayout;
import com.duffopuffo.weatherglass.client.GlassBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;

public final class FrapiGlassModel extends BakedModelWrapper<BakedModel> implements FabricBakedModel {
   private static final ChunkRenderTypeSet TRANSLUCENT = ChunkRenderTypeSet.of(new RenderType[]{RenderType.translucent()});
   private static RenderMaterial material;
   private final FilmLayout.Films films;

   public FrapiGlassModel(BakedModel original, FilmLayout.Films films) {
      super(original);
      this.films = films;
   }

   static boolean available() {
      return RendererAccess.INSTANCE.hasRenderer();
   }

   public boolean isVanillaAdapter() {
      return false;
   }

   public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
      return ChunkRenderTypeSet.union(new ChunkRenderTypeSet[]{super.getRenderTypes(state, rand, data), TRANSLUCENT});
   }

   public void emitBlockQuads(BlockAndTintGetter view, BlockState state, BlockPos pos, Supplier<RandomSource> random, RenderContext context) {
      RenderType pass = context.getRenderType();
      boolean translucent = pass == null || pass == RenderType.translucent();
      boolean own = pass == null || this.originalModel.getRenderTypes(state, random.get(), context.getModelData()).contains(pass);
      List<FilmClip.Rect> glass = new ArrayList<>();
      if (own) {
         boolean note = translucent && GlassBlocks.is(state);
         if (note) {
            context.pushTransform(quad -> {
               FilmClip.note(glass, quad::x, quad::y, quad::z);
               return true;
            });
         }

         try {
            ((FabricBakedModel)this.originalModel).emitBlockQuads(view, state, pos, random, context);
         } finally {
            if (note) {
               context.popTransform();
            }
         }
      }

      if (translucent && GlassBlocks.is(state)) {
         boolean pane = GlassBlocks.isPane(state);
         QuadEmitter emitter = context.getEmitter();
         RenderMaterial material = material();
         FilmLayout.emit(
            view,
            pos,
            state,
            pane,
            context::isFaceCulled,
            this.films,
            (filmVertices, filmLight, face, cull, film) -> FilmClip.clip(filmVertices, filmLight, glass, (vertices, light) -> {
               for (int i = 0; i < 4; i++) {
                  emitter.pos(i, vertices[i * 5], vertices[i * 5 + 1], vertices[i * 5 + 2]);
                  emitter.uv(i, vertices[i * 5 + 3], vertices[i * 5 + 4]);
                  emitter.lightmap(i, light[i]);
               }

               emitter.spriteBake(film, 32);
               emitter.color(-1, -1, -1, -1);
               emitter.colorIndex(-1);
               emitter.nominalFace(face);
               emitter.cullFace(cull);
               emitter.material(material);
               emitter.emit();
            })
         );
      }
   }

   private static RenderMaterial material() {
      if (material == null) {
         material = RendererAccess.INSTANCE.getRenderer().materialFinder().blendMode(BlendMode.TRANSLUCENT).ambientOcclusion(TriState.FALSE).find();
      }

      return material;
   }
}
