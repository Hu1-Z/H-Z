package crash_assistant_relocated_libs.nightconfig.core.conversion;

import crash_assistant_relocated_libs.nightconfig.core.EnumGetMethod;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface SpecEnum {
   EnumGetMethod method();
}
