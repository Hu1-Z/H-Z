package crash_assistant_relocated_libs.jexl3.internal;

import crash_assistant_relocated_libs.jexl3.JexlArithmetic;
import crash_assistant_relocated_libs.jexl3.JexlCache;
import crash_assistant_relocated_libs.jexl3.JexlEngine;
import crash_assistant_relocated_libs.jexl3.JexlException;
import crash_assistant_relocated_libs.jexl3.JexlOperator;
import crash_assistant_relocated_libs.jexl3.internal.introspection.MethodExecutor;
import crash_assistant_relocated_libs.jexl3.internal.introspection.MethodKey;
import crash_assistant_relocated_libs.jexl3.introspection.JexlMethod;
import crash_assistant_relocated_libs.jexl3.introspection.JexlUberspect;
import crash_assistant_relocated_libs.jexl3.parser.JexlNode;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.Consumer;

public final class Operator implements JexlOperator.Uberspect {
   private static final String METHOD_IS_EMPTY = "isEmpty";
   private static final String METHOD_SIZE = "size";
   private static final String METHOD_CONTAINS = "contains";
   private static final String METHOD_STARTS_WITH = "startsWith";
   private static final String METHOD_ENDS_WITH = "endsWith";
   private static final Set<JexlOperator> CMP_OPS = EnumSet.of(JexlOperator.GT, JexlOperator.LT, JexlOperator.EQ, JexlOperator.GTE, JexlOperator.LTE);
   private static final Set<JexlOperator> POSTFIX_OPS = EnumSet.of(JexlOperator.GET_AND_INCREMENT, JexlOperator.GET_AND_DECREMENT);
   private final JexlUberspect uberspect;
   private final JexlArithmetic arithmetic;
   private final Set<JexlOperator> overloads;
   private final JexlArithmetic.Uberspect delegate;
   private volatile int caching = -1;

   public Operator(JexlUberspect theUberspect, JexlArithmetic theArithmetic) {
      this.uberspect = theUberspect;
      this.arithmetic = theArithmetic;
      this.overloads = Collections.emptySet();
      this.delegate = theUberspect.getArithmetic(theArithmetic);
   }

   public Operator(JexlUberspect theUberspect, JexlArithmetic theArithmetic, Set<JexlOperator> theOverloads) {
      this(theUberspect, theArithmetic, theOverloads, -1);
   }

   public Operator(JexlUberspect theUberspect, JexlArithmetic theArithmetic, Set<JexlOperator> theOverloads, int theCache) {
      this.uberspect = theUberspect;
      this.arithmetic = theArithmetic;
      this.overloads = theOverloads;
      this.delegate = null;
      this.caching = theCache;
   }

   @Override
   public JexlMethod getOperator(JexlOperator operator, Object... args) {
      if (this.delegate != null) {
         return this.delegate.getOperator(operator, args);
      } else {
         return this.overloads.contains(operator) && args != null && args.length == operator.getArity()
            ? this.uberspectOperator(this.arithmetic, operator, args)
            : null;
      }
   }

   @Override
   public boolean overloads(JexlOperator operator) {
      return this.delegate != null ? this.delegate.overloads(operator) : this.overloads.contains(operator);
   }

   private boolean isCaching() {
      int c = this.caching;
      if (c < 0) {
         synchronized (this) {
            c = this.caching;
            if (c < 0) {
               JexlEngine jexl = JexlEngine.getThreadEngine();
               this.caching = c = jexl instanceof Engine && ((Engine)jexl).cache != null ? 1 : 0;
            }
         }
      }

      return c > 0;
   }

   private Object[] arguments(JexlOperator operator, Object... args) {
      return operator.getArity() == 1 && args.length > 1 ? new Object[]{args[0]} : args;
   }

   private Boolean booleanDuckCall(String methodName, Object left, Object right) throws Exception {
      JexlMethod vm = this.uberspect.getMethod(left, methodName, right);
      if (this.returnsBoolean(vm)) {
         return (Boolean)vm.invoke(left, right);
      }

      Object[] argv = new Object[]{right};
      if (this.arithmetic.narrowArguments(argv)) {
         vm = this.uberspect.getMethod(left, methodName, argv);
         if (this.returnsBoolean(vm)) {
            return (Boolean)vm.invoke(left, argv);
         }
      }

      return null;
   }

