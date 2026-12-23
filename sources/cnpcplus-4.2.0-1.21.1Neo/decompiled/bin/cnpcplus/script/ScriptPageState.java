package bin.cnpcplus.script;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import javax.script.ScriptEngine;
import javax.script.ScriptException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import noppes.npcs.CustomNpcs;
import noppes.npcs.controllers.IScriptHandler;
import noppes.npcs.controllers.ScriptContainer;
import noppes.npcs.controllers.ScriptController;
import noppes.npcs.controllers.data.PlayerScriptData;
import top.cnpcplus.api.script.ApiText;
import top.cnpcplus.api.script.ScriptDiagnosticApi;
import top.cnpcplus.api.script.ScriptLanguageApi;
import top.cnpcplus.api.script.ScriptPageApi;
import top.cnpcplus.api.script.ScriptScopeApi;

public final class ScriptPageState {
   public static final String LANGUAGE_KEY = "CNPCPlusLanguage";
   public static final String DIAGNOSTIC_KEY = "CNPCPlusRuntimeDiagnostic";
   private final WeakReference<ScriptContainer> page;
   private final WeakReference<IScriptHandler> handler;
   private String override = "";
   private String text;
   private String language;
   private List<String> links;
   private List<String> linkedText;
   private ScriptController controller;
   private long loaded;
   private long playerUpdate;
   private long revision = 1L;
   private boolean enabled;
   private boolean scriptingEnabled;
   private boolean reset;
   private boolean pendingLoad;
   private boolean pendingLegacy;
   private boolean externallyReported;
   private BooleanSupplier ownerAlive = () -> true;
   private ScriptDiagnosticApi.RuntimeDiagnostic diagnostic;
   private String diagnosticHash = "";

   public ScriptPageState(ScriptContainer page, IScriptHandler handler) {
      this.page = new WeakReference<>(page);
      this.handler = new WeakReference<>(handler);
      this.remember();
   }

   public static ScriptPageState of(ScriptContainer page) {
      Objects.requireNonNull(page, "page");
      return ((ScriptPageAccess)page).cnpcplus$pageState();
   }

   public long revision() {
      return this.revision;
   }

   public boolean takeReset() {
      boolean value = this.reset;
      this.reset = false;
      return value;
   }

   public String languageOverride() {
      return this.override;
   }

   public String effectiveLanguage() {
      IScriptHandler owner = this.handler.get();
      return ScriptLanguageApi.resolve(this.override.isEmpty() ? (owner == null ? "" : owner.getLanguage()) : this.override);
   }

   public void setLanguage(String value) {
      String next = value.isEmpty() ? "" : ScriptLanguageApi.resolve(value);
      if (!this.override.equals(next)) {
         this.override = next;
         this.invalidate(ScriptPageApi.ResetReason.LANGUAGE_CHANGED);
         this.remember();
      }
   }

   private List<String> linkedText(ScriptContainer script) {
      ScriptController current = ScriptController.Instance;
      return script.scripts.stream().map(name -> current == null ? "" : current.scripts.getOrDefault(name, "")).toList();
   }

   private void remember() {
      ScriptContainer script = this.page.get();
      IScriptHandler owner = this.handler.get();
      if (script != null && owner != null) {
         this.text = script.script;
         this.links = List.copyOf(script.scripts);
         this.linkedText = this.linkedText(script);
         this.language = this.effectiveLanguage();
         this.controller = ScriptController.Instance;
         this.loaded = this.controller == null ? 0L : this.controller.lastLoaded;
         this.playerUpdate = this.controller == null ? 0L : this.controller.lastPlayerUpdate;
         this.enabled = owner.getEnabled();
         this.scriptingEnabled = CustomNpcs.EnableScripting;
      }
   }

