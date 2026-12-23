package tocraft.craftedcore.platform.neoforge;

import java.lang.module.ModuleDescriptor.Version;
import java.nio.file.Path;
import java.util.Objects;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;
import tocraft.craftedcore.config.ConfigLoader;
import tocraft.craftedcore.platform.PlatformData;

public final class PlatformDataImpl {
   public static boolean isModLoaded(String modid) {
      return ModList.get().isLoaded(modid);
   }

   @Nullable
   public static Version getModVersion(String modid) {
      return ModList.get().getModContainerById(modid).map(modContainer -> Version.parse(modContainer.getModInfo().getVersion().toString())).orElse(null);
   }

   public static boolean isDevEnv() {
      return !FMLLoader.isProduction();
   }

   public static Dist getEnv() {
      return FMLLoader.getDist();
   }

   public static Path getConfigPath() {
      return FMLPaths.CONFIGDIR.get();
   }

   public static PlatformData.ModLoader getModLoaderId() {
      return PlatformData.ModLoader.NEOFORGE;
   }

   @OnlyIn(Dist.CLIENT)
   @Internal
   public static void registerConfigScreen(String name) {
      if (ModList.get().getModContainerById("cloth_config").isPresent()) {
         ModList.get()
            .getModContainerById(name)
            .ifPresent(
               mod -> mod.registerExtensionPoint(
                  IConfigScreenFactory.class,
                  (IConfigScreenFactory)(minecraft, parent) -> Objects.requireNonNull(ConfigLoader.getConfigByName(name)).constructConfigScreen(parent)
               )
            );
      }
   }
}
