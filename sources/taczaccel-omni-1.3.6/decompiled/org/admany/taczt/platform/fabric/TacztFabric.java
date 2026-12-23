package org.admany.taczt.platform.fabric;

import com.mojang.logging.LogUtils;
import net.fabricmc.api.ModInitializer;

public final class TacztFabric implements ModInitializer {
   public void onInitialize() {
      LogUtils.getLogger().info("[TaCZ:Accel] Fabric 1.21.1 payload loaded");
   }
}