   public void refresh() {
      ScriptContainer script = this.page.get();
      IScriptHandler owner = this.handler.get();
      if (script != null && owner != null) {
         if (this.pendingLoad) {
            this.remember();
            this.pendingLoad = false;
            if (this.pendingLegacy && this.diagnostic != null) {
               this.diagnosticHash = this.fingerprint();
            }

            this.pendingLegacy = false;
         }

         ScriptController current = ScriptController.Instance;
         ScriptPageApi.ResetReason reason = !Objects.equals(this.text, script.script)
            ? ScriptPageApi.ResetReason.SOURCE_CHANGED
            : (
               !this.links.equals(script.scripts) || !this.linkedText.equals(this.linkedText(script))
                  ? ScriptPageApi.ResetReason.LINKS_CHANGED
                  : (
                     !this.language.equals(this.effectiveLanguage())
                        ? ScriptPageApi.ResetReason.LANGUAGE_CHANGED
                        : (
                           this.controller == current
                                 && this.loaded == (current == null ? 0L : current.lastLoaded)
                                 && (!(owner instanceof PlayerScriptData) || this.playerUpdate == (current == null ? 0L : current.lastPlayerUpdate))
                              ? (
                                 this.enabled == owner.getEnabled() && this.scriptingEnabled == CustomNpcs.EnableScripting
                                    ? null
                                    : ScriptPageApi.ResetReason.EXPLICIT
                              )
                              : ScriptPageApi.ResetReason.RELOAD
                        )
                  )
            );
         if (reason != null) {
            this.invalidate(reason);
            this.remember();
         }

         if (this.diagnostic != null && !this.diagnosticHash.equals(this.fingerprint())) {
            this.diagnostic(null);
         }
      }
   }

   public void invalidate(ScriptPageApi.ResetReason reason) {
      this.revision++;
      this.reset = true;
      ScriptLanguageRuntime.unwatch(this);
      ScriptContainer script = this.page.get();
      if (script != null) {
         ScriptPageAccess access = (ScriptPageAccess)script;
         ScriptEngine engine = access.cnpcplus$engine();
         access.cnpcplus$resetExecutor();
         if (engine != null) {
            ScriptLanguageRuntime.close(engine);
         }
      }

      if (reason == ScriptPageApi.ResetReason.SOURCE_CHANGED
         || reason == ScriptPageApi.ResetReason.LINKS_CHANGED
         || reason == ScriptPageApi.ResetReason.LANGUAGE_CHANGED) {
         this.diagnostic(null);
      }
   }

   public void begin(BooleanSupplier ownerAlive) {
      this.refresh();
      this.ownerAlive = ownerAlive;
      this.externallyReported = false;
      ScriptLanguageRuntime.watch(this);
   }

   public boolean ownerPresent() {
      ScriptContainer script = this.page.get();
      IScriptHandler owner = this.handler.get();
      return script != null && owner != null && owner.getScripts().contains(script) && this.ownerAlive.getAsBoolean();
   }

   public ScriptScopeApi.ScriptLifetime lifetime() {
      this.refresh();
      ScriptLanguageRuntime.watch(this);
      final WeakReference<ScriptPageState> weak = new WeakReference<>(this);
      final long captured = this.revision;
      return new ScriptScopeApi.ScriptLifetime() {
         private boolean valid = true;

         @Override
         public boolean isValid() {
            if (!this.valid) {
               return false;
            }

            ScriptPageState state = weak.get();
            if (state == null) {
               return this.valid = false;
            }

            state.refresh();
            ScriptContainer script = state.page.get();
            IScriptHandler owner = state.handler.get();
            this.valid = state.revision == captured
               && CustomNpcs.EnableScripting
               && script != null
               && !script.errored
               && owner != null
               && owner.getEnabled()
               && !(owner instanceof PlayerScriptData player && !player.isEnabled())
               && state.ownerPresent();
            return this.valid;
         }
      };
   }

   private String fingerprint() {
      ScriptContainer script = this.page.get();
      if (script == null) {
         return "";
      }

      StringBuilder value = new StringBuilder();

      for (String part : List.of(script.script, this.effectiveLanguage())) {
         value.append(part.length()).append(':').append(part);
      }

      List<String> bodies = this.linkedText(script);

      for (int i = 0; i < script.scripts.size(); i++) {
         String name = (String)script.scripts.get(i);
         String body = bodies.get(i);
         value.append(name.length()).append(':').append(name).append(body.length()).append(':').append(body);
      }

      return ScriptError.hash(value.toString());
   }

   public ScriptDiagnosticApi.RuntimeDiagnostic diagnostic() {
      return this.diagnostic;
   }

   public void reportDiagnostic(ScriptDiagnosticApi.RuntimeDiagnostic value) {
      this.diagnostic(value);
      this.externallyReported = true;
   }

