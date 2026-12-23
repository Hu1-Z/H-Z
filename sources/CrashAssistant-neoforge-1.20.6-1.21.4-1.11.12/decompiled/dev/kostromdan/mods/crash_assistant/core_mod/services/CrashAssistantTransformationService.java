package dev.kostromdan.mods.crash_assistant.core_mod.services;

import cpw.mods.modlauncher.ArgumentHandler;
import cpw.mods.modlauncher.Launcher;
import cpw.mods.modlauncher.api.IEnvironment;
import cpw.mods.modlauncher.api.ITransformationService;
import cpw.mods.modlauncher.api.ITransformer;
import dev.kostromdan.mods.crash_assistant.common_config.loading_utils.ArgUtils;
import dev.kostromdan.mods.crash_assistant.common_config.loading_utils.JarInJarHelper;
import dev.kostromdan.mods.crash_assistant.common_config.loading_utils.LibrariesJarLocator;
import dev.kostromdan.mods.crash_assistant.common_config.platform.PlatformHelp;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CrashAssistantTransformationService implements ITransformationService {
   public static final Logger LOGGER = LoggerFactory.getLogger("CrashAssistantTransformationService");
   private static String earlyLaunchTarget = "unknown";
   private static String earlyMinecraftVersion = "unknown";
   private static String earlyNeoForgeVersion = "unknown";

   public CrashAssistantTransformationService() {
      try {
         reflectivelyExtractLaunchData();
         PlatformHelp.platform = PlatformHelp.NEOFORGE;
         PlatformHelp.minecraftVersion = earlyMinecraftVersion;
         LibrariesJarLocator.setupLoaderJarName("neoforge-" + earlyNeoForgeVersion);
         JarInJarHelper.launchCrashAssistantApp(earlyLaunchTarget);
         JarInJarHelper.checkDuplicatedCrashAssistantMod(true);
      } catch (Throwable throwable) {
         LOGGER.error("A critical error occurred during Crash Assistant setup: ", throwable);
      }
   }

   private static void reflectivelyExtractLaunchData() {
      try {
         Field argumentHandlerField = Launcher.class.getDeclaredField("argumentHandler");
         argumentHandlerField.setAccessible(true);
         Object argumentHandler = argumentHandlerField.get(Launcher.INSTANCE);
         Field argsField = ArgumentHandler.class.getDeclaredField("args");
         argsField.setAccessible(true);
         String[] rawArgs = (String[])argsField.get(argumentHandler);
         ArgUtils.setLaunchArgs(rawArgs);
         if (rawArgs == null) {
            LOGGER.warn("Could not find raw launch arguments via reflection; they were null.");
            return;
         }

         for (int i = 0; i < rawArgs.length - 1; i++) {
            if ("--launchTarget".equals(rawArgs[i])) {
               earlyLaunchTarget = rawArgs[i + 1];
            }

            if ("--fml.mcVersion".equals(rawArgs[i])) {
               earlyMinecraftVersion = rawArgs[i + 1];
            }

            if ("--fml.neoForgeVersion".equals(rawArgs[i])) {
               earlyNeoForgeVersion = rawArgs[i + 1];
            }
         }
      } catch (NoSuchFieldException | IllegalAccessException | ClassCastException e) {
         LOGGER.error("Failed to reflectively access ModLauncher arguments. This might happen with a future ModLauncher update.", e);
      }
   }

   @NotNull
   public String name() {
      return "crash_assistant";
   }

   public void initialize(IEnvironment environment) {
   }

   public void onLoad(IEnvironment env, Set<String> otherServices) {
   }

   @NotNull
   public List<? extends ITransformer<?>> transformers() {
      return List.of();
   }
}
