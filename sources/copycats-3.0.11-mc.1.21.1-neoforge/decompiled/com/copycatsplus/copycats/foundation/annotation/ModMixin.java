package com.copycatsplus.copycats.foundation.annotation;

import com.copycatsplus.copycats.compat.Mods;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ModMixin {
   Mods[] requiredMods();

   boolean applyIfPresent() default true;
}
