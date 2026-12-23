package com.ezylang.axiom.evalex.operators.arithmetic;

import com.ezylang.axiom.evalex.EvaluationException;
import com.ezylang.axiom.evalex.Expression;
import com.ezylang.axiom.evalex.data.EvaluationValue;
import com.ezylang.axiom.evalex.operators.AbstractOperator;
import com.ezylang.axiom.evalex.operators.PrefixOperator;
import com.ezylang.axiom.evalex.parser.Token;

@PrefixOperator(leftAssociative = false)
public class PrefixMinusOperator extends AbstractOperator {
   @Override
   public EvaluationValue evaluate(Expression expression, Token operatorToken, EvaluationValue... operands) throws EvaluationException {
      EvaluationValue operand = operands[0];
      if (operand.isNumberValue()) {
         return new EvaluationValue(operand.getNumberValue().negate(expression.getConfiguration().getMathContext()));
      } else {
         throw EvaluationException.ofUnsupportedDataTypeInOperation(operatorToken);
      }
   }
}
