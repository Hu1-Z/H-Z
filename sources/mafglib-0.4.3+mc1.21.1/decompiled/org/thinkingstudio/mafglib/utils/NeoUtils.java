package org.thinkingstudio.mafglib.utils;

import java.util.function.Function;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.moddiscovery.ModInfo;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;

@Deprecated(forRemoval = true, since = "1.21.5")
public class NeoUtils {
   private static NeoUtils INSTANCE;

   @Deprecated
   public void registerModConfigScreen(ModContainer modContainer, NeoUtils.ConfigScreenProvider configScreenProvider) {
      this.registerConfigScreen(modContainer, configScreenProvider::provide);
   }

   @Deprecated
   public void registerConfigScreen(ModContainer modContainer, Function<Screen, Screen> screenFunction) {
      modContainer.registerExtensionPoint(IConfigScreenFactory.class, (IConfigScreenFactory)(container, screen) -> screenFunction.apply(screen));
   }

   @Deprecated
   public ArtifactVersion getModArtifactVersion(String modId) {
      for (ModInfo modInfo : FMLLoader.getLoadingModList().getMods()) {
         if (modInfo.getModId().equals(modId)) {
            return modInfo.getVersion();
         }
      }

      return new DefaultArtifactVersion("?");
   }

   public static NeoUtils getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new NeoUtils();
      }

      return INSTANCE;
   }

   @Deprecated
   @OnlyIn(Dist.CLIENT)
   @FunctionalInterface
   public interface ConfigScreenProvider {
      Screen provide(Screen var1);
   }
}
