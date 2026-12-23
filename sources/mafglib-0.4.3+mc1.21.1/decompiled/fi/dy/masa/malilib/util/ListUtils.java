package fi.dy.masa.malilib.util;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import org.jetbrains.annotations.ApiStatus.Experimental;

@Experimental
public class ListUtils {
   public static <T> void extractEntriesToSecondList(List<T> listFrom, List<T> listTo, Predicate<T> filter, boolean removeMatched) {
      ArrayList<T> newList = new ArrayList<>();

      for (T entry : listFrom) {
         boolean matches = filter.test(entry);
         if (matches) {
            listTo.add(entry);
         } else if (removeMatched) {
            newList.add(entry);
         }
      }

      if (removeMatched) {
         listFrom.clear();
         listFrom.addAll(newList);
      }
   }

   public static <T> T getNextEntry(List<T> list, T currentValue, boolean reverse) {
      return getNextEntry(list, currentValue, reverse, v -> true);
   }

   public static <T> T getNextEntry(List<T> list, T currentValue, boolean reverse, Predicate<T> predicate) {
      int size = list.size();
      if (size > 1) {
         int newIndex = list.indexOf(currentValue);
         if (newIndex != -1) {
            int maxIndex = size - 1;
            int increment = reverse ? -1 : 1;

            for (int i = 0; i < size; i++) {
               newIndex += increment;
               if (newIndex >= size) {
                  newIndex = 0;
               } else if (newIndex < 0) {
                  newIndex = maxIndex;
               }

               T tmp = list.get(newIndex);
               if (predicate.test(tmp)) {
                  return tmp;
               }
            }
         }
      }

      return currentValue;
   }

   public static <T> ImmutableList<T> getAppendedList(Collection<? extends T> originalList, Collection<? extends T> additionalEntries) {
      Builder<T> builder = ImmutableList.builder();
      builder.addAll(originalList);
      builder.addAll(additionalEntries);
      return builder.build();
   }

   public static <T> ImmutableList<T> getAppendedList(Collection<? extends T> originalList, T newEntry) {
      Builder<T> builder = ImmutableList.builder();
      builder.addAll(originalList);
      builder.add(newEntry);
      return builder.build();
   }

   public static <T> ImmutableList<T> getPrependedList(T newEntry, Collection<? extends T> originalList) {
      Builder<T> builder = ImmutableList.builder();
      builder.add(newEntry);
      builder.addAll(originalList);
      return builder.build();
   }

   public static <T> ImmutableList<T> replaceOrAddValue(Collection<? extends T> originalList, T oldValue, T newValue, boolean replaceInPlace) {
      Builder<T> builder = ImmutableList.builder();
      boolean replaced = false;

      for (T value : originalList) {
         if (!value.equals(oldValue)) {
            builder.add(value);
         } else if (replaceInPlace) {
            builder.add(newValue);
            replaced = true;
         }
      }

      if (!replaceInPlace || !replaced) {
         builder.add(newValue);
      }

      return builder.build();
   }

   public static <T> boolean containsAny(Collection<T> hayStack, Collection<T> needles) {
      for (T needle : needles) {
         if (hayStack.contains(needle)) {
            return true;
         }
      }

      return false;
   }
}
