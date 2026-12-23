package frontline.combat.fcp.init;

import frontline.combat.fcp.menu.VehicleInventoryMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenus {
   public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, "fcp");
   public static final DeferredHolder<MenuType<?>, MenuType<VehicleInventoryMenu>> VEHICLE_INVENTORY = MENUS.register(
      "vehicle_inventory", () -> IMenuTypeExtension.create(VehicleInventoryMenu::fromNetwork)
   );
}
