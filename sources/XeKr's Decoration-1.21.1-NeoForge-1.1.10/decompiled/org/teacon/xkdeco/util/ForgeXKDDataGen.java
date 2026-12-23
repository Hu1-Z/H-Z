package org.teacon.xkdeco.util;

import net.fabricmc.fabric.impl.datagen.FabricDataGenHelper;
import net.neoforged.bus.api.IEventBus;
import org.teacon.xkdeco.data.XKDDataGen;

public class ForgeXKDDataGen {
   public static void init(IEventBus modEventBus) {
      modEventBus.addListener(event -> FabricDataGenHelper.runDatagenForMod("xkdeco", "xkdeco", new XKDDataGen(), event));
   }
}
