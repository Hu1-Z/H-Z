package crash_assistant_relocated_libs.jexl3;

import crash_assistant_relocated_libs.jexl3.internal.Engine;
import java.math.MathContext;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;

public final class JexlOptions {
   private static final int BOOLEAN_LOGICAL = 10;
   private static final int STRICT_INTERPOLATION = 9;
   private static final int CONST_CAPTURE = 8;
   private static final int SHARED = 7;
   private static final int SHADE = 6;
   private static final int ANTISH = 5;
   private static final int LEXICAL = 4;
   private static final int SAFE = 3;
   private static final int SILENT = 2;
   private static final int STRICT = 1;
   private static final int CANCELLABLE = 0;
   private static final String[] NAMES = new String[]{
      "cancellable",
      "strict",
      "silent",
      "safe",
      "lexical",
      "antish",
      "lexicalShade",
      "sharedInstance",
      "constCapture",
      "strictInterpolation",
      "booleanShortCircuit"
   };
   private static int DEFAULT = 43;
   private MathContext mathContext;
   private int mathScale = Integer.MIN_VALUE;
   private boolean strictArithmetic = true;
   private int flags = DEFAULT;
   private Map<String, Object> namespaces = Collections.emptyMap();
   private Collection<String> imports = Collections.emptySet();

   private static boolean isSet(int ordinal, int mask) {
      return (mask & 1 << ordinal) != 0;
   }

   public static int parseFlags(int initial, String... flags) {
      int mask = initial;

      for (String flag : flags) {
         boolean b = true;
         String name;
         if (flag.charAt(0) == '+') {
            name = flag.substring(1);
         } else if (flag.charAt(0) == '-') {
            name = flag.substring(1);
            b = false;
         } else {
            name = flag;
         }

         for (int f = 0; f < NAMES.length; f++) {
            if (NAMES[f].equals(name)) {
               if (b) {
                  mask |= 1 << f;
               } else {
                  mask &= ~(1 << f);
               }
               break;
            }
         }
      }

      return mask;
   }

   private static int set(int ordinal, int mask, boolean value) {
      return value ? mask | 1 << ordinal : mask & ~(1 << ordinal);
   }

   public static void setDefaultFlags(String... flags) {
      DEFAULT = parseFlags(DEFAULT, flags);
   }

   public JexlOptions copy() {
      return new JexlOptions().set(this);
   }

   public Collection<String> getImports() {
      return this.imports;
   }

   public MathContext getMathContext() {
      return this.mathContext;
   }

   public int getMathScale() {
      return this.mathScale;
   }

   public Map<String, Object> getNamespaces() {
      return this.namespaces;
   }

   public boolean isAntish() {
      return isSet(5, this.flags);
   }

   public boolean isBooleanLogical() {
      return isSet(10, this.flags);
   }

   public boolean isCancellable() {
      return isSet(0, this.flags);
   }

   public boolean isConstCapture() {
      return isSet(8, this.flags);
   }

   public boolean isLexical() {
      return isSet(4, this.flags);
   }

   public boolean isLexicalShade() {
      return isSet(6, this.flags);
   }

   public boolean isSafe() {
      return isSet(3, this.flags);
   }

   public boolean isSharedInstance() {
      return isSet(7, this.flags);
   }

   public boolean isSilent() {
      return isSet(2, this.flags);
   }

   public boolean isStrict() {
      return isSet(1, this.flags);
   }

   public boolean isStrictArithmetic() {
      return this.strictArithmetic;
   }

   public boolean isStrictInterpolation() {
      return isSet(9, this.flags);
   }

   public JexlOptions set(JexlEngine jexl) {
      if (jexl instanceof Engine) {
         return ((Engine)jexl).optionsSet(this);
      } else {
         throw new UnsupportedOperationException("JexlEngine is not an Engine instance: " + jexl.getClass().getName());
      }
   }

   public JexlOptions set(JexlOptions src) {
      this.mathContext = src.mathContext;
      this.mathScale = src.mathScale;
      this.strictArithmetic = src.strictArithmetic;
      this.flags = src.flags;
      this.namespaces = src.namespaces;
      this.imports = src.imports;
      return this;
   }

   public void setAntish(boolean flag) {
      this.flags = set(5, this.flags, flag);
   }

   public void setBooleanLogical(boolean flag) {
      this.flags = set(10, this.flags, flag);
   }

   public void setCancellable(boolean flag) {
      this.flags = set(0, this.flags, flag);
   }

   public void setConstCapture(boolean flag) {
      this.flags = set(8, this.flags, flag);
   }

   public void setFlags(String... opts) {
      this.flags = parseFlags(this.flags, opts);
   }

   public void setImports(Collection<String> imports) {
      this.imports = imports != null && !imports.isEmpty() ? imports : Collections.emptySet();
   }

   public void setLexical(boolean flag) {
      this.flags = set(4, this.flags, flag);
   }

   public void setLexicalShade(boolean flag) {
      this.flags = set(6, this.flags, flag);
      if (flag) {
         this.flags = set(4, this.flags, true);
      }
   }

   public void setMathContext(MathContext mcontext) {
      this.mathContext = mcontext;
   }

   public void setMathScale(int mscale) {
      this.mathScale = mscale;
   }

   public void setNamespaces(Map<String, Object> ns) {
      this.namespaces = ns != null && !ns.isEmpty() ? ns : Collections.emptyMap();
   }

   public void setSafe(boolean flag) {
      this.flags = set(3, this.flags, flag);
   }

   public void setSharedInstance(boolean flag) {
      this.flags = set(7, this.flags, flag);
   }

   public void setSilent(boolean flag) {
      this.flags = set(2, this.flags, flag);
   }

   public void setStrict(boolean flag) {
      this.flags = set(1, this.flags, flag);
   }

   public void setStrictArithmetic(boolean stricta) {
      this.strictArithmetic = stricta;
   }

   public void setStrictInterpolation(boolean strict) {
      this.flags = set(9, this.flags, strict);
   }

   @Override
   public String toString() {
      StringBuilder strb = new StringBuilder();

      for (int i = 0; i < NAMES.length; i++) {
         if (i > 0) {
            strb.append(' ');
         }

         strb.append((char)((this.flags & 1 << i) != 0 ? '+' : '-'));
         strb.append(NAMES[i]);
      }

      return strb.toString();
   }
}
