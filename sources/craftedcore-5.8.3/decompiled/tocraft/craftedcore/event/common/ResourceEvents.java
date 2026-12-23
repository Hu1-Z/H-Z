package tocraft.craftedcore.event.common;

import net.minecraft.server.level.ServerPlayer;
import tocraft.craftedcore.event.Event;
import tocraft.craftedcore.event.EventFactory;

public final class ResourceEvents {
   public static final Event<ResourceEvents.DataPackSync> DATA_PACK_SYNC = EventFactory.createWithVoid();

   @FunctionalInterface
   public interface DataPackSync {
      void onSync(ServerPlayer var1);
   }
}
