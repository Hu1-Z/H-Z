package noppes.npcs;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import noppes.npcs.api.event.ForgeEvent;
import noppes.npcs.controllers.ScriptController;
import noppes.npcs.shared.common.util.LogWriter;
import org.apache.commons.lang3.StringUtils;

public class ForgeEventHandler {
   public static List<String> eventNames = new ArrayList<>();
   private Event lastSeenEvent;

   public void forgeEntity(Event event) {
      if (CustomNpcs.Server != null && ScriptController.Instance.forgeScripts.isEnabled()) {
         if (this.lastSeenEvent != event) {
            this.lastSeenEvent = event;

            try {
               if (event instanceof PlayerEvent ev && (ev.getEntity() == null || !(ev.getEntity().level() instanceof ServerLevel))) {
                  return;
               }

               if (event instanceof EntityEvent ev) {
                  if (ev.getEntity() != null && ev.getEntity().level() instanceof ServerLevel) {
                     EventHooks.onForgeEntityEvent(ev);
                     return;
                  }

                  return;
               }

               if (event instanceof LevelEvent ev) {
                  if (!(ev.getLevel() instanceof ServerLevel)) {
                     return;
                  }

                  EventHooks.onForgeLevelEvent(ev);
                  return;
               }

               if (event instanceof ClientTickEvent) {
                  return;
               }

               EventHooks.onForgeEvent(new ForgeEvent(event), event);
            } catch (Throwable t) {
               LogWriter.error("Error in " + event.getClass().getName(), t);
            }
         }
      }
   }

   public static String getEventName(Class c) {
      String eventName = c.getName();
      int i = eventName.lastIndexOf(".");
      return StringUtils.uncapitalize(eventName.substring(i + 1).replace("$", ""));
   }
}
