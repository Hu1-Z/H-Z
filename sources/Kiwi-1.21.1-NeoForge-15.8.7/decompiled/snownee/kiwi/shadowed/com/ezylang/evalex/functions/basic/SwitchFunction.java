package snownee.kiwi.shadowed.com.ezylang.evalex.functions.basic;

import snownee.kiwi.shadowed.com.ezylang.evalex.EvaluationException;
import snownee.kiwi.shadowed.com.ezylang.evalex.Expression;
import snownee.kiwi.shadowed.com.ezylang.evalex.data.EvaluationValue;
import snownee.kiwi.shadowed.com.ezylang.evalex.functions.AbstractFunction;
import snownee.kiwi.shadowed.com.ezylang.evalex.functions.FunctionParameter;
import snownee.kiwi.shadowed.com.ezylang.evalex.functions.FunctionParameters;
import snownee.kiwi.shadowed.com.ezylang.evalex.parser.Token;

@FunctionParameters(
   {
         @FunctionParameter(name = "expression"),
         @FunctionParameter(name = "value1"),
         @FunctionParameter(name = "result1", isLazy = true),
         @FunctionParameter(name = "additionalValues", isLazy = true, isVarArg = true)
   }
)
public class SwitchFunction extends AbstractFunction {
   @Override
   public EvaluationValue evaluate(Expression expression, Token functionToken, EvaluationValue... parameterValues) throws EvaluationException {
      EvaluationValue result = EvaluationValue.NULL_VALUE;
      EvaluationValue value = parameterValues[0];
      int index = 1;

      while (index < parameterValues.length) {
         int next = index + 1;
         if (next < parameterValues.length) {
            if (value.equals(this.evaluateParameter(expression, parameterValues[index]))) {
               result = parameterValues[next];
               break;
            }

            index += 2;
         } else {
            result = parameterValues[index++];
         }
      }

      return this.evaluateParameter(expression, result);
   }

   private EvaluationValue evaluateParameter(Expression expression, EvaluationValue parameter) throws EvaluationException {
      return parameter.isExpressionNode() ? expression.evaluateSubtree(parameter.getExpressionNode()) : parameter;
   }
}
