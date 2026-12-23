package starlight_lnk.tacz_x_guns_lights_addon.client;

import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public final class ClientConfigRegistration {
   private ClientConfigRegistration() {
   }

   public static void register(ModContainer container) {
      container.registerExtensionPoint(IConfigScreenFactory.class, (IConfigScreenFactory)(mc, parent) -> new ModConfigScreen(parent));
   }
}
