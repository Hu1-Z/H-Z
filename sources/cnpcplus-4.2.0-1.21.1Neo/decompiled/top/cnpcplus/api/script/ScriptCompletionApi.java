package top.cnpcplus.api.script;

import bin.cnpcplus.script.ApiCompletion;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class ScriptCompletionApi {
   private static final Pattern ID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_.-]+");
   private static final ScriptCompletionApi.Language ES5 = new ScriptCompletionApi.Language(
      Set.of("javascript", "js", "ecmascript", "nashorn", "javascript es5", "js es5", "ecmascript 5", "ecmascript 5.1"), true, true, ""
   );
   private static volatile Map<String, ScriptCompletionApi.Registration> registrations = Map.of();
   private static volatile long revision;

   private ScriptCompletionApi() {
   }

   public static synchronized void register(String id, ScriptCompletionApi.Language language, ScriptCompletionApi.Provider provider) {
      if (id != null && ID.matcher(id).matches()) {
         Objects.requireNonNull(language, "language");
         Objects.requireNonNull(provider, "provider");

         for (Entry<String, ScriptCompletionApi.Registration> entry : registrations.entrySet()) {
            if (!entry.getKey().equals(id) && entry.getValue().language.aliases.stream().anyMatch(language.aliases::contains)) {
               throw new IllegalArgumentException("Language alias already owned by " + entry.getKey());
            }
         }

         LinkedHashMap<String, ScriptCompletionApi.Registration> updated = new LinkedHashMap<>(registrations);
         updated.put(id, new ScriptCompletionApi.Registration(language, provider));
         registrations = Map.copyOf(updated);
         revision++;
      } else {
         throw new IllegalArgumentException("id");
      }
   }

   public static synchronized void unregister(String id) {
      if (id != null && registrations.containsKey(id)) {
         LinkedHashMap<String, ScriptCompletionApi.Registration> updated = new LinkedHashMap<>(registrations);
         updated.remove(id);
         registrations = Map.copyOf(updated);
         revision++;
      }
   }

   public static Set<String> registeredIds() {
      return registrations.keySet();
   }

   public static long revision() {
      return revision;
   }

   public static ScriptCompletionApi.Language language(String name) {
      String alias = normalize(name);
      ScriptCompletionApi.Registration registered = find(alias);
      return registered != null ? registered.language : (ES5.aliases.contains(alias) ? ES5 : null);
   }

   public static boolean supports(String language) {
      return language(language) != null;
   }

   public static boolean usesBuiltinChecks(String language) {
      ScriptCompletionApi.Language profile = language(language);
      return profile != null && profile.builtinChecks;
   }

   public static ScriptCompletionApi.Result complete(ScriptCompletionApi.Request request) {
      Objects.requireNonNull(request, "request");
      String engineName = ScriptLanguageApi.engineName(request.language);
      if (!engineName.equals(request.language)) {
         request = new ScriptCompletionApi.Request(request.text, request.cursor, engineName, request.context, request.hooks, request.explicit);
      }

      String alias = normalize(request.language);
      ScriptCompletionApi.Registration registered = find(alias);
      ScriptCompletionApi.Language profile = registered != null ? registered.language : (ES5.aliases.contains(alias) ? ES5 : null);
      ScriptCompletionApi.Result defaults = new ScriptCompletionApi.Result(List.of(), List.of());
      if (profile != null && profile.builtinCompletion) {
         ApiCompletion.Result completion = ApiCompletion.complete(request.text, request.cursor, request.context, request.hooks);
         ArrayList<ScriptCompletionApi.Suggestion> suggestions = new ArrayList<>();
         int end = request.cursor;

         while (end < request.text.length() && Character.isJavaIdentifierPart(request.text.charAt(end))) {
            end++;
         }

         if (request.explicit || completion.start() != request.cursor || request.cursor > 0 && request.text.charAt(request.cursor - 1) == '.') {
            for (ApiCompletion.Entry entry : completion.entries()) {
               String insert = end < request.text.length() && request.text.charAt(end) == '(' && entry.method() ? entry.name() : entry.insert();
               suggestions.add(new ScriptCompletionApi.Suggestion(entry.signature(), insert, entry.signature(), completion.start(), end, insert.length()));
            }
         }

         defaults = new ScriptCompletionApi.Result(
            suggestions, ApiCompletion.hint(request.text, request.cursor, request.context).stream().map(ApiCompletion.Entry::signature).toList()
         );
      }

      if (registered == null) {
         return defaults;
      }

      try {
         ScriptCompletionApi.Result result = Objects.requireNonNull(registered.provider.complete(request, defaults), "provider result");

         for (ScriptCompletionApi.Suggestion suggestion : result.suggestions) {
            if (suggestion.start < 0
               || suggestion.end < suggestion.start
               || suggestion.end > request.text.length()
               || suggestion.caret < 0
               || suggestion.caret > suggestion.insertText.length()
               || suggestion.insertText.indexOf(13) >= 0) {
               throw new IllegalArgumentException("Invalid replacement range/caret or non-LF insertion");
            }
         }

         return result;
      } catch (RuntimeException | LinkageError failure) {
         return new ScriptCompletionApi.Result(defaults.suggestions, defaults.signatures, "Completion provider: " + failure.getClass().getSimpleName());
      }
   }

   public static List<ScriptCompletionApi.Member> members(Class<?> owner) {
      return ApiCompletion.members(owner)
         .stream()
         .map(
            entry -> new ScriptCompletionApi.Member(
               entry.name(), entry.insert(), entry.signature(), entry.type() == null ? "?" : entry.type().getTypeName(), entry.method()
            )
         )
         .toList();
   }

   private static ScriptCompletionApi.Registration find(String alias) {
      for (ScriptCompletionApi.Registration registered : registrations.values()) {
         if (registered.language.aliases.stream().map(ScriptCompletionApi::normalize).anyMatch(alias::equals)) {
            return registered;
         }
      }

      return null;
   }

   private static String normalize(String language) {
      return ScriptLanguageApi.engineName(language).strip().toLowerCase(Locale.ROOT);
   }

   public record Language(Set<String> aliases, boolean builtinCompletion, boolean builtinChecks, String helpText) {
      public Language(Set<String> aliases, boolean builtinCompletion, boolean builtinChecks, String helpText) {
         Objects.requireNonNull(aliases, "aliases");
         aliases = aliases.stream().map(ScriptCompletionApi::normalize).collect(Collectors.toUnmodifiableSet());
         if (!aliases.isEmpty() && !aliases.contains("")) {
            helpText = Objects.requireNonNull(helpText, "helpText");
            this.aliases = aliases;
            this.builtinCompletion = builtinCompletion;
            this.builtinChecks = builtinChecks;
            this.helpText = helpText;
         } else {
            throw new IllegalArgumentException("aliases");
         }
      }
   }

   public record Member(String name, String insertText, String signature, String typeName, boolean method) {
   }

   @FunctionalInterface
   public interface Provider {
      ScriptCompletionApi.Result complete(ScriptCompletionApi.Request var1, ScriptCompletionApi.Result var2);
   }

   private record Registration(ScriptCompletionApi.Language language, ScriptCompletionApi.Provider provider) {
   }

   public record Request(String text, int cursor, String language, String context, List<String> hooks, boolean explicit) {
      public Request {
         text = text == null ? "" : text;
         cursor = Math.max(0, Math.min(text.length(), cursor));
         language = language == null ? "" : language;
         context = context == null ? "NpcEvent" : context;
         hooks = hooks == null ? List.of() : List.copyOf(hooks);
      }
   }

   public record Result(List<ScriptCompletionApi.Suggestion> suggestions, List<String> signatures, String error) {
      public Result {
         suggestions = List.copyOf(suggestions);
         signatures = List.copyOf(signatures);
         Objects.requireNonNull(error, "error");
      }

      public Result(List<ScriptCompletionApi.Suggestion> suggestions, List<String> signatures) {
         this(suggestions, signatures, "");
      }
   }

   public record Suggestion(String label, String insertText, String detail, int start, int end, int caret) {
      public Suggestion {
         Objects.requireNonNull(label, "label");
         Objects.requireNonNull(insertText, "insertText");
         Objects.requireNonNull(detail, "detail");
      }
   }
}
