package com.concorddeco.menu;

import com.concorddeco.platform.Reg;
import com.concorddeco.platform.Registrar;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;

public final class ModMenus {
   public static final Registrar<MenuType<?>> MENUS = Registrar.of(Registries.MENU);
   public static final Reg<MenuType<WorkbenchMenu>> WORKBENCH = MENUS.register("workbench", () -> IMenuTypeExtension.create(WorkbenchMenu::new));
   public static final Reg<MenuType<PaintWorkbenchMenu>> PAINT_WORKBENCH = MENUS.register(
      "paint_workbench", () -> IMenuTypeExtension.create(PaintWorkbenchMenu::new)
   );
   public static final Reg<MenuType<FieldKitchenMenu>> FIELD_KITCHEN = MENUS.register("field_kitchen", () -> IMenuTypeExtension.create(FieldKitchenMenu::new));
   public static final Reg<MenuType<CrateMenu>> CRATE = MENUS.register("crate", () -> IMenuTypeExtension.create(CrateMenu::new));

   private ModMenus() {
   }
}
