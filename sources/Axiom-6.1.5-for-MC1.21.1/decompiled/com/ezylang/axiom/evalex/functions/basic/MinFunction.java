package com.ezylang.axiom.evalex.functions.basic;

import com.ezylang.axiom.evalex.Expression;
import com.ezylang.axiom.evalex.data.EvaluationValue;
import com.ezylang.axiom.evalex.functions.AbstractFunction;
import com.ezylang.axiom.evalex.functions.FunctionParameter;
import com.ezylang.axiom.evalex.parser.Token;
import java.math.BigDecimal;

@FunctionParameter(name = "value", isVarArg = true)
public class MinFunction extends AbstractFunction {
   @Override
   public EvaluationValue evaluate(Expression expression, Token functionToken, EvaluationValue... parameterValues) {
      BigDecimal min = null;

      for (EvaluationValue parameter : parameterValues) {
         if (min == null || parameter.getNumberValue().compareTo(min) < 0) {
            min = parameter.getNumberValue();
         }
      }

      return new EvaluationValue(min);
   }
}
