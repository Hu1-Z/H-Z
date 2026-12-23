package com.ezylang.axiom.evalex.functions.basic;

import com.ezylang.axiom.evalex.Expression;
import com.ezylang.axiom.evalex.data.EvaluationValue;
import com.ezylang.axiom.evalex.functions.AbstractFunction;
import com.ezylang.axiom.evalex.functions.FunctionParameter;
import com.ezylang.axiom.evalex.functions.FunctionParameters;
import com.ezylang.axiom.evalex.parser.Token;

@FunctionParameters({@FunctionParameter(name = "value"), @FunctionParameter(name = "scale")})
public class RoundFunction extends AbstractFunction {
   @Override
   public EvaluationValue evaluate(Expression expression, Token functionToken, EvaluationValue... parameterValues) {
      EvaluationValue value = parameterValues[0];
      EvaluationValue precision = parameterValues[1];
      return new EvaluationValue(
         value.getNumberValue().setScale(precision.getNumberValue().intValue(), expression.getConfiguration().getMathContext().getRoundingMode())
      );
   }
}
