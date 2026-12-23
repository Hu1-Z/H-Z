package com.ezylang.axiom.evalex.config;

import com.ezylang.axiom.evalex.data.DataAccessorIfc;
import com.ezylang.axiom.evalex.data.EvaluationValue;
import com.ezylang.axiom.evalex.data.MapBasedDataAccessor;
import com.ezylang.axiom.evalex.functions.FunctionIfc;
import com.ezylang.axiom.evalex.functions.basic.AbsFunction;
import com.ezylang.axiom.evalex.functions.basic.CeilingFunction;
import com.ezylang.axiom.evalex.functions.basic.FactFunction;
import com.ezylang.axiom.evalex.functions.basic.FloorFunction;
import com.ezylang.axiom.evalex.functions.basic.IfFunction;
import com.ezylang.axiom.evalex.functions.basic.Log10Function;
import com.ezylang.axiom.evalex.functions.basic.LogFunction;
import com.ezylang.axiom.evalex.functions.basic.MaxFunction;
import com.ezylang.axiom.evalex.functions.basic.MinFunction;
import com.ezylang.axiom.evalex.functions.basic.NotFunction;
import com.ezylang.axiom.evalex.functions.basic.RandomFunction;
import com.ezylang.axiom.evalex.functions.basic.RoundFunction;
import com.ezylang.axiom.evalex.functions.basic.SqrtFunction;
import com.ezylang.axiom.evalex.functions.basic.SumFunction;
import com.ezylang.axiom.evalex.functions.string.StringContains;
import com.ezylang.axiom.evalex.functions.string.StringLowerFunction;
import com.ezylang.axiom.evalex.functions.string.StringUpperFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.AcosFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.AcosHFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.AcosRFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.AcotFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.AcotHFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.AcotRFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.AsinFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.AsinHFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.AsinRFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.Atan2Function;
import com.ezylang.axiom.evalex.functions.trigonometric.Atan2RFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.AtanFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.AtanHFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.AtanRFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.CosFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.CosHFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.CosRFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.CotFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.CotHFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.CotRFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.CscFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.CscHFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.CscRFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.DegFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.RadFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.SecFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.SecHFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.SecRFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.SinFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.SinHFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.SinRFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.TanFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.TanHFunction;
import com.ezylang.axiom.evalex.functions.trigonometric.TanRFunction;
import com.ezylang.axiom.evalex.operators.OperatorIfc;
import com.ezylang.axiom.evalex.operators.arithmetic.InfixDivisionOperator;
import com.ezylang.axiom.evalex.operators.arithmetic.InfixMinusOperator;
import com.ezylang.axiom.evalex.operators.arithmetic.InfixModuloOperator;
import com.ezylang.axiom.evalex.operators.arithmetic.InfixMultiplicationOperator;
import com.ezylang.axiom.evalex.operators.arithmetic.InfixPlusOperator;
import com.ezylang.axiom.evalex.operators.arithmetic.InfixPowerOfOperator;
import com.ezylang.axiom.evalex.operators.arithmetic.PrefixMinusOperator;
import com.ezylang.axiom.evalex.operators.arithmetic.PrefixPlusOperator;
import com.ezylang.axiom.evalex.operators.booleans.InfixAndOperator;
import com.ezylang.axiom.evalex.operators.booleans.InfixEqualsOperator;
import com.ezylang.axiom.evalex.operators.booleans.InfixGreaterEqualsOperator;
import com.ezylang.axiom.evalex.operators.booleans.InfixGreaterOperator;
import com.ezylang.axiom.evalex.operators.booleans.InfixLessEqualsOperator;
import com.ezylang.axiom.evalex.operators.booleans.InfixLessOperator;
import com.ezylang.axiom.evalex.operators.booleans.InfixNotEqualsOperator;
import com.ezylang.axiom.evalex.operators.booleans.InfixOrOperator;
import com.ezylang.axiom.evalex.operators.booleans.PrefixNotOperator;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;
import java.util.Map.Entry;
import java.util.function.Supplier;
import lombok.Generated;

