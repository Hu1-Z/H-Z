package top.cnpcplus.script.tools;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.script.ScriptEngine;
import javax.script.ScriptException;

public final class ScriptApiRegistry {
   private static final List<ScriptApiRegistry.Module> MODULES = List.of(
      new ScriptApiRegistry.Module(
         "Math", new ScriptMath(), ScriptApiRegistry.ThreadPolicy.ANY_THREAD, "VALUE", "Degrees and blocks. AABB and sphere include the boundary."
      ),
      new ScriptApiRegistry.Module(
         "Text", new ScriptText(), ScriptApiRegistry.ThreadPolicy.ANY_THREAD, "VALUE", "Explicit UTF-16, code point and grapheme operations."
      ),
      new ScriptApiRegistry.Module("UI", new ScriptUI(), ScriptApiRegistry.ThreadPolicy.ANY_THREAD, "VALUE", "Pure layout. Alignment names use uppercase."),
      new ScriptApiRegistry.Module(
         "WorldQuery", new ScriptWorld(), ScriptApiRegistry.ThreadPolicy.MAIN_THREAD_ONLY, "WORLD", "Loaded chunks only. Coordinates round down to blocks."
      ),
      new ScriptApiRegistry.Module(
         "EntityQuery", new ScriptEntities(), ScriptApiRegistry.ThreadPolicy.MAIN_THREAD_ONLY, "WORLD", "Loaded entities only. Distance ties use UUID order."
      ),
      new ScriptApiRegistry.Module(
         "RayTrace", new ScriptRayTrace(), ScriptApiRegistry.ThreadPolicy.MAIN_THREAD_ONLY, "WORLD", "Distance in blocks. Tracing stops at unloaded chunks."
      ),
      new ScriptApiRegistry.Module(
         "Teleport",
         new ScriptTeleport(),
         ScriptApiRegistry.ThreadPolicy.MAIN_THREAD_ONLY,
         "WORLD",
         "Loaded chunks only. Cross-dimension travel requires ALLOW."
      ),
      new ScriptApiRegistry.Module(
         "Navigation",
         new ScriptNavigation(),
         ScriptApiRegistry.ThreadPolicy.MAIN_THREAD_ONLY,
         "ENTITY",
         "Native pathfinding. Probes are limited to once every 10 ticks per mob."
      ),
      new ScriptApiRegistry.Module(
         "Scheduler", new ScriptScheduler(), ScriptApiRegistry.ThreadPolicy.MAIN_THREAD_ONLY, "SCRIPT", "Server ticks. Script-scoped callbacks by default."
      ),
      new ScriptApiRegistry.Module(
         "events",
         new ScriptEvents(() -> false),
         ScriptApiRegistry.ThreadPolicy.MAIN_THREAD_ONLY,
         "SCRIPT_PAGE",
         "NeoForge game bus, server thread only. on returns an ID. off/has/offAll/list are page-local. list returns immutable id/eventClass records. Deleted, disabled or reloaded pages are unregistered by the next server tick."
      ),
      new ScriptApiRegistry.Module(
         "Async",
         new ScriptAsync(),
         ScriptApiRegistry.ThreadPolicy.MAIN_THREAD_ONLY,
         "SCRIPT",
         "Wall-clock milliseconds. Detached jobs run in workers. Script callbacks run on the server."
      ),
      new ScriptApiRegistry.Module(
         "Debug", new ScriptDebug(), ScriptApiRegistry.ThreadPolicy.ANY_THREAD, "SERVER", "Bounded diagnostics. Capture and metrics require the server thread."
      ),
      new ScriptApiRegistry.Module(
         "Cooldown", new ScriptCooldowns(), ScriptApiRegistry.ThreadPolicy.MAIN_THREAD_ONLY, "SERVER", "Server ticks. Runtime state per owner and ID."
      )
   );
   private static final Map<String, Class<?>> ROOTS = rootsMap();
   private static final List<ScriptApiRegistry.Entry> ENTRIES = buildEntries();
   private static final Set<String> CLIENT_ONLY = ENTRIES.stream()
      .filter(entry -> entry.threadPolicy == ScriptApiRegistry.ThreadPolicy.CLIENT_THREAD_ONLY)
      .map(ScriptApiRegistry.Entry::publicName)
      .collect(Collectors.toUnmodifiableSet());

   private ScriptApiRegistry() {
   }

   public static Map<String, Class<?>> roots() {
      return ROOTS;
   }

   public static List<ScriptApiRegistry.Entry> entries() {
      return ENTRIES;
   }

   public static boolean isClientOnly(String publicName) {
      return CLIENT_ONLY.contains(publicName);
   }

   public static void bind(Map<String, Object> bindings) {
      for (ScriptApiRegistry.Module module : MODULES) {
         if (!module.name.equals("events")) {
            bindings.put(module.name.equals("Math") ? "CNPCPlusMath" : module.name, module.tool);
         }
      }
   }

