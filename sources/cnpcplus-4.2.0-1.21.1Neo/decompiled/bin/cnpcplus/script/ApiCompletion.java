package bin.cnpcplus.script;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import top.cnpcplus.api.script.ScriptMetadataApi;
import top.cnpcplus.script.ExtraScriptHook;
import top.cnpcplus.script.tools.ScriptApiRegistry;

public final class ApiCompletion {
   private static final Pattern FUNCTION = Pattern.compile("\\bfunction\\s+(\\w+)\\s*\\(\\s*([\\w$]+)[^)]*\\)\\s*\\{");
   private static final Pattern ASSIGN = Pattern.compile("\\b(?:var|let|const)\\s+([\\w$]+)\\s*=\\s*([^;\\n]+)");
   private static final Pattern NAMED_FUNCTION = Pattern.compile("\\bfunction\\s+([$_\\p{L}][$_\\p{L}\\p{N}\\p{M}]*)\\s*\\(");
   private static final Pattern HOOK_NAME = Pattern.compile("[$_\\p{L}][$_\\p{L}\\p{N}\\p{M}]*");
   private static final Map<Class<?>, List<ApiCompletion.Entry>> CACHE = new ConcurrentHashMap<>();
   private static final String API = "noppes.npcs.api.";

   private ApiCompletion() {
   }

   public static ApiCompletion.Result complete(String text, int cursor, String context, List<String> hooks) {
      cursor = Math.max(0, Math.min(text.length(), cursor));
      String code = ScriptLexical.mask(text);
      if (ScriptLexical.mask(text.substring(0, cursor) + "X").charAt(cursor) != 'X') {
         return new ApiCompletion.Result(cursor, List.of());
      }

      int start = cursor;

      while (start > 0 && Character.isJavaIdentifierPart(code.charAt(start - 1))) {
         start--;
      }

      String prefix = code.substring(start, cursor);
      Map<String, Type> roots = roots(code, cursor, context);
      int dot = skipSpace(code, start - 1);
      List<ApiCompletion.Entry> choices = new ArrayList<>();
      if (dot >= 0 && code.charAt(dot) == '.') {
         choices.addAll(members(raw(resolve(expressionBefore(code, dot), roots, 0))));
      } else {
         boolean declaration = code.substring(0, start).matches("(?s).*\\bfunction\\s+");
         Map<String, ApiCompletion.Entry> functions = new LinkedHashMap<>();

         for (String hook : hooks) {
            if (hook != null && HOOK_NAME.matcher(hook).matches()) {
               functions.put(
                  hook,
                  new ApiCompletion.Entry(
                     hook, declaration ? hook : hook + "(", hook + "(event) [" + ScriptHookMetadata.hookSource(context, hook) + " hook]", null, !declaration
                  )
               );
            }
         }

         Matcher matcher = NAMED_FUNCTION.matcher(code);

         while (matcher.find()) {
            String name = matcher.group(1);
            functions.putIfAbsent(name, new ApiCompletion.Entry(name, declaration ? name : name + "(", name + "(...) [script]", null, !declaration));
         }

         choices.addAll(functions.values());
         if (!declaration) {
            for (Map.Entry<String, Type> root : roots.entrySet()) {
               choices.add(new ApiCompletion.Entry(root.getKey(), root.getKey(), root.getKey() + " : " + label(root.getValue()), root.getValue(), false));
            }

            choices.add(new ApiCompletion.Entry("log", "log(", "log(Object) : void", void.class, true));
            choices.add(new ApiCompletion.Entry("dump", "dump(", "dump(Object) : String", String.class, true));
         }
      }

      String lower = prefix.toLowerCase(Locale.ROOT);
      choices.removeIf(entry -> !entry.name().toLowerCase(Locale.ROOT).startsWith(lower));
      choices.sort(
         Comparator.<ApiCompletion.Entry, Boolean>comparing(entry -> !entry.name().startsWith(prefix))
            .thenComparing(ApiCompletion.Entry::name)
            .thenComparing(ApiCompletion.Entry::signature)
      );
      return new ApiCompletion.Result(start, choices);
   }