public class ExpressionConfiguration {
   public static final Map<String, EvaluationValue> StandardConstants = Collections.unmodifiableMap(getStandardConstants());
   public static final int DECIMAL_PLACES_ROUNDING_UNLIMITED = -1;
   public static final MathContext DEFAULT_MATH_CONTEXT = new MathContext(68, RoundingMode.HALF_EVEN);
   private final OperatorDictionaryIfc operatorDictionary;
   private final FunctionDictionaryIfc functionDictionary;
   private final MathContext mathContext;
   private final Supplier<DataAccessorIfc> dataAccessorSupplier;
   private final Map<String, EvaluationValue> defaultConstants;
   private final boolean arraysAllowed;
   private final boolean structuresAllowed;
   private final boolean implicitMultiplicationAllowed;
   private final int powerOfPrecedence;
   private final int decimalPlacesRounding;
   private final boolean stripTrailingZeros;
   private final boolean allowOverwriteConstants;

   public static ExpressionConfiguration defaultConfiguration() {
      return builder().build();
   }

   @SafeVarargs
   public final ExpressionConfiguration withAdditionalOperators(Entry<String, OperatorIfc>... operators) {
      Arrays.stream(operators).forEach(entry -> this.operatorDictionary.addOperator(entry.getKey(), entry.getValue()));
      return this;
   }

   @SafeVarargs
   public final ExpressionConfiguration withAdditionalFunctions(Entry<String, FunctionIfc>... functions) {
      Arrays.stream(functions).forEach(entry -> this.functionDictionary.addFunction(entry.getKey(), entry.getValue()));
      return this;
   }

   private static Map<String, EvaluationValue> getStandardConstants() {
      Map<String, EvaluationValue> constants = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
      constants.put("TRUE", new EvaluationValue(true));
      constants.put("FALSE", new EvaluationValue(false));
      constants.put(
         "PI", new EvaluationValue(new BigDecimal("3.1415926535897932384626433832795028841971693993751058209749445923078164062862089986280348253421170679"))
      );
      constants.put("E", new EvaluationValue(new BigDecimal("2.71828182845904523536028747135266249775724709369995957496696762772407663")));
      return constants;
   }

   @Generated
   private static OperatorDictionaryIfc $default$operatorDictionary() {
      return MapBasedOperatorDictionary.ofOperators(
         Map.entry("+", new PrefixPlusOperator()),
         Map.entry("-", new PrefixMinusOperator()),
         Map.entry("+", new InfixPlusOperator()),
         Map.entry("-", new InfixMinusOperator()),
         Map.entry("*", new InfixMultiplicationOperator()),
         Map.entry("/", new InfixDivisionOperator()),
         Map.entry("^", new InfixPowerOfOperator()),
         Map.entry("%", new InfixModuloOperator()),
         Map.entry("=", new InfixEqualsOperator()),
         Map.entry("==", new InfixEqualsOperator()),
         Map.entry("!=", new InfixNotEqualsOperator()),
         Map.entry("<>", new InfixNotEqualsOperator()),
         Map.entry(">", new InfixGreaterOperator()),
         Map.entry(">=", new InfixGreaterEqualsOperator()),
         Map.entry("<", new InfixLessOperator()),
         Map.entry("<=", new InfixLessEqualsOperator()),
         Map.entry("&&", new InfixAndOperator()),
         Map.entry("||", new InfixOrOperator()),
         Map.entry("!", new PrefixNotOperator())
      );
   }

