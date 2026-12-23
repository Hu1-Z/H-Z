package snownee.kiwi.shadowed.com.ezylang.evalex.functions.string;

import snownee.kiwi.shadowed.com.ezylang.evalex.Expression;
import snownee.kiwi.shadowed.com.ezylang.evalex.data.EvaluationValue;
import snownee.kiwi.shadowed.com.ezylang.evalex.functions.AbstractFunction;
import snownee.kiwi.shadowed.com.ezylang.evalex.functions.FunctionParameter;
import snownee.kiwi.shadowed.com.ezylang.evalex.functions.FunctionParameters;
import snownee.kiwi.shadowed.com.ezylang.evalex.parser.Token;

@FunctionParameters({@FunctionParameter(name = "string"), @FunctionParameter(name = "length")})
public class StringRightFunction extends AbstractFunction {
   @Override
   public EvaluationValue evaluate(Expression expression, Token functionToken, EvaluationValue... parameterValues) {
      String string = parameterValues[0].getStringValue();
      int length = Math.max(0, Math.min(parameterValues[1].getNumberValue().intValue(), string.length()));
      String substr = string.substring(string.length() - length);
      return expression.convertValue(substr);
   }
}
