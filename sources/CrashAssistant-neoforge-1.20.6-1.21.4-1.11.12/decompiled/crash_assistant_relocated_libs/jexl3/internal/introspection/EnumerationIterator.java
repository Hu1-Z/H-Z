package crash_assistant_relocated_libs.jexl3.internal.introspection;

import java.util.Enumeration;
import java.util.Iterator;

public class EnumerationIterator<T> implements Iterator<T> {
   private final Enumeration<T> enumeration;

   public EnumerationIterator(Enumeration<T> enumer) {
      this.enumeration = enumer;
   }

   @Override
   public boolean hasNext() {
      return this.enumeration.hasMoreElements();
   }

   @Override
   public T next() {
      return this.enumeration.nextElement();
   }
}
