package top.cnpcplus.smithing;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.RegisterEvent;

public class SmithingMenus {
   public static MenuType<ContainerSmithingRecipes> TYPE;

   public static void register(RegisterEvent event) {
      event.register(BuiltInRegistries.MENU.key(), helper -> {
         TYPE = new MenuType(ContainerSmithingRecipes::new, FeatureFlags.VANILLA_SET);
         helper.register(ResourceLocation.fromNamespaceAndPath("cnpcplus", "smithing_recipes"), TYPE);
      });
   }
}
