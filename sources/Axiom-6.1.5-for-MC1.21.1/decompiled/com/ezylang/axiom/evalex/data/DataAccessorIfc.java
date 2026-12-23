package com.ezylang.axiom.evalex.data;

public interface DataAccessorIfc {
   EvaluationValue getData(String var1);

   void setData(String var1, EvaluationValue var2);
}
