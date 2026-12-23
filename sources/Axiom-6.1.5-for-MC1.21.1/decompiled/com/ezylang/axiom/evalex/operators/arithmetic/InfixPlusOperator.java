package com.ezylang.axiom.evalex.operators.arithmetic;

import com.ezylang.axiom.evalex.Expression;
import com.ezylang.axiom.evalex.data.EvaluationValue;
import com.ezylang.axiom.evalex.operators.AbstractOperator;
import com.ezylang.axiom.evalex.operators.InfixOperator;
import com.ezylang.axiom.evalex.parser.Token;

@InfixOperator(precedence = 20)
public class InfixPlusOperator extends AbstractOperator {
   @Override
   public EvaluationValue evaluate(Expression expression, Token operatorToken, EvaluationValue... operands) {
      EvaluationValue leftOperand = operands[0];
      EvaluationValue rightOperand = operands[1];
      return leftOperand.isNumberValue() && rightOperand.isNumberValue()
         ? new EvaluationValue(leftOperand.getNumberValue().add(rightOperand.getNumberValue(), expression.getConfiguration().getMathContext()))
         : new EvaluationValue(leftOperand.getStringValue() + rightOperand.getStringValue());
   }
}
