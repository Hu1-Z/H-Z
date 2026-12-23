package com.euphoriapatches.shadow.com.google.common.base;

import com.euphoriapatches.shadow.com.google.common.annotations.GwtCompatible;
import java.util.Arrays;
import javax.annotation.CheckForNull;
import org.checkerframework.checker.nullness.qual.Nullable;

@ElementTypesAreNonnullByDefault
@GwtCompatible
public final class Objects extends ExtraObjectsMethodsForWeb {
   private Objects() {
   }

   public static boolean equal(@CheckForNull Object a, @CheckForNull Object b) {
      return a == b || a != null && a.equals(b);
   }

   public static int hashCode(@CheckForNull @Nullable Object... objects) {
      return Arrays.hashCode(objects);
   }
}