   public static List<ApiCompletion.Entry> hint(String text, int cursor, String context) {
      String code = ScriptLexical.mask(text.substring(0, Math.min(cursor, text.length())));
      int depth = 0;

      for (int i = code.length() - 1; i >= 0; i--) {
         char c = code.charAt(i);
         if (c == ')') {
            depth++;
         }

         if (c == '(' && depth-- <= 0) {
            String call = expressionBefore(code, i);
            int dot = call.lastIndexOf(46);
            if (dot < 0) {
               return List.of();
            }

            String name = call.substring(dot + 1).trim();
            Type owner = resolve(call.substring(0, dot), roots(ScriptLexical.mask(text), cursor, context), 0);
            return members(raw(owner)).stream().filter(entry -> entry.method() && entry.name().equals(name)).toList();
         }
      }

      return List.of();
   }

   private static Map<String, Type> roots(String code, int cursor, String context) {
      Map<String, Type> roots = new LinkedHashMap<>();
      Class<?> base = load("noppes.npcs.api.event." + (context.equals("BlockDoorEvent") ? "BlockEvent" : context));
      String eventName = "event";
      String function = "";
      int scope = 0;
      Matcher matcher = FUNCTION.matcher(code);

      while (matcher.find() && matcher.end() <= cursor) {
         int end = closing(code, matcher.end() - 1, '{', '}');
         if (end < 0 || cursor <= end) {
            eventName = matcher.group(2);
            function = matcher.group(1);
            scope = matcher.end();
         }
      }

      Class<?> event = eventClass(base, function);
      if (event != null) {
         roots.put(eventName, event);
      }

      if (context.equals("BlockEvent") || context.equals("BlockDoorEvent")) {
         roots.put(eventName + ".block", load("noppes.npcs.api.block." + (context.equals("BlockDoorEvent") ? "IBlockScriptedDoor" : "IBlockScripted")));
      }

      roots.put("PosZero", load("noppes.npcs.api.IPos"));
      roots.put("CNPCPlusLog", Logger.class);
      roots.putAll(ScriptApiRegistry.roots());

      String contextId = switch (context) {
         case "NpcEvent" -> "cnpcplus:npc";
         case "PlayerEvent" -> "cnpcplus:player";
         case "BlockEvent" -> "cnpcplus:block";
         case "BlockDoorEvent" -> "cnpcplus:block_door";
         case "ItemEvent" -> "cnpcplus:item";
         case "ForgeEvent" -> "cnpcplus:forge_event";
         default -> "cnpcplus:unknown";
      };

      for (ScriptMetadataApi.GlobalDescriptor global : ScriptMetadataApi.globals(contextId)) {
         Class<?> type = load(global.typeName());
         if (type != null) {
            roots.putIfAbsent(global.name(), type);
         }
      }

      for (String name : new String[]{"AnimationType", "EntitiesType", "RoleType", "JobType", "SideType", "PotionEffectType", "ParticleType"}) {
         roots.put(name, load("noppes.npcs.api.constants." + name));
      }

      matcher = ASSIGN.matcher(code.substring(scope, Math.max(scope, Math.min(cursor, code.length()))));

      while (matcher.find()) {
         roots.put(matcher.group(1), resolve(matcher.group(2), roots, 0));
      }

      roots.values().removeIf(Objects::isNull);
      return roots;
   }

   public static Class<?> hookEventType(String context, String hook) {
      Class<?> base = load("noppes.npcs.api.event." + (context.equals("BlockDoorEvent") ? "BlockEvent" : context));
      Class<?> result = eventClass(base, hook);
      return result == base ? null : result;
   }

