package org.admany.taczt.platform.neoforge;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.common.Mod;

@Mod("taczaccelerated")
public final class TacztNeoForge {
   public TacztNeoForge() {
      LogUtils.getLogger().info("[TaCZ:Accel] NeoForge 1.21.1 payload loaded");
   }
}
