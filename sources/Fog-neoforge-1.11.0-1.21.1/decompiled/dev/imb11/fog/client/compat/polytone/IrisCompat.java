package dev.imb11.fog.client.compat.polytone;

import dev.imb11.fog.config.FogConfig;
import dev.imb11.mru.LoaderUtils;
import net.irisshaders.iris.Iris;

public class IrisCompat {
   public static boolean shouldDisableMod() {
      return LoaderUtils.isModInstalled("iris") && FogConfig.getInstance().disableModWhenIrisShaderPackIsEnabled ? Iris.isPackInUseQuick() : false;
   }
}
