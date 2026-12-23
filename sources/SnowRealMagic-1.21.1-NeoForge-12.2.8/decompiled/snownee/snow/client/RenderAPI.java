package snownee.snow.client;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

public interface RenderAPI {
   boolean render(BlockState var1, BakedModel var2, double var3, RenderAPI.ModelPart var5);

   BlockAndTintGetter level();

   BlockPos pos();

   enum ModelPart {
      CAMO,
      SNOW_LAYER,
      SNOW_OVERLAY,
      DECORATION,
      UNDEFINED;
   }
}
