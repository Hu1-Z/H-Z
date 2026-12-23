package snownee.kiwi.shadowed.com.ezylang.evalex.functions.string;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.stream.IntStream;
import snownee.kiwi.shadowed.com.ezylang.evalex.Expression;
import snownee.kiwi.shadowed.com.ezylang.evalex.config.ExpressionConfiguration;
import snownee.kiwi.shadowed.com.ezylang.evalex.data.EvaluationValue;
import snownee.kiwi.shadowed.com.ezylang.evalex.functions.AbstractFunction;
import snownee.kiwi.shadowed.com.ezylang.evalex.functions.FunctionParameter;
import snownee.kiwi.shadowed.com.ezylang.evalex.functions.FunctionParameters;
import snownee.kiwi.shadowed.com.ezylang.evalex.parser.Token;

@FunctionParameters({@FunctionParameter(name = "format"), @FunctionParameter(name = "arguments", isVarArg = true)})
public class StringFormatFunction extends AbstractFunction {
   @Override
   public EvaluationValue evaluate(Expression expression, Token functionToken, EvaluationValue... parameterValues) {
      String format = parameterValues[0].getStringValue();
      Object[] arguments = this.getFormatArguments(parameterValues, expression.getConfiguration());
      return expression.convertValue(String.format(expression.getConfiguration().getLocale(), format, arguments));
   }

   private Object[] getFormatArguments(EvaluationValue[] parameterValues, ExpressionConfiguration configuration) {
      return parameterValues.length > 1 ? this.convertParametersToObjects(parameterValues, configuration) : new Object[0];
   }

   private Object[] convertParametersToObjects(EvaluationValue[] parameterValues, ExpressionConfiguration configuration) {
      return IntStream.range(1, parameterValues.length).mapToObj(i -> this.convertParameterToObject(parameterValues[i], configuration)).toArray();
   }

   private Object convertParameterToObject(EvaluationValue parameterValue, ExpressionConfiguration configuration) {
      return parameterValue.isDateTimeValue()
         ? this.convertInstantToLocalDateTime(parameterValue.getDateTimeValue(), configuration.getZoneId())
         : parameterValue.getValue();
   }

   private ZonedDateTime convertInstantToLocalDateTime(Instant instant, ZoneId zoneId) {
      return instant.atZone(zoneId);
   }
}
