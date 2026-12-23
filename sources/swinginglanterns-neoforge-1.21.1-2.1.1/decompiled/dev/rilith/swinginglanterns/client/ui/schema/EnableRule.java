package dev.rilith.swinginglanterns.client.ui.schema;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public final class EnableRule {
   public static final String KEY_NEEDS = "gui.swinginglanterns.needs";
   public static final String KEY_NEEDS_EITHER = "gui.swinginglanterns.needs.either";
   public static final String KEY_SHOW = "gui.swinginglanterns.needs.show";
   public static final String KEY_NO_TURNING = "gui.swinginglanterns.reason.no_turning";
   public static final EnableRule ALWAYS = new EnableRule(new EnableRule.Condition[0], new EnableRule.Reason[0]);
   private final EnableRule.Condition[] conditions;
   private final EnableRule.Reason[] reasons;

   private EnableRule(EnableRule.Condition[] conditions, EnableRule.Reason[] reasons) {
      this.conditions = conditions;
      this.reasons = reasons;
   }

   public static EnableRule when(EnableRule.Condition condition, EnableRule.Reason reason) {
      return ALWAYS.and(condition, reason);
   }

   public static EnableRule needs(Binding control) {
      return ALWAYS.andNeeds(control);
   }

   public static EnableRule needsEither(Binding a, Binding b) {
      requireToggle(a);
      requireToggle(b);
      return when(() -> a.getBoolean() || b.getBoolean(), EnableRule.Reason.needsEither(a, b));
   }

   public EnableRule and(EnableRule.Condition condition, EnableRule.Reason reason) {
      EnableRule.Condition[] moreConditions = Arrays.copyOf(this.conditions, this.conditions.length + 1);
      EnableRule.Reason[] moreReasons = Arrays.copyOf(this.reasons, this.reasons.length + 1);
      moreConditions[this.conditions.length] = Objects.requireNonNull(condition, "condition");
      moreReasons[this.reasons.length] = Objects.requireNonNull(reason, "reason");
      return new EnableRule(moreConditions, moreReasons);
   }

   public EnableRule andNeeds(Binding control) {
      requireToggle(control);
      return this.and(control::getBoolean, EnableRule.Reason.needs(control));
   }

   public EnableRule andThen(EnableRule next) {
      EnableRule rule = this;

      for (int i = 0; i < next.conditions.length; i++) {
         rule = rule.and(next.conditions[i], next.reasons[i]);
      }

      return rule;
   }

   public boolean enabled() {
      for (EnableRule.Condition condition : this.conditions) {
         if (!condition.holds()) {
            return false;
         }
      }

      return true;
   }

   public EnableRule.Reason reason() {
      for (int i = 0; i < this.conditions.length; i++) {
         if (!this.conditions[i].holds()) {
            return this.reasons[i];
         }
      }

      return null;
   }

   public boolean always() {
      return this.conditions.length == 0;
   }

   public List<EnableRule.Reason> reasons() {
      return List.of(this.reasons);
   }

   static String labelKey(Binding binding) {
      return "option.swinginglanterns." + binding.langId();
   }

   private static void requireToggle(Binding control) {
      if (control.kind() != Binding.Kind.TOGGLE) {
         throw new IllegalArgumentException("A row can only need a toggle, not " + control.id());
      }
   }

   @FunctionalInterface
   public interface Condition {
      boolean holds();
   }

   public record Reason(String key, List<String> argKeys, String showOptionId) {
      public Reason {
         Objects.requireNonNull(key, "key");
         argKeys = List.copyOf(argKeys);
      }

      public static EnableRule.Reason needs(Binding control) {
         return new EnableRule.Reason("gui.swinginglanterns.needs", List.of(EnableRule.labelKey(control)), control.id());
      }

      public static EnableRule.Reason needsEither(Binding a, Binding b) {
         return new EnableRule.Reason("gui.swinginglanterns.needs.either", List.of(EnableRule.labelKey(a), EnableRule.labelKey(b)), a.id());
      }

      public String text(Translator tr) {
         Object[] args = new Object[this.argKeys.size()];

         for (int i = 0; i < args.length; i++) {
            args[i] = tr.tr(this.argKeys.get(i));
         }

         return tr.tr(this.key, args);
      }
   }
}
