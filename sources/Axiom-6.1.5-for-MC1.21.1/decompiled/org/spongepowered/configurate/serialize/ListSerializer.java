package org.spongepowered.configurate.serialize;

import io.leangen.geantyref.TypeToken;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.util.CheckedConsumer;

final class ListSerializer extends AbstractListChildSerializer<List<?>> {
   static final TypeToken<List<?>> TYPE = new TypeToken<List<?>>() {};

   @Override
   protected Type elementType(final Type containerType) throws SerializationException {
      if (!(containerType instanceof ParameterizedType)) {
         throw new SerializationException(containerType, "Raw types are not supported for collections");
      } else {
         return ((ParameterizedType)containerType).getActualTypeArguments()[0];
      }
   }

   protected List<?> createNew(final int length, final Type elementType) {
      return new ArrayList(length);
   }

   protected void forEachElement(final List<?> collection, final CheckedConsumer<Object, SerializationException> action) throws SerializationException {
      for (Object el : collection) {
         action.accept(el);
      }
   }

   protected void deserializeSingle(final int index, final List<?> collection, final @Nullable Object deserialized) {
      ((List<Object>)collection).add(deserialized);
   }
}