   @Generated
   private static FunctionDictionaryIfc $default$functionDictionary() {
      return MapBasedFunctionDictionary.ofFunctions(
         Map.entry("ABS", new AbsFunction()),
         Map.entry("CEILING", new CeilingFunction()),
         Map.entry("FACT", new FactFunction()),
         Map.entry("FLOOR", new FloorFunction()),
         Map.entry("IF", new IfFunction()),
         Map.entry("LOG", new LogFunction()),
         Map.entry("LOG10", new Log10Function()),
         Map.entry("MAX", new MaxFunction()),
         Map.entry("MIN", new MinFunction()),
         Map.entry("NOT", new NotFunction()),
         Map.entry("RANDOM", new RandomFunction()),
         Map.entry("ROUND", new RoundFunction()),
         Map.entry("SUM", new SumFunction()),
         Map.entry("SQRT", new SqrtFunction()),
         Map.entry("ACOS", new AcosFunction()),
         Map.entry("ACOSH", new AcosHFunction()),
         Map.entry("ACOSR", new AcosRFunction()),
         Map.entry("ACOT", new AcotFunction()),
         Map.entry("ACOTH", new AcotHFunction()),
         Map.entry("ACOTR", new AcotRFunction()),
         Map.entry("ASIN", new AsinFunction()),
         Map.entry("ASINH", new AsinHFunction()),
         Map.entry("ASINR", new AsinRFunction()),
         Map.entry("ATAN", new AtanFunction()),
         Map.entry("ATAN2", new Atan2Function()),
         Map.entry("ATAN2R", new Atan2RFunction()),
         Map.entry("ATANH", new AtanHFunction()),
         Map.entry("ATANR", new AtanRFunction()),
         Map.entry("COS", new CosFunction()),
         Map.entry("COSH", new CosHFunction()),
         Map.entry("COSR", new CosRFunction()),
         Map.entry("COT", new CotFunction()),
         Map.entry("COTH", new CotHFunction()),
         Map.entry("COTR", new CotRFunction()),
         Map.entry("CSC", new CscFunction()),
         Map.entry("CSCH", new CscHFunction()),
         Map.entry("CSCR", new CscRFunction()),
         Map.entry("DEG", new DegFunction()),
         Map.entry("RAD", new RadFunction()),
         Map.entry("SIN", new SinFunction()),
         Map.entry("SINH", new SinHFunction()),
         Map.entry("SINR", new SinRFunction()),
         Map.entry("SEC", new SecFunction()),
         Map.entry("SECH", new SecHFunction()),
         Map.entry("SECR", new SecRFunction()),
         Map.entry("TAN", new TanFunction()),
         Map.entry("TANH", new TanHFunction()),
         Map.entry("TANR", new TanRFunction()),
         Map.entry("STR_CONTAINS", new StringContains()),
         Map.entry("STR_LOWER", new StringLowerFunction()),
         Map.entry("STR_UPPER", new StringUpperFunction())
      );
   }

   @Generated
   private static MathContext $default$mathContext() {
      return DEFAULT_MATH_CONTEXT;
   }

   @Generated
   private static Supplier<DataAccessorIfc> $default$dataAccessorSupplier() {
      return MapBasedDataAccessor::new;
   }

   @Generated
   private static Map<String, EvaluationValue> $default$defaultConstants() {
      return getStandardConstants();
   }

   @Generated
   private static boolean $default$arraysAllowed() {
      return true;
   }

   @Generated
   private static boolean $default$structuresAllowed() {
      return true;
   }

   @Generated
   private static boolean $default$implicitMultiplicationAllowed() {
      return true;
   }

   @Generated
   private static int $default$powerOfPrecedence() {
      return 40;
   }

   @Generated
   private static int $default$decimalPlacesRounding() {
      return -1;
   }

   @Generated
   private static boolean $default$stripTrailingZeros() {
      return true;
   }

   @Generated
   private static boolean $default$allowOverwriteConstants() {
      return true;
   }

