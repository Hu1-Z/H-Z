package dev.kostromdan.mods.crash_assistant.common_config.scripts;

import crash_assistant_relocated_libs.jexl3.JexlContext;
import crash_assistant_relocated_libs.jexl3.JexlEngine;
import crash_assistant_relocated_libs.jexl3.JexlScript;
import crash_assistant_relocated_libs.jexl3.MapContext;
import dev.kostromdan.mods.crash_assistant.common_config.config.CrashAssistantConfig;
import dev.kostromdan.mods.crash_assistant.common_config.scripts.permissions.Permissions;
import dev.kostromdan.mods.crash_assistant.common_config.scripts.script_utils.GeneratedMessage;
import dev.kostromdan.mods.crash_assistant.common_config.scripts.script_utils.Logger;
import dev.kostromdan.mods.crash_assistant.common_config.scripts.script_utils.ScriptUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public abstract class AbstractScriptManager {
   protected static final Set<String> executedScripts = Collections.synchronizedSet(new HashSet<>());

   public static void clearExecutedScripts() {
      executedScripts.clear();
   }

   public static Set<String> getExecutedScripts() {
      return executedScripts;
   }

   protected abstract Path getScriptsDir();

   protected abstract JexlContext createContext();

   protected JexlContext createBaseContext() {
      JexlContext context = new AbstractScriptManager.ScriptContext();
      Map<String, Class<?>> allowedClasses = Permissions.getClassMap();

      for (Entry<String, Class<?>> entry : allowedClasses.entrySet()) {
         context.set(entry.getKey(), entry.getValue());
      }

      return context;
   }

   public void runScripts() {
      if (this.isEnabled()) {
         Path scriptsDir = this.getScriptsDir();
         if (Files.exists(scriptsDir) && Files.isDirectory(scriptsDir)) {
            List<Path> scriptPaths;
            try (Stream<Path> stream = Files.walk(scriptsDir)) {
               scriptPaths = stream.filter(x$0 -> Files.isRegularFile(x$0))
                  .filter(pathx -> pathx.toString().endsWith(".jexl"))
                  .sorted(Comparator.comparing(Path::getFileName))
                  .collect(Collectors.toList());
            } catch (IOException e) {
               Logger.error("Failed to walk scripts directory: {}", scriptsDir, e);
               return;
            }

            if (!scriptPaths.isEmpty()) {
               JexlEngine engine = Permissions.getEngine();
               JexlContext context = this.createContext();

               for (Path path : scriptPaths) {
                  this.runScript(path, engine, context);
               }
            }
         }
      }
   }

   protected boolean isEnabled() {
      return CrashAssistantConfig.getBoolean("scripts.enabled");
   }

   protected void runScript(Path path, JexlEngine engine, JexlContext context) {
      Path scriptsDir = this.getScriptsDir();
      String relativizedPath = scriptsDir.relativize(path).toString().replace('\\', '/');
      String scriptName = scriptsDir.getFileName().toString() + "/" + relativizedPath;
      if (!executedScripts.contains(scriptName) || ScriptUtils.isAlwaysRun(scriptName)) {
         GeneratedMessage.clearContributionsForScript(scriptName);
         Logger.info("Running script: {}", scriptName);
         ScriptUtils.setCurrentScriptName(scriptName);

         try {
            String scriptContent;
            try {
               scriptContent = new String(Files.readAllBytes(path));
            } catch (IOException e) {
               Logger.error("Failed to read script: {}", path, e);
               return;
            }

            try {
               JexlScript script = engine.createScript(scriptContent);
               script.execute(context);
               executedScripts.add(scriptName);
            } catch (Exception e) {
               Logger.error("Error executing script: {}", path, e);
            }
         } finally {
            ScriptUtils.setCurrentScriptName(null);
         }
      }
   }

   private static final class ScriptContext extends MapContext implements JexlContext.ThreadLocal {
      private ScriptContext() {
      }
   }
}
