package fi.dy.masa.malilib.event;

import fi.dy.masa.malilib.config.ConfigManager;
import fi.dy.masa.malilib.data.CachedTagManager;
import fi.dy.masa.malilib.interfaces.IWorldLoadListener;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.RegistryAccess.Frozen;
import org.jetbrains.annotations.ApiStatus.Internal;

public class WorldLoadHandler implements IWorldLoadManager {
   private static final WorldLoadHandler INSTANCE = new WorldLoadHandler();
   private final List<IWorldLoadListener> worldLoadPreHandlers = new ArrayList<>();
   private final List<IWorldLoadListener> worldLoadPostHandlers = new ArrayList<>();

   public static IWorldLoadManager getInstance() {
      return INSTANCE;
   }

   @Override
   public void registerWorldLoadPreHandler(IWorldLoadListener listener) {
      if (!this.worldLoadPreHandlers.contains(listener)) {
         this.worldLoadPreHandlers.add(listener);
      }
   }

   @Override
   public void unregisterWorldLoadPreHandler(IWorldLoadListener listener) {
      this.worldLoadPreHandlers.remove(listener);
   }

   @Override
   public void registerWorldLoadPostHandler(IWorldLoadListener listener) {
      if (!this.worldLoadPostHandlers.contains(listener)) {
         this.worldLoadPostHandlers.add(listener);
      }
   }

   @Override
   public void unregisterWorldLoadPostHandler(IWorldLoadListener listener) {
      this.worldLoadPostHandlers.remove(listener);
   }

   @Internal
   public void onWorldLoadImmutable(Frozen immutable) {
      if (!this.worldLoadPreHandlers.isEmpty()) {
         for (IWorldLoadListener listener : this.worldLoadPreHandlers) {
            listener.onWorldLoadImmutable(immutable);
         }
      }
   }

   @Internal
   public void onWorldLoadPre(@Nullable ClientLevel worldBefore, @Nullable ClientLevel worldAfter, Minecraft mc) {
      if (!this.worldLoadPreHandlers.isEmpty()) {
         for (IWorldLoadListener listener : this.worldLoadPreHandlers) {
            listener.onWorldLoadPre(worldBefore, worldAfter, mc);
         }
      }
   }

   @Internal
   public void onWorldLoadPost(@Nullable ClientLevel worldBefore, @Nullable ClientLevel worldAfter, Minecraft mc) {
      if (worldBefore != null && worldAfter == null) {
         ((ConfigManager)ConfigManager.getInstance()).saveAllConfigs();
      } else if (worldBefore == null && worldAfter != null) {
         ((ConfigManager)ConfigManager.getInstance()).loadAllConfigs();
         InputEventHandler.getKeybindManager().updateUsedKeys();
         CachedTagManager.startCache();
      }

      if (!this.worldLoadPostHandlers.isEmpty() && (worldBefore != null || worldAfter != null)) {
         for (IWorldLoadListener listener : this.worldLoadPostHandlers) {
            listener.onWorldLoadPost(worldBefore, worldAfter, mc);
         }
      }
   }
}
