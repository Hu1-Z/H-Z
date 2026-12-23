package net.mehvahdjukaar.supplementaries.client.block_models;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.mehvahdjukaar.moonlight.api.client.model.BakedQuadsTransformer;
import net.mehvahdjukaar.moonlight.api.client.model.CustomBakedModel;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class RandomRotationModel implements CustomBakedModel {
   private final Map<Direction, List<BakedQuad>[]> quadCache = new EnumMap<>(Direction.class);
   private final BakedModel wrapped;

   public RandomRotationModel(BakedModel back, ModelState modelTransform) {
      this.wrapped = back;
      RandomSource rand = RandomSource.create(42L);

      for (Direction side : Direction.values()) {
         List<BakedQuad>[] rotations = new List[4];

         for (int i = 0; i < 4; i++) {
            rotations[i] = this.buildRotatedQuads(side, rand, i * 90.0F);
         }

         this.quadCache.put(side, rotations);
      }
   }

   private List<BakedQuad> buildRotatedQuads(Direction side, RandomSource rand, float angle) {
      List<BakedQuad> list = new ArrayList<>();

      for (BakedQuad q : this.wrapped.getQuads(null, side, rand)) {
         Quaternionf rotation = new Quaternionf().rotateAxis(angle * (float) (Math.PI / 180.0), q.getDirection().step());
         BakedQuadsTransformer transformer = BakedQuadsTransformer.create().applyingTransform(new Matrix4f().rotate(rotation));
         list.add(transformer.transform(q));
      }

      return List.copyOf(list);
   }

   public List<BakedQuad> getBlockQuads(BlockState state, Direction side, RandomSource rand, RenderType renderType, ExtraModelData data) {
      return side == null ? this.wrapped.getQuads(state, null, rand) : this.quadCache.get(side)[rand.nextInt(4)];
   }

   public boolean useAmbientOcclusion() {
      return this.wrapped.useAmbientOcclusion();
   }

   public boolean isGui3d() {
      return this.wrapped.isGui3d();
   }

   public boolean usesBlockLight() {
      return this.wrapped.usesBlockLight();
   }

   public boolean isCustomRenderer() {
      return this.wrapped.isCustomRenderer();
   }

   public TextureAtlasSprite getBlockParticle(ExtraModelData data) {
      return this.wrapped.getParticleIcon();
   }

   public ItemOverrides getOverrides() {
      return this.wrapped.getOverrides();
   }

   public ItemTransforms getTransforms() {
      return this.wrapped.getTransforms();
   }
}
