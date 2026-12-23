package crash_assistant_relocated_libs.jexl3.internal;

import java.util.Iterator;
import java.util.NoSuchElementException;

final class DescLongIterator implements Iterator<Long> {
   private final long min;
   private final long max;
   private long cursor;

   DescLongIterator(long l, long h) {
      this.min = l;
      this.max = h;
      this.cursor = this.max;
   }

   @Override
   public boolean hasNext() {
      return this.cursor >= this.min;
   }

   public Long next() {
      if (this.cursor >= this.min) {
         return this.cursor--;
      } else {
         throw new NoSuchElementException();
      }
   }
}
