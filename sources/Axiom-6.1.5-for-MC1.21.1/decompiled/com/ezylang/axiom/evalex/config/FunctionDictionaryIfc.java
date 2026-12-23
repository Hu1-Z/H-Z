package com.ezylang.axiom.evalex.config;

import com.ezylang.axiom.evalex.functions.FunctionIfc;

public interface FunctionDictionaryIfc {
   void addFunction(String var1, FunctionIfc var2);

   default boolean hasFunction(String functionName) {
      return this.getFunction(functionName) != null;
   }

   FunctionIfc getFunction(String var1);
}
