package fi.dy.masa.malilib.util.data.tag;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import org.jetbrains.annotations.NotNull;

public interface ArrayData extends Iterable<BaseData> {
   void clear();

   boolean set(int var1, BaseData var2);

   boolean add(int var1, BaseData var2);

   BaseData remove(int var1);

   BaseData get(int var1);

   int size();

   default boolean isEmpty() {
      return this.size() == 0;
   }

   @NotNull
   @Override
   default Iterator<BaseData> iterator() {
      return new Iterator<BaseData>() {
         private int index;

         @Override
         public boolean hasNext() {
            return this.index < ArrayData.this.size();
         }

         public BaseData next() {
            if (this.hasNext()) {
               return ArrayData.this.get(this.index++);
            } else {
               throw new NoSuchElementException();
            }
         }
      };
   }

   default Stream<BaseData> stream() {
      return StreamSupport.stream(this.spliterator(), false);
   }
}
