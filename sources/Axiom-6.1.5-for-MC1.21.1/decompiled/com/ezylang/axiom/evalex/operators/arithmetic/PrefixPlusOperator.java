package com.ezylang.axiom.evalex.operators.arithmetic;

import com.ezylang.axiom.evalex.EvaluationException;
import com.ezylang.axiom.evalex.Expression;
import com.ezylang.axiom.evalex.data.EvaluationValue;
import com.ezylang.axiom.evalex.operators.AbstractOperator;
import com.ezylang.axiom.evalex.operators.PrefixOperator;
import com.ezylang.axiom.evalex.parser.Token;

@PrefixOperator(leftAssociative = false)
public class PrefixPlusOperator extends AbstractOperator {
   @Override
   public EvaluationValue evaluate(Expression expression, Token operatorToken, EvaluationValue... operands) throws EvaluationException {
      EvaluationValue operator = operands[0];
      if (operator.isNumberValue()) {
         return new EvaluationValue(operator.getNumberValue().plus(expression.getConfiguration().getMathContext()));
      } else {
         throw EvaluationException.ofUnsupportedDataTypeInOperation(operatorToken);
      }
   }
}
