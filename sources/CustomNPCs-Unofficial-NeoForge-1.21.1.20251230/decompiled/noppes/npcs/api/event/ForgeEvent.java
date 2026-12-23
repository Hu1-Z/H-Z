package noppes.npcs.api.event;

import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import noppes.npcs.api.IWorld;
import noppes.npcs.api.entity.IEntity;

public class ForgeEvent extends CustomNPCsEvent implements ICancellableEvent {
   public final Event event;

   public ForgeEvent(Event event) {
      this.event = event;
   }

   public static class EntityEvent extends ForgeEvent implements ICancellableEvent {
      public final IEntity entity;

      public EntityEvent(net.neoforged.neoforge.event.entity.EntityEvent event, IEntity entity) {
         super(event);
         this.entity = entity;
      }
   }

   public static class InitEvent extends ForgeEvent {
      public InitEvent() {
         super(null);
      }
   }

   public static class LevelEvent extends ForgeEvent implements ICancellableEvent {
      public final IWorld world;

      public LevelEvent(net.neoforged.neoforge.event.level.LevelEvent event, IWorld world) {
         super(event);
         this.world = world;
      }
   }
}
