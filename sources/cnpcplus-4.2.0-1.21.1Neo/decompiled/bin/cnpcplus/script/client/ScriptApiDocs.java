package bin.cnpcplus.script.client;

import bin.cnpcplus.script.ScriptHookMetadata;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.WildcardType;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.language.ModFileScanData;
import net.neoforged.neoforgespi.language.ModFileScanData.AnnotationData;
import net.neoforged.neoforgespi.language.ModFileScanData.ClassData;
import noppes.npcs.controllers.ScriptContainer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Type;
import org.spongepowered.asm.mixin.transformer.meta.MixinMerged;
import top.cnpcplus.script.tools.ScriptApiRegistry;

public final class ScriptApiDocs {
   public static final String UNKNOWN = "?";
   private static final String API = "noppes.npcs.api.";
   private static List<ScriptApiDocs.Line> cached;

   private ScriptApiDocs() {
   }

   public static List<ScriptApiDocs.Line> lines() {
      if (cached != null) {
         return cached;
      }

      Set<Class<?>> classes = new LinkedHashSet<>();

      try (InputStream stream = ScriptApiDocs.class.getResourceAsStream("/assets/cnpcplus/api-classes.txt")) {
         if (stream != null) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
               for (String name : reader.lines().toList()) {
                  addClass(classes, name);
               }
            }
         }
      } catch (IOException var9) {
      }

      discover(classes);
      Map<String, String> sources = new HashMap<>();
      cached = index(new ArrayList<>(classes), new HashMap<>(ScriptContainer.Data), namex -> sources.computeIfAbsent(namex, ScriptApiDocs::modSource));
      return cached;
   }

   private static void discover(Set<Class<?>> classes) {
      ModList mods = ModList.get();
      if (mods != null) {
         for (IModFileInfo info : mods.getModFiles()) {
            try {
               ModFileScanData scan = info.getFile().getScanResult();
               if (scan != null) {
                  Set<String> mixins = new HashSet<>();
                  Set<String> apiMixins = new HashSet<>();
                  boolean addon = info.getMods()
                     .stream()
                     .anyMatch(mod -> mod.getDependencies().stream().anyMatch(dependency -> dependency.getModId().equals("customnpcs")));

                  for (AnnotationData annotation : scan.getAnnotations()) {
                     if (annotation.annotationType().getClassName().equals("org.spongepowered.asm.mixin.Mixin")) {
                        String mixin = annotation.clazz().getClassName();
                        mixins.add(mixin);

                        for (String key : List.of("value", "targets")) {
                           Object var14 = annotation.annotationData().get(key);
                           if (var14 instanceof List) {
                              for (Object target : (List)var14) {
                                 String name = target instanceof Type type ? type.getClassName() : String.valueOf(target);
                                 if (name.startsWith("noppes.npcs.api.") || name.startsWith("noppes.npcs.entity.")) {
                                    addon = true;
                                    apiMixins.add(mixin);
                                    addClass(classes, name);
                                 }
                              }
                           }
                        }
                     }
                  }

                  for (ClassData type : scan.getClasses()) {
                     String name = type.clazz().getClassName();
                     if (apiMixins.contains(name)) {
                        for (Type contract : type.interfaces()) {
                           addClass(classes, contract.getClassName());
                        }
                     }

                     if (!mixins.contains(name) && !name.contains(".mixin.")) {
                        if (name.startsWith("noppes.")
                           && type.interfaces().stream().anyMatch(contractx -> contractx.getClassName().startsWith("noppes.npcs.api."))) {
                           addClass(classes, name);
                        } else if (addon && external(name) && (name.contains(".api.") || name.endsWith("API") || name.endsWith("Api"))) {
                           addClass(classes, name);
                        }
                     }
                  }
               }
            } catch (LinkageError | RuntimeException var18) {
            }
         }
      }
   }

   private static void addClass(Set<Class<?>> classes, String name) {
      if (!name.contains(".mixin.") && !name.contains(".mixins.")) {
         try {
            classes.add(Class.forName(name, false, ScriptApiDocs.class.getClassLoader()));
         } catch (ClassNotFoundException | LinkageError | RuntimeException var3) {
         }
      }
   }

   public static List<ScriptApiDocs.Line> index(List<Class<?>> classes, Function<String, String> sourceOf) {
      return index(classes, Map.of(), sourceOf);
   }

   public static List<ScriptApiDocs.Line> index(List<Class<?>> classes, Map<String, ?> globals, Function<String, String> sourceOf) {
      Map<String, ScriptApiDocs.Line> result = new TreeMap<>();
      List<ScriptApiRegistry.Entry> registry = ScriptApiRegistry.entries();
      Map<String, Class<?>> roots = ScriptApiRegistry.roots();

      for (ScriptApiRegistry.Entry entry : registry) {
         String parameters = entry.parameters().stream().map(parameterx -> parameterx.name() + ": " + parameterx.type()).collect(Collectors.joining(", "));
         String signature = entry.publicName()
            + "("
            + parameters
            + ") : "
            + entry.returnType()
            + " ["
            + entry.threadPolicy()
            + ", "
            + entry.lifecycle()
            + "] "
            + entry.behaviorNotes();
         put(result, new ScriptApiDocs.Line("+ / CNPCplus / " + entry.module(), entry.module(), signature, "CNPCplus", true));
      }

      Map<Class<?>, Set<String>> originals = new HashMap<>();
      Set<Class<?>> extraTypes = new LinkedHashSet<>();

      for (Entry<String, ?> global : globals.entrySet()) {
         if (!roots.containsKey(global.getKey())) {
            Object value = global.getValue();
            if (value != null) {
               Class<?> owner = value instanceof Class<?> type ? type : value.getClass();
               if (external(owner.getName())) {
                  String origin = sourceOf.apply(owner.getName());
                  put(result, new ScriptApiDocs.Line("+ / " + origin, owner.getName(), global.getKey() + " : " + owner.getSimpleName(), origin, true));
                  extraTypes.add(owner);
               }
            }
         }
      }

      for (Class<?> owner : classes) {
         if (external(owner.getName())) {
            extraTypes.add(owner);
         } else {
            try {
               String source = sourceOf.apply(owner.getName());
               String group = "CNPC / " + owner.getPackageName().replace("noppes.npcs.api.", "");
               Set<String> declaredOriginal = originals.computeIfAbsent(owner, ScriptApiDocs::originalMembers);
               if (owner.getName().startsWith("noppes.npcs.api.") && !owner.getName().startsWith("noppes.npcs.api.wrapper.")) {
                  for (Field field : owner.getDeclaredFields()) {
                     if (Modifier.isPublic(field.getModifiers()) && !field.isSynthetic()) {
                        boolean extra = declaredOriginal != null && !declaredOriginal.contains(field.getName() + ":" + Type.getDescriptor(field.getType()));
                        String origin = extra ? "?" : source;
                        put(
                           result,
                           new ScriptApiDocs.Line(
                              extra ? "+ / " + origin : group, owner.getName(), field.getName() + " : " + label(field.getGenericType()), origin, extra
                           )
                        );
                        if (extra) {
                           addTypes(extraTypes, field.getGenericType());
                        }
                     }
                  }

                  for (Method method : owner.getDeclaredMethods()) {
                     if (exposed(method)) {
                        MixinMerged merged = method.getAnnotation(MixinMerged.class);
                        boolean extra = merged != null
                           || declaredOriginal != null && !declaredOriginal.contains(method.getName() + Type.getMethodDescriptor(method));
                        String origin = extra ? (merged == null ? "?" : sourceOf.apply(merged.mixin())) : source;
                        put(result, new ScriptApiDocs.Line(extra ? "+ / " + origin : group, owner.getName(), signature(method), origin, extra));
                        if (extra) {
                           addTypes(extraTypes, method.getGenericReturnType());

                           for (java.lang.reflect.Type parameter : method.getGenericParameterTypes()) {
                              addTypes(extraTypes, parameter);
                           }
                        }
                     }
                  }
               }

               Class<?> runtime = ApiCompletion.runtimeWrapper(owner);
               if (runtime == null) {
                  runtime = owner;
               }

               for (Method method : runtime.getMethods()) {
                  if (exposed(method)) {
                     Set<String> original = originals.computeIfAbsent(method.getDeclaringClass(), ScriptApiDocs::originalMembers);
                     MixinMerged merged = method.getAnnotation(MixinMerged.class);
                     if (merged != null
                        || external(method.getDeclaringClass().getName())
                        || original == null
                        || !original.contains(method.getName() + Type.getMethodDescriptor(method))) {
                        String contributor = merged == null ? method.getDeclaringClass().getName() : merged.mixin();
                        String origin = original == null && merged == null ? "?" : sourceOf.apply(contributor);
                        put(result, new ScriptApiDocs.Line("+ / " + origin, owner.getName(), signature(method), origin, true));
                        addTypes(extraTypes, method.getGenericReturnType());

                        for (java.lang.reflect.Type parameter : method.getGenericParameterTypes()) {
                           addTypes(extraTypes, parameter);
                        }
                     }
                  }
               }

               for (Field field : runtime.getFields()) {
                  if (!field.isSynthetic() && !field.getName().contains("$")) {
                     Set<String> original = originals.computeIfAbsent(field.getDeclaringClass(), ScriptApiDocs::originalMembers);
                     if (original == null || !original.contains(field.getName() + ":" + Type.getDescriptor(field.getType()))) {
                        String origin = original == null ? "?" : sourceOf.apply(field.getDeclaringClass().getName());
                        if (field.getDeclaringClass().getName().startsWith("noppes.")) {
                           origin = "?";
                        }

                        put(
                           result,
                           new ScriptApiDocs.Line("+ / " + origin, owner.getName(), field.getName() + " : " + label(field.getGenericType()), origin, true)
                        );
                        addTypes(extraTypes, field.getGenericType());
                     }
                  }
               }
            } catch (LinkageError | RuntimeException var27) {
            }
         }
      }

      Set<Class<?>> visited = new HashSet<>();

      while (!extraTypes.isEmpty()) {
         Class<?> owner = extraTypes.iterator().next();
         extraTypes.remove(owner);
         if (owner.isArray()) {
            owner = owner.getComponentType();
         }

         if (visited.add(owner) && !owner.isPrimitive() && external(owner.getName())) {
            try {
               String origin = sourceOf.apply(owner.getName());
               if (!"?".equals(origin)) {
                  for (Method method : owner.getMethods()) {
                     if (exposed(method)) {
                        put(result, new ScriptApiDocs.Line("+ / " + origin, owner.getName(), signature(method), origin, true));
                        addTypes(extraTypes, method.getGenericReturnType());

                        for (java.lang.reflect.Type parameter : method.getGenericParameterTypes()) {
                           addTypes(extraTypes, parameter);
                        }
                     }
                  }

                  for (Field field : owner.getFields()) {
                     if (!field.isSynthetic()) {
                        put(
                           result,
                           new ScriptApiDocs.Line("+ / " + origin, owner.getName(), field.getName() + " : " + label(field.getGenericType()), origin, true)
                        );
                        addTypes(extraTypes, field.getGenericType());
                     }
                  }
               }
            } catch (LinkageError | RuntimeException var26) {
            }
         }
      }

      return List.copyOf(result.values());
   }

   public static List<ScriptApiDocs.Line> hooks(String context, List<String> methods) {
      Map<String, ScriptApiDocs.Line> result = new TreeMap<>();

      for (String method : methods) {
         if (method != null && method.matches("[$_\\p{L}][$_\\p{L}\\p{N}\\p{M}]*")) {
            String source = hookSource(context, method);
            boolean extra = !source.equals("CNPC");
            put(result, new ScriptApiDocs.Line(extra ? "+ / " + source + " / hooks" : "CNPC / hooks", context, method + "(event)", source, extra));
         }
      }

      return List.copyOf(result.values());
   }

   public static String hookSource(String context, String hook) {
      return ScriptHookMetadata.hookSource(context, hook);
   }

   private static void put(Map<String, ScriptApiDocs.Line> lines, ScriptApiDocs.Line line) {
      lines.putIfAbsent(line.group() + "\n" + line.owner() + "\n" + line.signature(), line);
   }

   private static boolean exposed(Method method) {
      return Modifier.isPublic(method.getModifiers()) && !method.isBridge() && !method.isSynthetic() && method.getDeclaringClass() != Object.class;
   }

   private static boolean external(String name) {
      return !name.startsWith("noppes.")
         && !name.startsWith("java.")
         && !name.startsWith("javax.")
         && !name.startsWith("net.minecraft.")
         && !name.startsWith("net.neoforged.")
         && !name.startsWith("net.minecraftforge.")
         && !name.startsWith("com.mojang.")
         && !name.startsWith("org.spongepowered.");
   }

   private static void addTypes(Set<Class<?>> types, java.lang.reflect.Type type) {
      if (type instanceof Class<?> owner) {
         types.add(owner);
      } else if (type instanceof ParameterizedType generic) {
         addTypes(types, generic.getRawType());

         for (java.lang.reflect.Type argument : generic.getActualTypeArguments()) {
            addTypes(types, argument);
         }
      } else if (type instanceof GenericArrayType array) {
         addTypes(types, array.getGenericComponentType());
      } else if (type instanceof WildcardType wildcard) {
         for (java.lang.reflect.Type bound : wildcard.getUpperBounds()) {
            addTypes(types, bound);
         }

         for (java.lang.reflect.Type bound : wildcard.getLowerBounds()) {
            addTypes(types, bound);
         }
      }
   }

   private static String signature(Method method) {
      StringBuilder text = new StringBuilder(method.getName()).append('(');
      java.lang.reflect.Type[] params = method.getGenericParameterTypes();
      Parameter[] names = method.getParameters();

      for (int i = 0; i < params.length; i++) {
         if (i > 0) {
            text.append(", ");
         }

         text.append(label(params[i]));
         if (names[i].isNamePresent()) {
            text.append(' ').append(names[i].getName());
         }
      }

      return text.append(") : ").append(label(method.getGenericReturnType())).toString();
   }

   private static String label(java.lang.reflect.Type type) {
      return type.getTypeName().replaceAll("(?:[a-zA-Z_$][\\w$]*\\.)+", "").replace('$', '.');
   }

   private static Set<String> originalMembers(Class<?> owner) {
      try (InputStream stream = owner.getResourceAsStream("/" + owner.getName().replace('.', '/') + ".class")) {
         if (stream == null) {
            return null;
         }

         final Set<String> members = new HashSet<>();
         new ClassReader(stream).accept(new ClassVisitor(589824) {
            public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
               members.add(name + descriptor);
               return null;
            }

            public FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {
               members.add(name + ":" + descriptor);
               return null;
            }
         }, 7);
         return members;
      } catch (IOException | RuntimeException unavailable) {
         return null;
      }
   }

   private static String modSource(String name) {
      return ScriptHookMetadata.modSource(name);
   }

   public record Line(String group, String owner, String signature, String source, boolean extension) {
   }
}
