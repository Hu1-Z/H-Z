package com.fasterxml.jackson.axiom.databind.introspect;

import com.fasterxml.jackson.axiom.databind.BeanDescription;
import com.fasterxml.jackson.axiom.databind.DeserializationConfig;
import com.fasterxml.jackson.axiom.databind.JavaType;
import com.fasterxml.jackson.axiom.databind.SerializationConfig;
import com.fasterxml.jackson.axiom.databind.cfg.MapperConfig;

public abstract class ClassIntrospector {
   protected ClassIntrospector() {
   }

   public abstract ClassIntrospector copy();

   public abstract BeanDescription forSerialization(SerializationConfig var1, JavaType var2, ClassIntrospector.MixInResolver var3);

   public abstract BeanDescription forDeserialization(DeserializationConfig var1, JavaType var2, ClassIntrospector.MixInResolver var3);

   public abstract BeanDescription forDeserializationWithBuilder(
      DeserializationConfig var1, JavaType var2, ClassIntrospector.MixInResolver var3, BeanDescription var4
   );

   @Deprecated
   public abstract BeanDescription forDeserializationWithBuilder(DeserializationConfig var1, JavaType var2, ClassIntrospector.MixInResolver var3);

   public abstract BeanDescription forCreation(DeserializationConfig var1, JavaType var2, ClassIntrospector.MixInResolver var3);

   public abstract BeanDescription forClassAnnotations(MapperConfig<?> var1, JavaType var2, ClassIntrospector.MixInResolver var3);

   public abstract BeanDescription forDirectClassAnnotations(MapperConfig<?> var1, JavaType var2, ClassIntrospector.MixInResolver var3);

   public interface MixInResolver {
      Class<?> findMixInClassFor(Class<?> var1);

      ClassIntrospector.MixInResolver copy();
   }
}
