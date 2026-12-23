package tocraft.craftedcore.platform;

import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import java.lang.module.ModuleDescriptor.Version;
import java.nio.file.Path;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;
import tocraft.craftedcore.platform.neoforge.PlatformDataImpl;

public final class PlatformData {
   @ExpectPlatform
   @Transformed
   public static boolean isModLoaded(String modid) {
      return PlatformDataImpl.isModLoaded(modid);
   }

   @ExpectPlatform
   @Nullable
   @Transformed
   public static Version getModVersion(String modid) {
      return PlatformDataImpl.getModVersion(modid);
   }

   @ExpectPlatform
   @Transformed
   public static boolean isDevEnv() {
      return PlatformDataImpl.isDevEnv();
   }

   @Contract(value = " -> !null", pure = true)
   @ExpectPlatform
   @Transformed
   public static Dist getEnv() {
      return PlatformDataImpl.getEnv();
   }

   @ExpectPlatform
   @Contract(value = " -> !null", pure = true)
   @Transformed
   public static Path getConfigPath() {
      return PlatformDataImpl.getConfigPath();
   }

   @ExpectPlatform
   @Contract(value = " -> !null", pure = true)
   @Transformed
   public static PlatformData.ModLoader getModLoaderId() {
      return PlatformDataImpl.getModLoaderId();
   }

   @OnlyIn(Dist.CLIENT)
   @ExpectPlatform
   @Internal
   @Transformed
   public static void registerConfigScreen(String name) {
      PlatformDataImpl.registerConfigScreen(name);
   }

   public enum ModLoader {
      FABRIC,
      FORGE,
      NEOFORGE,
      OTHER;
   }
}
