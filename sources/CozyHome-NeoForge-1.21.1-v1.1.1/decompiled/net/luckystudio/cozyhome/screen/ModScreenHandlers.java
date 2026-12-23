package net.luckystudio.cozyhome.screen;

import java.util.ArrayList;
import java.util.List;
import net.luckystudio.cozyhome.CozyHome;
import net.luckystudio.cozyhome.block.custom.counters.StorageCounterScreenHandler;
import net.luckystudio.cozyhome.block.custom.drawers.DrawerScreenHandler;
import net.luckystudio.cozyhome.registry.ModRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.RegisterEvent;

public class ModScreenHandlers {
   private static final List<ModRegistries.Entry<MenuType<?>>> SCREEN_HANDLERS = new ArrayList<>();
   public static final MenuType<StorageCounterScreenHandler> STORAGE_COUNTER_SCREEN_HANDLER = register(
      "storage_counter", new MenuType(StorageCounterScreenHandler::new, FeatureFlagSet.of())
   );
   public static final MenuType<DrawerScreenHandler> DRAWER_SCREEN_HANDLER = register("drawer", new MenuType(DrawerScreenHandler::new, FeatureFlagSet.of()));

   private static <T extends MenuType<?>> T register(String name, T screenHandlerType) {
      SCREEN_HANDLERS.add(new ModRegistries.Entry<>(name, screenHandlerType));
      return screenHandlerType;
   }

   public static void onRegister(RegisterEvent event) {
      ModRegistries.registerAll(event, Registries.MENU, SCREEN_HANDLERS);
   }

   public static void registerScreenHandlers() {
      CozyHome.LOGGER.info("Registering screen handlers for cozyhome");
   }
}
