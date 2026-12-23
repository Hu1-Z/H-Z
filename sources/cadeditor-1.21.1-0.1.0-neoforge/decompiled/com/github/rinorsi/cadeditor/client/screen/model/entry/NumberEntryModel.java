package com.github.rinorsi.cadeditor.client.screen.model.entry;

import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.network.chat.MutableComponent;

public abstract class NumberEntryModel<T extends Number> extends ValueEntryModel<T> {
   private final Predicate<String> textPredicate;
   private final Function<T, String> toStringFunction;
   private final Function<String, T> toNumberFunction;

   protected NumberEntryModel(
      CategoryModel category,
      MutableComponent label,
      T value,
      Consumer<T> action,
      Predicate<String> textPredicate,
      Function<T, String> toStringFunction,
      Function<String, T> toNumberFunction
   ) {
      super(category, label, value, action);
      this.textPredicate = textPredicate;
      this.toStringFunction = toStringFunction;
      this.toNumberFunction = toNumberFunction;
   }

   protected NumberEntryModel(
      CategoryModel category,
      MutableComponent label,
      T value,
      Consumer<T> action,
      Predicate<T> validator,
      Predicate<String> textPredicate,
      Function<T, String> toStringFunction,
      Function<String, T> toNumberFunction
   ) {
      super(category, label, value, action, validator);
      this.textPredicate = textPredicate;
      this.toStringFunction = toStringFunction;
      this.toNumberFunction = toNumberFunction;
   }

   public Predicate<String> getTextPredicate() {
      return this.textPredicate;
   }

   public Function<T, String> getToStringFunction() {
      return this.toStringFunction;
   }

   public Function<String, T> getToNumberFunction() {
      return this.toNumberFunction;
   }

   public double getArrowStep() {
      return 1.0;
   }

   public double getArrowStepShift() {
      return this.getArrowStep() * 5.0;
   }

   public double getArrowStepCtrl() {
      return this.getArrowStep();
   }

   public abstract T offsetValue(T var1, double var2);

   @Override
   public EntryModel.Type getType() {
      return EntryModel.Type.NUMBER;
   }
}