   public void diagnostic(ScriptDiagnosticApi.RuntimeDiagnostic value) {
      this.diagnostic = value;
      this.diagnosticHash = value == null ? "" : this.fingerprint();
      ScriptContainer script = this.page.get();
      if (value == null && script instanceof ScriptErrorAccess access) {
         access.cnpcplus$clearError();
      }
   }

   public void nativeError(Throwable failure) {
      if (!this.externallyReported) {
         ScriptContainer script = this.page.get();
         if (script != null) {
            String source = "main";
            Throwable cause = failure;

            for (int depth = 0; cause != null && depth < 16; cause = cause.getCause()) {
               if (cause instanceof ScriptException error) {
                  String file = error.getFileName();
                  if (file != null && !Set.of("<eval>", "<script>", "<stdin>").contains(file)) {
                     source = file;
                  }
                  break;
               }

               if (cause == cause.getCause()) {
                  break;
               }

               depth++;
            }

            ScriptError legacy = ScriptError.from(script.script, failure);
            int[] range = source.equals("main") && legacy != null ? legacy.range(script.script) : null;
            if (source.equals("main") && legacy != null && range == null) {
               source = "linked";
            }

            String message = failure.toString();
            this.diagnostic(
               new ScriptDiagnosticApi.RuntimeDiagnostic(
                  source,
                  range == null ? -1 : range[0],
                  range == null ? 0 : range[1] - range[0],
                  ApiText.literal(message.substring(0, Math.min(512, message.length())))
               )
            );
         }
      }
   }

   public void load(CompoundTag tag) {
      this.override = tag.getString("CNPCPlusLanguage");
      this.remember();
      this.pendingLoad = true;
      this.pendingLegacy = false;
      this.diagnostic = null;
      if (tag.contains("CNPCPlusRuntimeDiagnostic")) {
         CompoundTag saved = tag.getCompound("CNPCPlusRuntimeDiagnostic");
         String source = saved.getString("Source");
         String message = saved.getString("Message");
         int offset = saved.getInt("Offset");
         int length = saved.getInt("Length");
         if (!source.isBlank()
            && offset >= -1
            && length >= 0
            && (offset != -1 || length == 0)
            && (!source.equals("main") || offset < 0 || offset <= this.text.length() && length <= this.text.length() - offset)) {
            List<String> arguments = new ArrayList<>();
            ListTag list = saved.getList("Arguments", 8);

            for (int i = 0; i < list.size(); i++) {
               arguments.add(list.getString(i));
            }

            this.diagnostic = new ScriptDiagnosticApi.RuntimeDiagnostic(
               source, offset, length, new ApiText(message, saved.getBoolean("Translatable"), arguments)
            );
            this.diagnosticHash = saved.getString("Fingerprint");
         }
      } else {
         ScriptError old = ScriptError.load(tag.getCompound("CNPCPlusScriptError"));
         if (old != null && old.matches(this.text)) {
            int[] range = old.range(this.text);
            this.diagnostic(
               new ScriptDiagnosticApi.RuntimeDiagnostic(
                  range == null ? "linked" : "main", range == null ? -1 : range[0], range == null ? 0 : range[1] - range[0], ApiText.literal(old.message())
               )
            );
            this.pendingLegacy = true;
         }
      }
   }

   public void save(CompoundTag tag) {
      this.refresh();
      if (this.override.isEmpty()) {
         tag.remove("CNPCPlusLanguage");
      } else {
         tag.putString("CNPCPlusLanguage", this.override);
      }

      if (this.diagnostic == null) {
         tag.remove("CNPCPlusRuntimeDiagnostic");
      } else {
         CompoundTag saved = new CompoundTag();
         saved.putString("Source", this.diagnostic.sourceId());
         saved.putInt("Offset", this.diagnostic.offset());
         saved.putInt("Length", this.diagnostic.length());
         saved.putString("Message", this.diagnostic.message().value());
         saved.putBoolean("Translatable", this.diagnostic.message().translatable());
         ListTag arguments = new ListTag();
         this.diagnostic.message().arguments().forEach(value -> arguments.add(StringTag.valueOf(value)));
         saved.put("Arguments", arguments);
         saved.putString("Fingerprint", this.diagnosticHash);
         tag.put("CNPCPlusRuntimeDiagnostic", saved);
      }
   }
}
