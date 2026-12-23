package dev.kostromdan.mods.crash_assistant.common_config.scripts;

import crash_assistant_relocated_libs.jexl3.JexlArithmetic;
import crash_assistant_relocated_libs.jexl3.JexlContext;
import crash_assistant_relocated_libs.jexl3.JexlEngine;
import crash_assistant_relocated_libs.jexl3.JexlScript;
import crash_assistant_relocated_libs.jexl3.MapContext;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Spliterators;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class JexlStreamArithmetic extends JexlArithmetic {
   private static final MapContext EMPTY_CONTEXT = new MapContext();

   public JexlStreamArithmetic(boolean strict) {
      super(strict);
   }

   public Stream<?> filter(Stream<?> stream, JexlScript predicate) {
      JexlContext context = this.currentContext();
      return stream.filter(item -> this.toBoolean(predicate.execute(context, item)));
   }

   public Stream<?> map(Stream<?> stream, JexlScript mapper) {
      JexlContext context = this.currentContext();
      return stream.map(item -> mapper.execute(context, item));
   }

   public Stream<?> flatMap(Stream<?> stream, JexlScript mapper) {
      JexlContext context = this.currentContext();
      return stream.flatMap(item -> {
         Object mapped = mapper.execute(context, item);
         return this.toStream(mapped);
      });
   }

   public Stream<?> sorted(Stream<?> stream, JexlScript comparator) {
      JexlContext context = this.currentContext();
      return stream.sorted((o1, o2) -> {
         Object res = comparator.execute(context, o1, o2);
         return ((Number)res).intValue();
      });
   }

   public Stream<?> peek(Stream<?> stream, JexlScript action) {
      JexlContext context = this.currentContext();
      return stream.peek(item -> action.execute(context, item));
   }

   public void forEach(Stream<?> stream, JexlScript action) {
      JexlContext context = this.currentContext();
      stream.forEach(item -> action.execute(context, item));
   }

   public void forEachOrdered(Stream<?> stream, JexlScript action) {
      JexlContext context = this.currentContext();
      stream.forEachOrdered(item -> action.execute(context, item));
   }

   public boolean anyMatch(Stream<?> stream, JexlScript predicate) {
      JexlContext context = this.currentContext();
      return stream.anyMatch(item -> this.toBoolean(predicate.execute(context, item)));
   }

   public boolean allMatch(Stream<?> stream, JexlScript predicate) {
      JexlContext context = this.currentContext();
      return stream.allMatch(item -> this.toBoolean(predicate.execute(context, item)));
   }

   public boolean noneMatch(Stream<?> stream, JexlScript predicate) {
      JexlContext context = this.currentContext();
      return stream.noneMatch(item -> this.toBoolean(predicate.execute(context, item)));
   }

   public Object reduce(Stream<?> stream, Object identity, JexlScript accumulator) {
      JexlContext context = this.currentContext();
      return ((Stream<Object>)stream).reduce(identity, (acc, item) -> accumulator.execute(context, acc, item));
   }

   public Object reduce(Stream<?> stream, JexlScript accumulator) {
      JexlContext context = this.currentContext();
      return stream.reduce((acc, item) -> accumulator.execute(context, acc, item));
   }

   public Object collect(Stream<?> stream, JexlScript supplier, JexlScript accumulator, JexlScript combiner) {
      JexlContext context = this.currentContext();
      return stream.collect(
         () -> supplier.execute(context), (acc, item) -> accumulator.execute(context, acc, item), (acc1, acc2) -> combiner.execute(context, acc1, acc2)
      );
   }

   public Object min(Stream<?> stream, JexlScript comparator) {
      JexlContext context = this.currentContext();
      return stream.min((o1, o2) -> {
         Object res = comparator.execute(context, o1, o2);
         return ((Number)res).intValue();
      }).orElse(null);
   }

   public Object max(Stream<?> stream, JexlScript comparator) {
      JexlContext context = this.currentContext();
      return stream.max((o1, o2) -> {
         Object res = comparator.execute(context, o1, o2);
         return ((Number)res).intValue();
      }).orElse(null);
   }

   public boolean removeIf(Collection<?> collection, JexlScript filter) {
      JexlContext context = this.currentContext();
      return collection.removeIf(item -> this.toBoolean(filter.execute(context, item)));
   }

   public void replaceAll(List<Object> list, JexlScript operator) {
      JexlContext context = this.currentContext();
      list.replaceAll(item -> operator.execute(context, item));
   }

   public void sort(List<Object> list, JexlScript comparator) {
      JexlContext context = this.currentContext();
      list.sort((o1, o2) -> {
         Object res = comparator.execute(context, o1, o2);
         return ((Number)res).intValue();
      });
   }

   public void forEach(Iterable<?> iterable, JexlScript action) {
      JexlContext context = this.currentContext();
      iterable.forEach(item -> action.execute(context, item));
   }

   public void forEach(Map<?, ?> map, JexlScript action) {
      JexlContext context = this.currentContext();
      map.forEach((k, v) -> action.execute(context, k, v));
   }

   public void replaceAll(Map<Object, Object> map, JexlScript function) {
      JexlContext context = this.currentContext();
      map.replaceAll((k, v) -> function.execute(context, k, v));
   }

   public Object computeIfAbsent(Map<Object, Object> map, Object key, JexlScript mappingFunction) {
      JexlContext context = this.currentContext();
      return map.computeIfAbsent(key, k -> mappingFunction.execute(context, k));
   }

   public Object computeIfPresent(Map<Object, Object> map, Object key, JexlScript remappingFunction) {
      JexlContext context = this.currentContext();
      return map.computeIfPresent(key, (k, v) -> remappingFunction.execute(context, k, v));
   }

   public Object merge(Map<Object, Object> map, Object key, Object value, JexlScript remappingFunction) {
      JexlContext context = this.currentContext();
      return map.merge(key, value, (v1, v2) -> remappingFunction.execute(context, v1, v2));
   }

   public void ifPresent(Optional<?> optional, JexlScript consumer) {
      JexlContext context = this.currentContext();
      optional.ifPresent(val -> consumer.execute(context, val));
   }

   public Optional<?> map(Optional<?> optional, JexlScript mapper) {
      JexlContext context = this.currentContext();
      return optional.map(val -> mapper.execute(context, val));
   }

   public Optional<?> filter(Optional<?> optional, JexlScript predicate) {
      JexlContext context = this.currentContext();
      return optional.filter(val -> this.toBoolean(predicate.execute(context, val)));
   }

   public Object orElseGet(Optional<?> optional, JexlScript supplier) {
      return optional.isPresent() ? optional.get() : supplier.execute(this.currentContext());
   }

   public Object orElseThrow(Optional<?> optional, JexlScript exceptionSupplier) {
      if (optional.isPresent()) {
         return optional.get();
      } else {
         Object ex = exceptionSupplier.execute(this.currentContext());
         if (ex instanceof Throwable) {
            throw new RuntimeException((Throwable)ex);
         } else {
            throw new RuntimeException(String.valueOf(ex));
         }
      }
   }

   public Map<?, List<Object>> groupBy(Stream<?> stream, JexlScript classifier) {
      JexlContext ctx = this.currentContext();
      Map<Object, List<Object>> result = new LinkedHashMap<>();
      stream.forEach(item -> {
         Object key = classifier.execute(ctx, item);
         result.computeIfAbsent(key, k -> new ArrayList<>()).add(item);
      });
      return result;
   }

   public Map<Boolean, List<Object>> partitioningBy(Stream<?> stream, JexlScript predicate) {
      JexlContext ctx = this.currentContext();
      Map<Boolean, List<Object>> result = new LinkedHashMap<>();
      result.put(true, new ArrayList<>());
      result.put(false, new ArrayList<>());
      stream.forEach(item -> {
         boolean key = this.toBoolean(predicate.execute(ctx, item));
         result.get(key).add(item);
      });
      return result;
   }

   public Map<?, ?> toMap(Stream<?> stream, JexlScript keyMapper, JexlScript valueMapper) {
      JexlContext ctx = this.currentContext();
      Map<Object, Object> result = new LinkedHashMap<>();
      stream.forEach(item -> {
         Object key = keyMapper.execute(ctx, item);
         Object value = Objects.requireNonNull(valueMapper.execute(ctx, item));
         Object old = result.putIfAbsent(key, value);
         if (old != null) {
            throw this.duplicateKeyException(key, old, value);
         }
      });
      return result;
   }

   public Map<?, ?> toMap(Stream<?> stream, JexlScript keyMapper, JexlScript valueMapper, JexlScript mergeFunction) {
      JexlContext ctx = this.currentContext();
      Map<Object, Object> result = new LinkedHashMap<>();
      stream.forEach(item -> {
         Object key = keyMapper.execute(ctx, item);
         Object value = Objects.requireNonNull(valueMapper.execute(ctx, item));
         result.merge(key, value, (v1, v2) -> mergeFunction.execute(ctx, v1, v2));
      });
      return result;
   }

   public List<?> toList(Stream<?> stream) {
      List<Object> result = new ArrayList<>();
      stream.forEach(result::add);
      return result;
   }

   public Set<?> toSet(Stream<?> stream) {
      Set<Object> result = new LinkedHashSet<>();
      stream.forEach(result::add);
      return result;
   }

   private JexlContext currentContext() {
      JexlContext.ThreadLocal context = JexlEngine.getThreadContext();
      return context != null ? context : EMPTY_CONTEXT;
   }

   private Stream<Object> toStream(Object object) {
      if (object == null) {
         return Stream.empty();
      }

      if (object instanceof Stream) {
         return (Stream<Object>)object;
      }

      if (object instanceof Collection) {
         return ((Collection)object).stream();
      }

      if (!object.getClass().isArray()) {
         if (object instanceof Iterable) {
            return StreamSupport.stream(((Iterable)object).spliterator(), false);
         } else {
            return object instanceof Iterator
               ? StreamSupport.stream(Spliterators.spliteratorUnknownSize((Iterator<? extends Object>)object, 16), false)
               : Stream.of(object);
         }
      } else {
         Object[] objArray;
         if (object instanceof Object[]) {
            objArray = (Object[])object;
         } else {
            int len = Array.getLength(object);
            objArray = new Object[len];

            for (int i = 0; i < len; i++) {
               objArray[i] = Array.get(object, i);
            }
         }

         return Arrays.stream(objArray);
      }
   }

   private IllegalStateException duplicateKeyException(Object key, Object oldValue, Object newValue) {
      return new IllegalStateException("Duplicate key " + key + " (attempted merging values " + oldValue + " and " + newValue + ")");
   }
}
