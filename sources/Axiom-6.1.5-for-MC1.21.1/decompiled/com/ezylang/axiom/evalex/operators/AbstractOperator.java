package com.ezylang.axiom.evalex.operators;

import com.ezylang.axiom.evalex.config.ExpressionConfiguration;
import lombok.Generated;

public abstract class AbstractOperator implements OperatorIfc {
   private final int precedence;
   private final boolean leftAssociative;
   OperatorIfc.OperatorType type;

   protected AbstractOperator() {
      InfixOperator infixAnnotation = this.getClass().getAnnotation(InfixOperator.class);
      PrefixOperator prefixAnnotation = this.getClass().getAnnotation(PrefixOperator.class);
      PostfixOperator postfixAnnotation = this.getClass().getAnnotation(PostfixOperator.class);
      if (infixAnnotation != null) {
         this.type = OperatorIfc.OperatorType.INFIX_OPERATOR;
         this.precedence = infixAnnotation.precedence();
         this.leftAssociative = infixAnnotation.leftAssociative();
      } else if (prefixAnnotation != null) {
         this.type = OperatorIfc.OperatorType.PREFIX_OPERATOR;
         this.precedence = prefixAnnotation.precedence();
         this.leftAssociative = prefixAnnotation.leftAssociative();
      } else {
         if (postfixAnnotation == null) {
            throw new OperatorAnnotationNotFoundException(this.getClass().getName());
         }

         this.type = OperatorIfc.OperatorType.POSTFIX_OPERATOR;
         this.precedence = postfixAnnotation.precedence();
         this.leftAssociative = postfixAnnotation.leftAssociative();
      }
   }

   @Override
   public int getPrecedence(ExpressionConfiguration configuration) {
      return this.getPrecedence();
   }

   @Override
   public boolean isLeftAssociative() {
      return this.leftAssociative;
   }

   @Override
   public boolean isPrefix() {
      return this.type == OperatorIfc.OperatorType.PREFIX_OPERATOR;
   }

   @Override
   public boolean isPostfix() {
      return this.type == OperatorIfc.OperatorType.POSTFIX_OPERATOR;
   }

   @Override
   public boolean isInfix() {
      return this.type == OperatorIfc.OperatorType.INFIX_OPERATOR;
   }

   @Generated
   @Override
   public int getPrecedence() {
      return this.precedence;
   }
}
