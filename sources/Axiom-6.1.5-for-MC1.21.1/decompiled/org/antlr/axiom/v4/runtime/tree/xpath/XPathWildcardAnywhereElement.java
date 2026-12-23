package org.antlr.axiom.v4.runtime.tree.xpath;

import java.util.ArrayList;
import java.util.Collection;
import org.antlr.axiom.v4.runtime.tree.ParseTree;
import org.antlr.axiom.v4.runtime.tree.Trees;

public class XPathWildcardAnywhereElement extends XPathElement {
   public XPathWildcardAnywhereElement() {
      super("*");
   }

   @Override
   public Collection<ParseTree> evaluate(ParseTree t) {
      return this.invert ? new ArrayList<>() : Trees.getDescendants(t);
   }
}
