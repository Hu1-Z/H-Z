package crash_assistant_relocated_libs.jexl3.internal;

import java.util.Iterator;
import java.util.NoSuchElementException;

final class AscIntegerIterator implements Iterator<Integer> {
   private final int min;
   private final int max;
   private int cursor;

   public AscIntegerIterator(int l, int h) {
      this.min = l;
      this.max = h;
      this.cursor = this.min;
   }

   @Override
   public boolean hasNext() {
      return this.cursor <= this.max;
   }

   public Integer next() {
      if (this.cursor <= this.max) {
         return this.cursor++;
      } else {
         throw new NoSuchElementException();
      }
   }
}