   private void controlNullOperands(JexlArithmetic arithmetic, JexlOperator operator, Object... args) {
      for (Object arg : args) {
         if (arg == null) {
            if (arithmetic.isStrict(operator)) {
               throw new JexlArithmetic.NullOperand();
            }
            break;
         }
      }
   }

   private <T> T operatorError(JexlCache.Reference ref, JexlOperator operator, Throwable cause, T alt) {
      JexlNode node = ref instanceof JexlNode ? (JexlNode)ref : null;
      Engine engine = (Engine)JexlEngine.getThreadEngine();
      if (engine != null && !engine.isStrict()) {
         if (engine.logger.isDebugEnabled()) {
            engine.logger.debug(JexlException.operatorError(node, operator.getOperatorSymbol()), cause);
         }

         return alt;
      } else {
         throw new JexlException.Operator(node, operator.getOperatorSymbol(), cause);
      }
   }

   private JexlMethod uberspectOperator(JexlArithmetic arithmetic, JexlOperator operator, Object... args) {
      JexlMethod me = this.uberspect.getMethod(arithmetic, operator.getMethodName(), args);
      return me instanceof MethodExecutor && JexlArithmetic.class.equals(((MethodExecutor)me).getMethod().getDeclaringClass()) ? null : me;
   }

   private boolean returnsBoolean(JexlMethod vm) {
      if (vm == null) {
         return false;
      }

      Class<?> rc = vm.getReturnType();
      return boolean.class.equals(rc) || Boolean.class.equals(rc);
   }

   private boolean returnsInteger(JexlMethod vm) {
      if (vm == null) {
         return false;
      }

      Class<?> rc = vm.getReturnType();
      return int.class.equals(rc) || Integer.class.equals(rc);
   }

   @Override
   public Object empty(JexlCache.Reference node, Object object) {
      if (object == null) {
         return true;
      }

      Object result = this.overloads(JexlOperator.EMPTY) ? this.tryOverload(node, JexlOperator.EMPTY, object) : JexlEngine.TRY_FAILED;
      if (result == JexlEngine.TRY_FAILED) {
         result = this.arithmetic.isEmpty(object, null);
         if (result == null) {
            result = false;
            JexlMethod vm = this.uberspect.getMethod(object, "isEmpty", InterpreterBase.EMPTY_PARAMS);
            if (this.returnsBoolean(vm)) {
               try {
                  result = vm.invoke(object, InterpreterBase.EMPTY_PARAMS);
               } catch (Exception any) {
                  return this.operatorError(node, JexlOperator.EMPTY, any, false);
               }
            }
         }
      }

      return result;
   }

   @Override
   public Object size(JexlCache.Reference node, Object object) {
      if (object == null) {
         return 0;
      }

      Object result = this.overloads(JexlOperator.SIZE) ? this.tryOverload(node, JexlOperator.SIZE, object) : JexlEngine.TRY_FAILED;
      if (result == JexlEngine.TRY_FAILED) {
         result = this.arithmetic.size(object, null);
         if (result == null) {
            JexlMethod vm = this.uberspect.getMethod(object, "size", InterpreterBase.EMPTY_PARAMS);
            if (this.returnsInteger(vm)) {
               try {
                  result = vm.invoke(object, InterpreterBase.EMPTY_PARAMS);
               } catch (Exception any) {
                  return this.operatorError(node, JexlOperator.SIZE, any, 0);
               }
            }
         }
      }

      return result instanceof Number ? ((Number)result).intValue() : 0;
   }

   @Override
   public boolean contains(JexlCache.Reference node, JexlOperator operator, Object left, Object right) {
      try {
         Object result = this.overloads(JexlOperator.CONTAINS) ? this.tryOverload(node, JexlOperator.CONTAINS, left, right) : null;
         boolean contained;
         if (result instanceof Boolean) {
            contained = (Boolean)result;
         } else {
            Boolean matched = this.arithmetic.contains(left, right);
            if (matched != null) {
               contained = matched;
            } else {
               Boolean duck = this.booleanDuckCall("contains", left, right);
               if (duck != null) {
                  contained = duck;
               } else {
                  contained = this.arithmetic.equals(left, right);
               }
            }
         }

         return JexlOperator.CONTAINS == operator == contained;
      } catch (Exception any) {
         return this.operatorError(node, operator, any, false);
      }
   }

