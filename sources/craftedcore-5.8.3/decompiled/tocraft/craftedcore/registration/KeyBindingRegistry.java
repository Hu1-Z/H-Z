package tocraft.craftedcore.registration;

import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import tocraft.craftedcore.registration.neoforge.KeyBindingRegistryImpl;

@OnlyIn(Dist.CLIENT)
public final class KeyBindingRegistry {
   @ExpectPlatform
   @Transformed
   public static void register(KeyMapping keyMapping) {
      KeyBindingRegistryImpl.register(keyMapping);
   }
}
