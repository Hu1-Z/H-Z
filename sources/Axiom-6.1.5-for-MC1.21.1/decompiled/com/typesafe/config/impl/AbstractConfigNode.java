package com.typesafe.config.impl;

import com.typesafe.config.parser.ConfigNode;
import java.util.Collection;

abstract class AbstractConfigNode implements ConfigNode {
   abstract Collection<Token> tokens();

   @Override
   public final String render() {
      StringBuilder origText = new StringBuilder();

      for (Token t : this.tokens()) {
         origText.append(t.tokenText());
      }

      return origText.toString();
   }

   @Override
   public final boolean equals(Object other) {
      return other instanceof AbstractConfigNode && this.render().equals(((AbstractConfigNode)other).render());
   }

   @Override
   public final int hashCode() {
      return this.render().hashCode();
   }
}