   @Generated
   ExpressionConfiguration(
      OperatorDictionaryIfc operatorDictionary,
      FunctionDictionaryIfc functionDictionary,
      MathContext mathContext,
      Supplier<DataAccessorIfc> dataAccessorSupplier,
      Map<String, EvaluationValue> defaultConstants,
      boolean arraysAllowed,
      boolean structuresAllowed,
      boolean implicitMultiplicationAllowed,
      int powerOfPrecedence,
      int decimalPlacesRounding,
      boolean stripTrailingZeros,
      boolean allowOverwriteConstants
   ) {
      this.operatorDictionary = operatorDictionary;
      this.functionDictionary = functionDictionary;
      this.mathContext = mathContext;
      this.dataAccessorSupplier = dataAccessorSupplier;
      this.defaultConstants = defaultConstants;
      this.arraysAllowed = arraysAllowed;
      this.structuresAllowed = structuresAllowed;
      this.implicitMultiplicationAllowed = implicitMultiplicationAllowed;
      this.powerOfPrecedence = powerOfPrecedence;
      this.decimalPlacesRounding = decimalPlacesRounding;
      this.stripTrailingZeros = stripTrailingZeros;
      this.allowOverwriteConstants = allowOverwriteConstants;
   }

   @Generated
   public static ExpressionConfiguration.ExpressionConfigurationBuilder builder() {
      return new ExpressionConfiguration.ExpressionConfigurationBuilder();
   }

   @Generated
   public OperatorDictionaryIfc getOperatorDictionary() {
      return this.operatorDictionary;
   }

   @Generated
   public FunctionDictionaryIfc getFunctionDictionary() {
      return this.functionDictionary;
   }

   @Generated
   public MathContext getMathContext() {
      return this.mathContext;
   }

   @Generated
   public Supplier<DataAccessorIfc> getDataAccessorSupplier() {
      return this.dataAccessorSupplier;
   }

   @Generated
   public Map<String, EvaluationValue> getDefaultConstants() {
      return this.defaultConstants;
   }

   @Generated
   public boolean isArraysAllowed() {
      return this.arraysAllowed;
   }

   @Generated
   public boolean isStructuresAllowed() {
      return this.structuresAllowed;
   }

   @Generated
   public boolean isImplicitMultiplicationAllowed() {
      return this.implicitMultiplicationAllowed;
   }

   @Generated
   public int getPowerOfPrecedence() {
      return this.powerOfPrecedence;
   }

   @Generated
   public int getDecimalPlacesRounding() {
      return this.decimalPlacesRounding;
   }

   @Generated
   public boolean isStripTrailingZeros() {
      return this.stripTrailingZeros;
   }

   @Generated
   public boolean isAllowOverwriteConstants() {
      return this.allowOverwriteConstants;
   }

   @Generated
   public static class ExpressionConfigurationBuilder {
      @Generated
      private boolean operatorDictionary$set;
      @Generated
      private OperatorDictionaryIfc operatorDictionary$value;
      @Generated
      private boolean functionDictionary$set;
      @Generated
      private FunctionDictionaryIfc functionDictionary$value;
      @Generated
      private boolean mathContext$set;
      @Generated
      private MathContext mathContext$value;
      @Generated
      private boolean dataAccessorSupplier$set;
      @Generated
      private Supplier<DataAccessorIfc> dataAccessorSupplier$value;
      @Generated
      private boolean defaultConstants$set;
      @Generated
      private Map<String, EvaluationValue> defaultConstants$value;
      @Generated
      private boolean arraysAllowed$set;
      @Generated
      private boolean arraysAllowed$value;
      @Generated
      private boolean structuresAllowed$set;
      @Generated
      private boolean structuresAllowed$value;
      @Generated
      private boolean implicitMultiplicationAllowed$set;
      @Generated
      private boolean implicitMultiplicationAllowed$value;
      @Generated
      private boolean powerOfPrecedence$set;
      @Generated
      private int powerOfPrecedence$value;
      @Generated
      private boolean decimalPlacesRounding$set;
      @Generated
      private int decimalPlacesRounding$value;
      @Generated
      private boolean stripTrailingZeros$set;
      @Generated
      private boolean stripTrailingZeros$value;
      @Generated
      private boolean allowOverwriteConstants$set;
      @Generated
      private boolean allowOverwriteConstants$value;

