package bin.cnpcplus.smelting;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.RegisterEvent;

public final class SmeltingMenus {
   public static MenuType<ContainerSmeltingRecipes> TYPE;

   private SmeltingMenus() {
   }

   public static void register(RegisterEvent event) {
      event.register(BuiltInRegistries.MENU.key(), helper -> {
         TYPE = new MenuType(ContainerSmeltingRecipes::new, FeatureFlags.VANILLA_SET);
         helper.register(ResourceLocation.fromNamespaceAndPath("cnpcplus", "smelting_recipes"), TYPE);
      });
   }
}
