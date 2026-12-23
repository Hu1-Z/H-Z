package com.fasterxml.jackson.axiom.databind.introspect;

import com.fasterxml.jackson.axiom.core.Version;
import com.fasterxml.jackson.axiom.databind.AnnotationIntrospector;
import com.fasterxml.jackson.axiom.databind.cfg.PackageVersion;
import java.io.Serializable;

public abstract class NopAnnotationIntrospector extends AnnotationIntrospector implements Serializable {
   private static final long serialVersionUID = 1L;
   public static final NopAnnotationIntrospector instance = new NopAnnotationIntrospector() {
      private static final long serialVersionUID = 1L;

      @Override
      public Version version() {
         return PackageVersion.VERSION;
      }
   };

   @Override
   public Version version() {
      return Version.unknownVersion();
   }
}
