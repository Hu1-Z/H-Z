package com.ezylang.axiom.evalex.functions.basic;

import com.ezylang.axiom.evalex.Expression;
import com.ezylang.axiom.evalex.data.EvaluationValue;
import com.ezylang.axiom.evalex.functions.AbstractFunction;
import com.ezylang.axiom.evalex.functions.FunctionParameter;
import com.ezylang.axiom.evalex.parser.Token;

@FunctionParameter(name = "value")
public class AbsFunction extends AbstractFunction {
   @Override
   public EvaluationValue evaluate(Expression expression, Token functionToken, EvaluationValue... parameterValues) {
      return new EvaluationValue(parameterValues[0].getNumberValue().abs(expression.getConfiguration().getMathContext()));
   }
}
