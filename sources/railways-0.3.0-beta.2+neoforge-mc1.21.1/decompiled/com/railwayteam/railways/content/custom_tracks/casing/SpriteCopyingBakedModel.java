package com.railwayteam.railways.content.custom_tracks.casing;

import com.railwayteam.railways.Railways;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class SpriteCopyingBakedModel implements BakedModel {
   protected final BakedModel baseModel;
   protected final BakedModel spriteSourceModel;
   protected final BlockState spriteSourceState;

   public SpriteCopyingBakedModel(BakedModel baseModel, BakedModel spriteSourceModel, BlockState spriteSourceState) {
      this.baseModel = baseModel;
      this.spriteSourceModel = spriteSourceModel;
      this.spriteSourceState = spriteSourceState;
   }

   public List<BakedQuad> getQuads(@Nullable BlockState pState, @Nullable Direction pSide, RandomSource pRand) {
      ArrayList<BakedQuad> quads = new ArrayList<>();
      TextureAtlasSprite overrideSprite = this.spriteSourceModel.getParticleIcon();
      BakedQuad overrideQuad = null;
      List<BakedQuad> sourceQuads = this.spriteSourceModel.getQuads(this.spriteSourceState, pSide, pRand);
      if (!sourceQuads.isEmpty()) {
         overrideSprite = sourceQuads.get(0).getSprite();
         overrideQuad = sourceQuads.get(0);
      } else if (pSide != null) {
         List<BakedQuad> nullQuads = this.spriteSourceModel.getQuads(this.spriteSourceState, null, pRand);
         if (!nullQuads.isEmpty()) {
            overrideSprite = nullQuads.get(0).getSprite();
            overrideQuad = nullQuads.get(0);
         }
      }

      for (BakedQuad quad : this.baseModel.getQuads(pState, pSide, pRand)) {
         if (overrideSprite == null || overrideQuad == null) {
            Railways.LOGGER
               .error(
                  "No overriding sprites found for side "
                     + (pSide == null ? "null" : pSide.toString())
                     + " blockstate: "
                     + (pState == null ? "null" : pState.toString())
               );
         }

         quads.add(
            new BakedQuad(
               this.transformVertices(quad.getVertices(), quad.getSprite(), overrideQuad != null ? overrideQuad : quad),
               quad.getTintIndex(),
               quad.getDirection(),
               overrideSprite != null ? overrideSprite : quad.getSprite(),
               true
            )
         );
      }

      return quads;
   }

   private int[] transformVertices(int[] baseVertices, TextureAtlasSprite baseSprite, BakedQuad uvSource) {
      TextureAtlasSprite goalSprite = uvSource.getSprite();
      int[] newVertices = (int[])baseVertices.clone();

      for (int i = 0; i < baseVertices.length; i += 8) {
         newVertices[i + 4] = Float.floatToRawIntBits(Float.intBitsToFloat(baseVertices[i + 4]) - baseSprite.getU0() + goalSprite.getU0());
         newVertices[i + 5] = Float.floatToRawIntBits(Float.intBitsToFloat(baseVertices[i + 5]) - baseSprite.getV0() + goalSprite.getV0());
      }

      return newVertices;
   }

   public boolean useAmbientOcclusion() {
      return this.spriteSourceModel.useAmbientOcclusion();
   }

   public boolean isGui3d() {
      return this.spriteSourceModel.isGui3d();
   }

   public boolean usesBlockLight() {
      return this.spriteSourceModel.usesBlockLight();
   }

   public boolean isCustomRenderer() {
      return this.baseModel.isCustomRenderer();
   }

   public TextureAtlasSprite getParticleIcon() {
      return this.spriteSourceModel.getParticleIcon();
   }

   public ItemTransforms getTransforms() {
      return ItemTransforms.NO_TRANSFORMS;
   }

   public ItemOverrides getOverrides() {
      return this.baseModel.getOverrides();
   }
}
