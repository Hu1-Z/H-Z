package bin.cnpcplus;

import java.lang.reflect.Field;
import java.util.List;
import net.minecraft.server.ServerScoreboard;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;

public class ScoreboardFixListener {
   private static final Logger LOGGER = CnpcPlus.LOGGER;

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onServerStarted(ServerStartedEvent event) {
      try {
         ServerScoreboard scoreboard = event.getServer().getScoreboard();
         Field dirtyListenersField = findDirtyListenersField(scoreboard);
         if (dirtyListenersField == null) {
            return;
         }

         dirtyListenersField.setAccessible(true);
         List<Runnable> dirtyListeners = (List<Runnable>)dirtyListenersField.get(scoreboard);
         if (dirtyListeners == null) {
            return;
         }

         for (int i = 0; i < dirtyListeners.size(); i++) {
            Runnable original = dirtyListeners.get(i);
            dirtyListeners.set(i, () -> {
               try {
                  original.run();
               } catch (Exception var2x) {
               }
            });
         }
      } catch (Exception e) {
         LOGGER.error("[CNPCPlus] Failed to wrap scoreboard dirty listeners", e);
      }
   }

   private static Field findDirtyListenersField(ServerScoreboard scoreboard) {
      for (Class<?> clazz = scoreboard.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
         for (Field field : clazz.getDeclaredFields()) {
            if (field.getType() == List.class && field.getName().equals("dirtyListeners")) {
               return field;
            }
         }
      }

      return null;
   }
}
