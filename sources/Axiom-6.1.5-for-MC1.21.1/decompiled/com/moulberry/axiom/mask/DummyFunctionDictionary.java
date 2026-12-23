package com.moulberry.axiom.mask;

import com.ezylang.axiom.evalex.config.FunctionDictionaryIfc;
import com.ezylang.axiom.evalex.functions.FunctionIfc;

public class DummyFunctionDictionary implements FunctionDictionaryIfc {
   @Override
   public void addFunction(String functionName, FunctionIfc function) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean hasFunction(String functionName) {
      return FunctionDictionaryIfc.super.hasFunction(functionName);
   }

   @Override
   public FunctionIfc getFunction(String functionName) {
      return new DummyFunction(functionName);
   }
}
