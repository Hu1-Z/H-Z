package com.ezylang.axiom.evalex.functions.basic;

import com.ezylang.axiom.evalex.Expression;
import com.ezylang.axiom.evalex.data.EvaluationValue;
import com.ezylang.axiom.evalex.functions.AbstractFunction;
import com.ezylang.axiom.evalex.parser.Token;
import java.security.SecureRandom;

public class RandomFunction extends AbstractFunction {
   @Override
   public EvaluationValue evaluate(Expression expression, Token functionToken, EvaluationValue... parameterValues) {
      SecureRandom secureRandom = new SecureRandom();
      return expression.convertDoubleValue(secureRandom.nextDouble());
   }
}
