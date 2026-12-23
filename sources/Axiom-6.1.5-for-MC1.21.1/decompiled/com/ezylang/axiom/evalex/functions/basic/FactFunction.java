package com.ezylang.axiom.evalex.functions.basic;

import com.ezylang.axiom.evalex.Expression;
import com.ezylang.axiom.evalex.data.EvaluationValue;
import com.ezylang.axiom.evalex.functions.AbstractFunction;
import com.ezylang.axiom.evalex.functions.FunctionParameter;
import com.ezylang.axiom.evalex.parser.Token;
import java.math.BigDecimal;

@FunctionParameter(name = "base")
public class FactFunction extends AbstractFunction {
   @Override
   public EvaluationValue evaluate(Expression expression, Token functionToken, EvaluationValue... parameterValues) {
      int number = parameterValues[0].getNumberValue().intValue();
      BigDecimal factorial = BigDecimal.ONE;

      for (int i = 1; i <= number; i++) {
         factorial = factorial.multiply(new BigDecimal(i, expression.getConfiguration().getMathContext()), expression.getConfiguration().getMathContext());
      }

      return new EvaluationValue(factorial);
   }
}
