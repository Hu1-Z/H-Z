package frontline.combat.fcp.client.screen;

import frontline.combat.fcp.client.VehicleInventoryKeyHandler;
import frontline.combat.fcp.init.ModMenus;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = "fcp", bus = Bus.MOD, value = Dist.CLIENT)
public class FCPMenuScreens {
   @SubscribeEvent
   public static void onRegisterScreens(RegisterMenuScreensEvent event) {
      event.register((MenuType)ModMenus.VEHICLE_INVENTORY.get(), VehicleInventoryScreen::new);
   }

   @SubscribeEvent
   public static void onClientSetup(FMLClientSetupEvent event) {
      event.enqueueWork(() -> VehicleInventoryKeyHandler.register());
   }
}
