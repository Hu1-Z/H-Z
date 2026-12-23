package snownee.snow.client.model;

import java.util.function.Supplier;
import net.fabricmc.fabric.api.blockview.v2.FabricBlockView;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import snownee.kiwi.util.NotNullByDefault;
import snownee.snow.block.entity.RenderData;
import snownee.snow.client.ClientHooks;
import snownee.snow.client.FabricRendererRenderAPI;

@NotNullByDefault
public class SnowCoveredModel extends ForwardingBakedModel {
   public SnowCoveredModel(BakedModel model) {
      this.wrapped = model;
   }

   public void emitBlockQuads(BlockAndTintGetter blockView, BlockState blockState, BlockPos pos, Supplier<RandomSource> randomSupplier, RenderContext context) {
      if (((FabricBlockView)blockView).getBlockEntityRenderData(pos) instanceof RenderData renderData) {
         FabricRendererRenderAPI api = new FabricRendererRenderAPI(blockView, context, context.getRenderType(), randomSupplier, blockState, pos, this.wrapped);
         ClientHooks.renderHook(blockState, renderData.camo(), renderData.options(), context.getRenderType(), api);
      }
   }

   public ItemTransforms getTransforms() {
      return ItemTransforms.NO_TRANSFORMS;
   }

   public boolean isVanillaAdapter() {
      return false;
   }
}
