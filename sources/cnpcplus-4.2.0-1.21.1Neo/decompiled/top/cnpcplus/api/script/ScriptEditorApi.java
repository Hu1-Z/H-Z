package top.cnpcplus.api.script;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.LoggerFactory;

public final class ScriptEditorApi {
   private static volatile Map<String, ScriptEditorApi.LanguageEditorProvider> providers = Map.of();
   private static volatile long revision;

   private ScriptEditorApi() {
   }

   public static synchronized void register(String languageId, ScriptEditorApi.LanguageEditorProvider provider) {
      if (languageId != null && languageId.matches("[a-z0-9_.-]+:[a-z0-9_.-]+")) {
         HashMap<String, ScriptEditorApi.LanguageEditorProvider> updated = new HashMap<>(providers);
         updated.put(languageId, Objects.requireNonNull(provider));
         providers = Map.copyOf(updated);
         revision++;
      } else {
         throw new IllegalArgumentException("languageId");
      }
   }

   public static synchronized void unregister(String languageId) {
      HashMap<String, ScriptEditorApi.LanguageEditorProvider> updated = new HashMap<>(providers);
      updated.remove(languageId);
      providers = Map.copyOf(updated);
      revision++;
   }

   public static long revision() {
      return revision;
   }

   public static boolean hasProvider(String language) {
      return providers.containsKey(ScriptLanguageApi.resolve(language));
   }

   public static Optional<List<ScriptEditorApi.HighlightSpan>> highlight(ScriptEditorApi.EditorSource source) {
      ScriptEditorApi.LanguageEditorProvider provider = providers.get(ScriptLanguageApi.resolve(source.effectiveLanguage()));
      if (provider == null) {
         return Optional.empty();
      }

      try {
         List<ScriptEditorApi.HighlightSpan> spans = List.copyOf(provider.highlight(source));
         int end = 0;

         for (ScriptEditorApi.HighlightSpan span : spans) {
            if (span.kind() == null
               || span.offset() < end
               || span.length() < 0
               || span.offset() > source.text().length()
               || span.length() > source.text().length() - span.offset()) {
               throw new IllegalArgumentException("unsorted/overlapping/out-of-source highlight");
            }

            end = span.offset() + span.length();
         }

         return Optional.of(spans);
      } catch (RuntimeException | LinkageError failure) {
         failed(source.effectiveLanguage(), "highlight", failure);
         return Optional.empty();
      }
   }

   public static String hookTemplate(String language, ScriptMetadataApi.HookDescriptor hook) {
      ScriptEditorApi.LanguageEditorProvider provider = providers.get(ScriptLanguageApi.resolve(language));
      if (provider == null) {
         return ScriptCompletionApi.usesBuiltinChecks(language) ? "function " + hook.name() + "(event) {\n\n}\n" : hook.name();
      }

      try {
         String template = Objects.requireNonNull(provider.hookTemplate(hook));
         if (template.indexOf(13) >= 0) {
            throw new IllegalArgumentException("template must use LF");
         } else {
            return template;
         }
      } catch (RuntimeException | LinkageError failure) {
         failed(language, "template", failure);
         return "";
      }
   }

   public static ApiText completionHelp(String language) {
      ScriptEditorApi.LanguageEditorProvider provider = providers.get(ScriptLanguageApi.resolve(language));
      if (provider == null) {
         return ApiText.literal("");
      }

      try {
         return Objects.requireNonNull(provider.completionHelp());
      } catch (RuntimeException | LinkageError failure) {
         failed(language, "help", failure);
         return ApiText.literal("");
      }
   }

   private static void failed(String language, String operation, Throwable failure) {
      LoggerFactory.getLogger("cnpcplus.script").warn("Editor provider {} failed: {}", new Object[]{ScriptLanguageApi.resolve(language), operation, failure});
   }

   public record EditorSource(String text, String effectiveLanguage, String contextId, List<ScriptMetadataApi.HookDescriptor> hooks) {
      public EditorSource {
         Objects.requireNonNull(text);
         Objects.requireNonNull(effectiveLanguage);
         Objects.requireNonNull(contextId);
         hooks = List.copyOf(hooks);
      }
   }

   public enum HighlightKind {
      KEYWORD,
      STRING,
      COMMENT,
      NUMBER,
      TYPE,
      FUNCTION,
      GLOBAL,
      LITERAL,
      OPERATOR;
   }

   public record HighlightSpan(int offset, int length, ScriptEditorApi.HighlightKind kind) {
   }

   public interface LanguageEditorProvider {
      default List<ScriptEditorApi.HighlightSpan> highlight(ScriptEditorApi.EditorSource source) {
         return List.of();
      }

      default String hookTemplate(ScriptMetadataApi.HookDescriptor hook) {
         return "";
      }

      default ApiText completionHelp() {
         return ApiText.literal("");
      }
   }
}
