package dev.rilith.swinginglanterns.client.ui.state;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.client.ui.core.UiPlatform;
import dev.rilith.swinginglanterns.client.ui.schema.AddonSchema;
import dev.rilith.swinginglanterns.client.ui.schema.Binding;
import dev.rilith.swinginglanterns.client.ui.schema.OptionSpec;
import dev.rilith.swinginglanterns.client.ui.schema.PageId;
import dev.rilith.swinginglanterns.client.ui.schema.SettingsSchema;
import dev.rilith.swinginglanterns.config.AddonSettings;
import dev.rilith.swinginglanterns.config.LanternConfig;
import dev.rilith.swinginglanterns.config.preset.Preset;
import dev.rilith.swinginglanterns.config.preset.PresetFamily;
import dev.rilith.swinginglanterns.config.preset.Presets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class EditSession {
   public static final long KEY_BURST_MS = 600L;
   public static final String KEY_STEP_RESET_PAGE = "gui.swinginglanterns.undo.reset_page";
   public static final String KEY_STEP_RESET_ALL = "gui.swinginglanterns.undo.reset_all";
   public static final String KEY_STEP_REVERT = "gui.swinginglanterns.undo.revert";
   public static final String KEY_STEP_RESET_ADDON = "addon.swinginglanterns.reset_card";
   private final UiPlatform platform;
   private final SettingsSchema schema;
   private final AddonSchema addons;
   private final EditSession.Saver saver;
   private final UndoStack history = new UndoStack();
   private final SideEffects effects;
   private final Binding.Snapshot opened;
   private Binding.Snapshot saved;
   private EditSession.Pending pending = EditSession.Pending.NONE;
   private OptionSpec pendingOption;
   private Binding.Snapshot pendingBefore;
   private UndoStack.Label pendingLabel;
   private long pendingLastMs;
   private int revision;
   private final EditSession.AddonDiff savedAddonDiff = new EditSession.AddonDiff();
   private final EditSession.AddonDiff stepAddonDiff = new EditSession.AddonDiff();

   public EditSession(UiPlatform platform, SettingsSchema schema, AddonSchema addons) {
      this(platform, schema, addons, EditSession.Saver.FILES);
   }

   public EditSession(UiPlatform platform, SettingsSchema schema, AddonSchema addons, EditSession.Saver saver) {
      this.platform = Objects.requireNonNull(platform, "platform");
      this.schema = Objects.requireNonNull(schema, "schema");
      this.addons = Objects.requireNonNull(addons, "addons");
      this.saver = Objects.requireNonNull(saver, "saver");
      if (SwingingLanterns.CONFIG == null) {
         SwingingLanterns.CONFIG = LanternConfig.load();
      }

      this.opened = Binding.Snapshot.capture();
      this.saved = this.opened;
      this.effects = new SideEffects(platform, rebuildRows(schema, addons));
   }

   private static List<Binding> rebuildRows(SettingsSchema schema, AddonSchema addons) {
      List<Binding> rows = new ArrayList<>();

      for (OptionSpec option : schema.options()) {
         if (option.has(OptionSpec.Effect.REBUILD_CHUNKS)) {
            rows.add(option.binding());
         }
      }

      for (OptionSpec option : addons.options()) {
         if (option.has(OptionSpec.Effect.REBUILD_CHUNKS)) {
            rows.add(option.binding());
         }
      }

      return rows;
   }

   public UiPlatform platform() {
      return this.platform;
   }

   public SettingsSchema schema() {
      return this.schema;
   }

   public AddonSchema addons() {
      return this.addons;
   }

   public Binding.Snapshot opened() {
      return this.opened;
   }

   public Binding.Snapshot saved() {
      return this.saved;
   }

   public int revision() {
      return this.revision;
   }

   private static LanternConfig config() {
      return SwingingLanterns.CONFIG;
   }

   public void beginEvent() {
      this.effects.beginEvent();
   }

   public void endEvent() {
      this.effects.endEvent();
   }

   public void tick() {
      if (this.pending == EditSession.Pending.KEYS && this.platform.millis() - this.pendingLastMs > 600L) {
         this.closePending();
      }

      this.effects.tick();
   }

   public void finish() {
      this.closePending();
      this.effects.flushNow();
   }

   public SideEffects sideEffects() {
      return this.effects;
   }

   public boolean setNumber(OptionSpec option, float value) {
      return this.setNumber(option, value, EditSession.Via.POINTER);
   }

   public boolean setNumber(OptionSpec option, float value, EditSession.Via via) {
      Binding binding = option.binding();
      this.open(option, via);
      float before = binding.getNumber();
      binding.setNumber(value);
      return this.afterEdit(Float.compare(before, binding.getNumber()) != 0);
   }

   public boolean setBoolean(OptionSpec option, boolean on) {
      return this.setBoolean(option, on, EditSession.Via.POINTER);
   }

   public boolean setBoolean(OptionSpec option, boolean on, EditSession.Via via) {
      Binding binding = option.binding();
      this.open(option, via);
      boolean before = binding.getBoolean();
      binding.setBoolean(on);
      return this.afterEdit(before != binding.getBoolean());
   }

   public boolean setChoice(OptionSpec option, Enum<?> value) {
      return this.setChoice(option, value, EditSession.Via.POINTER);
   }

   public boolean setChoice(OptionSpec option, Enum<?> value, EditSession.Via via) {
      Binding binding = option.binding();
      this.open(option, via);
      Enum<?> before = binding.getChoice();
      binding.setChoice(value);
      return this.afterEdit(before != binding.getChoice());
   }

   public void beginGesture(OptionSpec option) {
      this.closePending();
      this.begin(EditSession.Pending.GESTURE, Objects.requireNonNull(option, "option"));
   }

   public void endGesture() {
      if (this.pending == EditSession.Pending.GESTURE) {
         this.closePending();
      }
   }

   public boolean cancelGesture() {
      if (this.pending != EditSession.Pending.GESTURE) {
         return false;
      }

      Binding.Snapshot before = this.pendingBefore;
      this.clearPending();
      if (!this.liveEquals(before)) {
         restore(before);
         this.changed();
      }

      return true;
   }

   public boolean gestureActive() {
      return this.pending == EditSession.Pending.GESTURE;
   }

   public OptionSpec gestureOption() {
      return this.pending == EditSession.Pending.GESTURE ? this.pendingOption : null;
   }

   public boolean applyPreset(Preset preset) {
      PresetFamily family = Presets.family(preset.familyId());
      String familyKey = family != null ? family.langKey() : "preset.swinginglanterns." + preset.familyId();
      return this.step(UndoStack.Label.of("preset.swinginglanterns.caption", familyKey, preset.langKey()), () -> preset.applyTo(config()));
   }

   public boolean resetOption(OptionSpec option) {
      Binding binding = option.binding();
      return this.step(labelOf(option), binding::resetToDefault);
   }

   public boolean resetPage(PageId page) {
      UndoStack.Label label = UndoStack.Label.of("gui.swinginglanterns.undo.reset_page", page.titleKey());
      if (page == PageId.ADDONS) {
         return this.step(label, () -> AddonSettings.resetToDefaults(this.addons.typeIds()));
      }

      List<PresetFamily> families = this.schema.resetFamilies(page);
      List<OptionSpec> rows = this.schema.resetOptions(page);
      return this.step(label, () -> {
         LanternConfig config = config();

         for (PresetFamily family : families) {
            family.defaultPreset().applyTo(config);
         }

         for (OptionSpec row : rows) {
            row.binding().resetToDefault();
         }
      });
   }

   public boolean resetEverything() {
      return this.step(UndoStack.Label.of("gui.swinginglanterns.undo.reset_all"), () -> {
         config().resetToDefaults();
         AddonSettings.resetToDefaults(this.addons.typeIds());
      });
   }

   public boolean resetAddonTypes(List<String> typeIds) {
      List<String> types = List.copyOf(typeIds);
      return this.step(UndoStack.Label.of("addon.swinginglanterns.reset_card"), () -> AddonSettings.resetToDefaults(types));
   }

   public boolean revertToOpened() {
      return this.step(UndoStack.Label.of("gui.swinginglanterns.undo.revert"), () -> restore(this.opened));
   }

   public boolean canUndo() {
      return this.pending != EditSession.Pending.GESTURE && (this.history.canUndo() || this.pendingChanged());
   }

   public boolean canRedo() {
      return this.pending != EditSession.Pending.GESTURE && this.history.canRedo();
   }

   public boolean undo() {
      if (this.pending == EditSession.Pending.GESTURE) {
         return false;
      }

      this.closePending();
      UndoStack.Entry entry = this.history.undo();
      if (entry == null) {
         return false;
      }

      restore(entry.before());
      this.changed();
      return true;
   }

   public boolean redo() {
      if (this.pending == EditSession.Pending.GESTURE) {
         return false;
      }

      this.closePending();
      UndoStack.Entry entry = this.history.redo();
      if (entry == null) {
         return false;
      }

      restore(entry.after());
      this.changed();
      return true;
   }

   public UndoStack.Label undoLabel() {
      if (this.pending != EditSession.Pending.NONE && this.pendingChanged()) {
         return this.pendingLabel;
      }

      UndoStack.Entry entry = this.history.peekUndo();
      return entry != null ? entry.label() : null;
   }

   public UndoStack.Label redoLabel() {
      UndoStack.Entry entry = this.history.peekRedo();
      return entry != null ? entry.label() : null;
   }

   public UndoStack.Entry latestStep() {
      return this.history.peekUndo();
   }

   public boolean isLatestStep(UndoStack.Entry step) {
      return step != null && this.pending != EditSession.Pending.GESTURE && !this.pendingChanged() && this.history.peekUndo() == step;
   }

   public int undoDepth() {
      return this.history.size();
   }

   public int redoDepth() {
      return this.history.redoSize();
   }

   public boolean isDirty() {
      return !this.liveEquals(this.saved);
   }

   public int dirtyCount() {
      LanternConfig config = config();
      LanternConfig baseline = this.saved.config();
      int count = this.addonDifferences() + fileOnlyDifferences(config, baseline);
      List<OptionSpec> rows = this.schema.declaredOptions();

      for (int i = 0; i < rows.size(); i++) {
         if (rows.get(i).binding().differsFrom(this.saved)) {
            count++;
         }
      }

      return count == 0 && this.isDirty() ? 1 : count;
   }

   public int dirtyCount(PageId page) {
      if (page == PageId.ADDONS) {
         return this.addonDifferences();
      }

      int count = 0;
      List<OptionSpec> rows = this.schema.declaredOptions();

      for (int i = 0; i < rows.size(); i++) {
         OptionSpec row = rows.get(i);
         if (row.page() == page && row.binding().differsFrom(this.saved)) {
            count++;
         }
      }

      return count;
   }

   public boolean isUnsaved(OptionSpec option) {
      return option.binding().differsFrom(this.saved);
   }

   public boolean isAtDefault(OptionSpec option) {
      return option.binding().isDefault();
   }

   private int addonDifferences() {
      return this.savedAddonDiff.count(this.saved.addons());
   }

   private static int fileOnlyDifferences(LanternConfig a, LanternConfig b) {
      int count = 0;
      if (a.schemaVersion != b.schemaVersion) {
         count++;
      }

      if (a.physicsAuroraWallLanterns != b.physicsAuroraWallLanterns) {
         count++;
      }

      if (a.physicsMacawsWallLanterns != b.physicsMacawsWallLanterns) {
         count++;
      }

      if (a.performanceOverlayKeybindEnabled != b.performanceOverlayKeybindEnabled) {
         count++;
      }

      return count;
   }

   public EditSession.SaveResult save() {
      LanternConfig config = config();
      LanternConfig savedConfig = this.saved.config();
      EditSession.SaveResult.Outcome configOutcome = EditSession.SaveResult.Outcome.UNCHANGED;
      if (!config.contentEquals(savedConfig)) {
         if (this.saver.saveConfig(config)) {
            configOutcome = EditSession.SaveResult.Outcome.SAVED;
            savedConfig = config.copy();
         } else {
            configOutcome = EditSession.SaveResult.Outcome.FAILED;
         }
      }

      Map<String, AddonSettings.Entry> liveAddons = AddonSettings.snapshot();
      Map<String, AddonSettings.Entry> savedAddons = this.saved.addons();
      EditSession.SaveResult.Outcome addonsOutcome = EditSession.SaveResult.Outcome.UNCHANGED;
      if (!Binding.Snapshot.sameAddons(liveAddons, savedAddons)) {
         if (this.saver.saveAddons()) {
            addonsOutcome = EditSession.SaveResult.Outcome.SAVED;
            savedAddons = liveAddons;
         } else {
            addonsOutcome = EditSession.SaveResult.Outcome.FAILED;
         }
      }

      if (configOutcome == EditSession.SaveResult.Outcome.SAVED || addonsOutcome == EditSession.SaveResult.Outcome.SAVED) {
         this.saved = new Binding.Snapshot(savedConfig, savedAddons);
      }

      return new EditSession.SaveResult(configOutcome, addonsOutcome);
   }

   public boolean discard() {
      this.clearPending();
      boolean changedAny = !this.liveEquals(this.saved);
      if (changedAny) {
         restore(this.saved);
         this.changed();
      }

      this.effects.flushNow();
      return changedAny;
   }

   private void open(OptionSpec option, EditSession.Via via) {
      Objects.requireNonNull(option, "option");
      if (this.pending == EditSession.Pending.GESTURE) {
         if (this.pendingOption == option) {
            return;
         }

         this.closePending();
      }

      if (via == EditSession.Via.KEYBOARD) {
         long now = this.platform.millis();
         if (this.pending == EditSession.Pending.KEYS && this.pendingOption == option && now - this.pendingLastMs <= 600L) {
            this.pendingLastMs = now;
         } else {
            this.closePending();
            this.begin(EditSession.Pending.KEYS, option);
            this.pendingLastMs = now;
         }
      } else {
         this.closePending();
         this.begin(EditSession.Pending.DISCRETE, option);
      }
   }

   private boolean afterEdit(boolean changedValue) {
      if (changedValue) {
         this.history.clearRedo();
         this.changed();
      }

      if (this.pending == EditSession.Pending.DISCRETE) {
         this.closePending();
      }

      return changedValue;
   }

   private void begin(EditSession.Pending kind, OptionSpec option) {
      this.pending = kind;
      this.pendingOption = option;
      this.pendingBefore = Binding.Snapshot.capture();
      this.pendingLabel = labelOf(option);
   }

   private void closePending() {
      if (this.pending != EditSession.Pending.NONE) {
         Binding.Snapshot before = this.pendingBefore;
         UndoStack.Label label = this.pendingLabel;
         this.clearPending();
         if (!this.liveEquals(before)) {
            this.history.push(new UndoStack.Entry(before, Binding.Snapshot.capture(), label));
         }
      }
   }

   private void clearPending() {
      this.pending = EditSession.Pending.NONE;
      this.pendingOption = null;
      this.pendingBefore = null;
      this.pendingLabel = null;
   }

   private boolean pendingChanged() {
      return this.pending != EditSession.Pending.NONE && !this.liveEquals(this.pendingBefore);
   }

   private boolean step(UndoStack.Label label, Runnable change) {
      this.closePending();
      Binding.Snapshot before = Binding.Snapshot.capture();
      change.run();
      if (this.liveEquals(before)) {
         return false;
      }

      this.history.push(new UndoStack.Entry(before, Binding.Snapshot.capture(), label));
      this.changed();
      return true;
   }

   private void changed() {
      this.revision++;
      this.effects.changed();
   }

   private boolean liveEquals(Binding.Snapshot snapshot) {
      EditSession.AddonDiff diff = snapshot == this.saved ? this.savedAddonDiff : this.stepAddonDiff;
      return config().contentEquals(snapshot.config()) && diff.count(snapshot.addons()) == 0;
   }

   private static void restore(Binding.Snapshot snapshot) {
      config().copyFrom(snapshot.config());
      AddonSettings.restore(snapshot.addons());
   }

   private static UndoStack.Label labelOf(OptionSpec option) {
      return UndoStack.Label.of(option.labelKey());
   }

   private static final class AddonDiff {
      private int version = Integer.MIN_VALUE;
      private Map<String, AddonSettings.Entry> baseline;
      private int count;

      int count(Map<String, AddonSettings.Entry> against) {
         int now = AddonSettings.version();
         if (now != this.version || against != this.baseline) {
            this.count = Binding.Snapshot.addonDifferences(AddonSettings.snapshot(), against);
            this.version = now;
            this.baseline = against;
         }

         return this.count;
      }
   }

   private enum Pending {
      NONE,
      DISCRETE,
      GESTURE,
      KEYS;
   }

   public record SaveResult(EditSession.SaveResult.Outcome config, EditSession.SaveResult.Outcome addons) {
      public boolean ok() {
         return this.config != EditSession.SaveResult.Outcome.FAILED && this.addons != EditSession.SaveResult.Outcome.FAILED;
      }

      public boolean wroteAnything() {
         return this.config == EditSession.SaveResult.Outcome.SAVED || this.addons == EditSession.SaveResult.Outcome.SAVED;
      }

      public enum Outcome {
         UNCHANGED,
         SAVED,
         FAILED;
      }
   }

   public interface Saver {
      EditSession.Saver FILES = new EditSession.Saver() {
         @Override
         public boolean saveConfig(LanternConfig config) {
            return config.save();
         }

         @Override
         public boolean saveAddons() {
            return AddonSettings.save();
         }
      };

      boolean saveConfig(LanternConfig var1);

      boolean saveAddons();
   }

   public enum Via {
      POINTER,
      KEYBOARD;
   }
}
