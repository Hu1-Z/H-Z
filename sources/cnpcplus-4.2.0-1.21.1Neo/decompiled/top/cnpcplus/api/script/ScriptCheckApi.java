package top.cnpcplus.api.script;

import bin.cnpcplus.script.ScriptDiagnostic;
import bin.cnpcplus.script.ScriptStaticCheck;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import org.slf4j.LoggerFactory;

public final class ScriptCheckApi {
   private static final Pattern ID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_.-]+");
   private static final ConcurrentHashMap<String, ScriptCheckApi.Registration> CHECKERS = new ConcurrentHashMap<>();
   private static final Set<String> GLOBALS = ConcurrentHashMap.newKeySet();

   private ScriptCheckApi() {
   }

   public static void register(String id, ScriptCheckApi.Checker checker) {
      if (id != null && ID.matcher(id).matches() && checker != null) {
         CHECKERS.put(id, new ScriptCheckApi.Registration(Set.of(), checker, null));
      } else {
         throw new IllegalArgumentException("id/checker");
      }
   }

   public static void register(String id, Set<String> languageIds, ScriptCheckApi.Checker checker) {
      if (id != null && ID.matcher(id).matches() && checker != null && languageIds != null && !languageIds.isEmpty()) {
         CHECKERS.put(id, new ScriptCheckApi.Registration(Set.copyOf(languageIds), checker, null));
      } else {
         throw new IllegalArgumentException("id/languageIds/checker");
      }
   }

   public static void registerDetailed(String id, Set<String> languageIds, ScriptCheckApi.DetailedChecker checker) {
      if (id != null && ID.matcher(id).matches() && checker != null && languageIds != null && !languageIds.isEmpty()) {
         CHECKERS.put(id, new ScriptCheckApi.Registration(Set.copyOf(languageIds), null, checker));
      } else {
         throw new IllegalArgumentException("id/languageIds/checker");
      }
   }

   public static void unregister(String id) {
      if (id != null) {
         CHECKERS.remove(id);
      }
   }

   public static void registerGlobal(String name) {
      if (name != null && !name.isBlank() && Character.isJavaIdentifierStart(name.charAt(0))) {
         for (int i = 1; i < name.length(); i++) {
            if (!Character.isJavaIdentifierPart(name.charAt(i))) {
               throw new IllegalArgumentException("name");
            }
         }

         GLOBALS.add(name);
      } else {
         throw new IllegalArgumentException("name");
      }
   }

   public static void unregisterGlobal(String name) {
      if (name != null) {
         GLOBALS.remove(name);
      }
   }

   public static Set<String> registeredGlobals() {
      return Set.copyOf(GLOBALS);
   }

   public static List<ScriptCheckApi.Finding> check(ScriptCheckApi.Source source) {
      if (source == null) {
         throw new IllegalArgumentException("source");
      } else {
         return collect(new ScriptCheckApi.Source(source.text(), ScriptLanguageApi.engineName(source.language()), source.globals()), false, false, Set.of())
            .findings();
      }
   }

   private static ScriptCheckApi.AnalysisResult collect(ScriptCheckApi.Source source, boolean builtin, boolean references, Set<String> hooks) {
      if (source == null) {
         throw new IllegalArgumentException("source");
      }

      ArrayList<ScriptCheckApi.Finding> findings = new ArrayList<>();
      ScriptCheckApi.Reporter reporter = (severity, offset, length, key, subject) -> {
         if (severity != null && key != null && !key.isBlank()) {
            int start = Math.max(0, Math.min(source.text().length(), offset));
            findings.add(
               new ScriptCheckApi.Finding(severity, start, Math.max(0, Math.min(source.text().length() - start, length)), key, subject == null ? "" : subject)
            );
         }
      };
      boolean supported = builtin;
      boolean incomplete = false;
      ApiText status = ApiText.literal("");
      if (builtin) {
         try {
            for (ScriptDiagnostic item : ScriptStaticCheck.checkAll(source.text(), source.globals(), references, hooks)) {
               int start = ScriptStaticCheck.offset(source.text(), item.line, item.column);
               reporter.report(ScriptCheckApi.Severity.valueOf(item.severity.name()), start, item.length, item.hintKey, item.subject);
            }
         } catch (RuntimeException | LinkageError failure) {
            incomplete = true;
            status = ApiText.literal("Built-in checker: " + failure);
            LoggerFactory.getLogger("cnpcplus.script").warn("Built-in script check failed", failure);
         }
      }

      String language = ScriptLanguageApi.resolve(source.language());

      for (Entry<String, ScriptCheckApi.Registration> entry : CHECKERS.entrySet().stream().sorted(Entry.comparingByKey()).toList()) {
         ScriptCheckApi.Registration registration = entry.getValue();
         boolean declared = !registration.languages.isEmpty();
         if (!declared || !registration.languages.stream().map(ScriptLanguageApi::resolve).noneMatch(language::equals)) {
            try {
               if (registration.detailed == null) {
                  registration.checker.check(source, reporter);
                  if (declared) {
                     supported = true;
                  }
               } else {
                  ScriptCheckApi.AnalysisResult result = Objects.requireNonNull(registration.detailed.check(source));

                  for (ScriptCheckApi.Finding item : result.findings()) {
                     reporter.report(item.severity(), item.offset(), item.length(), item.translationKey(), item.subject());
                  }

                  if (result.state() != ScriptCheckApi.AnalysisState.UNSUPPORTED) {
                     supported = true;
                  }

                  if (result.state() == ScriptCheckApi.AnalysisState.INCOMPLETE) {
                     incomplete = true;
                     status = result.statusMessage().value().isEmpty()
                        ? ApiText.translatable("cnpcplus.script.check_backend_incomplete", entry.getKey())
                        : result.statusMessage();
                  }
               }
            } catch (RuntimeException | LinkageError failure) {
               reporter.report(ScriptCheckApi.Severity.WARN, 0, 0, "cnpcplus.script.addon_check_failed", entry.getKey());
               LoggerFactory.getLogger("cnpcplus.script").warn("Script checker {} failed", entry.getKey(), failure);
               if (declared) {
                  incomplete = true;
                  status = ApiText.literal(entry.getKey() + ": " + failure);
               }
            }
         }
      }

      ScriptCheckApi.AnalysisState state = incomplete
         ? ScriptCheckApi.AnalysisState.INCOMPLETE
         : (supported ? ScriptCheckApi.AnalysisState.COMPLETE : ScriptCheckApi.AnalysisState.UNSUPPORTED);
      return new ScriptCheckApi.AnalysisResult(state, findings, status);
   }

   public static List<ScriptCheckApi.Finding> analyze(ScriptCheckApi.Source source, boolean references, Set<String> hooks) {
      return analyzeDetailed(source, references, hooks).findings();
   }

   public static ScriptCheckApi.AnalysisResult analyzeDetailed(ScriptCheckApi.Source source, boolean references, Set<String> hooks) {
      if (source == null) {
         throw new IllegalArgumentException("source");
      }

      Set<String> globals = new HashSet<>(source.globals());
      globals.addAll(registeredGlobals());
      ScriptCheckApi.Source input = new ScriptCheckApi.Source(source.text(), ScriptLanguageApi.engineName(source.language()), globals);
      ScriptCheckApi.AnalysisResult result = collect(input, ScriptCompletionApi.usesBuiltinChecks(input.language()), references, hooks);
      ArrayList<ScriptCheckApi.Finding> findings = new ArrayList<>(result.findings());
      findings.sort(Comparator.<ScriptCheckApi.Finding>comparingInt(item -> item.severity().ordinal()).thenComparingInt(ScriptCheckApi.Finding::offset));
      return new ScriptCheckApi.AnalysisResult(result.state(), findings, result.statusMessage());
   }

   public record AnalysisResult(ScriptCheckApi.AnalysisState state, List<ScriptCheckApi.Finding> findings, ApiText statusMessage) {
      public AnalysisResult {
         Objects.requireNonNull(state);
         findings = List.copyOf(findings);
         Objects.requireNonNull(statusMessage);
      }
   }

   public enum AnalysisState {
      COMPLETE,
      UNSUPPORTED,
      INCOMPLETE;
   }

   @FunctionalInterface
   public interface Checker {
      void check(ScriptCheckApi.Source var1, ScriptCheckApi.Reporter var2);
   }

   @FunctionalInterface
   public interface DetailedChecker {
      ScriptCheckApi.AnalysisResult check(ScriptCheckApi.Source var1);
   }

   public record Finding(ScriptCheckApi.Severity severity, int offset, int length, String translationKey, String subject) {
   }

   private record Registration(Set<String> languages, ScriptCheckApi.Checker checker, ScriptCheckApi.DetailedChecker detailed) {
   }

   @FunctionalInterface
   public interface Reporter {
      void report(ScriptCheckApi.Severity var1, int var2, int var3, String var4, String var5);
   }

   public enum Severity {
      ERROR,
      WARN,
      INFO;
   }

   public record Source(String text, String language, Set<String> globals) {
      public Source {
         text = text == null ? "" : text;
         language = language == null ? "" : language;
         globals = globals == null ? Set.of() : Set.copyOf(globals);
      }
   }
}
