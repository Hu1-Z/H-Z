package com.mrcrayfish.framework.api.config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface FrameworkConfig {
   String id();

   String name();

   boolean readOnly() default false;

   ConfigType type() default ConfigType.UNIVERSAL;

   char separator() default '.';
}
