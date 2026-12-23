package crash_assistant_relocated_libs.jexl3;

import java.util.function.Consumer;

public enum JexlOperator {
   ADD("+", "add", 2),
   SUBTRACT("-", "subtract", 2),
   MULTIPLY("*", "multiply", 2),
   DIVIDE("/", "divide", 2),
   MOD("%", "mod", 2),
   AND("&", "and", 2),
   OR("|", "or", 2),
   XOR("^", "xor", 2),
   SHIFTRIGHT(">>", "shiftRight", 2),
   SHIFTRIGHTU(">>>", "shiftRightUnsigned", 2),
   SHIFTLEFT("<<", "shiftLeft", 2),
   EQ("==", "equals", 2),
   EQSTRICT("===", "strictEquals", 2),
   LT("<", "lessThan", 2),
   LTE("<=", "lessThanOrEqual", 2),
   GT(">", "greaterThan", 2),
   GTE(">=", "greaterThanOrEqual", 2),
   CONTAINS("=~", "contains", 2),
   STARTSWITH("=^", "startsWith", 2),
   ENDSWITH("=$", "endsWith", 2),
   NOT("!", "not", 1),
   COMPLEMENT("~", "complement", 1),
   NEGATE("-", "negate", 1),
   POSITIVIZE("+", "positivize", 1),
   EMPTY("empty", "empty", 1),
   SIZE("size", "size", 1),
   SELF_ADD("+=", "selfAdd", ADD),
   SELF_SUBTRACT("-=", "selfSubtract", SUBTRACT),
   SELF_MULTIPLY("*=", "selfMultiply", MULTIPLY),
   SELF_DIVIDE("/=", "selfDivide", DIVIDE),
   SELF_MOD("%=", "selfMod", MOD),
   SELF_AND("&=", "selfAnd", AND),
   SELF_OR("|=", "selfOr", OR),
   SELF_XOR("^=", "selfXor", XOR),
   SELF_SHIFTRIGHT(">>=", "selfShiftRight", SHIFTRIGHT),
   SELF_SHIFTRIGHTU(">>>=", "selfShiftRightUnsigned", SHIFTRIGHTU),
   SELF_SHIFTLEFT("<<=", "selfShiftLeft", SHIFTLEFT),
   INCREMENT("+1", "increment", 1),
   DECREMENT("-1", "decrement", 1),
   INCREMENT_AND_GET("++.", "incrementAndGet", INCREMENT, 1),
   GET_AND_INCREMENT(".++", "getAndIncrement", INCREMENT, 1),
   DECREMENT_AND_GET("--.", "decrementAndGet", DECREMENT, 1),
   GET_AND_DECREMENT(".--", "getAndDecrement", DECREMENT, 1),
   @Deprecated
   ASSIGN("=", null, null),
   PROPERTY_GET(".", "propertyGet", 2),
   PROPERTY_SET(".=", "propertySet", 3),
   ARRAY_GET("[]", "arrayGet", 2),
   ARRAY_SET("[]=", "arraySet", 3),
   FOR_EACH("for(...)", "forEach", 1),
   CONDITION("?", "testCondition", 1),
   COMPARE("<>", "compare", 2),
   NOT_CONTAINS("!~", null, CONTAINS),
   NOT_STARTSWITH("!^", null, STARTSWITH),
   NOT_ENDSWITH("!$", null, ENDSWITH);

   private final String operator;
   private final String methodName;
   private final int arity;
   private final JexlOperator base;

   JexlOperator(final String o, final String m, final int argc) {
      this(o, m, null, argc);
   }

   JexlOperator(final String o, final String m, final JexlOperator b) {
      this(o, m, b, 2);
   }

   JexlOperator(final String o, final String m, final JexlOperator b, final int a) {
      this.operator = o;
      this.methodName = m;
      this.arity = a;
      this.base = b;
   }

   public int getArity() {
      return this.arity;
   }

   public final JexlOperator getBaseOperator() {
      return this.base;
   }

   public final String getMethodName() {
      return this.methodName;
   }

   public final String getOperatorSymbol() {
      return this.operator;
   }

   public interface Uberspect extends JexlArithmetic.Uberspect {
      Object tryOverload(JexlCache.Reference var1, JexlOperator var2, Object... var3);

      Object tryAssignOverload(JexlCache.Reference var1, JexlOperator var2, Consumer<Object> var3, Object... var4);

      Object size(JexlCache.Reference var1, Object var2);

      Object empty(JexlCache.Reference var1, Object var2);

      boolean contains(JexlCache.Reference var1, JexlOperator var2, Object var3, Object var4);

      boolean startsWith(JexlCache.Reference var1, JexlOperator var2, Object var3, Object var4);

      boolean endsWith(JexlCache.Reference var1, JexlOperator var2, Object var3, Object var4);
   }
}
