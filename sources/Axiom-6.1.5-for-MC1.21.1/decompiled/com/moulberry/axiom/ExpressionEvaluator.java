package com.moulberry.axiom;

import com.ezylang.axiom.evalex.EvaluationException;
import com.ezylang.axiom.evalex.Expression;
import com.ezylang.axiom.evalex.parser.ParseException;

public class ExpressionEvaluator {
   public static double evaluateFallible(String input) {
      try {
         return Double.parseDouble(input);
      } catch (NumberFormatException ignored) {
         input = input.replace("^", "**").replace("−", "-").replace("×", "*").replace("÷", "/");
         Expression expression = new Expression(input);

         try {
            return expression.evaluate().getNumberValue().doubleValue();
         } catch (EvaluationException | ParseException e) {
            throw new RuntimeException(e);
         }
      }
   }

   public static double evaluate(String input) {
      try {
         return evaluateFallible(input);
      } catch (Exception e) {
         e.printStackTrace();
         return 0.0;
      }
   }
}
