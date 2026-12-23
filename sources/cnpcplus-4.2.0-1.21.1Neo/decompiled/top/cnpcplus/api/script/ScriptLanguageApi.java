package top.cnpcplus.api.script;

import bin.cnpcplus.script.ScriptLanguageRuntime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineFactory;

public final class ScriptLanguageApi {
   private ScriptLanguageApi() {
   }

   public static void register(ScriptLanguageApi.LanguageDescriptor descriptor, ScriptEngineFactory factory, Consumer<ScriptEngine> onClose) {
      ScriptLanguageRuntime.register(Objects.requireNonNull(descriptor), Objects.requireNonNull(factory), Objects.requireNonNull(onClose));
   }

   public static Optional<ScriptLanguageApi.LanguageDescriptor> find(String idOrAlias) {
      return ScriptLanguageRuntime.find(idOrAlias);
   }

   public static List<ScriptLanguageApi.LanguageDescriptor> languages() {
      return ScriptLanguageRuntime.languages();
   }

   public static String resolve(String idOrAlias) {
      return find(idOrAlias).map(ScriptLanguageApi.LanguageDescriptor::id).orElse(idOrAlias == null ? "" : idOrAlias);
   }

   public static String engineName(String idOrAlias) {
      return find(idOrAlias).map(ScriptLanguageApi.LanguageDescriptor::engineName).orElse(idOrAlias == null ? "" : idOrAlias);
   }

   public static String extension(String idOrAlias) {
      return ScriptLanguageRuntime.extension(idOrAlias);
   }

   public record LanguageDescriptor(String id, String engineName, Set<String> aliases, String extension, ApiText displayName, ApiText description) {
      public LanguageDescriptor(String id, String engineName, Set<String> aliases, String extension, ApiText displayName, ApiText description) {
         if (id == null || !id.matches("[a-z0-9_.-]+:[a-z0-9_.-]+")) {
            throw new IllegalArgumentException("language id");
         }

         if (engineName != null && !engineName.isBlank()) {
            engineName = engineName.strip();
            aliases = Set.copyOf(aliases);
            if (aliases.stream().anyMatch(String::isBlank)) {
               throw new IllegalArgumentException("aliases");
            }

            if (extension != null && extension.matches("\\.[a-zA-Z0-9_.-]+")) {
               extension = extension.toLowerCase(Locale.ROOT);
               Objects.requireNonNull(displayName, "displayName");
               Objects.requireNonNull(description, "description");
               this.id = id;
               this.engineName = engineName;
               this.aliases = aliases;
               this.extension = extension;
               this.displayName = displayName;
               this.description = description;
            } else {
               throw new IllegalArgumentException("extension");
            }
         } else {
            throw new IllegalArgumentException("engineName");
         }
      }
   }
}
