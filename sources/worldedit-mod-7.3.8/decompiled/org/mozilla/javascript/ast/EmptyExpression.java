package org.mozilla.javascript.ast;

public class EmptyExpression extends AstNode {
   public EmptyExpression() {
      this.type = 129;
   }

   public EmptyExpression(int pos) {
      super(pos);
      this.type = 129;
   }

   public EmptyExpression(int pos, int len) {
      super(pos, len);
      this.type = 129;
   }

   @Override
   public String toSource(int depth) {
      return this.makeIndent(depth);
   }

   @Override
   public void visit(NodeVisitor v) {
      v.visit(this);
   }
}
