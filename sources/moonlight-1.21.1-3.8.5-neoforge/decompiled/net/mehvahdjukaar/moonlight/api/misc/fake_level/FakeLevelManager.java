package net.mehvahdjukaar.moonlight.api.misc.fake_level;

import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.core.Moonlight;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.VisibleForTesting;
import org.jetbrains.annotations.ApiStatus.Internal;

public class FakeLevelManager {
   private static final Map<String, FakeLevel> CLIENT_INSTANCES = new ConcurrentHashMap<>();
   private static final Map<String, FakeServerLevel> SERVER_INSTANCES = new ConcurrentHashMap<>();

   @Internal
   @VisibleForTesting
   public static void invalidateAll() {
      invalidateAll(true);
      invalidateAll(false);
   }

   @Internal
   public static void invalidateAll(boolean clientSide) {
      Map<String, ? extends Level> map = SERVER_INSTANCES;
      if (clientSide) {
         map = CLIENT_INSTANCES;
      }

      for (Level l : new ArrayList<>(map.values())) {
         invalidate(l);
      }
   }

   public static boolean invalidate(Level level) {
      if (level == null) {
         return false;
      }

      boolean removed = CLIENT_INSTANCES.values().remove(level) || SERVER_INSTANCES.values().remove(level);
      PlatHelper.invokeLevelUnload(level);
      if (level instanceof FakeServerLevel sl) {
         close(sl);
      }

      return removed;
   }

   private static void close(FakeServerLevel level) {
      try {
         level.close();
      } catch (Exception e) {
         if (PlatHelper.isDev()) {
            throw new RuntimeException(e);
         }

         Moonlight.LOGGER.error("An error occurred while closing fake level", e);
      }
   }

   @Deprecated(forRemoval = true)
   public static void invalidate(String name) {
   }

   public static FakeLevel getDefaultClient(Level original) {
      return getClient("dummy_world", original, FakeLevel::new);
   }

   public static <T extends FakeLevel> T getClient(String id, Level original, BiFunction<String, RegistryAccess, FakeLevel> constructor) {
      id = "client_" + id;
      FakeLevel existing = CLIENT_INSTANCES.get(id);
      if (existing != null) {
         return (T)existing;
      }

      FakeLevel created = constructor.apply(id, original.registryAccess());
      FakeLevel raced = CLIENT_INSTANCES.putIfAbsent(id, created);
      return (T)(raced != null ? raced : created);
   }

   public static FakeServerLevel getDefaultServer(ServerLevel original) {
      return getServer("dummy_world", original, FakeServerLevel::new);
   }

   public static <T extends FakeServerLevel> T getServer(String id, ServerLevel original, BiFunction<String, ServerLevel, FakeServerLevel> constructor) {
      id = "server_" + id;
      FakeServerLevel existing = SERVER_INSTANCES.get(id);
      if (existing != null) {
         return (T)existing;
      } else {
         FakeServerLevel created = constructor.apply(id, original);
         FakeServerLevel raced = SERVER_INSTANCES.putIfAbsent(id, created);
         if (raced != null) {
            close(created);
            return (T)raced;
         } else {
            return (T)created;
         }
      }
   }

   public static Level get(
      String id, Level original, BiFunction<String, RegistryAccess, FakeLevel> clientConstr, BiFunction<String, ServerLevel, FakeServerLevel> serverConstr
   ) {
      return original instanceof ServerLevel sl ? getServer(id, sl, serverConstr) : getClient(id, original, clientConstr);
   }

   public static Level getDefault(Level original) {
      return (Level)(original instanceof ServerLevel sl ? getDefaultServer(sl) : getDefaultClient(original));
   }

   public interface ILevelLike {
      Level cast();
   }
}
