package org.antlr.axiom.v4.runtime.tree;

public interface Tree {
   Tree getParent();

   Object getPayload();

   Tree getChild(int var1);

   int getChildCount();

   String toStringTree();
}
