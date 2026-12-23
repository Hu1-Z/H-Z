package net.conczin.immersive_furniture.neoforge.client;

import java.util.List;
import java.util.Map;
import net.conczin.immersive_furniture.block.entity.FurnitureOffsetHolder;
import net.conczin.immersive_furniture.client.model.CompositeBakedModel;
import net.conczin.immersive_furniture.client.model.FurnitureBakedModelWrapper;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.extensions.IBakedModelExtension;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.client.model.data.ModelData.Builder;

public class NeoForgeFurnitureBakedModelWrapper extends FurnitureBakedModelWrapper implements IBakedModelExtension {
   public static final ModelProperty<CompositeBakedModel> PROPERTY = new ModelProperty();
   public static final ModelProperty<Vec3> OFFSET_PROPERTY = new ModelProperty();

   public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
      CompositeBakedModel model = getBakedModel(pos, state);
      Builder builder = modelData.derive();
      if (model != null) {
         builder.with(PROPERTY, model);
      }

      if (level != null && level.getBlockEntity(pos) instanceof FurnitureOffsetHolder holder) {
         float dx = holder.getSubOffsetX() / 16.0F - 0.5F;
         float dy = holder.getSubOffsetY() / 16.0F - 0.5F;
         float dz = holder.getSubOffsetZ() / 16.0F - 0.5F;
         builder.with(OFFSET_PROPERTY, new Vec3(dx, dy, dz));
      }

      return builder.build();
   }

   public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand, ModelData data, RenderType renderType) {
      CompositeBakedModel model = (CompositeBakedModel)data.get(PROPERTY);
      if (model == null) {
         return List.of();
      }

      Map<RenderType, BakedModel> models = model.getModels();
      if (!models.containsKey(renderType)) {
         return List.of();
      }

      List<BakedQuad> quads = models.get(renderType).getQuads(state, side, rand, data, renderType);
      Vec3 offset = (Vec3)data.get(OFFSET_PROPERTY);
      if (offset != null) {
         double dx = offset.x;
         double dy = offset.y;
         double dz = offset.z;
         if (dx != 0.0 || dy != 0.0 || dz != 0.0) {
            return quads.stream().map(q -> translateQuad(q, (float)dx, (float)dy, (float)dz)).toList();
         }
      }

      return quads;
   }

   private static BakedQuad translateQuad(BakedQuad quad, float dx, float dy, float dz) {
      int[] v = (int[])quad.getVertices().clone();

      for (int i = 0; i < v.length; i += 8) {
         float x = Float.intBitsToFloat(v[i]);
         float y = Float.intBitsToFloat(v[i + 1]);
         float z = Float.intBitsToFloat(v[i + 2]);
         v[i] = Float.floatToIntBits(x + dx);
         v[i + 1] = Float.floatToIntBits(y + dy);
         v[i + 2] = Float.floatToIntBits(z + dz);
      }

      return new BakedQuad(v, quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade());
   }

   public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
      CompositeBakedModel model = (CompositeBakedModel)data.get(PROPERTY);
      return model == null ? ChunkRenderTypeSet.of(new RenderType[]{RenderType.solid()}) : ChunkRenderTypeSet.of(model.getModels().keySet());
   }
}