   public static void extendJavaScriptMath(ScriptEngine engine) throws ScriptException {
      TreeSet<String> functions = new TreeSet<>();

      for (ScriptApiRegistry.Entry entry : ENTRIES) {
         String name = entry.publicName;
         if (name.startsWith("Math.") && name.indexOf(46, 5) < 0) {
            functions.add(name.substring(5));
         }
      }

      StringBuilder code = new StringBuilder("(function(api){");

      for (String name : functions) {
         int count = ENTRIES.stream().filter(entryx -> entryx.publicName.equals("Math." + name)).findFirst().orElseThrow().parameters.size();
         String args = IntStream.range(0, count).mapToObj(i -> "a" + i).collect(Collectors.joining(","));
         code.append("Object.defineProperty(Math,'")
            .append(name)
            .append("',{ value:function(")
            .append(args)
            .append("){return api.")
            .append(name)
            .append('(')
            .append(args)
            .append(");}, configurable:true });");
      }

      engine.eval(code.append("})(CNPCPlusMath)").toString());
   }

   private static Map<String, Class<?>> rootsMap() {
      Map<String, Class<?>> roots = new LinkedHashMap<>();

      for (ScriptApiRegistry.Module module : MODULES) {
         roots.put(module.name, module.tool.getClass());
      }

      roots.put("CNPCPlusMath", ScriptMath.class);
      return Map.copyOf(roots);
   }

   private static List<ScriptApiRegistry.Entry> buildEntries() {
      ArrayList<ScriptApiRegistry.Entry> entries = new ArrayList<>();

      for (ScriptApiRegistry.Module module : MODULES) {
         methods(entries, module, module.name, module.tool.getClass());

         for (Class<?> type : module.tool.getClass().getClasses()) {
            if (type == ScriptUI.Scale.class
               || type == ScriptUI.Layout.class
               || type.isRecord()
               || Set.of(
                     ScriptEntities.Query.class,
                     ScriptScheduler.TaskHandle.class,
                     ScriptScheduler.TaskGroup.class,
                     ScriptAsync.Task.class,
                     ScriptAsync.Group.class
                  )
                  .contains(type)) {
               methods(entries, module, module.name + "." + type.getSimpleName(), type);
            }
         }
      }

      ScriptApiRegistry.Module math = MODULES.get(0);
      methods(entries, math, "Math.Position", Position.class);
      ScriptApiRegistry.Module shared = new ScriptApiRegistry.Module(
         "Shared", math.tool, ScriptApiRegistry.ThreadPolicy.ANY_THREAD, "VALUE", "Immutable shared results."
      );
      methods(entries, shared, "OperationResult", OperationResult.class);
      methods(entries, shared, "Diagnostic", OperationResult.Diagnostic.class);
      entries.sort(Comparator.comparing(ScriptApiRegistry.Entry::publicName).thenComparing(entry -> entry.parameters.toString()));
      return List.copyOf(entries);
   }

   private static void methods(List<ScriptApiRegistry.Entry> entries, ScriptApiRegistry.Module module, String path, Class<?> type) {
      for (Method method : type.getDeclaredMethods()) {
         if (Modifier.isPublic(method.getModifiers())
            && !Modifier.isStatic(method.getModifiers())
            && !method.isSynthetic()
            && !Set.of("equals", "hashCode", "toString").contains(method.getName())) {
            List<ScriptApiRegistry.Parameter> parameters = Arrays.stream(method.getParameters())
               .map(p -> new ScriptApiRegistry.Parameter(p.getName(), p.getType().getSimpleName()))
               .toList();
            ScriptApiRegistry.ThreadPolicy policy = module.threadPolicy;
            if (module.name.equals("Debug") && Set.of("getMetrics", "capture").contains(method.getName())) {
               policy = ScriptApiRegistry.ThreadPolicy.MAIN_THREAD_ONLY;
            } else if (type == ScriptRayTrace.Result.class && method.getName().equals("entity")) {
               policy = ScriptApiRegistry.ThreadPolicy.MAIN_THREAD_ONLY;
            } else if (type.isRecord()
               || type == Position.class
               || type == ScriptAsync.Task.class && Set.of("getState", "getError", "isCancelled", "isDone").contains(method.getName())) {
               policy = ScriptApiRegistry.ThreadPolicy.ANY_THREAD;
            }

            String side = policy == ScriptApiRegistry.ThreadPolicy.MAIN_THREAD_ONLY
               ? "SERVER"
               : (policy == ScriptApiRegistry.ThreadPolicy.CLIENT_THREAD_ONLY ? "CLIENT" : "BOTH");
            entries.add(
               new ScriptApiRegistry.Entry(
                  path + "." + method.getName(),
                  module.name,
                  parameters,
                  method.getReturnType().getSimpleName(),
                  side,
                  policy,
                  module.lifecycle,
                  "4.2.0",
                  null,
                  List.of("NeoForge 1.21.1"),
                  module.notes
               )
            );
         }
      }
   }

   public record Entry(
      String publicName,
      String module,
      List<ScriptApiRegistry.Parameter> parameters,
      String returnType,
      String side,
      ScriptApiRegistry.ThreadPolicy threadPolicy,
      String lifecycle,
      String since,
      String deprecatedSince,
      List<String> supportedVersions,
      String behaviorNotes
   ) {
   }

   private record Module(String name, Object tool, ScriptApiRegistry.ThreadPolicy threadPolicy, String lifecycle, String notes) {
   }

   public record Parameter(String name, String type) {
   }

   public enum ThreadPolicy {
      ANY_THREAD,
      MAIN_THREAD_ONLY,
      CLIENT_THREAD_ONLY,
      SNAPSHOT_ONLY;
   }
}
