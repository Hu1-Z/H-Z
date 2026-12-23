package net.karto.mc2.mc2_interactivefoliage.platform.neoforge;

import com.github.razorplay01.sway.platform.neoforge.util.SwayModel;
import java.util.List;
import net.karto.mc2.mc2_interactivefoliage.gpu.GpuFoliageSplit;
import net.karto.mc2.mc2_interactivefoliage.gpu.SnowRealMagicCompat;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

public final class NeoforgeFoliageModel extends BakedModelWrapper<BakedModel> {
   private static final ModelProperty<Boolean> LEFT_TO_GPU = new ModelProperty();
   private static final ModelProperty<Boolean> SNOWY = new ModelProperty();
   private BakedModel snowyVariant;
   private BakedModel swayedSnowyVariant;

   public NeoforgeFoliageModel(BakedModel swayModel) {
      super(swayModel);
   }

   public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
      if (GpuFoliageSplit.isFoliageAt(level, pos, state) && GpuFoliageSplit.leaveToGpu(level, pos)) {
         return modelData.derive().with(LEFT_TO_GPU, Boolean.TRUE).build();
      }

      ModelData data = super.getModelData(level, pos, state, modelData);
      if (SnowRealMagicCompat.drawnSnowy(level, pos, state)) {
         data = data.derive().with(SNOWY, Boolean.TRUE).build();
      }

      return data;
   }

   public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
      return data.has(LEFT_TO_GPU) ? ChunkRenderTypeSet.none() : super.getRenderTypes(state, rand, data);
   }

   public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand, ModelData extraData, RenderType renderType) {
      if (extraData.has(LEFT_TO_GPU)) {
         return List.of();
      }

      if (state != null && extraData.has(SNOWY)) {
         BakedModel variant = SnowRealMagicCompat.snowyVariantOf(this);
         if (variant != null) {
            if (variant != this.snowyVariant) {
               this.swayedSnowyVariant = new SwayModel(variant);
               this.snowyVariant = variant;
            }

            return this.swayedSnowyVariant.getQuads(state, side, rand, extraData, renderType);
         }
      }

      return super.getQuads(state, side, rand, extraData, renderType);
   }
}
