package crash_assistant_relocated_libs.jexl3.internal;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Iterator;

public abstract class IntegerRange implements Collection<Integer> {
   protected final int min;
   protected final int max;

   public static IntegerRange create(int from, int to) {
      return from <= to ? new IntegerRange.Ascending(from, to) : new IntegerRange.Descending(to, from);
   }

   public IntegerRange(int from, int to) {
      this.min = from;
      this.max = to;
   }

   public boolean add(Integer e) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean addAll(Collection<? extends Integer> c) {
      throw new UnsupportedOperationException();
   }

   @Override
   public void clear() {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean contains(Object o) {
      if (!(o instanceof Number)) {
         return false;
      }

      long v = ((Number)o).intValue();
      return this.min <= v && v <= this.max;
   }

   @Override
   public boolean containsAll(Collection<?> c) {
      for (Object cc : c) {
         if (!this.contains(cc)) {
            return false;
         }
      }

      return true;
   }

   @Override
   public boolean equals(Object obj) {
      if (obj == null) {
         return false;
      }

      if (this.getClass() != obj.getClass()) {
         return false;
      }

      IntegerRange other = (IntegerRange)obj;
      return this.min != other.min ? false : this.max == other.max;
   }

   public int getMax() {
      return this.max;
   }

   public int getMin() {
      return this.min;
   }

   @Override
   public int hashCode() {
      int hash = this.getClass().hashCode();
      hash = 13 * hash + this.min;
      return 13 * hash + this.max;
   }

   @Override
   public boolean isEmpty() {
      return false;
   }

   @Override
   public abstract Iterator<Integer> iterator();

   @Override
   public boolean remove(Object o) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean removeAll(Collection<?> c) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean retainAll(Collection<?> c) {
      throw new UnsupportedOperationException();
   }

   @Override
   public int size() {
      return this.max - this.min + 1;
   }

   @Override
   public Object[] toArray() {
      int size = this.size();
      Object[] array = new Object[size];

      for (int a = 0; a < size; a++) {
         array[a] = this.min + a;
      }

      return array;
   }

   @Override
   public <T> T[] toArray(T[] array) {
      Class<?> ct = array.getClass().getComponentType();
      int length = this.size();
      T[] copy = array;
      if (!ct.isAssignableFrom(Integer.class)) {
         throw new UnsupportedOperationException();
      }

      if (array.length < length) {
         copy = (T[])Array.newInstance(ct, length);
      }

      for (int a = 0; a < length; a++) {
         Array.set(copy, a, this.min + a);
      }

      if (length < copy.length) {
         copy[length] = null;
      }

      return copy;
   }

   public static class Ascending extends IntegerRange {
      protected Ascending(int from, int to) {
         super(from, to);
      }

      @Override
      public Iterator<Integer> iterator() {
         return new AscIntegerIterator(this.min, this.max);
      }
   }

   public static class Descending extends IntegerRange {
      protected Descending(int from, int to) {
         super(from, to);
      }

      @Override
      public Iterator<Integer> iterator() {
         return new DescIntegerIterator(this.min, this.max);
      }
   }
}
