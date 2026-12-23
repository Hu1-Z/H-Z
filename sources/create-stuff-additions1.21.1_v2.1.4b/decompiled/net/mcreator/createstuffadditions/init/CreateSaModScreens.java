package net.mcreator.createstuffadditions.init;

import java.util.HashMap;
import net.mcreator.createstuffadditions.client.gui.BrassDroneGUIScreen;
import net.mcreator.createstuffadditions.client.gui.VaultModuleGUIScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(bus = Bus.MOD, value = Dist.CLIENT)
public class CreateSaModScreens {
   @SubscribeEvent
   public static void clientLoad(RegisterMenuScreensEvent event) {
      event.register((MenuType)CreateSaModMenus.BRASS_DRONE_GUI.get(), BrassDroneGUIScreen::new);
      event.register((MenuType)CreateSaModMenus.VAULT_MODULE_GUI.get(), VaultModuleGUIScreen::new);
   }

   static void handleTextBoxMessage(CreateSaModMenus.GuiSyncMessage message) {
      String editbox = message.editbox();
      String value = message.value();
      if (Minecraft.getInstance().screen instanceof CreateSaModScreens.WidgetScreen sc) {
         HashMap<String, Object> widgets = sc.getWidgets();
         if (widgets.get("text:" + editbox) instanceof EditBox box) {
            box.setValue(value);
         }
      }
   }

   public interface WidgetScreen {
      HashMap<String, Object> getWidgets();
   }
}
