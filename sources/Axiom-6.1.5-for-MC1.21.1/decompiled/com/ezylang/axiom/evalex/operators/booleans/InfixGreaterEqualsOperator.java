package com.ezylang.axiom.evalex.operators.booleans;

import com.ezylang.axiom.evalex.Expression;
import com.ezylang.axiom.evalex.data.EvaluationValue;
import com.ezylang.axiom.evalex.operators.AbstractOperator;
import com.ezylang.axiom.evalex.operators.InfixOperator;
import com.ezylang.axiom.evalex.parser.Token;

@InfixOperator(precedence = 10)
public class InfixGreaterEqualsOperator extends AbstractOperator {
   @Override
   public EvaluationValue evaluate(Expression expression, Token operatorToken, EvaluationValue... operands) {
      return new EvaluationValue(operands[0].compareTo(operands[1]) >= 0);
   }
}
