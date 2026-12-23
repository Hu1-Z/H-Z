package top.cnpcplus.api.script;

import bin.cnpcplus.script.ScriptError;
import bin.cnpcplus.script.ScriptPageState;
import java.lang.ref.WeakReference;
import java.util.Objects;
import noppes.npcs.controllers.ScriptContainer;

public final class ScriptPageApi {
   private ScriptPageApi() {
   }

   public static String getLanguageOverride(ScriptContainer page) {
      return ScriptPageState.of(page).languageOverride();
   }

   public static String getEffectiveLanguage(ScriptContainer page) {
      return ScriptPageState.of(page).effectiveLanguage();
   }

   public static void setLanguageOverride(ScriptContainer page, String idOrAlias) {
      ScriptPageState.of(page).setLanguage(Objects.requireNonNull(idOrAlias, "idOrAlias"));
   }

   public static void invalidateRuntime(ScriptContainer page, ScriptPageApi.ResetReason reason) {
      ScriptPageState.of(page).invalidate(Objects.requireNonNull(reason));
   }

   public static ScriptPageApi.ScriptSourceSnapshot snapshot(ScriptContainer page) {
      ScriptPageState state = ScriptPageState.of(page);
      state.refresh();
      return new ScriptPageApi.ScriptSourceSnapshot(page, state.revision(), page.script, state.effectiveLanguage());
   }

   public enum ResetReason {
      SOURCE_CHANGED,
      LINKS_CHANGED,
      LANGUAGE_CHANGED,
      RELOAD,
      OWNER_REMOVED,
      SHUTDOWN,
      EXPLICIT;
   }

   public static final class ScriptSourceSnapshot {
      private final WeakReference<ScriptContainer> page;
      private final long revision;
      private final String mainText;
      private final String sourceHash;
      private final String effectiveLanguage;

      private ScriptSourceSnapshot(ScriptContainer page, long revision, String text, String language) {
         this.page = new WeakReference<>(page);
         this.revision = revision;
         this.mainText = text;
         this.sourceHash = ScriptError.hash(text);
         this.effectiveLanguage = language;
      }

      public long revision() {
         return this.revision;
      }

      public String mainText() {
         return this.mainText;
      }

      public String sourceHash() {
         return this.sourceHash;
      }

      public String effectiveLanguage() {
         return this.effectiveLanguage;
      }

      boolean belongsTo(ScriptContainer owner) {
         return this.page.get() == owner;
      }
   }
}
