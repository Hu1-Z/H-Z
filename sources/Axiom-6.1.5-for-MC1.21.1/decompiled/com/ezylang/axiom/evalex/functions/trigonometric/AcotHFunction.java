package com.ezylang.axiom.evalex.functions.trigonometric;

import com.ezylang.axiom.evalex.Expression;
import com.ezylang.axiom.evalex.data.EvaluationValue;
import com.ezylang.axiom.evalex.functions.AbstractFunction;
import com.ezylang.axiom.evalex.functions.FunctionParameter;
import com.ezylang.axiom.evalex.parser.Token;

@FunctionParameter(name = "value")
public class AcotHFunction extends AbstractFunction {
   @Override
   public EvaluationValue evaluate(Expression expression, Token functionToken, EvaluationValue... parameterValues) {
      double value = parameterValues[0].getNumberValue().doubleValue();
      return expression.convertDoubleValue(Math.log((value + 1.0) / (value - 1.0)) * 0.5);
   }
}