   private static Class<?> eventClass(Class<?> base, String function) {
      if (base == null) {
         return null;
      }

      String name = function.toLowerCase(Locale.ROOT);
      switch (name) {
         case "tick":
            name = "update";
            break;
         case "tickfix":
            if (base.getSimpleName().equals("ItemEvent")) {
               return ExtraScriptHook.ItemTickEvent.class;
            }

            return eventClass(base, "tick");
         case "timer":
            if (base.getSimpleName().equals("ItemEvent")) {
               return ExtraScriptHook.ItemTimerEvent.class;
            }
            break;
         case "kill":
            name = "killedentity";
            break;
         case "collide":
            name = base.getSimpleName().equals("BlockEvent") ? "collided" : "collide";
            break;
         case "broken":
            name = "break";
            break;
         case "rainfilled":
            name = "rainfill";
            break;
         case "fallenupon":
            name = "entityfallenupon";
            break;
         case "dialog":
            return load("noppes.npcs.api.event.DialogEvent$OpenEvent");
         case "dialogoption":
            return load("noppes.npcs.api.event.DialogEvent$OptionEvent");
         case "dialogclose":
            return load("noppes.npcs.api.event.DialogEvent$CloseEvent");
         case "customguibutton":
            return load("noppes.npcs.api.event.CustomGuiEvent$ButtonEvent");
         case "customguiscroll":
            return load("noppes.npcs.api.event.CustomGuiEvent$ScrollEvent");
         case "customguiclosed":
            return load("noppes.npcs.api.event.CustomGuiEvent$CloseEvent");
         case "customguislot":
            return load("noppes.npcs.api.event.CustomGuiEvent$SlotEvent");
         case "customguislotclicked":
            return load("noppes.npcs.api.event.CustomGuiEvent$SlotClickEvent");
         case "customchestclosed":
            return load("noppes.npcs.api.event.CustomContainerEvent$CloseEvent");
         case "customchestclicked":
            return load("noppes.npcs.api.event.CustomContainerEvent$SlotClickedEvent");
         case "projectiletick":
            return load("noppes.npcs.api.event.ProjectileEvent$UpdateEvent");
         case "projectileimpact":
            return load("noppes.npcs.api.event.ProjectileEvent$ImpactEvent");
         case "queststart":
            return load("noppes.npcs.api.event.QuestEvent$QuestStartEvent");
         case "questcompleted":
            return load("noppes.npcs.api.event.QuestEvent$QuestCompletedEvent");
         case "questturnin":
            return load("noppes.npcs.api.event.QuestEvent$QuestTurnedInEvent");
         case "scriptcommand":
            return load("noppes.npcs.api.event.WorldEvent$ScriptCommandEvent");
      }

      for (Class<?> nested : base.getDeclaredClasses()) {
         if (nested.getSimpleName().replace("Event", "").equalsIgnoreCase(name)) {
            return nested;
         }
      }

      return base;
   }

   public static List<ApiCompletion.Entry> members(Class<?> owner) {
      if (owner != null && owner != Object.class && !owner.isPrimitive()) {
         List<ApiCompletion.Entry> cached = CACHE.get(owner);
         if (cached != null) {
            return cached;
         }

         Map<String, ApiCompletion.Entry> entries = new TreeMap<>();
         collectMembers(owner, entries);
         Class<?> runtime = runtimeWrapper(owner);
         if (runtime != null) {
            collectMembers(runtime, entries);
         }

         if (owner.isArray()) {
            entries.put("length", new ApiCompletion.Entry("length", "length", "length : int", int.class, false));
         }

         cached = List.copyOf(entries.values());
         CACHE.put(owner, cached);
         return cached;
      } else {
         return List.of();
      }
   }

