package top.cnpcplus.script.tools;

import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import javax.script.ScriptEngine;
import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.IModBusEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Pre;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.slf4j.LoggerFactory;

@EventBusSubscriber(modid = "cnpcplus")
public final class ScriptEvents {
   private static final Set<ScriptEvents> ACTIVE = new LinkedHashSet<>();
   private static long lastId;
   private final Map<Long, ScriptEvents.Listener> listeners = new LinkedHashMap<>();
   private final BooleanSupplier owner;

   ScriptEvents(BooleanSupplier owner) {
      this.owner = owner;
   }

   public static void bind(ScriptEngine engine) {
      if (engine.get("events") instanceof ScriptEvents previous) {
         previous.clear();
      }

      engine.put("events", new ScriptEvents(ScriptScope.current()));
   }

   public long on(String eventClass, Consumer<Object> callback) {
      ScriptWorld.server();
      Objects.requireNonNull(callback, "Event callback");
      if (!this.owner.getAsBoolean()) {
         throw new IllegalStateException("CNPCPLUS.SCRIPT.UNLOADED");
      }

      Class<?> type;
      try {
         type = Class.forName(Objects.requireNonNull(eventClass, "Event class"), false, ScriptEvents.class.getClassLoader());
      } catch (ClassNotFoundException | LinkageError error) {
         throw new IllegalArgumentException("Event class not found: " + eventClass, error);
      }

      if (Event.class.isAssignableFrom(type) && !IModBusEvent.class.isAssignableFrom(type) && !Modifier.isAbstract(type.getModifiers())) {
         ScriptEvents.Listener listener = new ScriptEvents.Listener(++lastId, eventClass, callback);
         NeoForge.EVENT_BUS.addListener(type, listener);
         this.listeners.put(listener.info.id, listener);
         ACTIVE.add(this);
         return listener.info.id;
      } else {
         throw new IllegalArgumentException("Expected a NeoForge game-bus Event: " + eventClass);
      }
   }

   public boolean off(long id) {
      ScriptWorld.server();
      return this.remove(id);
   }

   public int offAll() {
      ScriptWorld.server();
      return this.clear();
   }

   public boolean has(long id) {
      ScriptWorld.server();
      if (!this.owner.getAsBoolean()) {
         this.clear();
      }

      return this.listeners.containsKey(id);
   }

   public List<ScriptEvents.Subscription> list() {
      ScriptWorld.server();
      if (!this.owner.getAsBoolean()) {
         this.clear();
      }

      return this.listeners.values().stream().map(listener -> listener.info).toList();
   }

   private boolean remove(long id) {
      ScriptEvents.Listener listener = this.listeners.remove(id);
      if (listener == null) {
         return false;
      }

      NeoForge.EVENT_BUS.unregister(listener);
      if (this.listeners.isEmpty()) {
         ACTIVE.remove(this);
      }

      return true;
   }

   private int clear() {
      int count = this.listeners.size();

      for (ScriptEvents.Listener listener : this.listeners.values()) {
         NeoForge.EVENT_BUS.unregister(listener);
      }

      this.listeners.clear();
      ACTIVE.remove(this);
      return count;
   }

   @SubscribeEvent
   public static void tick(Pre event) {
      for (ScriptEvents page : List.copyOf(ACTIVE)) {
         if (!page.owner.getAsBoolean()) {
            page.clear();
         }
      }
   }

   @SubscribeEvent
   public static void stop(ServerStoppedEvent event) {
      for (ScriptEvents page : List.copyOf(ACTIVE)) {
         page.clear();
      }
   }

   private final class Listener implements Consumer<Event> {
      private final ScriptEvents.Subscription info;
      private final Consumer<Object> callback;

      private Listener(long id, String eventClass, Consumer<Object> callback) {
         this.info = new ScriptEvents.Subscription(id, eventClass);
         this.callback = callback;
      }

      public void accept(Event event) {
         MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
         if (server != null && server.isSameThread() && ScriptEvents.this.listeners.containsKey(this.info.id)) {
            if (!ScriptEvents.this.owner.getAsBoolean()) {
               ScriptEvents.this.clear();
            } else {
               try {
                  ScriptScope.callback(ScriptEvents.this.owner, () -> this.callback.accept(event));
               } catch (RuntimeException error) {
                  ScriptEvents.this.remove(this.info.id);
                  ScriptDebug.record(OperationResult.failure("EVENTS", "CALLBACK_FAILED").getDiagnostic());
                  LoggerFactory.getLogger("cnpcplus.script")
                     .warn("Script event listener {} ({}) failed and was removed", new Object[]{this.info.id, this.info.eventClass, error});
               }
            }
         }
      }
   }

   public record Subscription(long id, String eventClass) {
   }
}
