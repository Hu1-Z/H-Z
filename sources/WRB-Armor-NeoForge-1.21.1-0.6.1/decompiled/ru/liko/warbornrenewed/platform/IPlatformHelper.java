package ru.liko.warbornrenewed.platform;

import java.nio.file.Path;

public interface IPlatformHelper {
   String getPlatformName();

   boolean isModLoaded(String var1);

   boolean isDevelopmentEnvironment();

   Path getGameDir();
}
