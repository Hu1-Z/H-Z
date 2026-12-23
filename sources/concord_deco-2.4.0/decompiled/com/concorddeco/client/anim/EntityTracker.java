package com.concorddeco.client.anim;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.world.entity.Entity;

public final class EntityTracker<S> {
   private static final int MAX_CATCH_UP = 20;
   private final Map<Entity, EntityTracker.Slot<S>> states = new WeakHashMap<>();
   private final Supplier<S> factory;
   private final BiConsumer<S, Entity> ticker;

   public EntityTracker(Supplier<S> factory, BiConsumer<S, Entity> ticker) {
      this.factory = factory;
      this.ticker = ticker;
   }

   public S get(Entity entity) {
      EntityTracker.Slot<S> slot = this.states.get(entity);
      int now = entity.tickCount;
      if (slot != null && now >= slot.tick && now - slot.tick <= 20) {
         while (slot.tick < now) {
            this.ticker.accept(slot.state, entity);
            slot.tick++;
         }

         return slot.state;
      } else {
         slot = new EntityTracker.Slot<>(this.factory.get(), now);
         this.states.put(entity, slot);
         this.ticker.accept(slot.state, entity);
         return slot.state;
      }
   }

   private static final class Slot<S> {
      private final S state;
      private int tick;

      private Slot(S state, int tick) {
         this.state = state;
         this.tick = tick;
      }
   }
}
