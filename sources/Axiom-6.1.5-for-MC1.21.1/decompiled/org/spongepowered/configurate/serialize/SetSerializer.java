package org.spongepowered.configurate.serialize;

import io.leangen.geantyref.GenericTypeReflector;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.Set;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.util.CheckedConsumer;

final class SetSerializer extends AbstractListChildSerializer<Set<?>> {
   static boolean accepts(final Type type) {
      Class<?> erased = GenericTypeReflector.erase(type);
      return Set.class.isAssignableFrom(erased) && (erased.isAssignableFrom(EnumSet.class) || erased.isAssignableFrom(LinkedHashSet.class));
   }

   @Override
   protected Type elementType(final Type containerType) throws SerializationException {
      if (!(containerType instanceof ParameterizedType)) {
         throw new SerializationException("Raw types are not supported for collections");
      } else {
         return ((ParameterizedType)containerType).getActualTypeArguments()[0];
      }
   }

   protected Set<?> createNew(final int length, final Type elementType) {
      Class<?> erased = GenericTypeReflector.erase(elementType);
      return erased.isEnum() ? EnumSet.noneOf(erased.asSubclass(Enum.class)) : new LinkedHashSet(length);
   }

   protected void forEachElement(final Set<?> collection, final CheckedConsumer<Object, SerializationException> action) throws SerializationException {
      for (Object el : collection) {
         action.accept(el);
      }
   }

   protected void deserializeSingle(final int index, final Set<?> collection, final @Nullable Object deserialized) {
      ((Set<Object>)collection).add(deserialized);
   }
}
