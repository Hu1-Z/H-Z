package bin.cnpcplus.script;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineFactory;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Pre;
import noppes.npcs.controllers.ScriptController;
import org.slf4j.LoggerFactory;
import top.cnpcplus.api.script.ScriptLanguageApi;
import top.cnpcplus.api.script.ScriptPageApi;

@EventBusSubscriber(modid = "cnpcplus")
public final class ScriptLanguageRuntime {
   private static volatile Map<String, ScriptLanguageRuntime.Registration> registrations = Map.of();
   private static final Map<ScriptEngine, Consumer<ScriptEngine>> engines = new IdentityHashMap<>();
   private static final Set<ScriptPageState> active = ConcurrentHashMap.newKeySet();
   private static boolean frozen;

   private ScriptLanguageRuntime() {
   }

   private static String key(String name) {
      return name == null ? "" : name.strip().toLowerCase(Locale.ROOT);
   }

   private static Set<String> names(ScriptLanguageApi.LanguageDescriptor descriptor) {
      HashSet<String> names = new HashSet<>();
      names.add(key(descriptor.id()));
      names.add(key(descriptor.engineName()));
      descriptor.aliases().forEach(name -> names.add(key(name)));
      return names;
   }

   public static synchronized void register(ScriptLanguageApi.LanguageDescriptor descriptor, ScriptEngineFactory factory, Consumer<ScriptEngine> close) {
      if (frozen) {
         throw new IllegalStateException(
            "Language registration closed: register in the addon mod constructor, before common setup/ScriptController construction"
         );
      }

      Set<String> claimed = names(descriptor);
      if (claimed.stream()
         .anyMatch(Set.of("javascript", "js", "ecmascript", "nashorn", "javascript es5", "js es5", "ecmascript 5", "ecmascript 5.1")::contains)) {
         throw new IllegalArgumentException("Language " + descriptor.id() + " conflicts with native ES5");
      }

      for (Entry<String, ScriptLanguageRuntime.Registration> entry : registrations.entrySet()) {
         if (!entry.getKey().equals(descriptor.id()) && !Collections.disjoint(claimed, names(entry.getValue().descriptor))) {
            throw new IllegalArgumentException("Language " + descriptor.id() + " conflicts with " + entry.getKey());
         }
      }

      TreeMap<String, ScriptLanguageRuntime.Registration> updated = new TreeMap<>(registrations);
      updated.put(descriptor.id(), new ScriptLanguageRuntime.Registration(descriptor, factory, close));
      registrations = Map.copyOf(updated);
   }

   private static ScriptLanguageRuntime.Registration registration(String name) {
      String key = key(name);

      for (ScriptLanguageRuntime.Registration entry : registrations.values()) {
         if (names(entry.descriptor).contains(key)) {
            return entry;
         }
      }

      return null;
   }

   public static Optional<ScriptLanguageApi.LanguageDescriptor> find(String name) {
      ScriptLanguageRuntime.Registration entry = registration(name);
      return entry == null ? Optional.empty() : Optional.of(entry.descriptor);
   }

   public static List<ScriptLanguageApi.LanguageDescriptor> languages() {
      return registrations.values()
         .stream()
         .map(ScriptLanguageRuntime.Registration::descriptor)
         .sorted(Comparator.comparing(ScriptLanguageApi.LanguageDescriptor::id))
         .toList();
   }

   public static String extension(String name) {
      ScriptLanguageRuntime.Registration entry = registration(name);
      if (entry != null) {
         return entry.descriptor.extension();
      }

      ScriptController controller = ScriptController.Instance;
      if (controller != null) {
         for (Entry<String, String> language : controller.languages.entrySet()) {
            if (key(language.getKey()).equals(key(name))) {
               return language.getValue();
            }
         }
      }

      return "";
   }

   public static synchronized void attach(ScriptController controller) {
      for (ScriptLanguageRuntime.Registration entry : registrations.values()) {
         for (String name : names(entry.descriptor)) {
            ScriptEngineFactory existing = (ScriptEngineFactory)controller.factories.get(name);
            if (existing != null && existing != entry.factory) {
               throw new IllegalStateException("Language " + entry.descriptor.id() + " cannot replace existing engine " + name);
            }

            for (String label : controller.languages.keySet()) {
               if (key(label).equals(name) && existing != entry.factory) {
                  throw new IllegalStateException("Language " + entry.descriptor.id() + " conflicts with existing label " + label);
               }
            }
         }
      }

      for (ScriptLanguageRuntime.Registration entry : registrations.values()) {
         controller.languages.put(entry.descriptor.engineName(), entry.descriptor.extension());
         controller.factories.put(key(entry.descriptor.engineName()), entry.factory);
      }

      frozen = true;
   }

   public static ScriptEngine create(String name) {
      ScriptLanguageRuntime.Registration entry = Objects.requireNonNull(registration(name));
      ScriptEngine engine = Objects.requireNonNull(entry.factory.getScriptEngine(), "Factory returned null: " + entry.descriptor.id());
      engines.put(engine, entry.close);
      return engine;
   }

   public static void close(ScriptEngine engine) {
      Consumer<ScriptEngine> close = engines.remove(engine);
      if (close != null) {
         try {
            close.accept(engine);
         } catch (RuntimeException | LinkageError failure) {
            LoggerFactory.getLogger("cnpcplus.script").error("Registered script engine close failed: {}", engine.getClass().getName(), failure);
         }
      }
   }

   static void watch(ScriptPageState state) {
      active.add(state);
   }

   static void unwatch(ScriptPageState state) {
      active.remove(state);
   }

   public static void reload() {
      for (ScriptPageState state : List.copyOf(active)) {
         state.invalidate(ScriptPageApi.ResetReason.RELOAD);
      }
   }

   @SubscribeEvent
   public static void tick(Pre event) {
      for (ScriptPageState state : List.copyOf(active)) {
         state.refresh();
         if (!state.ownerPresent()) {
            state.invalidate(ScriptPageApi.ResetReason.OWNER_REMOVED);
         }
      }
   }

   @SubscribeEvent
   public static void stop(ServerStoppingEvent event) {
      for (ScriptPageState state : List.copyOf(active)) {
         state.invalidate(ScriptPageApi.ResetReason.SHUTDOWN);
      }

      for (ScriptEngine engine : List.copyOf(engines.keySet())) {
         close(engine);
      }
   }

   private record Registration(ScriptLanguageApi.LanguageDescriptor descriptor, ScriptEngineFactory factory, Consumer<ScriptEngine> close) {
   }
}
