package top.cnpcplus.drop;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.RegisterEvent;

public class DropMenus {
   public static MenuType<ContainerDropRecipes> TYPE;

   public static void register(RegisterEvent event) {
      event.register(BuiltInRegistries.MENU.key(), helper -> {
         TYPE = new MenuType(ContainerDropRecipes::new, FeatureFlags.VANILLA_SET);
         helper.register(ResourceLocation.fromNamespaceAndPath("cnpcplus", "drop_recipes"), TYPE);
      });
   }
}
