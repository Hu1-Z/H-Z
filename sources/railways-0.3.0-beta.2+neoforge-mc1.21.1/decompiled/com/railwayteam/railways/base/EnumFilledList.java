package com.railwayteam.railways.base;

import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Function;
import java.util.function.IntFunction;
import org.jetbrains.annotations.NotNull;

public class EnumFilledList<E extends Enum<E>, T> implements Iterable<T> {
   protected final Class<E> clazz;
   protected final T[] values;
   protected final int[] ordinal_to_idx;

   public EnumFilledList(Class<E> clazz, Function<@NotNull E, T> filler) {
      this.clazz = clazz;
      E[] enumVals = clazz.getEnumConstants();
      this.ordinal_to_idx = new int[enumVals.length];
      int idx = 0;

      for (E value : enumVals) {
         if (this.filter(value)) {
            this.ordinal_to_idx[value.ordinal()] = idx++;
         } else {
            this.ordinal_to_idx[value.ordinal()] = -1;
         }
      }

      this.values = (T[])(new Object[idx]);

      for (E value : enumVals) {
         int i = this.ordinal_to_idx[value.ordinal()];
         if (i != -1) {
            this.values[i] = filler.apply(value);
         }
      }
   }

   protected boolean filter(E value) {
      return true;
   }

   public T get(E e) {
      int idx = this.ordinal_to_idx[e.ordinal()];
      if (idx == -1) {
         throw new NoSuchElementException();
      } else {
         return this.values[idx];
      }
   }

   public T[] toArray() {
      return (T[])Arrays.copyOf(this.values, this.values.length);
   }

   public T[] toArray(IntFunction<T[]> newType) {
      T[] array = (T[])((Object[])newType.apply(this.values.length));
      System.arraycopy(this.values, 0, array, 0, this.values.length);
      return array;
   }

   @NotNull
   @Override
   public Iterator<T> iterator() {
      return new EnumFilledList.EnumFilledListIterator();
   }

   private class EnumFilledListIterator implements Iterator<T> {
      private int index = 0;

      @Override
      public boolean hasNext() {
         return this.index + 1 < ((Enum[])EnumFilledList.this.clazz.getEnumConstants()).length;
      }

      @Override
      public T next() {
         if (!this.hasNext()) {
            throw new IndexOutOfBoundsException();
         } else {
            return EnumFilledList.this.values[this.index++];
         }
      }
   }
}
