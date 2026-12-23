package cc.cassian.mru;

import cc.cassian.mru.neoforge.NeoforgePlatformImpl;
import java.nio.file.Path;
import java.util.ArrayList;

public interface Platform {
   Platform INSTANCE = new NeoforgePlatformImpl();

   boolean isLoaded(String var1);

   boolean isLoadingLoaded(String var1);

   String loader();

   Path configPath();

   ArrayList<String> getMods();

   boolean isDeveloperEnvironment();
}
