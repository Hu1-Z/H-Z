package signplates;

import net.minecraft.world.inventory.MenuType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import signplates.client.PlateEditorScreen;
import signplates.menu.PlateEditorMenu;

@EventBusSubscriber(modid = "sign_plates", bus = Bus.MOD, value = Dist.CLIENT)
public final class SignPlatesClient {
   @SubscribeEvent
   public static void screens(RegisterMenuScreensEvent event) {
      event.register((MenuType)PlateEditorMenu.TYPE.get(), PlateEditorScreen::new);
   }
}
