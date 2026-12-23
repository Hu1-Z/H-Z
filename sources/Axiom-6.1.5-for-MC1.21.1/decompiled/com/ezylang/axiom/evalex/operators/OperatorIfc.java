package com.ezylang.axiom.evalex.operators;

import com.ezylang.axiom.evalex.EvaluationException;
import com.ezylang.axiom.evalex.Expression;
import com.ezylang.axiom.evalex.config.ExpressionConfiguration;
import com.ezylang.axiom.evalex.data.EvaluationValue;
import com.ezylang.axiom.evalex.parser.Token;

public interface OperatorIfc {
   int OPERATOR_PRECEDENCE_OR = 2;
   int OPERATOR_PRECEDENCE_AND = 4;
   int OPERATOR_PRECEDENCE_EQUALITY = 7;
   int OPERATOR_PRECEDENCE_COMPARISON = 10;
   int OPERATOR_PRECEDENCE_ADDITIVE = 20;
   int OPERATOR_PRECEDENCE_MULTIPLICATIVE = 30;
   int OPERATOR_PRECEDENCE_POWER = 40;
   int OPERATOR_PRECEDENCE_UNARY = 60;
   int OPERATOR_PRECEDENCE_POWER_HIGHER = 80;

   int getPrecedence();

   boolean isLeftAssociative();

   boolean isPrefix();

   boolean isPostfix();

   boolean isInfix();

   int getPrecedence(ExpressionConfiguration var1);

   EvaluationValue evaluate(Expression var1, Token var2, EvaluationValue... var3) throws EvaluationException;

   enum OperatorType {
      PREFIX_OPERATOR,
      POSTFIX_OPERATOR,
      INFIX_OPERATOR;
   }
}
