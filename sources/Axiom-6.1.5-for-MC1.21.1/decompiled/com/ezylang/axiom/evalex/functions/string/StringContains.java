package com.ezylang.axiom.evalex.functions.string;

import com.ezylang.axiom.evalex.Expression;
import com.ezylang.axiom.evalex.data.EvaluationValue;
import com.ezylang.axiom.evalex.functions.AbstractFunction;
import com.ezylang.axiom.evalex.functions.FunctionParameter;
import com.ezylang.axiom.evalex.functions.FunctionParameters;
import com.ezylang.axiom.evalex.parser.Token;

@FunctionParameters({@FunctionParameter(name = "string"), @FunctionParameter(name = "substring")})
public class StringContains extends AbstractFunction {
   @Override
   public EvaluationValue evaluate(Expression expression, Token functionToken, EvaluationValue... parameterValues) {
      String string = parameterValues[0].getStringValue();
      String substring = parameterValues[1].getStringValue();
      return new EvaluationValue(string.toUpperCase().contains(substring.toUpperCase()));
   }
}
