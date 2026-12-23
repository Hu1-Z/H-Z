package org.luaj.vm2.ast;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class NameScope {
   private static final Set<String> LUA_KEYWORDS = new HashSet<>();
   public final Map<String, Variable> namedVariables = new HashMap<>();
   public final NameScope outerScope;
   public int functionNestingCount;

   public NameScope() {
      this.outerScope = null;
      this.functionNestingCount = 0;
   }

   public NameScope(NameScope outerScope) {
      this.outerScope = outerScope;
      this.functionNestingCount = outerScope != null ? outerScope.functionNestingCount : 0;
   }

   public Variable find(String name) throws IllegalArgumentException {
      this.validateIsNotKeyword(name);

      for (NameScope n = this; n != null; n = n.outerScope) {
         if (n.namedVariables.containsKey(name)) {
            return n.namedVariables.get(name);
         }
      }

      Variable value = new Variable(name);
      this.namedVariables.put(name, value);
      return value;
   }

   public Variable define(String name) throws IllegalStateException, IllegalArgumentException {
      this.validateIsNotKeyword(name);
      Variable value = new Variable(name, this);
      this.namedVariables.put(name, value);
      return value;
   }

   private void validateIsNotKeyword(String name) {
      if (LUA_KEYWORDS.contains(name)) {
         throw new IllegalArgumentException("name is a keyword: '" + name + "'");
      }
   }

   static {
      String[] k = new String[]{
         "and",
         "break",
         "do",
         "else",
         "elseif",
         "end",
         "false",
         "for",
         "function",
         "if",
         "in",
         "local",
         "nil",
         "not",
         "or",
         "repeat",
         "return",
         "then",
         "true",
         "until",
         "while"
      };

      for (String element : k) {
         LUA_KEYWORDS.add(element);
      }
   }
}
