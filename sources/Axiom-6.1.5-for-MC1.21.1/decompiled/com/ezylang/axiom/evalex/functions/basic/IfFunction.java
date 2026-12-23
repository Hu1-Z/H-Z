package com.ezylang.axiom.evalex.functions.basic;

import com.ezylang.axiom.evalex.EvaluationException;
import com.ezylang.axiom.evalex.Expression;
import com.ezylang.axiom.evalex.data.EvaluationValue;
import com.ezylang.axiom.evalex.functions.AbstractFunction;
import com.ezylang.axiom.evalex.functions.FunctionParameter;
import com.ezylang.axiom.evalex.functions.FunctionParameters;
import com.ezylang.axiom.evalex.parser.Token;

@FunctionParameters(
   {@FunctionParameter(name = "condition"), @FunctionParameter(name = "resultIfTrue", isLazy = true), @FunctionParameter(name = "resultIfFalse", isLazy = true)}
)
public class IfFunction extends AbstractFunction {
   @Override
   public EvaluationValue evaluate(Expression expression, Token functionToken, EvaluationValue... parameterValues) throws EvaluationException {
      return Boolean.TRUE.equals(parameterValues[0].getBooleanValue())
         ? expression.evaluateSubtree(parameterValues[1].getExpressionNode())
         : expression.evaluateSubtree(parameterValues[2].getExpressionNode());
   }
}
