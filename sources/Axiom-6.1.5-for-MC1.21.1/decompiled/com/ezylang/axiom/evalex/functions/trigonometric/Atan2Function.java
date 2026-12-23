package com.ezylang.axiom.evalex.functions.trigonometric;

import com.ezylang.axiom.evalex.Expression;
import com.ezylang.axiom.evalex.data.EvaluationValue;
import com.ezylang.axiom.evalex.functions.AbstractFunction;
import com.ezylang.axiom.evalex.functions.FunctionParameter;
import com.ezylang.axiom.evalex.functions.FunctionParameters;
import com.ezylang.axiom.evalex.parser.Token;

@FunctionParameters({@FunctionParameter(name = "y"), @FunctionParameter(name = "x")})
public class Atan2Function extends AbstractFunction {
   @Override
   public EvaluationValue evaluate(Expression expression, Token functionToken, EvaluationValue... parameterValues) {
      return expression.convertDoubleValue(
         Math.toDegrees(Math.atan2(parameterValues[0].getNumberValue().doubleValue(), parameterValues[1].getNumberValue().doubleValue()))
      );
   }
}
