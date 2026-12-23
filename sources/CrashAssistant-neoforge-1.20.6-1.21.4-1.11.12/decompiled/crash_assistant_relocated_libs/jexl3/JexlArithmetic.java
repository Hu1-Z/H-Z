package crash_assistant_relocated_libs.jexl3;

import crash_assistant_relocated_libs.jexl3.internal.IntegerRange;
import crash_assistant_relocated_libs.jexl3.internal.LongRange;
import crash_assistant_relocated_libs.jexl3.internal.introspection.ArrayListWrapper;
import crash_assistant_relocated_libs.jexl3.introspection.JexlMethod;
import crash_assistant_relocated_libs.logging.Log;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
import java.util.function.ToLongFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JexlArithmetic {
   protected static final BigDecimal BIGD_DOUBLE_MAX_VALUE = BigDecimal.valueOf(Double.MAX_VALUE);
   protected static final BigDecimal BIGD_DOUBLE_MIN_VALUE = BigDecimal.valueOf(-Double.MAX_VALUE);
   protected static final BigInteger BIGI_LONG_MAX_VALUE = BigInteger.valueOf(Long.MAX_VALUE);
   protected static final BigInteger BIGI_LONG_MIN_VALUE = BigInteger.valueOf(Long.MIN_VALUE);
   protected static final int BIGD_SCALE = -1;
   public static final Pattern FLOAT_PATTERN = Pattern.compile("^[+-]?\\d*(\\.\\d*)?([eE][+-]?\\d+)?$");
   private final boolean strict;
   private final MathContext mathContext;
   private final int mathScale;
   private final Constructor<? extends JexlArithmetic> ctor;
   private final boolean compare321 = computeCompare321(this);

   private static Object arrayWrap(Object container) {
      return container.getClass().isArray() ? new ArrayListWrapper(container) : container;
   }

   private static boolean computeCompare321(JexlArithmetic arithmetic) {
      Class<?> arithmeticClass = arithmetic.getClass();

      while (arithmeticClass != JexlArithmetic.class) {
         try {
            Method cmp = arithmeticClass.getDeclaredMethod("compare", Object.class, Object.class, String.class);
            if (cmp.getDeclaringClass() != JexlArithmetic.class) {
               return true;
            }
         } catch (NoSuchMethodException xany) {
            arithmeticClass = arithmeticClass.getSuperclass();
         } catch (SecurityException xany) {
            break;
         }
      }

      return false;
   }

   protected static boolean isMultiplyExact(long x, long y, long r) {
      long ax = Math.abs(x);
      long ay = Math.abs(y);
      return (ax | ay) >>> 31 == 0L || (y == 0L || r / y == x) && (x != Long.MIN_VALUE || y != -1L);
   }

   public JexlArithmetic(boolean astrict) {
      this(astrict, null, Integer.MIN_VALUE);
   }

   public JexlArithmetic(boolean astrict, MathContext bigdContext, int bigdScale) {
      this.strict = astrict;
      this.mathContext = bigdContext == null ? MathContext.DECIMAL128 : bigdContext;
      this.mathScale = bigdScale == Integer.MIN_VALUE ? -1 : bigdScale;
      Constructor<? extends JexlArithmetic> actor = null;

      try {
         actor = (Constructor<? extends JexlArithmetic>)this.getClass().getConstructor(boolean.class, MathContext.class, int.class);
      } catch (Exception var6) {
      }

      this.ctor = actor;
   }

   public Object add(Object left, Object right) {
      if (left == null && right == null) {
         return this.controlNullNullOperands(JexlOperator.ADD);
      }

      boolean strconcat = this.strict ? left instanceof String || right instanceof String : left instanceof String && right instanceof String;
      if (!strconcat) {
         try {
            boolean strictCast = this.isStrict(JexlOperator.ADD);
            Number ln = this.asLongNumber(strictCast, left);
            Number rn = this.asLongNumber(strictCast, right);
            if (ln != null && rn != null) {
               long x = ln.longValue();
               long y = rn.longValue();
               long result = x + y;
               if (((x ^ result) & (y ^ result)) < 0L) {
                  return BigInteger.valueOf(x).add(BigInteger.valueOf(y));
               }

               return this.narrowLong(left, right, result);
            }

            if (!(left instanceof BigDecimal) && !(right instanceof BigDecimal)) {
               if (!this.isFloatingPointNumber(left) && !this.isFloatingPointNumber(right)) {
                  BigInteger l = this.toBigInteger(strictCast, left);
                  BigInteger r = this.toBigInteger(strictCast, right);
                  BigInteger result = l.add(r);
                  return this.narrowBigInteger(left, right, result);
               }

               double l = this.toDouble(strictCast, left);
               double r = this.toDouble(strictCast, right);
               return l + r;
            }

            BigDecimal l = this.toBigDecimal(strictCast, left);
            BigDecimal r = this.toBigDecimal(strictCast, right);
            return l.add(r, this.getMathContext());
         } catch (ArithmeticException var13) {
         }
      }

      return (left == null ? "" : this.toString(left)).concat(right == null ? "" : this.toString(right));
   }

   public Object and(Object left, Object right) {
      long l = this.toLong(left);
      long r = this.toLong(right);
      return l & r;
   }

   @Deprecated
   public JexlArithmetic.ArrayBuilder arrayBuilder(int size) {
      return this.arrayBuilder(size, false);
   }

   public JexlArithmetic.ArrayBuilder arrayBuilder(int size, boolean extended) {
      return new crash_assistant_relocated_libs.jexl3.internal.ArrayBuilder(size, extended);
   }

   protected Number asLongNumber(boolean strict, Object value) {
      if (value instanceof Long || value instanceof Integer || value instanceof Short || value instanceof Byte) {
         return (Number)value;
      } else if (value instanceof Boolean) {
         return (Boolean)value ? 1L : 0L;
      } else if (value instanceof AtomicBoolean) {
         AtomicBoolean b = (AtomicBoolean)value;
         return b.get() ? 1L : 0L;
      } else {
         return value == null && !strict ? 0L : null;
      }
   }

   protected Number asLongNumber(Object value) {
      return this.asLongNumber(this.strict, value);
   }

   @Deprecated
   public final Object bitwiseAnd(Object lhs, Object rhs) {
      return this.and(lhs, rhs);
   }

   @Deprecated
   public final Object bitwiseOr(Object lhs, Object rhs) {
      return this.or(lhs, rhs);
   }

   @Deprecated
   public final Object bitwiseXor(Object lhs, Object rhs) {
      return this.xor(lhs, rhs);
   }

   protected Boolean collectionContains(Object collection, Object value) {
      Object left = arrayWrap(collection);
      if (left instanceof Collection) {
         Object right = arrayWrap(value);
         return right instanceof Collection ? ((Collection)left).containsAll((Collection<?>)right) : ((Collection)left).contains(value);
      } else {
         return null;
      }
   }

   protected int compare(Object left, Object right, JexlOperator operator) {
      return this.compare321 ? this.compare(left, right, operator.toString()) : this.doCompare(left, right, operator);
   }

   @Deprecated
   protected int compare(Object left, Object right, String symbol) {
      JexlOperator operator;
      try {
         operator = JexlOperator.valueOf(symbol);
      } catch (IllegalArgumentException xill) {
         operator = JexlOperator.EQ;
      }

      return this.doCompare(left, right, operator);
   }

   public Object complement(Object val) {
      boolean strictCast = this.isStrict(JexlOperator.COMPLEMENT);
      long l = this.toLong(strictCast, val);
      return ~l;
   }

   public Boolean contains(Object container, Object value) {
      if (value == null && container == null) {
         return true;
      } else if (value == null || container == null) {
         return false;
      } else if (container instanceof Pattern) {
         return ((Pattern)container).matcher(value.toString()).matches();
      } else if (container instanceof CharSequence) {
         return value.toString().matches(container.toString());
      } else if (!(container instanceof Map)) {
         return this.collectionContains(container, value);
      } else {
         return value instanceof Map ? ((Map)container).keySet().containsAll(((Map)value).keySet()) : ((Map)container).containsKey(value);
      }
   }

   @Deprecated
   protected Object controlNullNullOperands() {
      if (this.isStrict()) {
         throw new JexlArithmetic.NullOperand();
      } else {
         return 0;
      }
   }

   protected Object controlNullNullOperands(JexlOperator operator) {
      if (this.isStrict(operator)) {
         throw new JexlArithmetic.NullOperand();
      } else {
         return 0;
      }
   }

   @Deprecated
   protected void controlNullOperand() {
      if (this.isStrict()) {
         throw new JexlArithmetic.NullOperand();
      }
   }

   protected <T> T controlNullOperand(boolean strictCast, T defaultValue) {
      if (strictCast) {
         throw new JexlArithmetic.NullOperand();
      } else {
         return defaultValue;
      }
   }

   public Object controlReturn(Object returned) {
      return returned;
   }

   public Iterable<?> createRange(Object from, Object to) throws ArithmeticException {
      long lfrom = this.toLong(from);
      long lto = this.toLong(to);
      return lfrom >= -2147483648L && lfrom <= 2147483647L && lto >= -2147483648L && lto <= 2147483647L
         ? IntegerRange.create((int)lfrom, (int)lto)
         : LongRange.create(lfrom, lto);
   }

   protected JexlArithmetic createWithOptions(boolean astrict, MathContext bigdContext, int bigdScale) {
      if (this.ctor != null) {
         try {
            return this.ctor.newInstance(astrict, bigdContext, bigdScale);
         } catch (IllegalAccessException | IllegalArgumentException | InstantiationException | InvocationTargetException var5) {
         }
      }

      return new JexlArithmetic(astrict, bigdContext, bigdScale);
   }

   public Object decrement(Object val) {
      return this.increment(val, -1);
   }

   public Object divide(Object left, Object right) {
      if (left == null && right == null) {
         return this.controlNullNullOperands(JexlOperator.DIVIDE);
      }

      boolean strictCast = this.isStrict(JexlOperator.DIVIDE);
      Number ln = this.asLongNumber(strictCast, left);
      Number rn = this.asLongNumber(strictCast, right);
      if (ln != null && rn != null) {
         long x = ln.longValue();
         long y = rn.longValue();
         if (y == 0L) {
            throw new ArithmeticException("/");
         }

         long result = x / y;
         return this.narrowLong(left, right, result);
      } else if (left instanceof BigDecimal || right instanceof BigDecimal) {
         BigDecimal l = this.toBigDecimal(strictCast, left);
         BigDecimal r = this.toBigDecimal(strictCast, right);
         if (BigDecimal.ZERO.equals(r)) {
            throw new ArithmeticException("/");
         } else {
            return l.divide(r, this.getMathContext());
         }
      } else if (!this.isFloatingPointNumber(left) && !this.isFloatingPointNumber(right)) {
         BigInteger l = this.toBigInteger(strictCast, left);
         BigInteger r = this.toBigInteger(strictCast, right);
         if (BigInteger.ZERO.equals(r)) {
            throw new ArithmeticException("/");
         }

         BigInteger result = l.divide(r);
         return this.narrowBigInteger(left, right, result);
      } else {
         double l = this.toDouble(strictCast, left);
         double r = this.toDouble(strictCast, right);
         if (r == 0.0) {
            throw new ArithmeticException("/");
         } else {
            return l / r;
         }
      }
   }

   private int doCompare(Object left, Object right, JexlOperator operator) {
      boolean strictCast = this.isStrict(operator);
      if (left != null && right != null) {
         try {
            if (left instanceof BigDecimal || right instanceof BigDecimal) {
               BigDecimal l = this.toBigDecimal(strictCast, left);
               BigDecimal r = this.toBigDecimal(strictCast, right);
               return l.compareTo(r);
            }

            if (left instanceof BigInteger || right instanceof BigInteger) {
               BigInteger l = this.toBigInteger(strictCast, left);
               BigInteger r = this.toBigInteger(strictCast, right);
               return l.compareTo(r);
            }

            if (this.isFloatingPoint(left) || this.isFloatingPoint(right)) {
               double lhs = this.toDouble(strictCast, left);
               double rhs = this.toDouble(strictCast, right);
               if (Double.isNaN(lhs)) {
                  if (Double.isNaN(rhs)) {
                     return 0;
                  }

                  return -1;
               }

               if (Double.isNaN(rhs)) {
                  return 1;
               }

               return Double.compare(lhs, rhs);
            }

            if (this.isNumberable(left) || this.isNumberable(right)) {
               long lhs = this.toLong(strictCast, left);
               long rhs = this.toLong(strictCast, right);
               return Long.compare(lhs, rhs);
            }

            if (left instanceof String || right instanceof String) {
               return this.toString(left).compareTo(this.toString(right));
            }
         } catch (JexlArithmetic.CoercionException var11) {
         }

         if (JexlOperator.EQ == operator) {
            return left.equals(right) ? 0 : -1;
         }

         if (left instanceof Comparable) {
            Comparable<Object> comparable = (Comparable<Object>)left;

            try {
               return comparable.compareTo(right);
            } catch (ClassCastException var10) {
            }
         }

         if (right instanceof Comparable) {
            Comparable<Object> comparable = (Comparable<Object>)right;

            try {
               return -Integer.signum(comparable.compareTo(left));
            } catch (ClassCastException var9) {
            }
         }
      }

      throw new ArithmeticException("Object comparison:(" + left + " " + operator.getOperatorSymbol() + " " + right + ")");
   }

   public Boolean empty(Object object) {
      return object == null || this.isEmpty(object, false);
   }

   public Boolean endsWith(Object left, Object right) {
      if (left == null && right == null) {
         return true;
      } else if (left == null || right == null) {
         return false;
      } else {
         return left instanceof CharSequence ? this.toString(left).endsWith(this.toString(right)) : null;
      }
   }

   public boolean equals(Object left, Object right) {
      if (left == right) {
         return true;
      } else if (left != null && right != null) {
         boolean strictCast = this.isStrict(JexlOperator.EQ);
         return !(left instanceof Boolean) && !(right instanceof Boolean)
            ? this.compare(left, right, JexlOperator.EQ) == 0
            : this.toBoolean(left) == this.toBoolean(strictCast, right);
      } else {
         return false;
      }
   }

   public MathContext getMathContext() {
      return this.mathContext;
   }

   public int getMathScale() {
      return this.mathScale;
   }

   public boolean greaterThan(Object left, Object right) {
      return left != right && left != null && right != null ? this.compare(left, right, JexlOperator.GT) > 0 : false;
   }

   public boolean greaterThanOrEqual(Object left, Object right) {
      if (left == right) {
         return true;
      } else {
         return left != null && right != null ? this.compare(left, right, JexlOperator.GTE) >= 0 : false;
      }
   }

   public Object increment(Object val) {
      return this.increment(val, 1);
   }

   protected Object increment(Object val, int incr) {
      if (val == null) {
         return incr;
      } else if (val instanceof Integer) {
         return (Integer)val + incr;
      } else if (val instanceof Double) {
         return (Double)val + incr;
      } else if (val instanceof Long) {
         return (Long)val + incr;
      } else if (val instanceof BigDecimal) {
         BigDecimal bd = (BigDecimal)val;
         return bd.add(BigDecimal.valueOf(incr), this.mathContext);
      } else if (val instanceof BigInteger) {
         BigInteger bi = (BigInteger)val;
         return bi.add(BigInteger.valueOf(incr));
      } else if (val instanceof Float) {
         return (Float)val + incr;
      } else if (val instanceof Short) {
         return (short)((Short)val + incr);
      } else if (val instanceof Byte) {
         return (byte)((Byte)val + incr);
      } else {
         throw new ArithmeticException("Object " + (incr < 0 ? "decrement" : "increment") + ":(" + val + ")");
      }
   }

   public Object evaluate(Log logger, Supplier<Object> arg) {
      try {
         return arg.get();
      } catch (JexlException e) {
         if (logger != null && logger.isWarnEnabled()) {
            String em = e.getMessage();
            Throwable t = e.getCause();
            if (t == null) {
               logger.warn(em, e.clean());
            } else {
               String tm = t.getMessage();
               String warning = em != null ? (tm != null ? em + ", " + tm : em) : tm;
               logger.warn(warning, JexlException.clean(t));
            }
         }

         return JexlEngine.TRY_FAILED;
      }
   }

   public Boolean isEmpty(Object object) {
      return this.isEmpty(object, object == null);
   }

   public Boolean isEmpty(Object object, Boolean def) {
      if (object != null) {
         if (object instanceof Number) {
            double d = ((Number)object).doubleValue();
            return Double.isNaN(d) || d == 0.0;
         }

         if (object instanceof CharSequence) {
            return ((CharSequence)object).length() == 0;
         }

         if (object.getClass().isArray()) {
            return Array.getLength(object) == 0;
         }

         if (object instanceof Collection) {
            return ((Collection)object).isEmpty();
         }

         if (object instanceof Map) {
            return ((Map)object).isEmpty();
         }
      }

      return def;
   }

   protected boolean isFloatingPoint(Object o) {
      return o instanceof Float || o instanceof Double;
   }

   protected boolean isFloatingPointNumber(Object val) {
      if (val instanceof Float || val instanceof Double) {
         return true;
      }

      if (!(val instanceof CharSequence)) {
         return false;
      }

      Matcher m = FLOAT_PATTERN.matcher((CharSequence)val);
      return m.matches() && (m.start(1) >= 0 || m.start(2) >= 0);
   }

   public boolean isNegateStable() {
      return true;
   }

   protected boolean isNullOperand(Object value) {
      return value == null;
   }

   protected boolean isNumberable(Object o) {
      return o instanceof Integer || o instanceof Long || o instanceof Byte || o instanceof Short || o instanceof Character;
   }

   public boolean isPositivizeStable() {
      return true;
   }

   public boolean isStrict() {
      return this.strict;
   }

   public boolean isStrict(JexlOperator operator) {
      if (operator != null) {
         switch (operator) {
            case EQ:
            case EQSTRICT:
            case ARRAY_GET:
            case ARRAY_SET:
            case PROPERTY_GET:
            case PROPERTY_SET:
            case EMPTY:
            case SIZE:
            case CONTAINS:
               return false;
            default:
               return this.isStrict();
         }
      } else {
         return this.isStrict();
      }
   }

   public boolean lessThan(Object left, Object right) {
      return left != right && left != null && right != null ? this.compare(left, right, JexlOperator.LT) < 0 : false;
   }

   public boolean lessThanOrEqual(Object left, Object right) {
      if (left == right) {
         return true;
      } else {
         return left != null && right != null ? this.compare(left, right, JexlOperator.LTE) <= 0 : false;
      }
   }

   @Deprecated
   public final Object logicalNot(Object arg) {
      return this.not(arg);
   }

   @Deprecated
   public JexlArithmetic.MapBuilder mapBuilder(int size) {
      return this.mapBuilder(size, false);
   }

   public JexlArithmetic.MapBuilder mapBuilder(int size, boolean extended) {
      return new crash_assistant_relocated_libs.jexl3.internal.MapBuilder(size, extended);
   }

   @Deprecated
   public final Object matches(Object lhs, Object rhs) {
      return this.contains(rhs, lhs);
   }

   public Object mod(Object left, Object right) {
      if (left == null && right == null) {
         return this.controlNullNullOperands(JexlOperator.MOD);
      }

      boolean strictCast = this.isStrict(JexlOperator.MOD);
      Number ln = this.asLongNumber(strictCast, left);
      Number rn = this.asLongNumber(strictCast, right);
      if (ln != null && rn != null) {
         long x = ln.longValue();
         long y = rn.longValue();
         if (y == 0L) {
            throw new ArithmeticException("%");
         }

         long result = x % y;
         return this.narrowLong(left, right, result);
      } else if (left instanceof BigDecimal || right instanceof BigDecimal) {
         BigDecimal l = this.toBigDecimal(strictCast, left);
         BigDecimal r = this.toBigDecimal(strictCast, right);
         if (BigDecimal.ZERO.equals(r)) {
            throw new ArithmeticException("%");
         } else {
            return l.remainder(r, this.getMathContext());
         }
      } else if (!this.isFloatingPointNumber(left) && !this.isFloatingPointNumber(right)) {
         BigInteger l = this.toBigInteger(strictCast, left);
         BigInteger r = this.toBigInteger(strictCast, right);
         if (BigInteger.ZERO.equals(r)) {
            throw new ArithmeticException("%");
         }

         BigInteger result = l.mod(r);
         return this.narrowBigInteger(left, right, result);
      } else {
         double l = this.toDouble(strictCast, left);
         double r = this.toDouble(strictCast, right);
         if (r == 0.0) {
            throw new ArithmeticException("%");
         } else {
            return l % r;
         }
      }
   }

   public Object multiply(Object left, Object right) {
      if (left == null && right == null) {
         return this.controlNullNullOperands(JexlOperator.MULTIPLY);
      } else {
         boolean strictCast = this.isStrict(JexlOperator.MULTIPLY);
         Number ln = this.asLongNumber(strictCast, left);
         Number rn = this.asLongNumber(strictCast, right);
         if (ln != null && rn != null) {
            long x = ln.longValue();
            long y = rn.longValue();
            long result = x * y;
            return !isMultiplyExact(x, y, result) ? BigInteger.valueOf(x).multiply(BigInteger.valueOf(y)) : this.narrowLong(left, right, result);
         } else if (left instanceof BigDecimal || right instanceof BigDecimal) {
            BigDecimal l = this.toBigDecimal(strictCast, left);
            BigDecimal r = this.toBigDecimal(strictCast, right);
            return l.multiply(r, this.getMathContext());
         } else if (!this.isFloatingPointNumber(left) && !this.isFloatingPointNumber(right)) {
            BigInteger l = this.toBigInteger(strictCast, left);
            BigInteger r = this.toBigInteger(strictCast, right);
            BigInteger result = l.multiply(r);
            return this.narrowBigInteger(left, right, result);
         } else {
            double l = this.toDouble(strictCast, left);
            double r = this.toDouble(strictCast, right);
            return l * r;
         }
      }
   }

   private Number narrow(Class<?> narrow, double value) {
      return this.narrowAccept(narrow, Float.class) && (float)value == value ? (float)value : value;
   }

   public Number narrow(Number original) {
      return this.narrowNumber(original, null);
   }

   protected boolean narrowAccept(Class<?> narrow, Class<?> source) {
      return narrow == null || narrow.equals(source);
   }

   public boolean narrowArguments(Object[] args) {
      boolean narrowed = false;
      if (args != null) {
         for (int a = 0; a < args.length; a++) {
            Object arg = args[a];
            if (arg instanceof Number) {
               Number narg = (Number)arg;
               Number narrow = this.narrow(narg);
               if (!narg.equals(narrow)) {
                  args[a] = narrow;
                  narrowed = true;
               }
            }
         }
      }

      return narrowed;
   }

   protected Number narrowBigDecimal(Object lhs, Object rhs, BigDecimal big) {
      return this.narrowToLong(lhs, rhs, big, BigDecimal::longValueExact);
   }

   protected Number narrowBigInteger(Object lhs, Object rhs, BigInteger big) {
      return this.narrowToLong(lhs, rhs, big, BigInteger::longValueExact);
   }

   protected <X extends Number> Number narrowToLong(Object lhs, Object rhs, X big, ToLongFunction<X> toLongFunction) {
      if (this.isNumberable(lhs) || this.isNumberable(rhs)) {
         try {
            long l = toLongFunction.applyAsLong(big);
            if ((int)l == l) {
               return (int)l;
            }

            return l;
         } catch (ArithmeticException var7) {
         }
      }

      return big;
   }

   protected Number narrowLong(Object lhs, Object rhs, long r) {
      return !(lhs instanceof Long) && !(rhs instanceof Long) && (int)r == r ? (int)r : r;
   }

   public Number narrowNumber(Number original, Class<?> narrow) {
      if (original != null) {
         long value;
         if (original instanceof BigDecimal) {
            BigDecimal big = (BigDecimal)original;

            try {
               value = big.longValueExact();
            } catch (ArithmeticException xa) {
               if (big.compareTo(BIGD_DOUBLE_MAX_VALUE) <= 0 && big.compareTo(BIGD_DOUBLE_MIN_VALUE) >= 0) {
                  return this.narrow(narrow, original.doubleValue());
               }

               return original;
            }
         } else {
            if (this.isFloatingPoint(original)) {
               double doubleValue = original.doubleValue();
               if ((long)doubleValue != doubleValue) {
                  return this.narrow(narrow, doubleValue);
               }
            } else if (original instanceof BigInteger) {
               BigInteger bigi = (BigInteger)original;
               if (!BigInteger.valueOf(bigi.longValue()).equals(bigi)) {
                  return original;
               }
            }

            value = original.longValue();
         }

         if (this.narrowAccept(narrow, Byte.class) && (byte)value == value) {
            return (byte)value;
         }

         if (this.narrowAccept(narrow, Short.class) && (short)value == value) {
            return (short)value;
         }

         if (this.narrowAccept(narrow, Integer.class) && (int)value == value) {
            return (int)value;
         }
      }

      return original;
   }

   public Object negate(Object val) {
      if (val == null) {
         return null;
      } else if (val instanceof Integer) {
         return -(Integer)val;
      } else if (val instanceof Double) {
         return -(Double)val;
      } else if (val instanceof Long) {
         return -(Long)val;
      } else if (val instanceof BigDecimal) {
         return ((BigDecimal)val).negate();
      } else if (val instanceof BigInteger) {
         return ((BigInteger)val).negate();
      } else if (val instanceof Float) {
         return -(Float)val;
      } else if (val instanceof Short) {
         return (short)(-(Short)val);
      } else if (val instanceof Byte) {
         return (byte)(-(Byte)val);
      } else if (val instanceof Boolean) {
         return !(Boolean)val;
      } else if (val instanceof AtomicBoolean) {
         return !((AtomicBoolean)val).get();
      } else {
         throw new ArithmeticException("Object negate:(" + val + ")");
      }
   }

   public Object not(Object val) {
      boolean strictCast = this.isStrict(JexlOperator.NOT);
      return !this.toBoolean(strictCast, val);
   }

   public JexlArithmetic options(JexlContext context) {
      if (context instanceof JexlContext.OptionsHandle) {
         return this.options(((JexlContext.OptionsHandle)context).getEngineOptions());
      } else {
         return context instanceof JexlEngine.Options ? this.options((JexlEngine.Options)context) : this;
      }
   }

   @Deprecated
   public JexlArithmetic options(JexlEngine.Options options) {
      if (options != null) {
         boolean strict = Boolean.TRUE.equals(options.isStrictArithmetic()) || this.isStrict();
         MathContext bigdContext = options.getArithmeticMathContext();
         if (bigdContext == null) {
            bigdContext = this.getMathContext();
         }

         int bigdScale = options.getArithmeticMathScale();
         if (bigdScale == Integer.MIN_VALUE) {
            bigdScale = this.getMathScale();
         }

         if (strict != this.isStrict() || bigdScale != this.getMathScale() || bigdContext != this.getMathContext()) {
            return this.createWithOptions(strict, bigdContext, bigdScale);
         }
      }

      return this;
   }

   public JexlArithmetic options(JexlOptions options) {
      if (options != null) {
         boolean ostrict = options.isStrictArithmetic();
         MathContext bigdContext = options.getMathContext();
         if (bigdContext == null) {
            bigdContext = this.getMathContext();
         }

         int bigdScale = options.getMathScale();
         if (bigdScale == Integer.MIN_VALUE) {
            bigdScale = this.getMathScale();
         }

         if (ostrict != this.isStrict() || bigdScale != this.getMathScale() || bigdContext != this.getMathContext()) {
            return this.createWithOptions(ostrict, bigdContext, bigdScale);
         }
      }

      return this;
   }

   public Object or(Object left, Object right) {
      long l = this.toLong(left);
      long r = this.toLong(right);
      return l | r;
   }

   private BigDecimal parseBigDecimal(String arg) throws ArithmeticException {
      try {
         return arg.isEmpty() ? BigDecimal.ZERO : new BigDecimal(arg, this.getMathContext());
      } catch (NumberFormatException e) {
         throw new JexlArithmetic.CoercionException("BigDecimal coercion: (" + arg + ")", e);
      }
   }

   private BigInteger parseBigInteger(String arg) throws ArithmeticException {
      try {
         return arg.isEmpty() ? BigInteger.ZERO : new BigInteger(arg);
      } catch (NumberFormatException e) {
         throw new JexlArithmetic.CoercionException("BigDecimal coercion: (" + arg + ")", e);
      }
   }

   private double parseDouble(String arg) throws ArithmeticException {
      try {
         return arg.isEmpty() ? Double.NaN : Double.parseDouble(arg);
      } catch (NumberFormatException e) {
         throw new JexlArithmetic.CoercionException("Double coercion: (" + arg + ")", e);
      }
   }

   private int parseInteger(String arg) throws ArithmeticException {
      long l = this.parseLong(arg);
      int i = (int)l;
      if (i == l) {
         return i;
      } else {
         throw new JexlArithmetic.CoercionException("Int coercion: (" + arg + ")");
      }
   }

   private long parseLong(String arg) throws ArithmeticException {
      double d = this.parseDouble(arg);
      if (Double.isNaN(d)) {
         return 0L;
      } else {
         double f = StrictMath.floor(d);
         if (d == f) {
            return (long)d;
         } else {
            throw new JexlArithmetic.CoercionException("Long coercion: (" + arg + ")");
         }
      }
   }

   public static Integer parseIdentifier(Object id) {
      if (id instanceof Number) {
         return ((Number)id).intValue();
      }

      if (id instanceof CharSequence) {
         CharSequence str = (CharSequence)id;
         int length = str.length();
         if (length > 0 && length <= 10) {
            int val = 0;

            for (int i = 0; i < length; i++) {
               char c = str.charAt(i);
               if (c == '0' && val == 0 && length > 1 || c < '0' || c > '9') {
                  return null;
               }

               val *= 10;
               val += c - '0';
            }

            return val;
         }
      }

      return null;
   }

   public Object positivize(Object val) {
      if (val == null) {
         return null;
      } else if (val instanceof Short) {
         return ((Short)val).intValue();
      } else if (val instanceof Byte) {
         return ((Byte)val).intValue();
      } else if (val instanceof Number) {
         return val;
      } else if (val instanceof Character) {
         return Integer.valueOf((Character)val);
      } else if (val instanceof Boolean) {
         return val;
      } else if (val instanceof AtomicBoolean) {
         return ((AtomicBoolean)val).get();
      } else {
         throw new ArithmeticException("Object positivize:(" + val + ")");
      }
   }

   protected BigDecimal roundBigDecimal(BigDecimal number) {
      int mscale = this.getMathScale();
      return mscale >= 0 ? number.setScale(mscale, this.getMathContext().getRoundingMode()) : number;
   }

   @Deprecated
   public JexlArithmetic.SetBuilder setBuilder(int size) {
      return this.setBuilder(size, false);
   }

   public JexlArithmetic.SetBuilder setBuilder(int size, boolean extended) {
      return new crash_assistant_relocated_libs.jexl3.internal.SetBuilder(size, extended);
   }

   public Object shiftLeft(Object left, Object right) {
      long l = this.toLong(left);
      int r = this.toInteger(right);
      return l << r;
   }

   public Object shiftRight(Object left, Object right) {
      long l = this.toLong(left);
      long r = this.toInteger(right);
      return l >> (int)r;
   }

   public Object shiftRightUnsigned(Object left, Object right) {
      long l = this.toLong(left);
      long r = this.toInteger(right);
      return l >>> (int)r;
   }

   public Integer size(Object object) {
      return this.size(object, object == null ? 0 : 1);
   }

   public Integer size(Object object, Integer def) {
      if (object instanceof CharSequence) {
         return ((CharSequence)object).length();
      } else if (object.getClass().isArray()) {
         return Array.getLength(object);
      } else if (object instanceof Collection) {
         return ((Collection)object).size();
      } else {
         return object instanceof Map ? ((Map)object).size() : def;
      }
   }

   public Boolean startsWith(Object left, Object right) {
      if (left == null && right == null) {
         return true;
      } else if (left == null || right == null) {
         return false;
      } else {
         return left instanceof CharSequence ? this.toString(left).startsWith(this.toString(right)) : null;
      }
   }

   public boolean strictEquals(Object left, Object right) {
      if (left == right) {
         return true;
      } else if (left != null && right != null) {
         return left.getClass().equals(right.getClass()) ? left.equals(right) : false;
      } else {
         return false;
      }
   }

   public Object subtract(Object left, Object right) {
      if (left == null && right == null) {
         return this.controlNullNullOperands(JexlOperator.SUBTRACT);
      } else {
         boolean strictCast = this.isStrict(JexlOperator.SUBTRACT);
         Number ln = this.asLongNumber(strictCast, left);
         Number rn = this.asLongNumber(strictCast, right);
         if (ln != null && rn != null) {
            long x = ln.longValue();
            long y = rn.longValue();
            long result = x - y;
            return ((x ^ y) & (x ^ result)) < 0L ? BigInteger.valueOf(x).subtract(BigInteger.valueOf(y)) : this.narrowLong(left, right, result);
         } else if (left instanceof BigDecimal || right instanceof BigDecimal) {
            BigDecimal l = this.toBigDecimal(strictCast, left);
            BigDecimal r = this.toBigDecimal(strictCast, right);
            return l.subtract(r, this.getMathContext());
         } else if (!this.isFloatingPointNumber(left) && !this.isFloatingPointNumber(right)) {
            BigInteger l = this.toBigInteger(strictCast, left);
            BigInteger r = this.toBigInteger(strictCast, right);
            BigInteger result = l.subtract(r);
            return this.narrowBigInteger(left, right, result);
         } else {
            double l = this.toDouble(strictCast, left);
            double r = this.toDouble(strictCast, right);
            return l - r;
         }
      }
   }

   public boolean testPredicate(Object object) {
      boolean strictCast = this.isStrict(JexlOperator.CONDITION);
      return this.toBoolean(strictCast, object);
   }

   protected BigDecimal toBigDecimal(boolean strict, Object val) {
      return this.isNullOperand(val) ? this.controlNullOperand(strict, BigDecimal.ZERO) : this.toBigDecimal(val);
   }

   public BigDecimal toBigDecimal(Object val) {
      if (val instanceof BigDecimal) {
         return this.roundBigDecimal((BigDecimal)val);
      } else if (val instanceof Double) {
         return Double.isNaN((Double)val) ? BigDecimal.ZERO : this.roundBigDecimal(new BigDecimal(val.toString(), this.getMathContext()));
      } else if (val instanceof Number) {
         return this.roundBigDecimal(this.parseBigDecimal(val.toString()));
      } else if (val instanceof Boolean) {
         return BigDecimal.valueOf((Boolean)val ? 1.0 : 0.0);
      } else if (val instanceof AtomicBoolean) {
         return BigDecimal.valueOf(((AtomicBoolean)val).get() ? 1L : 0L);
      } else if (val instanceof String) {
         return this.roundBigDecimal(this.parseBigDecimal((String)val));
      } else if (val instanceof Character) {
         return new BigDecimal((Character)val);
      } else if (val == null) {
         return this.controlNullOperand(this.strict, BigDecimal.ZERO);
      } else {
         throw new JexlArithmetic.CoercionException("BigDecimal coercion: " + val.getClass().getName() + ":(" + val + ")");
      }
   }

   protected BigInteger toBigInteger(boolean strict, Object val) {
      return this.isNullOperand(val) ? this.controlNullOperand(strict, BigInteger.ZERO) : this.toBigInteger(val);
   }

   public BigInteger toBigInteger(Object val) {
      if (val instanceof BigInteger) {
         return (BigInteger)val;
      } else if (val instanceof Double) {
         Double dval = (Double)val;
         return Double.isNaN(dval) ? BigInteger.ZERO : BigInteger.valueOf(dval.longValue());
      } else if (val instanceof BigDecimal) {
         return ((BigDecimal)val).toBigInteger();
      } else if (val instanceof Number) {
         return BigInteger.valueOf(((Number)val).longValue());
      } else if (val instanceof Boolean) {
         return (Boolean)val ? BigInteger.ONE : BigInteger.ZERO;
      } else if (val instanceof AtomicBoolean) {
         return ((AtomicBoolean)val).get() ? BigInteger.ONE : BigInteger.ZERO;
      } else if (val instanceof String) {
         return this.parseBigInteger((String)val);
      } else if (val instanceof Character) {
         int i = (Character)val;
         return BigInteger.valueOf(i);
      } else if (val == null) {
         return this.controlNullOperand(this.strict, BigInteger.ZERO);
      } else {
         throw new JexlArithmetic.CoercionException("BigInteger coercion: " + val.getClass().getName() + ":(" + val + ")");
      }
   }

   protected boolean toBoolean(boolean strict, Object val) {
      return this.isNullOperand(val) ? this.controlNullOperand(strict, false) : this.toBoolean(val);
   }

   public boolean toBoolean(Object val) {
      if (val instanceof Boolean) {
         return (Boolean)val;
      }

      if (val instanceof Number) {
         double number = this.toDouble(this.strict, val);
         return !Double.isNaN(number) && number != 0.0;
      }

      if (val instanceof AtomicBoolean) {
         return ((AtomicBoolean)val).get();
      }

      if (!(val instanceof String)) {
         return val == null ? this.controlNullOperand(this.strict, false) : true;
      }

      String strval = val.toString();
      return !strval.isEmpty() && !"false".equals(strval);
   }

   protected double toDouble(boolean strict, Object val) {
      return this.isNullOperand(val) ? this.controlNullOperand(strict, 0.0) : this.toDouble(val);
   }

   public double toDouble(Object val) {
      if (val instanceof Double) {
         return (Double)val;
      } else if (val instanceof Number) {
         return ((Number)val).doubleValue();
      } else if (val instanceof Boolean) {
         return (Boolean)val ? 1.0 : 0.0;
      } else if (val instanceof AtomicBoolean) {
         return ((AtomicBoolean)val).get() ? 1.0 : 0.0;
      } else if (val instanceof String) {
         return this.parseDouble((String)val);
      } else if (val instanceof Character) {
         return ((Character)val).charValue();
      } else if (val == null) {
         return this.controlNullOperand(this.strict, 0.0);
      } else {
         throw new JexlArithmetic.CoercionException("Double coercion: " + val.getClass().getName() + ":(" + val + ")");
      }
   }

   protected int toInteger(boolean strict, Object val) {
      return this.isNullOperand(val) ? this.controlNullOperand(strict, 0) : this.toInteger(val);
   }

   public int toInteger(Object val) {
      if (val instanceof Double) {
         double dval = (Double)val;
         return Double.isNaN(dval) ? 0 : (int)dval;
      } else if (val instanceof Number) {
         return ((Number)val).intValue();
      } else if (val instanceof String) {
         return this.parseInteger((String)val);
      } else if (val instanceof Boolean) {
         return (Boolean)val ? 1 : 0;
      } else if (val instanceof AtomicBoolean) {
         return ((AtomicBoolean)val).get() ? 1 : 0;
      } else if (val instanceof Character) {
         return (Character)val;
      } else if (val == null) {
         return this.controlNullOperand(this.strict, 0);
      } else {
         throw new JexlArithmetic.CoercionException("Integer coercion: " + val.getClass().getName() + ":(" + val + ")");
      }
   }

   protected long toLong(boolean strict, Object val) {
      return this.isNullOperand(val) ? this.controlNullOperand(strict, 0L) : this.toLong(val);
   }

   public long toLong(Object val) {
      if (val instanceof Double) {
         double dval = (Double)val;
         return Double.isNaN(dval) ? 0L : (long)dval;
      } else if (val instanceof Number) {
         return ((Number)val).longValue();
      } else if (val instanceof String) {
         return this.parseLong((String)val);
      } else if (val instanceof Boolean) {
         return (Boolean)val ? 1L : 0L;
      } else if (val instanceof AtomicBoolean) {
         return ((AtomicBoolean)val).get() ? 1L : 0L;
      } else if (val instanceof Character) {
         return ((Character)val).charValue();
      } else if (val == null) {
         return this.controlNullOperand(this.strict, 0L);
      } else {
         throw new JexlArithmetic.CoercionException("Long coercion: " + val.getClass().getName() + ":(" + val + ")");
      }
   }

   protected String toString(boolean strict, Object val) {
      return this.isNullOperand(val) ? this.controlNullOperand(strict, "") : this.toString(val);
   }

   public String toString(Object val) {
      if (val instanceof Double) {
         Double dval = (Double)val;
         return Double.isNaN(dval) ? "" : dval.toString();
      } else {
         return val == null ? this.controlNullOperand(this.strict, "") : val.toString();
      }
   }

   public Object xor(Object left, Object right) {
      long l = this.toLong(left);
      long r = this.toLong(right);
      return l ^ r;
   }

   public interface ArrayBuilder {
      void add(Object var1);

      Object create(boolean var1);
   }

   public static class CoercionException extends ArithmeticException {
      private static final long serialVersionUID = 202402081150L;

      public CoercionException(String msg) {
         super(msg);
      }

      public CoercionException(String msg, Throwable cause) {
         super(msg);
         this.initCause(cause);
      }
   }

   public interface MapBuilder {
      Object create();

      void put(Object var1, Object var2);
   }

   public static class NullOperand extends ArithmeticException {
      private static final long serialVersionUID = 4720876194840764770L;
   }

   public interface SetBuilder {
      void add(Object var1);

      Object create();
   }

   public interface Uberspect {
      JexlMethod getOperator(JexlOperator var1, Object... var2);

      boolean overloads(JexlOperator var1);
   }
}
