package crash_assistant_relocated_libs.jexl3.internal;

import crash_assistant_relocated_libs.jexl3.JexlBuilder;
import crash_assistant_relocated_libs.jexl3.JexlContext;
import crash_assistant_relocated_libs.jexl3.JexlOptions;
import crash_assistant_relocated_libs.jexl3.parser.ASTArrayAccess;
import crash_assistant_relocated_libs.jexl3.parser.ASTAssignment;
import crash_assistant_relocated_libs.jexl3.parser.ASTEQNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTIdentifier;
import crash_assistant_relocated_libs.jexl3.parser.ASTNENode;
import crash_assistant_relocated_libs.jexl3.parser.ASTNullpNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTReference;
import crash_assistant_relocated_libs.jexl3.parser.ASTTernaryNode;
import crash_assistant_relocated_libs.jexl3.parser.JexlNode;

@Deprecated
public class Engine32 extends Engine {
   static Object getVariable(Interpreter ii, Frame frame, LexicalScope block, ASTIdentifier identifier) {
      int symbol = identifier.getSymbol();
      if ((ii.options.isLexicalShade() || identifier.isLexical()) && identifier.isShaded()) {
         return ii.undefinedVariable(identifier, identifier.getName());
      }

      if (symbol >= 0 && frame.has(symbol)) {
         Object value = frame.get(symbol);
         if (value != Scope.UNDEFINED) {
            return value;
         }
      }

      String name = identifier.getName();
      Object value = ii.context.get(name);
      if (value == null && !ii.context.has(name)) {
         boolean ignore = ii.isSafe() && (symbol >= 0 || identifier.jjtGetParent() instanceof ASTAssignment)
            || identifier.jjtGetParent() instanceof ASTReference;
         if (!ignore) {
            return ii.unsolvableVariable(identifier, name, true);
         }
      }

      return value;
   }

   static boolean isTernaryProtected(Interpreter ii, JexlNode startNode) {
      JexlNode node = startNode;
      JexlNode walk = node.jjtGetParent();

      while (walk != null) {
         if (!(walk instanceof ASTTernaryNode) && !(walk instanceof ASTNullpNode) && !(walk instanceof ASTEQNode) && !(walk instanceof ASTNENode)) {
            if (walk instanceof ASTReference || walk instanceof ASTArrayAccess) {
               node = walk;
               walk = walk.jjtGetParent();
               continue;
            }
            break;
         }

         return node == walk.jjtGetChild(0);
      }

      return false;
   }

   public Engine32() {
   }

   public Engine32(JexlBuilder conf) {
      super(conf);
   }

   @Override
   protected Interpreter createInterpreter(JexlContext context, Frame frame, JexlOptions opts) {
      return new Interpreter(this, opts, context, frame) {
         @Override
         protected Object getVariable(Frame frame, LexicalScope block, ASTIdentifier identifier) {
            return Engine32.getVariable(this, frame, block, identifier);
         }

         @Override
         protected boolean isStrictOperand(JexlNode node) {
            return false;
         }

         @Override
         protected boolean isTernaryProtected(JexlNode node) {
            return Engine32.isTernaryProtected(this, node);
         }
      };
   }

   @Override
   protected Interpreter createTemplateInterpreter(TemplateInterpreter.Arguments args) {
      return new TemplateInterpreter(args) {
         @Override
         protected Object getVariable(Frame frame, LexicalScope block, ASTIdentifier identifier) {
            return Engine32.getVariable(this, frame, block, identifier);
         }

         @Override
         protected boolean isStrictOperand(JexlNode node) {
            return false;
         }

         @Override
         protected boolean isTernaryProtected(JexlNode node) {
            return Engine32.isTernaryProtected(this, node);
         }
      };
   }
}