      @Generated
      ExpressionConfigurationBuilder() {
      }

      @Generated
      public ExpressionConfiguration.ExpressionConfigurationBuilder operatorDictionary(OperatorDictionaryIfc operatorDictionary) {
         this.operatorDictionary$value = operatorDictionary;
         this.operatorDictionary$set = true;
         return this;
      }

      @Generated
      public ExpressionConfiguration.ExpressionConfigurationBuilder functionDictionary(FunctionDictionaryIfc functionDictionary) {
         this.functionDictionary$value = functionDictionary;
         this.functionDictionary$set = true;
         return this;
      }

      @Generated
      public ExpressionConfiguration.ExpressionConfigurationBuilder mathContext(MathContext mathContext) {
         this.mathContext$value = mathContext;
         this.mathContext$set = true;
         return this;
      }

      @Generated
      public ExpressionConfiguration.ExpressionConfigurationBuilder dataAccessorSupplier(Supplier<DataAccessorIfc> dataAccessorSupplier) {
         this.dataAccessorSupplier$value = dataAccessorSupplier;
         this.dataAccessorSupplier$set = true;
         return this;
      }

      @Generated
      public ExpressionConfiguration.ExpressionConfigurationBuilder defaultConstants(Map<String, EvaluationValue> defaultConstants) {
         this.defaultConstants$value = defaultConstants;
         this.defaultConstants$set = true;
         return this;
      }

      @Generated
      public ExpressionConfiguration.ExpressionConfigurationBuilder arraysAllowed(boolean arraysAllowed) {
         this.arraysAllowed$value = arraysAllowed;
         this.arraysAllowed$set = true;
         return this;
      }

      @Generated
      public ExpressionConfiguration.ExpressionConfigurationBuilder structuresAllowed(boolean structuresAllowed) {
         this.structuresAllowed$value = structuresAllowed;
         this.structuresAllowed$set = true;
         return this;
      }

      @Generated
      public ExpressionConfiguration.ExpressionConfigurationBuilder implicitMultiplicationAllowed(boolean implicitMultiplicationAllowed) {
         this.implicitMultiplicationAllowed$value = implicitMultiplicationAllowed;
         this.implicitMultiplicationAllowed$set = true;
         return this;
      }

      @Generated
      public ExpressionConfiguration.ExpressionConfigurationBuilder powerOfPrecedence(int powerOfPrecedence) {
         this.powerOfPrecedence$value = powerOfPrecedence;
         this.powerOfPrecedence$set = true;
         return this;
      }

      @Generated
      public ExpressionConfiguration.ExpressionConfigurationBuilder decimalPlacesRounding(int decimalPlacesRounding) {
         this.decimalPlacesRounding$value = decimalPlacesRounding;
         this.decimalPlacesRounding$set = true;
         return this;
      }

      @Generated
      public ExpressionConfiguration.ExpressionConfigurationBuilder stripTrailingZeros(boolean stripTrailingZeros) {
         this.stripTrailingZeros$value = stripTrailingZeros;
         this.stripTrailingZeros$set = true;
         return this;
      }

      @Generated
      public ExpressionConfiguration.ExpressionConfigurationBuilder allowOverwriteConstants(boolean allowOverwriteConstants) {
         this.allowOverwriteConstants$value = allowOverwriteConstants;
         this.allowOverwriteConstants$set = true;
         return this;
      }

