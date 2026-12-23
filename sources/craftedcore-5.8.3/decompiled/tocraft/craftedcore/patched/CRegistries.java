package tocraft.craftedcore.patched;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public class CRegistries {
   public static Registry<?> getRegistry(ResourceLocation id) {
      return (Registry<?>)BuiltInRegistries.REGISTRY.get(id);
   }
}
