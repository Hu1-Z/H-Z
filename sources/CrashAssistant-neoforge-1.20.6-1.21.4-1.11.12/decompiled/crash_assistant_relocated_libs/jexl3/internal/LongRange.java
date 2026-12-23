package crash_assistant_relocated_libs.jexl3.internal;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Iterator;

public abstract class LongRange implements Collection<Long> {
   protected final long min;
   protected final long max;

   public static LongRange create(long from, long to) {
      return from <= to ? new LongRange.Ascending(from, to) : new LongRange.Descending(to, from);
   }

   protected LongRange(long from, long to) {
      this.min = from;
      this.max = to;
   }

   public boolean add(Long e) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean addAll(Collection<? extends Long> c) {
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

      long v = ((Number)o).longValue();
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

      LongRange other = (LongRange)obj;
      return this.min != other.min ? false : this.max == other.max;
   }

   public long getMax() {
      return this.max;
   }

   public long getMin() {
      return this.min;
   }

   @Override
   public int hashCode() {
      int hash = this.getClass().hashCode();
      hash = 13 * hash + (int)(this.min ^ this.min >>> 32);
      return 13 * hash + (int)(this.max ^ this.max >>> 32);
   }

   @Override
   public boolean isEmpty() {
      return false;
   }

   @Override
   public abstract Iterator<Long> iterator();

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
      return (int)(this.max - this.min + 1L);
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
      if (!ct.isAssignableFrom(Long.class)) {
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

   public static class Ascending extends LongRange {
      protected Ascending(long from, long to) {
         super(from, to);
      }

      @Override
      public Iterator<Long> iterator() {
         return new AscLongIterator(this.min, this.max);
      }
   }

   public static class Descending extends LongRange {
      protected Descending(long from, long to) {
         super(from, to);
      }

      @Override
      public Iterator<Long> iterator() {
         return new DescLongIterator(this.min, this.max);
      }
   }
}
