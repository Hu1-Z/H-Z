package com.fasterxml.jackson.axiom.databind.ext;

import com.fasterxml.jackson.axiom.databind.PropertyName;
import com.fasterxml.jackson.axiom.databind.introspect.Annotated;
import com.fasterxml.jackson.axiom.databind.introspect.AnnotatedParameter;
import com.fasterxml.jackson.axiom.databind.util.ClassUtil;

public abstract class Java7Support {
   private static final Java7Support IMPL;

   public static Java7Support instance() {
      return IMPL;
   }

   public abstract Boolean findTransient(Annotated var1);

   public abstract Boolean hasCreatorAnnotation(Annotated var1);

   public abstract PropertyName findConstructorName(AnnotatedParameter var1);

   static {
      Java7Support impl = null;

      try {
         Class<?> cls = Class.forName("com.fasterxml.jackson.axiom.databind.ext.Java7SupportImpl");
         impl = ClassUtil.createInstance((Class<Java7Support>)cls, false);
      } catch (Throwable var2) {
      }

      IMPL = impl;
   }
}
