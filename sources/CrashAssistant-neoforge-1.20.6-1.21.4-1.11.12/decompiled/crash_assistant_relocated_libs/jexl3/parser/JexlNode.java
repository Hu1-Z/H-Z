package crash_assistant_relocated_libs.jexl3.parser;

import crash_assistant_relocated_libs.jexl3.JexlArithmetic;
import crash_assistant_relocated_libs.jexl3.JexlCache;
import crash_assistant_relocated_libs.jexl3.JexlContext;
import crash_assistant_relocated_libs.jexl3.JexlInfo;
import crash_assistant_relocated_libs.jexl3.JxltEngine;
import crash_assistant_relocated_libs.jexl3.introspection.JexlMethod;
import crash_assistant_relocated_libs.jexl3.introspection.JexlPropertyGet;
import crash_assistant_relocated_libs.jexl3.introspection.JexlPropertySet;

public abstract class JexlNode extends SimpleNode implements JexlCache.Reference {
   private static final long serialVersionUID = 1L;
   private int lc = -1;

   @Override
   public Object getCache() {
      return this.jjtGetValue();
   }

   @Override
   public void setCache(Object cache) {
      this.jjtSetValue(cache);
   }

   public JexlNode(int id) {
      super(id);
   }

   @Deprecated
   public JexlNode(Parser p, int id) {
      super(p, id);
   }

   public void clearCache() {
      Object value = this.jjtGetValue();
      if (value instanceof JexlPropertyGet
         || value instanceof JexlPropertySet
         || value instanceof JexlMethod
         || value instanceof JexlNode.Funcall
         || value instanceof Class
         || value instanceof JexlContext.NamespaceFunctor) {
         this.jjtSetValue(null);
      }

      for (int n = 0; n < this.jjtGetNumChildren(); n++) {
         this.jjtGetChild(n).clearCache();
      }
   }

   public int getColumn() {
      return this.lc & 4095;
   }

   public int getLine() {
      return this.lc >>> 12;
   }

   public boolean isConstant() {
      return this.isConstant(this instanceof JexlNode.Constant);
   }

   protected boolean isConstant(boolean literal) {
      if (!literal) {
         return false;
      }

      for (int n = 0; n < this.jjtGetNumChildren(); n++) {
         JexlNode child = this.jjtGetChild(n);
         if (!(child instanceof ASTReference) && !(child instanceof ASTMapEntry)) {
            if (!child.isConstant()) {
               return false;
            }
         } else {
            boolean is = child.isConstant(true);
            if (!is) {
               return false;
            }
         }
      }

      return true;
   }

   public boolean isGlobalVar() {
      if (this instanceof ASTVar) {
         return false;
      } else if (this instanceof ASTIdentifier) {
         return ((ASTIdentifier)this).getSymbol() < 0;
      } else {
         int nc = this.jjtGetNumChildren() - 1;
         if (nc >= 0) {
            JexlNode first = this.jjtGetChild(0);
            return first.isGlobalVar();
         } else {
            return this.jjtGetParent() instanceof ASTReference;
         }
      }
   }

   public boolean isLeftValue() {
      JexlNode walk = this;

      while (!(walk instanceof ASTIdentifier) && !(walk instanceof ASTIdentifierAccess) && !(walk instanceof ASTArrayAccess)) {
         int nc = walk.jjtGetNumChildren() - 1;
         if (nc < 0) {
            return walk.jjtGetParent() instanceof ASTReference;
         }

         walk = walk.jjtGetChild(nc);
         if (walk == null) {
            return false;
         }
      }

      return true;
   }

   public boolean isSafeLhs(boolean safe) {
      if (this instanceof ASTReference) {
         return this.jjtGetChild(0).isSafeLhs(safe);
      }

      if (!(this instanceof ASTMethodNode)
         || this.jjtGetNumChildren() <= 1
         || !(this.jjtGetChild(0) instanceof ASTIdentifierAccess)
         || !((ASTIdentifierAccess)this.jjtGetChild(0)).isSafe() && !safe) {
         JexlNode parent = this.jjtGetParent();
         if (parent == null) {
            return false;
         }

         int nsiblings = parent.jjtGetNumChildren();
         int rhs = -1;

         for (int s = 0; s < nsiblings; s++) {
            JexlNode sibling = parent.jjtGetChild(s);
            if (sibling == this) {
               rhs = s + 1;
               break;
            }
         }

         if (rhs >= 0 && rhs < nsiblings) {
            JexlNode rsibling = parent.jjtGetChild(rhs);
            if (rsibling instanceof ASTMethodNode || rsibling instanceof ASTFunctionNode) {
               rsibling = rsibling.jjtGetChild(0);
            }

            if (rsibling instanceof ASTIdentifierAccess && (((ASTIdentifierAccess)rsibling).isSafe() || safe)) {
               return true;
            }

            if (rsibling instanceof ASTArrayAccess) {
               return safe;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   public boolean isStrictOperator(JexlArithmetic arithmetic) {
      return OperatorController.INSTANCE.isStrict(arithmetic, this);
   }

   public JexlInfo jexlInfo() {
      return this.jexlInfo(null);
   }

   public JexlInfo jexlInfo(String name) {
      JexlInfo info = null;

      for (JexlNode node = this; node != null; node = node.jjtGetParent()) {
         if (node.jjtGetValue() instanceof JexlInfo) {
            info = (JexlInfo)node.jjtGetValue();
            break;
         }
      }

      if (this.lc >= 0) {
         int c = this.lc & 4095;
         int l = this.lc >> 12;
         return info != null ? info.at(info.getLine() + l - 1, c) : new JexlInfo(name, l, c);
      } else {
         return info;
      }
   }

   public void jjtSetFirstToken(Token t) {
      this.lc = t.beginLine << 12 | 4095 & t.beginColumn;
   }

   public void jjtSetLastToken(Token t) {
   }

   public interface Constant<T> {
      T getLiteral();
   }

   public interface Funcall {
   }

   public static class Info extends JexlInfo {
      JexlNode node;

      public Info(JexlNode jnode) {
         this(jnode, jnode.jexlInfo());
      }

      public Info(JexlNode jnode, JexlInfo info) {
         this(jnode, info.getName(), info.getLine(), info.getColumn());
      }

      private Info(JexlNode jnode, String name, int l, int c) {
         super(name, l, c);
         this.node = jnode;
      }

      @Override
      public JexlInfo at(int l, int c) {
         return new JexlNode.Info(this.node, this.getName(), l, c);
      }

      @Override
      public JexlInfo detach() {
         this.node = null;
         return this;
      }

      public JexlNode getNode() {
         return this.node;
      }
   }

   public interface JxltHandle {
      String getExpressionSource();

      JxltEngine.Expression getExpression();

      void setExpression(JxltEngine.Expression var1);
   }
}