   @Override
   public boolean startsWith(JexlCache.Reference node, JexlOperator operator, Object left, Object right) {
      try {
         Object result = this.overloads(JexlOperator.STARTSWITH) ? this.tryOverload(node, JexlOperator.STARTSWITH, left, right) : null;
         boolean starts;
         if (result instanceof Boolean) {
            starts = (Boolean)result;
         } else {
            Boolean matched = this.arithmetic.startsWith(left, right);
            if (matched != null) {
               starts = matched;
            } else {
               Boolean duck = this.booleanDuckCall("startsWith", left, right);
               if (duck != null) {
                  starts = duck;
               } else {
                  starts = this.arithmetic.equals(left, right);
               }
            }
         }

         return JexlOperator.STARTSWITH == operator == starts;
      } catch (Exception any) {
         return this.operatorError(node, operator, any, false);
      }
   }

   @Override
   public boolean endsWith(JexlCache.Reference node, JexlOperator operator, Object left, Object right) {
      try {
         Object result = this.overloads(JexlOperator.ENDSWITH) ? this.tryOverload(node, JexlOperator.ENDSWITH, left, right) : null;
         boolean ends;
         if (result instanceof Boolean) {
            ends = (Boolean)result;
         } else {
            Boolean matched = this.arithmetic.endsWith(left, right);
            if (matched != null) {
               ends = matched;
            } else {
               Boolean duck = this.booleanDuckCall("endsWith", left, right);
               if (duck != null) {
                  ends = duck;
               } else {
                  ends = this.arithmetic.equals(left, right);
               }
            }
         }

         return JexlOperator.ENDSWITH == operator == ends;
      } catch (Exception any) {
         return this.operatorError(node, operator, any, false);
      }
   }

   @Override
   public Object tryAssignOverload(JexlCache.Reference node, JexlOperator operator, Consumer<Object> assignFun, Object... args) {
      if (args.length < operator.getArity()) {
         return JexlEngine.TRY_FAILED;
      }

      Object result = JexlEngine.TRY_FAILED;

      try {
         this.controlNullOperands(this.arithmetic, operator, args[0]);
         if (this.overloads(operator)) {
            result = this.tryOverload(node, operator, this.arguments(operator, args));
            if (result != JexlEngine.TRY_FAILED) {
               return result;
            }
         }

         JexlOperator base = operator.getBaseOperator();
         if (base != null && this.overloads(base)) {
            result = this.tryOverload(node, base, this.arguments(base, args));
         }

         if (result == JexlEngine.TRY_FAILED) {
            result = this.performBaseOperation(operator, args);
         }

         if (result != JexlEngine.TRY_FAILED) {
            assignFun.accept(result);
            if (POSTFIX_OPS.contains(operator)) {
               result = args[0];
            }
         }

         return result;
      } catch (Exception any) {
         return this.operatorError(node, operator, any, JexlEngine.TRY_FAILED);
      }
   }

   private Object performBaseOperation(JexlOperator operator, Object... args) {
      switch (operator) {
         case SELF_ADD:
            return this.arithmetic.add(args[0], args[1]);
         case SELF_SUBTRACT:
            return this.arithmetic.subtract(args[0], args[1]);
         case SELF_MULTIPLY:
            return this.arithmetic.multiply(args[0], args[1]);
         case SELF_DIVIDE:
            return this.arithmetic.divide(args[0], args[1]);
         case SELF_MOD:
            return this.arithmetic.mod(args[0], args[1]);
         case SELF_AND:
            return this.arithmetic.and(args[0], args[1]);
         case SELF_OR:
            return this.arithmetic.or(args[0], args[1]);
         case SELF_XOR:
            return this.arithmetic.xor(args[0], args[1]);
         case SELF_SHIFTLEFT:
            return this.arithmetic.shiftLeft(args[0], args[1]);
         case SELF_SHIFTRIGHT:
            return this.arithmetic.shiftRight(args[0], args[1]);
         case SELF_SHIFTRIGHTU:
            return this.arithmetic.shiftRightUnsigned(args[0], args[1]);
         case INCREMENT_AND_GET:
         case GET_AND_INCREMENT:
            return this.arithmetic.increment(args[0]);
         case DECREMENT_AND_GET:
         case GET_AND_DECREMENT:
            return this.arithmetic.decrement(args[0]);
         default:
            throw new UnsupportedOperationException(operator.getOperatorSymbol());
      }
   }

