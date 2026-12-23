package com.github.franckyi.databindings.api.factory;

import com.github.franckyi.databindings.api.ObservableBooleanValue;
import com.github.franckyi.databindings.api.ObservableDoubleValue;
import com.github.franckyi.databindings.api.ObservableIntegerValue;
import com.github.franckyi.databindings.api.ObservableList;
import com.github.franckyi.databindings.api.ObservableObjectValue;
import com.github.franckyi.databindings.api.ObservableStringValue;
import com.github.franckyi.databindings.api.ObservableValue;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.Function;
import java.util.function.IntSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;

public interface MappingFactory {
   <T> ObservableObjectValue<T> createMapping(Supplier<T> var1, ObservableValue<?>... var2);

   ObservableStringValue createStringMapping(Supplier<String> var1, ObservableValue<?>... var2);

   ObservableBooleanValue createBooleanMapping(BooleanSupplier var1, ObservableValue<?>... var2);

   ObservableIntegerValue createIntegerMapping(IntSupplier var1, ObservableValue<?>... var2);

   ObservableDoubleValue createDoubleMapping(DoubleSupplier var1, ObservableValue<?>... var2);

   <T> ObservableObjectValue<T> createPropertyMapping(Supplier<ObservableValue<T>> var1, ObservableValue<?>... var2);

   ObservableStringValue createStringPropertyMapping(Supplier<ObservableValue<String>> var1, ObservableValue<?>... var2);

   ObservableBooleanValue createBooleanPropertyMapping(Supplier<ObservableValue<Boolean>> var1, ObservableValue<?>... var2);

   ObservableIntegerValue createIntegerPropertyMapping(Supplier<ObservableValue<Integer>> var1, ObservableValue<?>... var2);

   ObservableDoubleValue createDoublePropertyMapping(Supplier<ObservableValue<Double>> var1, ObservableValue<?>... var2);

   <E, T> ObservableObjectValue<T> createListMapping(ObservableList<E> var1, Function<ObservableList<E>, T> var2, Function<E, ObservableValue<?>> var3);

   <E> ObservableStringValue createListStringMapping(ObservableList<E> var1, Function<ObservableList<E>, String> var2, Function<E, ObservableValue<?>> var3);

   <E> ObservableBooleanValue createListBooleanMapping(ObservableList<E> var1, Predicate<ObservableList<E>> var2, Function<E, ObservableValue<?>> var3);

   <E> ObservableIntegerValue createListIntegerMapping(ObservableList<E> var1, ToIntFunction<ObservableList<E>> var2, Function<E, ObservableValue<?>> var3);

   <E> ObservableDoubleValue createListDoubleMapping(ObservableList<E> var1, ToDoubleFunction<ObservableList<E>> var2, Function<E, ObservableValue<?>> var3);
}
