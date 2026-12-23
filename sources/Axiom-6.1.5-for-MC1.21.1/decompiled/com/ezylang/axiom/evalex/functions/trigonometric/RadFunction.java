package com.ezylang.axiom.evalex.functions.trigonometric;

import com.ezylang.axiom.evalex.Expression;
import com.ezylang.axiom.evalex.data.EvaluationValue;
import com.ezylang.axiom.evalex.functions.AbstractFunction;
import com.ezylang.axiom.evalex.functions.FunctionParameter;
import com.ezylang.axiom.evalex.parser.Token;

@FunctionParameter(name = "degrees")
public class RadFunction extends AbstractFunction {
   @Override
   public EvaluationValue evaluate(Expression expression, Token functionToken, EvaluationValue... parameterValues) {
      double deg = Math.toRadians(parameterValues[0].getNumberValue().doubleValue());
      return expression.convertDoubleValue(deg);
   }
}
