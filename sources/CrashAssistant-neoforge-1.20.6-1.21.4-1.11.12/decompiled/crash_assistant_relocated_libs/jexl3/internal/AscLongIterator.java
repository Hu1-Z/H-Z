package crash_assistant_relocated_libs.jexl3.internal;

import java.util.Iterator;
import java.util.NoSuchElementException;

final class AscLongIterator implements Iterator<Long> {
   private final long min;
   private final long max;
   private long cursor;

   AscLongIterator(long l, long h) {
      this.min = l;
      this.max = h;
      this.cursor = this.min;
   }

   @Override
   public boolean hasNext() {
      return this.cursor <= this.max;
   }

   public Long next() {
      if (this.cursor <= this.max) {
         return this.cursor++;
      } else {
         throw new NoSuchElementException();
      }
   }
}
