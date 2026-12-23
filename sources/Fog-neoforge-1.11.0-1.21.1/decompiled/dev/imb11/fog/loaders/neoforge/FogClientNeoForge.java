package dev.imb11.fog.loaders.neoforge;

import dev.imb11.fog.client.FogClient;
import dev.imb11.fog.config.FogConfig;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod("fog")
public class FogClientNeoForge {
   public FogClientNeoForge() {
      FogClient.initialize();
      ModLoadingContext.get()
         .getActiveContainer()
         .registerExtensionPoint(
            IConfigScreenFactory.class,
            (IConfigScreenFactory)(client, parent) -> FogConfig.getInstance().getYetAnotherConfigLibInstance().generateScreen(parent)
         );
   }
}