   @Override
   public Object tryOverload(JexlCache.Reference node, JexlOperator operator, Object... args) {
      this.controlNullOperands(this.arithmetic, operator, args);

      try {
         return this.tryEval(this.isCaching() ? node : null, operator, args);
      } catch (Exception any) {
         return this.operatorError(node, operator, any, JexlEngine.TRY_FAILED);
      }
   }

   private Object tryEval(JexlCache.Reference node, JexlOperator operator, Object... args) {
      if (node != null) {
         Object cached = node.getCache();
         if (cached instanceof JexlMethod) {
            JexlMethod me = (JexlMethod)cached;
            Object eval = me.tryInvoke(operator.getMethodName(), this.arithmetic, args);
            if (!me.tryFailed(eval)) {
               return eval;
            }
         } else if (cached instanceof MethodKey) {
            MethodKey cachedKey = (MethodKey)cached;
            MethodKey key = new MethodKey(operator.getMethodName(), args);
            if (key.equals(cachedKey)) {
               return JexlEngine.TRY_FAILED;
            }
         }
      }

      JexlMethod vm = this.getOperator(operator, args);
      if (vm == null) {
         vm = this.getAlternateOverload(operator, args);
      }

      if (vm != null) {
         Object result = vm.tryInvoke(operator.getMethodName(), this.arithmetic, args);
         if (node != null && !vm.tryFailed(result)) {
            node.setCache(vm);
         }

         return result;
      } else {
         if (node != null) {
            MethodKey key = new MethodKey(operator.getMethodName(), args);
            node.setCache(key);
         }

         return JexlEngine.TRY_FAILED;
      }
   }

   private JexlMethod getAlternateOverload(JexlOperator operator, Object... args) {
      if (CMP_OPS.contains(operator) && args.length == 2) {
         JexlMethod cmp = this.getOperator(JexlOperator.COMPARE, args);
         if (cmp != null) {
            return new Operator.CompareMethod(operator, cmp);
         }

         cmp = this.getOperator(JexlOperator.COMPARE, args[1], args[0]);
         if (cmp != null) {
            return new Operator.AntiCompareMethod(operator, cmp);
         }
      }

      return null;
   }

   private static class AntiCompareMethod extends Operator.CompareMethod {
      AntiCompareMethod(JexlOperator op, JexlMethod m) {
         super(op, m);
      }

      @Override
      public Object invoke(Object arithmetic, Object... params) throws Exception {
         return this.operate(-(Integer)this.compare.invoke(arithmetic, params[1], params[0]));
      }

      @Override
      public Object tryInvoke(String name, Object arithmetic, Object... params) throws JexlException.TryFailed {
         Object cmp = this.compare.tryInvoke(JexlOperator.COMPARE.getMethodName(), arithmetic, params[1], params[0]);
         return cmp instanceof Integer ? this.operate(-Integer.signum((Integer)cmp)) : JexlEngine.TRY_FAILED;
      }
   }

   private static class CompareMethod implements JexlMethod {
      protected final JexlOperator operator;
      protected final JexlMethod compare;

      CompareMethod(JexlOperator op, JexlMethod m) {
         this.operator = op;
         this.compare = m;
      }

      @Override
      public Class<?> getReturnType() {
         return boolean.class;
      }

      @Override
      public Object invoke(Object arithmetic, Object... params) throws Exception {
         return this.operate((Integer)this.compare.invoke(arithmetic, params));
      }

      @Override
      public boolean isCacheable() {
         return true;
      }

      @Override
      public boolean tryFailed(Object rval) {
         return rval == JexlEngine.TRY_FAILED;
      }

      @Override
      public Object tryInvoke(String name, Object arithmetic, Object... params) throws JexlException.TryFailed {
         Object cmp = this.compare.tryInvoke(JexlOperator.COMPARE.getMethodName(), arithmetic, params);
         return cmp instanceof Integer ? this.operate((Integer)cmp) : JexlEngine.TRY_FAILED;
      }

      protected boolean operate(int cmp) {
         switch (this.operator) {
            case EQ:
               return cmp == 0;
            case LT:
               return cmp < 0;
            case LTE:
               return cmp <= 0;
            case GT:
               return cmp > 0;
            case GTE:
               return cmp >= 0;
            default:
               throw new ArithmeticException("unexpected operator " + this.operator);
         }
      }
   }
}
