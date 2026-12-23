package com.raiiiden.fracturepoint.init;

import com.raiiiden.fracturepoint.gear.GearMenu;
import com.raiiiden.fracturepoint.workstation.WorkstationMenu;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class FPMenus {
   public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(BuiltInRegistries.MENU, "fracturepoint");
   public static final DeferredHolder<MenuType<?>, MenuType<GearMenu>> GEAR = MENUS.register("gear", () -> IMenuTypeExtension.create(GearMenu::new));
   public static final DeferredHolder<MenuType<?>, MenuType<WorkstationMenu>> WORKSTATION = MENUS.register(
      "workstation", () -> IMenuTypeExtension.create(WorkstationMenu::new)
   );

   private FPMenus() {
   }
}
