package com.euphoriapatches.shadow.com.google.common.base;

import com.euphoriapatches.shadow.com.google.common.annotations.GwtIncompatible;
import com.euphoriapatches.shadow.com.google.common.annotations.J2ktIncompatible;

@ElementTypesAreNonnullByDefault
@J2ktIncompatible
@GwtIncompatible
interface PatternCompiler {
   CommonPattern compile(String pattern);

   boolean isPcreLike();
}
