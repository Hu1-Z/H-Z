package com.github.franckyi.databindings.api;

import com.github.franckyi.databindings.api.event.ObservableValueChangeListener;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;

public interface ObservableValue<T> extends Supplier<T> {
   @Override
   T get();

   void addListener(ObservableValueChangeListener<? super T> var1);

   default ObservableValueChangeListener<? super T> addListener(Consumer<? super T> listener) {
      ObservableValueChangeListener<? super T> realListener = (oldVal, newVal) -> listener.accept(newVal);
      this.addListener(realListener);
      return realListener;
   }

   default ObservableValueChangeListener<? super T> addListener(Runnable listener) {
      ObservableValueChangeListener<? super T> realListener = (oldVal, newVal) -> listener.run();
      this.addListener(realListener);
      return realListener;
   }

   void removeListener(ObservableValueChangeListener<? super T> var1);

   static <T> ObservableValue<T> unmodifiable(T value) {
      return new ObservableValue.Unmodifiable<T>() {
         @Override
         public T get() {
            return value;
         }
      };
   }

   static <T> ObservableValue<T> observe(Supplier<T> valueSupplier, ObservableValue<?>... triggers) {
      return DataBindings.getMappingFactory().createMapping(valueSupplier, triggers);
   }

   default <X> ObservableObjectValue<X> map(Function<T, X> mapper) {
      return ObservableObjectValue.observe(() -> (T)mapper.apply(this.get()), this);
   }

   default <X> ObservableObjectValue<X> map(Function<T, X> mapper, X orIfNull) {
      return ObservableObjectValue.observe(() -> (T)(this.get() == null ? orIfNull : mapper.apply(this.get())), this);
   }

   default ObservableStringValue mapToString(Function<T, String> mapper) {
      return ObservableStringValue.observe(() -> mapper.apply(this.get()), this);
   }

   default ObservableStringValue mapToString(Function<T, String> mapper, String orIfNull) {
      return ObservableStringValue.observe(() -> this.get() == null ? orIfNull : mapper.apply(this.get()), this);
   }

   default ObservableBooleanValue mapToBoolean(Predicate<T> mapper) {
      return ObservableBooleanValue.observe(() -> mapper.test(this.get()), this);
   }

   default ObservableBooleanValue mapToBoolean(Predicate<T> mapper, boolean orIfNull) {
      return ObservableBooleanValue.observe(() -> this.get() == null ? orIfNull : mapper.test(this.get()), this);
   }

   default ObservableIntegerValue mapToInt(ToIntFunction<T> mapper) {
      return ObservableIntegerValue.observe(() -> mapper.applyAsInt(this.get()), this);
   }

   default ObservableIntegerValue mapToInt(ToIntFunction<T> mapper, int orIfNull) {
      return ObservableIntegerValue.observe(() -> this.get() == null ? orIfNull : mapper.applyAsInt(this.get()), this);
   }

   default ObservableDoubleValue mapToDouble(ToDoubleFunction<T> mapper) {
      return ObservableDoubleValue.observe(() -> mapper.applyAsDouble(this.get()), this);
   }

   default ObservableDoubleValue mapToDouble(ToDoubleFunction<T> mapper, double orIfNull) {
      return ObservableDoubleValue.observe(() -> this.get() == null ? orIfNull : mapper.applyAsDouble(this.get()), this);
   }

   default <X> ObservableObjectValue<X> mapToObservable(Function<T, ObservableValue<X>> mapper, X orIfNull) {
      return this.mapToObservable(mapper, unmodifiable(orIfNull));
   }

   default <X> ObservableObjectValue<X> mapToObservable(Function<T, ObservableValue<X>> mapper, ObservableValue<X> orIfNull) {
      return this.mapToObservable(t -> t == null ? orIfNull : mapper.apply(t));
   }

   default <X> ObservableObjectValue<X> mapToObservable(Function<T, ObservableValue<X>> mapper) {
      return DataBindings.getMappingFactory().createPropertyMapping(() -> mapper.apply(this.get()), this);
   }

   default ObservableStringValue mapToObservableString(Function<T, ObservableValue<String>> mapper, String orIfNull) {
      return this.mapToObservableString(mapper, ObservableStringValue.unmodifiable(orIfNull));
   }

   default ObservableStringValue mapToObservableString(Function<T, ObservableValue<String>> mapper, ObservableValue<String> orIfNull) {
      return this.mapToObservableString(t -> t == null ? orIfNull : mapper.apply(t));
   }

   default ObservableStringValue mapToObservableString(Function<T, ObservableValue<String>> mapper) {
      return DataBindings.getMappingFactory().createStringPropertyMapping(() -> mapper.apply(this.get()), this);
   }

   default ObservableBooleanValue mapToObservableBoolean(Function<T, ObservableValue<Boolean>> mapper, boolean orIfNull) {
      return this.mapToObservableBoolean(mapper, orIfNull ? ObservableBooleanValue.TRUE : ObservableBooleanValue.FALSE);
   }

   default ObservableBooleanValue mapToObservableBoolean(Function<T, ObservableValue<Boolean>> mapper, ObservableValue<Boolean> orIfNull) {
      return this.mapToObservableBoolean(t -> t == null ? orIfNull : mapper.apply(t));
   }

   default ObservableBooleanValue mapToObservableBoolean(Function<T, ObservableValue<Boolean>> mapper) {
      return DataBindings.getMappingFactory().createBooleanPropertyMapping(() -> mapper.apply(this.get()), this);
   }

   default ObservableIntegerValue mapToObservableInteger(Function<T, ObservableValue<Integer>> mapper, int orIfNull) {
      return this.mapToObservableInteger(mapper, ObservableIntegerValue.unmodifiable(orIfNull));
   }

   default ObservableIntegerValue mapToObservableInteger(Function<T, ObservableValue<Integer>> mapper, ObservableValue<Integer> orIfNull) {
      return this.mapToObservableInteger(t -> t == null ? orIfNull : mapper.apply(t));
   }

   default ObservableIntegerValue mapToObservableInteger(Function<T, ObservableValue<Integer>> mapper) {
      return DataBindings.getMappingFactory().createIntegerPropertyMapping(() -> mapper.apply(this.get()), this);
   }

   default ObservableDoubleValue mapToObservableDouble(Function<T, ObservableValue<Double>> mapper, double orIfNull) {
      return this.mapToObservableDouble(mapper, ObservableDoubleValue.unmodifiable(orIfNull));
   }

   default ObservableDoubleValue mapToObservableDouble(Function<T, ObservableValue<Double>> mapper, ObservableValue<Double> orIfNull) {
      return this.mapToObservableDouble(t -> t == null ? orIfNull : mapper.apply(t));
   }

   default ObservableDoubleValue mapToObservableDouble(Function<T, ObservableValue<Double>> mapper) {
      return DataBindings.getMappingFactory().createDoublePropertyMapping(() -> mapper.apply(this.get()), this);
   }

   default ObservableBooleanValue isNull() {
      return this.mapToBoolean(Objects::isNull);
   }

   default ObservableBooleanValue notNull() {
      return this.mapToBoolean(Objects::nonNull);
   }

   default ObservableBooleanValue is(T value) {
      return this.mapToBoolean(t -> t == value);
   }

   default ObservableBooleanValue isEqual(T value) {
      return this.mapToBoolean(t -> Objects.equals(t, value));
   }

   abstract class Unmodifiable<T> implements ObservableValue<T> {
      @Override
      public void addListener(ObservableValueChangeListener<? super T> listener) {
      }

      @Override
      public void removeListener(ObservableValueChangeListener<? super T> listener) {
      }
   }
}
