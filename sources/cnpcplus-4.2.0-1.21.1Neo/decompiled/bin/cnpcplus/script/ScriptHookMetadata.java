package bin.cnpcplus.script;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.language.ModFileScanData.ClassData;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;

public final class ScriptHookMetadata {
   private static final String UNKNOWN = "?";
   private static Set<String> nativeHooks;
   private static final Map<String, String> hookSources = new HashMap<>();
   private static Map<String, List<String>> eventCandidates;

   private ScriptHookMetadata() {
   }

   public static synchronized String hookSource(String context, String hook) {
      if (context.equals("ForgeEvent")) {
         return hookSources.computeIfAbsent(
            hook,
            name -> {
               ModList mods = ModList.get();
               if (mods == null) {
                  return "?";
               }

               if (eventCandidates == null) {
                  eventCandidates = new HashMap<>();

                  for (IModFileInfo file : mods.getModFiles()) {
                     for (ClassData metadata : file.getFile().getScanResult().getClasses()) {
                        String className = metadata.clazz().getClassName();
                        String simple = className.substring(className.lastIndexOf(46) + 1).replace("$", "");
                        if (!simple.isEmpty()) {
                           eventCandidates.computeIfAbsent(Character.toLowerCase(simple.charAt(0)) + simple.substring(1), ignored -> new ArrayList<>())
                              .add(className);
                        }
                     }
                  }
               }

               Set<String> origins = new HashSet<>();

               for (String className : eventCandidates.getOrDefault(name, List.of())) {
                  try {
                     Class<?> type = Class.forName(className, false, ScriptHookMetadata.class.getClassLoader());
                     if (Event.class.isAssignableFrom(type)) {
                        origins.add(modSource(className));
                     }
                  } catch (ClassNotFoundException | LinkageError var8) {
                  }
               }

               return origins.size() == 1 ? origins.iterator().next() : "?";
            }
         );
      }

      if (nativeHooks == null) {
         nativeHooks = new HashSet<>();

         try (InputStream stream = ScriptHookMetadata.class.getResourceAsStream("/noppes/npcs/constants/EnumScriptType.class")) {
            if (stream != null) {
               new ClassReader(stream)
                  .accept(
                     new ClassVisitor(589824) {
                        public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                           return !name.equals("<clinit>")
                              ? null
                              : new MethodVisitor(589824) {
                                 private String lastString;

                                 public void visitLdcInsn(Object value) {
                                    if (value instanceof String text) {
                                       this.lastString = text;
                                    }
                                 }

                                 public void visitMethodInsn(int opcode, String owner, String namex, String descriptorx, boolean itf) {
                                    if (owner.equals("noppes/npcs/constants/EnumScriptType")
                                       && namex.equals("<init>")
                                       && descriptorx.equals("(Ljava/lang/String;ILjava/lang/String;)V")) {
                                       ScriptHookMetadata.nativeHooks.add(this.lastString);
                                    }
                                 }
                              };
                        }
                     },
                     6
                  );
            }
         } catch (IOException var7) {
         }
      }

      return nativeHooks.contains(hook) ? "CNPC" : "?";
   }

   public static String modSource(String name) {
      ModList mods = ModList.get();
      if (mods == null) {
         return "?";
      }

      String resource = name.replace('.', '/') + ".class";
      String found = null;

      for (IModFileInfo info : mods.getModFiles()) {
         try {
            if (Files.isRegularFile(info.getFile().findResource(new String[]{resource}))) {
               String source = info.getMods().stream().map(mod -> mod.getDisplayName() + " [" + mod.getModId() + "]").collect(Collectors.joining(" / "));
               if (source.isEmpty()) {
                  source = info.getFile().getFileName();
               }

               if (found != null && !found.equals(source)) {
                  return "?";
               }

               found = source;
            }
         } catch (RuntimeException var7) {
         }
      }

      return found == null ? "?" : found;
   }
}
