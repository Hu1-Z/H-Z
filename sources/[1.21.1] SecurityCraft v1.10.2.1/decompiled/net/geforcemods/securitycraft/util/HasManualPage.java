package net.geforcemods.securitycraft.util;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import net.geforcemods.securitycraft.misc.PageGroup;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface HasManualPage {
   PageGroup value() default PageGroup.NONE;

   String designedBy() default "";

   boolean hasRecipeDescription() default false;
}
