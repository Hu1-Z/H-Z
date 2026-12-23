package traben.entity_texture_features.features;

import traben.entity_texture_features.features.state.ETFState;

@Deprecated(forRemoval = true)
public class ETFRenderContext {
   @Deprecated(forRemoval = true)
   public static void preventRenderLayerTextureModify() {
   }

   @Deprecated(forRemoval = true)
   public static void allowRenderLayerTextureModify() {
   }

   @Deprecated(forRemoval = true)
   public static boolean isAllowedToRenderLayerTextureModify() {
      return ETFState.isAllowedToRenderLayerTextureModify();
   }
}