   public static Class<?> runtimeWrapper(Class<?> owner) {
      if (owner == null) {
         return null;
      }

      if (owner.getName().equals("noppes.npcs.api.NpcAPI")) {
         return load("noppes.npcs.api.wrapper.WrapperNpcAPI");
      }

      if (owner.getName().equals("noppes.npcs.api.entity.data.role.IJobPuppet")) {
         return load("noppes.npcs.roles.JobPuppet");
      }

      if (owner.getName().equals("noppes.npcs.api.entity.data.role.IJobPuppet$IJobPuppetPart")) {
         return load("noppes.npcs.roles.JobPuppet$PartConfig");
      }

      if (owner.isInterface() && owner.getName().startsWith("noppes.npcs.api.")) {
         String simple = owner.getSimpleName();
         if (!simple.startsWith("I")) {
            return null;
         }

         String wrapper = switch (simple) {
            case "ICustomNpc" -> "NPCWrapper";
            case "IEntity" -> "EntityWrapper";
            case "IEntityLiving" -> "EntityLivingBaseWrapper";
            case "IMob" -> "EntityLivingWrapper";
            case "IItemStack" -> "ItemStackWrapper";
            case "INbt" -> "NBTWrapper";
            case "IPos" -> "BlockPosWrapper";
            default -> simple.substring(1) + "Wrapper";
         };
         Class<?> runtime = load("noppes.npcs.api.wrapper." + wrapper);
         if (runtime != null && owner.isAssignableFrom(runtime)) {
            return runtime;
         }

         for (Class<?> parent : owner.getInterfaces()) {
            runtime = runtimeWrapper(parent);
            if (runtime != null) {
               return runtime;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static void collectMembers(Class<?> owner, Map<String, ApiCompletion.Entry> entries) {
      Field[] fields;
      Method[] methods;
      try {
         fields = owner.getFields();
         methods = owner.getMethods();
      } catch (LinkageError | SecurityException unavailable) {
         return;
      }

      for (Field field : fields) {
         entries.putIfAbsent(
            "field:" + field.getName(),
            new ApiCompletion.Entry(field.getName(), field.getName(), field.getName() + " : " + label(field.getGenericType()), field.getGenericType(), false)
         );
      }

      for (Method method : methods) {
         if (method.getDeclaringClass() != Object.class && !method.isSynthetic() && !method.isBridge()) {
            StringBuilder signature = new StringBuilder(method.getName()).append('(');
            Type[] params = method.getGenericParameterTypes();

            for (int i = 0; i < params.length; i++) {
               if (i != 0) {
                  signature.append(", ");
               }

               signature.append(label(params[i]));
               if (method.getParameters()[i].isNamePresent()) {
                  signature.append(' ').append(method.getParameters()[i].getName());
               }
            }

            signature.append(") : ").append(label(method.getGenericReturnType()));
            ApiCompletion.Entry entry = new ApiCompletion.Entry(
               method.getName(), method.getName() + (params.length == 0 ? "()" : "("), signature.toString(), method.getGenericReturnType(), true
            );
            entries.putIfAbsent(method.getName() + Arrays.toString(method.getParameterTypes()), entry);
            if (params.length == 0 && method.getName().startsWith("get") && method.getName().length() > 3 && method.getReturnType() != void.class) {
               String property = Character.toLowerCase(method.getName().charAt(3)) + method.getName().substring(4);
               entries.putIfAbsent(
                  "field:" + property,
                  new ApiCompletion.Entry(property, property, property + " : " + label(entry.type()) + " [" + method.getName() + "()]", entry.type(), false)
               );
            }
         }
      }
   }

   private static Type resolve(String expression, Map<String, Type> roots, int depth) {
      if (depth > 12) {
         return null;
      }

      expression = expression.trim();
      int i = 0;

      while (i < expression.length() && Character.isJavaIdentifierPart(expression.charAt(i))) {
         i++;
      }

      Type type = roots.get(expression.substring(0, i));

      while (type != null && i < expression.length()) {
         while (i < expression.length() && Character.isWhitespace(expression.charAt(i))) {
            i++;
         }

         if (i == expression.length()) {
            break;
         }

         if (expression.charAt(i) == '[') {
            int end = closing(expression, i, '[', ']');
            if (end < 0) {
               return null;
            }

            type = element(type);
            i = end + 1;
         } else {
            if (expression.charAt(i++) != '.') {
               return null;
            }

            while (i < expression.length() && Character.isWhitespace(expression.charAt(i))) {
               i++;
            }

            int start = i;

            while (i < expression.length() && Character.isJavaIdentifierPart(expression.charAt(i))) {
               i++;
            }

            String member = expression.substring(start, i);

            while (i < expression.length() && Character.isWhitespace(expression.charAt(i))) {
               i++;
            }

            boolean call = i < expression.length() && expression.charAt(i) == '(';
            Type contextual = roots.get(expression.substring(0, i).replaceAll("\\s+", ""));
            if (!call && contextual != null) {
               type = contextual;
            } else {
               int args = -1;
               if (call) {
                  int end = closing(expression, i, '(', ')');
                  if (end < 0) {
                     return null;
                  }

                  args = argumentCount(expression.substring(i + 1, end));
                  i = end + 1;
               }

               if (call && member.equals("get") && type instanceof ParameterizedType && List.class.isAssignableFrom(raw(type))) {
                  type = element(type);
               } else {
                  Type next = null;

                  for (ApiCompletion.Entry entry : members(raw(type))) {
                     if (entry.name().equals(member)
                        && entry.method() == call
                        && (!call || argumentCount(entry.signature().substring(entry.signature().indexOf(40) + 1, entry.signature().indexOf(41))) == args)) {
                        if (next != null && !next.equals(entry.type())) {
                           return null;
                        }

                        next = entry.type();
                     }
                  }

                  type = next;
               }
            }
         }
      }

      return type;
   }

   private static Type element(Type type) {
      Class<?> raw = raw(type);
      if (raw != null && raw.isArray()) {
         return raw.getComponentType();
      } else {
         return type instanceof ParameterizedType parameterized ? parameterized.getActualTypeArguments()[0] : null;
      }
   }

   private static Class<?> raw(Type type) {
      if (type instanceof Class<?> clazz) {
         return clazz;
      } else if (type instanceof ParameterizedType parameterized) {
         return raw(parameterized.getRawType());
      } else if (type instanceof WildcardType wildcard) {
         return raw(wildcard.getUpperBounds()[0]);
      } else {
         return type instanceof TypeVariable<?> variable ? raw(variable.getBounds()[0]) : null;
      }
   }

   private static String label(Type type) {
      return type == null ? "?" : type.getTypeName().replaceAll("(?:[a-zA-Z_$][\\w$]*\\.)+", "").replace('$', '.');
   }

   private static Class<?> load(String name) {
      try {
         return Class.forName(name, false, ApiCompletion.class.getClassLoader());
      } catch (ClassNotFoundException | LinkageError ignored) {
         return null;
      }
   }

   private static int skipSpace(String code, int i) {
      while (i >= 0 && Character.isWhitespace(code.charAt(i))) {
         i--;
      }

      return i;
   }

   private static String expressionBefore(String code, int end) {
      int i = skipSpace(code, end - 1);
      int nesting = 0;

      while (i >= 0) {
         char c = code.charAt(i);
         if (c == ')' || c == ']') {
            nesting++;
         } else if (c != '(' && c != '[') {
            if (nesting == 0 && !Character.isJavaIdentifierPart(c) && c != '.' && c != ' ' && c != '\t') {
               break;
            }
         } else {
            if (nesting == 0) {
               break;
            }

            nesting--;
         }

         i--;
      }

      return code.substring(i + 1, end).trim().replaceFirst("^(?:return|throw|var|let|const)\\s+", "");
   }

   private static int closing(String code, int start, char open, char close) {
      int level = 0;

      for (int i = start; i < code.length(); i++) {
         if (code.charAt(i) == open) {
            level++;
         }

         if (code.charAt(i) == close) {
            if (--level == 0) {
               return i;
            }
         }
      }

      return -1;
   }

   private static int argumentCount(String code) {
      if (code.trim().isEmpty()) {
         return 0;
      }

      int count = 1;
      int depth = 0;

      for (char c : code.toCharArray()) {
         if (c == '(' || c == '[' || c == '{' || c == '<') {
            depth++;
         }

         if (c == ')' || c == ']' || c == '}' || c == '>') {
            depth--;
         }

         if (c == ',' && depth == 0) {
            count++;
         }
      }

      return count;
   }

   public record Entry(String name, String insert, String signature, Type type, boolean method) {
   }

   public record Result(int start, List<ApiCompletion.Entry> entries) {
   }
}
