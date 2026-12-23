package dev.rilith.swinginglanterns.client.ui.schema;

import dev.rilith.swinginglanterns.config.AddonSettings;
import dev.rilith.swinginglanterns.config.option.ConfigField;
import java.util.List;
import java.util.Objects;

public final class AddonBinding implements Binding {
   public static final float PERCENT_STEP = 0.05F;
   private static final int PERCENT_GRID = 5;
   private final String typeId;
   private final AddonBinding.Field field;
   private final String id;

   private AddonBinding(String typeId, AddonBinding.Field field) {
      this.typeId = typeId;
      this.field = field;
      this.id = field.langId + "@" + typeId;
   }

   public static AddonBinding forType(String typeId, AddonBinding.Field field) {
      return new AddonBinding(Objects.requireNonNull(typeId, "typeId"), Objects.requireNonNull(field, "field"));
   }

   public AddonBinding.Field setting() {
      return this.field;
   }

   @Override
   public String id() {
      return this.id;
   }

   @Override
   public String langId() {
      return this.field.langId;
   }

   @Override
   public Binding.Kind kind() {
      return this.field.kind;
   }

   @Override
   public ConfigField field() {
      return null;
   }

   @Override
   public String addonTypeId() {
      return this.typeId;
   }

   private AddonSettings.Entry entry() {
      return AddonSettings.get(this.typeId);
   }

   @Override
   public float getNumber() {
      return this.percentOf(this.entry()) / 100.0F;
   }

   @Override
   public void setNumber(float value) {
      int percent = Math.round(this.clamp(value) * 100.0F);
      AddonSettings.Entry entry = this.entry();

      AddonSettings.set(this.typeId, switch (this.requireNumber()) {
         case WIND -> entry.withWindPercent(percent);
         case PUSH -> entry.withPushPercent(percent);
         default -> throw new AssertionError(this.field);
      });
   }

   @Override
   public float snap(float value) {
      this.requireNumber();
      int percent = Math.round(this.clamp(value) * 100.0F);
      int snapped = Math.round(percent / 5.0F) * 5;
      return Math.max(0, Math.min(200, snapped)) / 100.0F;
   }

   private float clamp(float value) {
      return Float.isNaN(value) ? this.defaultNumber() : Math.max(this.min(), Math.min(this.max(), value));
   }

   @Override
   public float min() {
      this.requireNumber();
      return 0.0F;
   }

   @Override
   public float max() {
      this.requireNumber();
      return 2.0F;
   }

   @Override
   public float step() {
      this.requireNumber();
      return 0.05F;
   }

   @Override
   public float defaultNumber() {
      return this.percentOf(AddonSettings.Entry.DEFAULT) / 100.0F;
   }

   @Override
   public boolean getBoolean() {
      return this.booleanOf(this.entry());
   }

   @Override
   public void setBoolean(boolean on) {
      AddonSettings.Entry entry = this.entry();

      AddonSettings.set(this.typeId, switch (this.requireToggle()) {
         case ENABLED -> entry.withEnabled(on);
         case PASS_THROUGH -> entry.withPlayerPassThrough(on);
         default -> throw new AssertionError(this.field);
      });
   }

   @Override
   public boolean defaultBoolean() {
      return this.booleanOf(AddonSettings.Entry.DEFAULT);
   }

   @Override
   public Enum<?> getChoice() {
      throw this.notAChoice();
   }

   @Override
   public void setChoice(Enum<?> value) {
      throw this.notAChoice();
   }

   @Override
   public List<Enum<?>> choices() {
      throw this.notAChoice();
   }

   @Override
   public Enum<?> defaultChoice() {
      throw this.notAChoice();
   }

   @Override
   public boolean isDefault() {
      return this.same(this.entry(), AddonSettings.Entry.DEFAULT);
   }

   @Override
   public void resetToDefault() {
      AddonSettings.Entry entry = this.entry();
      AddonSettings.Entry defaults = AddonSettings.Entry.DEFAULT;

      AddonSettings.set(this.typeId, switch (this.field) {
         case ENABLED -> entry.withEnabled(defaults.enabled());
         case WIND -> entry.withWindPercent(defaults.windPercent());
         case PUSH -> entry.withPushPercent(defaults.pushPercent());
         case PASS_THROUGH -> entry.withPlayerPassThrough(defaults.playerPassThrough());
      });
   }

   @Override
   public boolean sameValue(Binding.Snapshot a, Binding.Snapshot b) {
      return this.same(a.entry(this.typeId), b.entry(this.typeId));
   }

   @Override
   public boolean differsFrom(Binding.Snapshot snapshot) {
      return !this.same(this.entry(), snapshot.entry(this.typeId));
   }

   private boolean same(AddonSettings.Entry a, AddonSettings.Entry b) {
      return switch (this.field) {
         case ENABLED -> a.enabled() == b.enabled();
         case WIND -> a.windPercent() == b.windPercent();
         case PUSH -> a.pushPercent() == b.pushPercent();
         case PASS_THROUGH -> a.playerPassThrough() == b.playerPassThrough();
      };
   }

   private int percentOf(AddonSettings.Entry entry) {
      return this.requireNumber() == AddonBinding.Field.WIND ? entry.windPercent() : entry.pushPercent();
   }

   private boolean booleanOf(AddonSettings.Entry entry) {
      return this.requireToggle() == AddonBinding.Field.ENABLED ? entry.enabled() : entry.playerPassThrough();
   }

   private AddonBinding.Field requireNumber() {
      if (this.field.kind != Binding.Kind.NUMBER) {
         throw new IllegalStateException(this.id + " is a toggle, not a number");
      } else {
         return this.field;
      }
   }

   private AddonBinding.Field requireToggle() {
      if (this.field.kind != Binding.Kind.TOGGLE) {
         throw new IllegalStateException(this.id + " is a number, not a toggle");
      } else {
         return this.field;
      }
   }

   private IllegalStateException notAChoice() {
      return new IllegalStateException(this.id + " is an add-on " + this.field.kind + ", never a choice");
   }

   @Override
   public boolean equals(Object other) {
      return other instanceof AddonBinding binding && binding.typeId.equals(this.typeId) && binding.field == this.field;
   }

   @Override
   public int hashCode() {
      return this.typeId.hashCode() * 31 + this.field.hashCode();
   }

   @Override
   public String toString() {
      return this.id;
   }

   public enum Field {
      ENABLED("addon_enabled", Binding.Kind.TOGGLE),
      WIND("addon_wind", Binding.Kind.NUMBER),
      PUSH("addon_push", Binding.Kind.NUMBER),
      PASS_THROUGH("addon_pass_through", Binding.Kind.TOGGLE);

      private final String langId;
      private final Binding.Kind kind;

      Field(String langId, Binding.Kind kind) {
         this.langId = langId;
         this.kind = kind;
      }

      public String langId() {
         return this.langId;
      }

      public Binding.Kind kind() {
         return this.kind;
      }
   }
}
