package net.geforcemods.securitycraft;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = "securitycraft", dist = Dist.CLIENT)
public class SecurityCraftClient {
   public SecurityCraftClient(ModContainer container) {
      container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
      container.registerConfig(Type.CLIENT, ConfigHandler.CLIENT_SPEC);
   }
}
