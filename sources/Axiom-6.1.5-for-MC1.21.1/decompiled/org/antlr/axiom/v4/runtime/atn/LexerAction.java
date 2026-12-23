package org.antlr.axiom.v4.runtime.atn;

import org.antlr.axiom.v4.runtime.Lexer;

public interface LexerAction {
   LexerActionType getActionType();

   boolean isPositionDependent();

   void execute(Lexer var1);
}