      @Generated
      public ExpressionConfiguration build() {
         OperatorDictionaryIfc operatorDictionary$value = this.operatorDictionary$value;
         if (!this.operatorDictionary$set) {
            operatorDictionary$value = ExpressionConfiguration.$default$operatorDictionary();
         }

         FunctionDictionaryIfc functionDictionary$value = this.functionDictionary$value;
         if (!this.functionDictionary$set) {
            functionDictionary$value = ExpressionConfiguration.$default$functionDictionary();
         }

         MathContext mathContext$value = this.mathContext$value;
         if (!this.mathContext$set) {
            mathContext$value = ExpressionConfiguration.$default$mathContext();
         }

         Supplier<DataAccessorIfc> dataAccessorSupplier$value = this.dataAccessorSupplier$value;
         if (!this.dataAccessorSupplier$set) {
            dataAccessorSupplier$value = ExpressionConfiguration.$default$dataAccessorSupplier();
         }

         Map<String, EvaluationValue> defaultConstants$value = this.defaultConstants$value;
         if (!this.defaultConstants$set) {
            defaultConstants$value = ExpressionConfiguration.$default$defaultConstants();
         }

         boolean arraysAllowed$value = this.arraysAllowed$value;
         if (!this.arraysAllowed$set) {
            arraysAllowed$value = ExpressionConfiguration.$default$arraysAllowed();
         }

         boolean structuresAllowed$value = this.structuresAllowed$value;
         if (!this.structuresAllowed$set) {
            structuresAllowed$value = ExpressionConfiguration.$default$structuresAllowed();
         }

         boolean implicitMultiplicationAllowed$value = this.implicitMultiplicationAllowed$value;
         if (!this.implicitMultiplicationAllowed$set) {
            implicitMultiplicationAllowed$value = ExpressionConfiguration.$default$implicitMultiplicationAllowed();
         }

         int powerOfPrecedence$value = this.powerOfPrecedence$value;
         if (!this.powerOfPrecedence$set) {
            powerOfPrecedence$value = ExpressionConfiguration.$default$powerOfPrecedence();
         }

         int decimalPlacesRounding$value = this.decimalPlacesRounding$value;
         if (!this.decimalPlacesRounding$set) {
            decimalPlacesRounding$value = ExpressionConfiguration.$default$decimalPlacesRounding();
         }

         boolean stripTrailingZeros$value = this.stripTrailingZeros$value;
         if (!this.stripTrailingZeros$set) {
            stripTrailingZeros$value = ExpressionConfiguration.$default$stripTrailingZeros();
         }

         boolean allowOverwriteConstants$value = this.allowOverwriteConstants$value;
         if (!this.allowOverwriteConstants$set) {
            allowOverwriteConstants$value = ExpressionConfiguration.$default$allowOverwriteConstants();
         }

         return new ExpressionConfiguration(
            operatorDictionary$value,
            functionDictionary$value,
            mathContext$value,
            dataAccessorSupplier$value,
            defaultConstants$value,
            arraysAllowed$value,
            structuresAllowed$value,
            implicitMultiplicationAllowed$value,
            powerOfPrecedence$value,
            decimalPlacesRounding$value,
            stripTrailingZeros$value,
            allowOverwriteConstants$value
         );
      }

      @Generated
      @Override
      public String toString() {
         return "ExpressionConfiguration.ExpressionConfigurationBuilder(operatorDictionary$value="
            + this.operatorDictionary$value
            + ", functionDictionary$value="
            + this.functionDictionary$value
            + ", mathContext$value="
            + this.mathContext$value
            + ", dataAccessorSupplier$value="
            + this.dataAccessorSupplier$value
            + ", defaultConstants$value="
            + this.defaultConstants$value
            + ", arraysAllowed$value="
            + this.arraysAllowed$value
            + ", structuresAllowed$value="
            + this.structuresAllowed$value
            + ", implicitMultiplicationAllowed$value="
            + this.implicitMultiplicationAllowed$value
            + ", powerOfPrecedence$value="
            + this.powerOfPrecedence$value
            + ", decimalPlacesRounding$value="
            + this.decimalPlacesRounding$value
            + ", stripTrailingZeros$value="
            + this.stripTrailingZeros$value
            + ", allowOverwriteConstants$value="
            + this.allowOverwriteConstants$value
            + ")";
      }
   }
}
