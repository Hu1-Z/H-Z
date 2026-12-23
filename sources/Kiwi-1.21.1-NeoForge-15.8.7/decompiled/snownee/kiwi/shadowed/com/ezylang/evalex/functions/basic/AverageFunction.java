package snownee.kiwi.shadowed.com.ezylang.evalex.functions.basic;

import java.math.BigDecimal;
import java.math.MathContext;
import snownee.kiwi.shadowed.com.ezylang.evalex.Expression;
import snownee.kiwi.shadowed.com.ezylang.evalex.data.EvaluationValue;
import snownee.kiwi.shadowed.com.ezylang.evalex.functions.FunctionParameter;
import snownee.kiwi.shadowed.com.ezylang.evalex.functions.FunctionParameters;
import snownee.kiwi.shadowed.com.ezylang.evalex.parser.Token;

@FunctionParameters({@FunctionParameter(name = "firstValue"), @FunctionParameter(name = "additionalValues", isVarArg = true)})
public class AverageFunction extends AbstractMinMaxFunction {
   @Override
   public EvaluationValue evaluate(Expression expression, Token functionToken, EvaluationValue... parameterValues) {
      MathContext mathContext = expression.getConfiguration().getMathContext();
      BigDecimal average = this.average(mathContext, parameterValues);
      return expression.convertValue(average);
   }

   private BigDecimal average(MathContext mathContext, EvaluationValue... parameterValues) {
      AverageFunction.SumAndCount aux = new AverageFunction.SumAndCount();

      for (EvaluationValue parameter : parameterValues) {
         aux = aux.plus(this.recursiveSumAndCount(parameter));
      }

      return aux.sum.divide(aux.count, mathContext);
   }

   private AverageFunction.SumAndCount recursiveSumAndCount(EvaluationValue parameter) {
      AverageFunction.SumAndCount aux = new AverageFunction.SumAndCount();
      if (!parameter.isArrayValue()) {
         return new AverageFunction.SumAndCount(parameter.getNumberValue(), BigDecimal.ONE);
      }

      for (EvaluationValue element : parameter.getArrayValue()) {
         aux = aux.plus(this.recursiveSumAndCount(element));
      }

      return aux;
   }

   private final class SumAndCount {
      private final BigDecimal sum;
      private final BigDecimal count;

      private SumAndCount() {
         this(BigDecimal.ZERO, BigDecimal.ZERO);
      }

      private SumAndCount(BigDecimal sum, BigDecimal count) {
         this.sum = sum;
         this.count = count;
      }

      private AverageFunction.SumAndCount plus(AverageFunction.SumAndCount other) {
         return AverageFunction.this.new SumAndCount(this.sum.add(other.sum), this.count.add(other.count));
      }
   }
}
