package org.antlr.axiom.v4.runtime.atn;

import org.antlr.axiom.v4.runtime.misc.IntervalSet;

public abstract class CodePointTransitions {
   public static Transition createWithCodePoint(ATNState target, int codePoint) {
      return Character.isSupplementaryCodePoint(codePoint) ? new SetTransition(target, IntervalSet.of(codePoint)) : new AtomTransition(target, codePoint);
   }

   public static Transition createWithCodePointRange(ATNState target, int codePointFrom, int codePointTo) {
      return !Character.isSupplementaryCodePoint(codePointFrom) && !Character.isSupplementaryCodePoint(codePointTo)
         ? new RangeTransition(target, codePointFrom, codePointTo)
         : new SetTransition(target, IntervalSet.of(codePointFrom, codePointTo));
   }
}
