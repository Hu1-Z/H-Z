package org.spongepowered.configurate.serialize;

import java.lang.reflect.Type;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

final class PatternSerializer extends ScalarSerializer<Pattern> {
   PatternSerializer() {
      super(Pattern.class);
   }

   public Pattern deserialize(final Type type, final Object obj) throws SerializationException {
      try {
         return Pattern.compile(obj.toString());
      } catch (PatternSyntaxException ex) {
         throw new SerializationException(ex);
      }
   }

   public Object serialize(final Pattern item, final Predicate<Class<?>> typeSupported) {
      return item.pattern();
   }
}
