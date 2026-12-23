package com.fasterxml.jackson.axiom.databind.util;

import com.fasterxml.jackson.axiom.databind.AnnotationIntrospector;
import com.fasterxml.jackson.axiom.databind.BeanDescription;
import com.fasterxml.jackson.axiom.databind.JavaType;
import com.fasterxml.jackson.axiom.databind.PropertyName;
import com.fasterxml.jackson.axiom.databind.cfg.MapperConfig;
import com.fasterxml.jackson.axiom.databind.introspect.AnnotatedClass;
import com.fasterxml.jackson.axiom.databind.type.ClassKey;
import java.io.Serializable;

public class RootNameLookup implements Serializable {
   private static final long serialVersionUID = 1L;
   protected transient LRUMap<ClassKey, PropertyName> _rootNames = new LRUMap<>(20, 200);

   public PropertyName findRootName(JavaType rootType, MapperConfig<?> config) {
      return this.findRootName(rootType.getRawClass(), config);
   }

   public PropertyName findRootName(Class<?> rootType, MapperConfig<?> config) {
      ClassKey key = new ClassKey(rootType);
      PropertyName name = this._rootNames.get(key);
      if (name != null) {
         return name;
      }

      BeanDescription beanDesc = config.introspectClassAnnotations(rootType);
      AnnotationIntrospector intr = config.getAnnotationIntrospector();
      AnnotatedClass ac = beanDesc.getClassInfo();
      name = intr.findRootName(ac);
      if (name == null || !name.hasSimpleName()) {
         name = PropertyName.construct(rootType.getSimpleName());
      }

      this._rootNames.put(key, name);
      return name;
   }

   protected Object readResolve() {
      return new RootNameLookup();
   }
}
