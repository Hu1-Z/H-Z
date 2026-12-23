package snownee.kiwi.util;

import com.google.common.base.Preconditions;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.resources.ResourceLocation;
import snownee.kiwi.KiwiCommonConfig;
import snownee.kiwi.KiwiModules;
import snownee.kiwi.loader.Platform;
import snownee.kiwi.shadowed.com.ezylang.evalex.EvaluationException;
import snownee.kiwi.shadowed.com.ezylang.evalex.Expression;
import snownee.kiwi.shadowed.com.ezylang.evalex.config.ExpressionConfiguration;
import snownee.kiwi.shadowed.com.ezylang.evalex.data.DataAccessorIfc;
import snownee.kiwi.shadowed.com.ezylang.evalex.data.EvaluationValue;
import snownee.kiwi.shadowed.com.ezylang.evalex.functions.AbstractFunction;
import snownee.kiwi.shadowed.com.ezylang.evalex.functions.FunctionParameter;
import snownee.kiwi.shadowed.com.ezylang.evalex.operators.AbstractOperator;
import snownee.kiwi.shadowed.com.ezylang.evalex.operators.InfixOperator;
import snownee.kiwi.shadowed.com.ezylang.evalex.parser.ASTNode;
import snownee.kiwi.shadowed.com.ezylang.evalex.parser.Token;

public class KEval {
   private static final ExpressionConfiguration CONFIG = ExpressionConfiguration.builder()
      .defaultConstants(generateConstants())
      .dataAccessorSupplier(() -> KEval.DataAccessor.INSTANCE)
      .singleQuoteStringLiteralsAllowed(true)
      .build();

   private static Map<String, EvaluationValue> generateConstants() {
      Map<String, EvaluationValue> map = new TreeMap<>(ExpressionConfiguration.StandardConstants);
      map.put("MC", EvaluationValue.arrayValue(IntList.of(Platform.getVersionNumber("minecraft"))));
      map.put("DEVENV", EvaluationValue.booleanValue(!Platform.isProduction()));
      map.put("ISCLIENT", EvaluationValue.booleanValue(Platform.isPhysicalClient()));
      map.put("MODLOADER", EvaluationValue.stringValue(Platform.getPlatform().name()));
      return map;
   }

   public static ExpressionConfiguration config() {
      return CONFIG;
   }

   static {
      config().getFunctionDictionary().addFunction("HAS", new KEval.HasFunction());
      config().getFunctionDictionary().addFunction("VER", new KEval.VerFunction());
      config().getFunctionDictionary().addFunction("RESET", new KEval.ResetFunction());
      config().getOperatorDictionary().addOperator("=", new KEval.AssignmentOperator());
      config().getOperatorDictionary().addOperator("??", new KEval.NullishCoalescingOperator());
   }

   @InfixOperator(precedence = -1, operandsLazy = true)
   private static class AssignmentOperator extends AbstractOperator {
      @Override
      public EvaluationValue evaluate(Expression expression, Token operatorToken, EvaluationValue... operands) throws EvaluationException {
         List<ASTNode> parameters;
         try {
            parameters = expression.getAbstractSyntaxTree().getParameters();
         } catch (Exception e) {
            throw new IllegalStateException(e);
         }

         Preconditions.checkArgument(parameters.size() == 2, "Assignment operator must have exactly two operands");
         ASTNode left = parameters.getFirst();
         Preconditions.checkArgument(left.getToken().getType() == Token.TokenType.VARIABLE_OR_CONSTANT, "Left side of assignment must be a variable");
         String varName = left.getToken().getValue();
         if (expression.getConstants().containsKey(varName)) {
            throw new IllegalArgumentException("Cannot assign to constant");
         }

         EvaluationValue value = expression.evaluateSubtree(operands[1].getExpressionNode());
         expression.getDataAccessor().setData(varName, value);
         return value;
      }
   }

   private static class DataAccessor implements DataAccessorIfc {
      static final KEval.DataAccessor INSTANCE = new KEval.DataAccessor();
      private final Map<String, EvaluationValue> variables = new TreeMap<>();

      @Override
      public EvaluationValue getData(String variable) {
         return KiwiCommonConfig.vars.containsKey(variable)
            ? EvaluationValue.of(KiwiCommonConfig.vars.get(variable), KEval.config())
            : this.variables.get(variable);
      }

      @Override
      public void setData(String variable, EvaluationValue value) {
         if (KiwiCommonConfig.vars.containsKey(variable)) {
            throw new IllegalArgumentException("Cannot assign to constant");
         }

         this.variables.put(variable, value);
      }
   }

   @FunctionParameter(name = "id")
   private static class HasFunction extends AbstractFunction {
      @Override
      public EvaluationValue evaluate(Expression expression, Token functionToken, EvaluationValue... parameterValues) {
         String string = parameterValues[0].getStringValue();
         return string.startsWith("@")
            ? EvaluationValue.booleanValue(KiwiModules.isLoaded(ResourceLocation.parse(string.substring(1))))
            : EvaluationValue.booleanValue(Platform.isModLoaded(string));
      }
   }

   @InfixOperator(precedence = 2, operandsLazy = true)
   private static class NullishCoalescingOperator extends AbstractOperator {
      @Override
      public EvaluationValue evaluate(Expression expression, Token operatorToken, EvaluationValue... operands) {
         return operands[0].isNullValue() ? operands[1] : operands[0];
      }
   }

   private static class ResetFunction extends AbstractFunction {
      @Override
      public EvaluationValue evaluate(Expression expression, Token functionToken, EvaluationValue... parameterValues) {
         ((KEval.DataAccessor)expression.getDataAccessor()).variables.clear();
         return EvaluationValue.stringValue("Variables reset");
      }
   }

   @FunctionParameter(name = "id")
   private static class VerFunction extends AbstractFunction {
      private final Map<String, IntList> cache = Maps.newHashMap();

      @Override
      public EvaluationValue evaluate(Expression expression, Token functionToken, EvaluationValue... parameterValues) {
         String s = parameterValues[0].getStringValue();
         return !Platform.isModLoaded(s)
            ? EvaluationValue.NULL_VALUE
            : EvaluationValue.arrayValue((List<?>)this.cache.computeIfAbsent(s, id -> IntList.of(Platform.getVersionNumber(id))));
      }
   }
}
