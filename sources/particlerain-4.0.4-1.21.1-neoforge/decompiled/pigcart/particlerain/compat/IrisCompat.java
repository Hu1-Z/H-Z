package pigcart.particlerain.compat;

import net.irisshaders.iris.api.v0.IrisApi;
import pigcart.particlerain.VersionUtil;

public class IrisCompat {
   public static boolean shadersEnabled() {
      return irisLoaded() && IrisApi.getInstance().isShaderPackInUse();
   }

   public static boolean irisLoaded() {
      return VersionUtil.isModLoaded("iris");
   }
}
