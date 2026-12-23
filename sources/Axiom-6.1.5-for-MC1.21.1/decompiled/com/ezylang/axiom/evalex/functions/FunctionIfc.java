package com.ezylang.axiom.evalex.functions;

import com.ezylang.axiom.evalex.EvaluationException;
import com.ezylang.axiom.evalex.Expression;
import com.ezylang.axiom.evalex.data.EvaluationValue;
import com.ezylang.axiom.evalex.parser.Token;
import java.util.List;

public interface FunctionIfc {
   List<FunctionParameterDefinition> getFunctionParameterDefinitions();

   EvaluationValue evaluate(Expression var1, Token var2, EvaluationValue... var3) throws EvaluationException;

   void validatePreEvaluation(Token var1, EvaluationValue... var2) throws EvaluationException;

   boolean hasVarArgs();

   default boolean isParameterLazy(int parameterIndex) {
      if (parameterIndex >= this.getFunctionParameterDefinitions().size()) {
         parameterIndex = this.getFunctionParameterDefinitions().size() - 1;
      }

      return this.getFunctionParameterDefinitions().get(parameterIndex).isLazy();
   }
}
