package crash_assistant_relocated_libs.jexl3;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;

public final class JexlFeatures {
   public static final Predicate<String> TEST_STR_FALSE = s -> false;
   private static final String[] F_NAMES = new String[]{
      "register",
      "reserved variable",
      "local variable",
      "assign/modify",
      "global assign/modify",
      "array reference",
      "create instance",
      "loop",
      "function",
      "method call",
      "set/map/array literal",
      "pragma",
      "annotation",
      "script",
      "lexical",
      "lexicalShade",
      "thin-arrow",
      "fat-arrow",
      "namespace pragma",
      "namespace identifier",
      "import pragma",
      "comparator names",
      "pragma anywhere",
      "const capture",
      "ref capture",
      "ambiguous statement",
      "ignore template prefix"
   };
   private static final int REGISTER = 0;
   public static final int RESERVED = 1;
   public static final int LOCAL_VAR = 2;
   public static final int SIDE_EFFECT = 3;
   public static final int SIDE_EFFECT_GLOBAL = 4;
   public static final int ARRAY_REF_EXPR = 5;
   public static final int NEW_INSTANCE = 6;
   public static final int LOOP = 7;
   public static final int LAMBDA = 8;
   public static final int METHOD_CALL = 9;
   public static final int STRUCTURED_LITERAL = 10;
   public static final int PRAGMA = 11;
   public static final int ANNOTATION = 12;
   public static final int SCRIPT = 13;
   public static final int LEXICAL = 14;
   public static final int LEXICAL_SHADE = 15;
   public static final int THIN_ARROW = 16;
   public static final int FAT_ARROW = 17;
   public static final int NS_PRAGMA = 18;
   public static final int NS_IDENTIFIER = 19;
   public static final int IMPORT_PRAGMA = 20;
   public static final int COMPARATOR_NAMES = 21;
   public static final int PRAGMA_ANYWHERE = 22;
   public static final int CONST_CAPTURE = 23;
   public static final int REF_CAPTURE = 24;
   public static final int AMBIGUOUS_STATEMENT = 25;
   public static final int IGNORE_TEMPLATE_PREFIX = 26;
   @Deprecated
   public static final int STRICT_STATEMENT = 25;
   private static final long ALL_FEATURES = 134217727L;
   private static final long DEFAULT_FEATURES = 7684092L;
   private static final long SCRIPT_FEATURES = 9830396L;
   private static final Set<String> RESERVED_WORDS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList("class", "jexl", "$jexl")));
   private long flags;
   private Set<String> reservedNames;
   private Predicate<String> nameSpaces;

   public static JexlFeatures createAll() {
      return new JexlFeatures(134217727L, null, null);
   }

   public static JexlFeatures createDefault() {
      return new JexlFeatures(7684092L, null, null);
   }

   public static JexlFeatures createNone() {
      return new JexlFeatures(0L, null, null);
   }

   public static JexlFeatures createScript() {
      return new JexlFeatures(9830396L, RESERVED_WORDS, null);
   }

   public static String stringify(int feature) {
      return feature >= 0 && feature < F_NAMES.length ? F_NAMES[feature] : "unsupported feature";
   }

   public JexlFeatures() {
      this(7684092L, null, null);
   }

   public JexlFeatures(JexlFeatures features) {
      this(features.flags, features.reservedNames, features.nameSpaces);
   }

   protected JexlFeatures(long f, Set<String> r, Predicate<String> n) {
      this.flags = f;
      this.reservedNames = r == null ? Collections.emptySet() : r;
      this.nameSpaces = n == null ? TEST_STR_FALSE : n;
   }

   public JexlFeatures annotation(boolean flag) {
      this.setFeature(12, flag);
      return this;
   }

   public JexlFeatures arrayReferenceExpr(boolean flag) {
      this.setFeature(5, flag);
      return this;
   }

   public JexlFeatures comparatorNames(boolean flag) {
      this.setFeature(21, flag);
      return this;
   }

   public JexlFeatures constCapture(boolean flag) {
      this.setFeature(23, flag);
      return this;
   }

   public JexlFeatures referenceCapture(boolean flag) {
      this.setFeature(24, flag);
      return this;
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj == null) {
         return false;
      } else if (this.getClass() != obj.getClass()) {
         return false;
      } else {
         JexlFeatures other = (JexlFeatures)obj;
         if (this.flags != other.flags) {
            return false;
         } else {
            return this.nameSpaces != other.nameSpaces ? false : Objects.equals(this.reservedNames, other.reservedNames);
         }
      }
   }

   public JexlFeatures fatArrow(boolean flag) {
      this.setFeature(17, flag);
      return this;
   }

   private boolean getFeature(int feature) {
      return (this.flags & 1L << feature) != 0L;
   }

   public long getFlags() {
      return this.flags;
   }

   public Set<String> getReservedNames() {
      return this.reservedNames;
   }

   @Override
   public int hashCode() {
      int hash = 3;
      hash = 53 * hash + Long.hashCode(this.flags);
      return 53 * hash + (this.reservedNames != null ? this.reservedNames.hashCode() : 0);
   }

   public JexlFeatures ignoreTemplatePrefix(boolean flag) {
      this.setFeature(26, flag);
      return this;
   }

   public boolean isIgnoreTemplatePrefix() {
      return this.getFeature(26);
   }

   public JexlFeatures importPragma(boolean flag) {
      this.setFeature(20, flag);
      return this;
   }

   public boolean isLexical() {
      return this.getFeature(14);
   }

   public boolean isLexicalShade() {
      return this.getFeature(15);
   }

   public boolean isReservedName(String name) {
      return name != null && this.reservedNames.contains(name);
   }

   public JexlFeatures lambda(boolean flag) {
      this.setFeature(8, flag);
      return this;
   }

   public JexlFeatures lexical(boolean flag) {
      this.setFeature(14, flag);
      if (!flag) {
         this.setFeature(15, false);
      }

      return this;
   }

   public JexlFeatures lexicalShade(boolean flag) {
      this.setFeature(15, flag);
      if (flag) {
         this.setFeature(14, true);
      }

      return this;
   }

   public JexlFeatures localVar(boolean flag) {
      this.setFeature(2, flag);
      return this;
   }

   public JexlFeatures loops(boolean flag) {
      this.setFeature(7, flag);
      return this;
   }

   public JexlFeatures methodCall(boolean flag) {
      this.setFeature(9, flag);
      return this;
   }

   public JexlFeatures namespacePragma(boolean flag) {
      this.setFeature(18, flag);
      return this;
   }

   public JexlFeatures namespaceIdentifier(boolean flag) {
      this.setFeature(19, flag);
      return this;
   }

   public Predicate<String> namespaceTest() {
      return this.nameSpaces;
   }

   public JexlFeatures namespaceTest(Predicate<String> names) {
      this.nameSpaces = names == null ? TEST_STR_FALSE : names;
      return this;
   }

   public JexlFeatures newInstance(boolean flag) {
      this.setFeature(6, flag);
      return this;
   }

   public JexlFeatures pragma(boolean flag) {
      this.setFeature(11, flag);
      if (!flag) {
         this.setFeature(18, false);
         this.setFeature(20, false);
      }

      return this;
   }

   public JexlFeatures pragmaAnywhere(boolean flag) {
      this.setFeature(22, flag);
      return this;
   }

   public JexlFeatures register(boolean flag) {
      this.setFeature(0, flag);
      return this;
   }

   public JexlFeatures reservedNames(Collection<String> names) {
      if (names != null && !names.isEmpty()) {
         this.reservedNames = Collections.unmodifiableSet(new TreeSet<>(names));
      } else {
         this.reservedNames = Collections.emptySet();
      }

      return this;
   }

   public JexlFeatures script(boolean flag) {
      this.setFeature(13, flag);
      return this;
   }

   private void setFeature(int feature, boolean flag) {
      if (flag) {
         this.flags |= 1L << feature;
      } else {
         this.flags &= ~(1L << feature);
      }
   }

   public JexlFeatures ambiguousStatement(boolean flag) {
      this.setFeature(25, flag);
      return this;
   }

   public boolean supportsAmbiguousStatement() {
      return this.getFeature(25);
   }

   public JexlFeatures sideEffect(boolean flag) {
      this.setFeature(3, flag);
      return this;
   }

   public JexlFeatures sideEffectGlobal(boolean flag) {
      this.setFeature(4, flag);
      return this;
   }

   public JexlFeatures structuredLiteral(boolean flag) {
      this.setFeature(10, flag);
      return this;
   }

   public boolean supportsAnnotation() {
      return this.getFeature(12);
   }

   public boolean supportsArrayReferenceExpr() {
      return this.getFeature(5);
   }

   public boolean supportsComparatorNames() {
      return this.getFeature(21);
   }

   public boolean supportsConstCapture() {
      return this.getFeature(23);
   }

   public boolean supportsReferenceCapture() {
      return this.getFeature(24);
   }

   public boolean supportsExpression() {
      return !this.getFeature(13);
   }

   public boolean supportsFatArrow() {
      return this.getFeature(17);
   }

   public boolean supportsImportPragma() {
      return this.getFeature(20);
   }

   public boolean supportsLambda() {
      return this.getFeature(8);
   }

   public boolean supportsLocalVar() {
      return this.getFeature(2);
   }

   public boolean supportsLoops() {
      return this.getFeature(7);
   }

   public boolean supportsMethodCall() {
      return this.getFeature(9);
   }

   public boolean supportsNamespacePragma() {
      return this.getFeature(18);
   }

   public boolean supportsNamespaceIdentifier() {
      return this.getFeature(19);
   }

   public boolean supportsNewInstance() {
      return this.getFeature(6);
   }

   public boolean supportsPragma() {
      return this.getFeature(11);
   }

   public boolean supportsPragmaAnywhere() {
      return this.getFeature(22);
   }

   public boolean supportsRegister() {
      return this.getFeature(0);
   }

   public boolean supportsScript() {
      return this.getFeature(13);
   }

   public boolean supportsSideEffect() {
      return this.getFeature(3);
   }

   public boolean supportsSideEffectGlobal() {
      return this.getFeature(4);
   }

   public boolean supportsStructuredLiteral() {
      return this.getFeature(10);
   }

   public boolean supportsThinArrow() {
      return this.getFeature(16);
   }

   public JexlFeatures thinArrow(boolean flag) {
      this.setFeature(16, flag);
      return this;
   }
}
