package crash_assistant_relocated_libs.jexl3.internal;

import crash_assistant_relocated_libs.jexl3.JexlContext;
import crash_assistant_relocated_libs.jexl3.JexlInfo;
import crash_assistant_relocated_libs.jexl3.JexlOptions;
import crash_assistant_relocated_libs.jexl3.JxltEngine;
import crash_assistant_relocated_libs.jexl3.introspection.JexlMethod;
import crash_assistant_relocated_libs.jexl3.introspection.JexlUberspect;
import crash_assistant_relocated_libs.jexl3.parser.ASTArguments;
import crash_assistant_relocated_libs.jexl3.parser.ASTFunctionNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTIdentifier;
import crash_assistant_relocated_libs.jexl3.parser.ASTJexlLambda;
import crash_assistant_relocated_libs.jexl3.parser.ASTJexlScript;
import crash_assistant_relocated_libs.jexl3.parser.JexlNode;
import java.io.IOException;
import java.io.Writer;
import java.util.Arrays;

public class TemplateInterpreter extends Interpreter {
   final TemplateEngine.TemplateExpression[] exprs;
   final Writer writer;

   protected TemplateInterpreter(TemplateInterpreter.Arguments args) {
      super(args.jexl, args.options, args.jcontext, args.jframe);
      this.exprs = args.expressions;
      this.writer = args.out;
      this.block = new LexicalFrame(this.frame, null);
   }

   private void doPrint(JexlInfo info, Object arg) {
      try {
         if (this.writer != null) {
            if (arg instanceof CharSequence) {
               this.writer.write(arg.toString());
            } else if (arg != null) {
               Object[] value = new Object[]{arg};
               JexlUberspect uber = this.jexl.getUberspect();
               JexlMethod method = uber.getMethod(this.writer, "print", value);
               if (method != null) {
                  method.invoke(this.writer, value);
               } else {
                  this.writer.write(arg.toString());
               }
            }
         }
      } catch (IOException xio) {
         throw TemplateEngine.createException(info, "call print", null, xio);
      } catch (Exception xany) {
         throw TemplateEngine.createException(info, "invoke print", null, xany);
      }
   }

   public void include(JxltEngine.Template script, Object... args) {
      script.evaluate(this.context, this.writer, args);
   }

   public void print(int e) {
      if (e >= 0 && e < this.exprs.length) {
         TemplateEngine.TemplateExpression expr = this.exprs[e];
         if (expr.isDeferred()) {
            expr = expr.prepare(this.context, this.frame, this.options);
         }

         if (expr instanceof TemplateEngine.CompositeExpression) {
            this.printComposite((TemplateEngine.CompositeExpression)expr);
         } else {
            this.doPrint(expr.getInfo(), expr.evaluate(this));
         }
      }
   }

   private void printComposite(TemplateEngine.CompositeExpression composite) {
      TemplateEngine.TemplateExpression[] composites = composite.exprs;

      for (TemplateEngine.TemplateExpression expr : composites) {
         Object value = expr.evaluate(this);
         this.doPrint(expr.getInfo(), value);
      }
   }

   @Override
   protected Object resolveNamespace(String prefix, JexlNode node) {
      return "jexl".equals(prefix) ? this : super.resolveNamespace(prefix, node);
   }

   @Override
   protected Object visit(ASTFunctionNode node, Object data) {
      int argc = node.jjtGetNumChildren();
      if (argc == 2) {
         ASTIdentifier functionNode = (ASTIdentifier)node.jjtGetChild(0);
         if ("jexl".equals(functionNode.getNamespace())) {
            String functionName = functionNode.getName();
            ASTArguments argNode = (ASTArguments)node.jjtGetChild(1);
            if ("print".equals(functionName)) {
               Object[] argv = this.visit(argNode, null);
               if (argv != null && argv.length > 0 && argv[0] instanceof Number) {
                  this.print(((Number)argv[0]).intValue());
                  return null;
               }
            }

            if ("include".equals(functionName)) {
               Object[] argv = this.visit(argNode, null);
               if (argv != null && argv.length > 0 && argv[0] instanceof TemplateScript) {
                  TemplateScript script = (TemplateScript)argv[0];
                  argv = argv.length > 1 ? Arrays.copyOfRange(argv, 1, argv.length) : null;
                  this.include(script, argv);
                  return null;
               }
            }

            throw new JxltEngine.Exception(node.jexlInfo(), "no callable template function " + functionName, null);
         }
      }

      return super.visit(node, data);
   }

   @Override
   protected Object visit(ASTIdentifier node, Object data) {
      String name = node.getName();
      return "$jexl".equals(name) ? this.writer : super.visit(node, data);
   }

   @Override
   protected Object visit(ASTJexlScript script, Object data) {
      if (script instanceof ASTJexlLambda && !((ASTJexlLambda)script).isTopLevel()) {
         return new Closure(this, (ASTJexlLambda)script) {
            @Override
            protected Interpreter createInterpreter(JexlContext context, Frame local, JexlOptions options) {
               TemplateInterpreter.Arguments targs = new TemplateInterpreter.Arguments(this.jexl)
                  .context(context)
                  .options(options)
                  .frame(local)
                  .expressions(TemplateInterpreter.this.exprs)
                  .writer(TemplateInterpreter.this.writer);
               return this.jexl.createTemplateInterpreter(targs);
            }
         };
      }

      Object[] stack = this.saveStack();

      try {
         return this.runScript(script, data);
      } finally {
         this.restoreStack(stack);
      }
   }

   private Object[] saveStack() {
      return this.frame != null && this.frame.stack != null ? (Object[])this.frame.stack.clone() : null;
   }

   private void restoreStack(Object[] stack) {
      if (stack != null) {
         System.arraycopy(stack, 0, this.frame.stack, 0, stack.length);
      }
   }

   public static class Arguments {
      Engine jexl;
      JexlOptions options;
      JexlContext jcontext;
      Frame jframe;
      TemplateEngine.TemplateExpression[] expressions;
      Writer out;

      Arguments(Engine e) {
         this.jexl = e;
      }

      TemplateInterpreter.Arguments context(JexlContext j) {
         this.jcontext = j;
         return this;
      }

      TemplateInterpreter.Arguments expressions(TemplateEngine.TemplateExpression[] e) {
         this.expressions = e;
         return this;
      }

      TemplateInterpreter.Arguments frame(Frame f) {
         this.jframe = f;
         return this;
      }

      TemplateInterpreter.Arguments options(JexlOptions o) {
         this.options = o;
         return this;
      }

      TemplateInterpreter.Arguments writer(Writer o) {
         this.out = o;
         return this;
      }
   }
}
