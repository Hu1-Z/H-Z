package crash_assistant_relocated_libs.jexl3.internal;

import crash_assistant_relocated_libs.jexl3.JexlContext;
import crash_assistant_relocated_libs.jexl3.JexlException;
import crash_assistant_relocated_libs.jexl3.JexlInfo;
import crash_assistant_relocated_libs.jexl3.JexlOptions;
import crash_assistant_relocated_libs.jexl3.JxltEngine;
import crash_assistant_relocated_libs.jexl3.parser.ASTArguments;
import crash_assistant_relocated_libs.jexl3.parser.ASTFunctionNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTIdentifier;
import crash_assistant_relocated_libs.jexl3.parser.ASTJexlScript;
import crash_assistant_relocated_libs.jexl3.parser.ASTNumberLiteral;
import crash_assistant_relocated_libs.jexl3.parser.JexlNode;
import java.io.Reader;
import java.io.Writer;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class TemplateScript implements JxltEngine.Template {
   private final String prefix;
   private final TemplateEngine.Block[] source;
   private final ASTJexlScript script;
   private final TemplateEngine.TemplateExpression[] exprs;
   private final TemplateEngine jxlt;

   private static void collectPrintScope(JexlNode node, JexlNode.Info[] callSites) {
      int nc = node.jjtGetNumChildren();
      if (node instanceof ASTFunctionNode && nc == 2) {
         ASTIdentifier nameNode = (ASTIdentifier)node.jjtGetChild(0);
         if ("print".equals(nameNode.getName()) && "jexl".equals(nameNode.getNamespace())) {
            ASTArguments argNode = (ASTArguments)node.jjtGetChild(1);
            if (argNode.jjtGetNumChildren() == 1) {
               JexlNode arg0 = argNode.jjtGetChild(0);
               if (arg0 instanceof ASTNumberLiteral) {
                  int exprNumber = ((ASTNumberLiteral)arg0).getLiteral().intValue();
                  callSites[exprNumber] = new JexlNode.Info(nameNode);
                  return;
               }
            }
         }
      }

      for (int c = 0; c < nc; c++) {
         collectPrintScope(node.jjtGetChild(c), callSites);
      }
   }

   private static Scope scopeOf(JexlNode.Info info, Scope scope) {
      Scope found = null;

      for (JexlNode walk = info.getNode(); walk != null; walk = walk.jjtGetParent()) {
         if (walk instanceof ASTJexlScript) {
            found = ((ASTJexlScript)walk).getScope();
            break;
         }
      }

      return found != null ? found : scope;
   }

   private TemplateEngine.TemplateExpression[] calleeScripts(Scope scope, TemplateEngine.Block[] blocks, JexlNode.Info[] callSites) {
      TemplateEngine.TemplateExpression[] expressions = new TemplateEngine.TemplateExpression[callSites.length];
      int jpe = 0;

      for (TemplateEngine.Block block : blocks) {
         if (block.getType() == TemplateEngine.BlockType.VERBATIM) {
            JexlNode.Info ji = callSites[jpe];
            TemplateEngine.TemplateExpression te = ji != null
               ? this.jxlt.parseExpression(ji, block.getBody(), scopeOf(ji, scope))
               : this.jxlt.new ConstantExpression(block.getBody(), null);
            expressions[jpe++] = te;
         }
      }

      return expressions;
   }

   private static String callerScript(TemplateEngine.Block[] blocks) {
      StringBuilder strb = new StringBuilder();
      int nuexpr = 0;
      int line = 1;

      for (TemplateEngine.Block block : blocks) {
         for (int bl = block.getLine(); line < bl; line++) {
            strb.append("//\n");
         }

         if (block.getType() == TemplateEngine.BlockType.VERBATIM) {
            strb.append("jexl:print(");
            strb.append(nuexpr++);
            strb.append(");\n");
            line++;
         } else {
            String body = block.getBody();
            strb.append(body);

            for (int c = 0; c < body.length(); c++) {
               if (body.charAt(c) == '\n') {
                  line++;
               }
            }
         }
      }

      return strb.toString();
   }

   public TemplateScript(TemplateEngine engine, JexlInfo jexlInfo, String directive, Reader reader, String... parms) {
      Objects.requireNonNull(directive, "directive");
      String engineImmediateCharString = Character.toString(engine.getImmediateChar());
      String engineDeferredCharString = Character.toString(engine.getDeferredChar());
      if (!engineImmediateCharString.equals(directive)
         && !engineDeferredCharString.equals(directive)
         && !(engineImmediateCharString + "{").equals(directive)
         && !(engineDeferredCharString + "{").equals(directive)) {
         Objects.requireNonNull(reader, "reader");
         this.jxlt = engine;
         this.prefix = directive;
         Engine jexl = this.jxlt.getEngine();
         TemplateEngine.Block[] blocks = this.jxlt.readTemplate(this.prefix, reader).toArray(new TemplateEngine.Block[0]);
         int verbatims = 0;

         for (TemplateEngine.Block b : blocks) {
            if (TemplateEngine.BlockType.VERBATIM == b.getType()) {
               verbatims++;
            }
         }

         String scriptSource = callerScript(blocks);
         JexlInfo info = jexlInfo == null ? jexl.createInfo() : jexlInfo;
         Scope scope = parms == null ? null : new Scope(null, parms);
         JexlInfo templateInfo = jexl.scriptFeatures.isIgnoreTemplatePrefix()
            ? new TemplateInfo(info.at(1, 1), Collections.singleton(this.prefix))
            : info.at(1, 1);
         ASTJexlScript callerScript = jexl.jxltParse(templateInfo, false, scriptSource, scope).script();
         JexlNode.Info[] callSites = new JexlNode.Info[verbatims];
         collectPrintScope(callerScript.script(), callSites);
         this.exprs = this.calleeScripts(scope, blocks, callSites);
         this.script = callerScript;
         this.source = blocks;
      } else {
         throw new IllegalArgumentException(directive + ": is not a valid directive pattern");
      }
   }

   TemplateScript(
      TemplateEngine engine, String thePrefix, TemplateEngine.Block[] theSource, ASTJexlScript theScript, TemplateEngine.TemplateExpression[] theExprs
   ) {
      this.jxlt = engine;
      this.prefix = thePrefix;
      this.source = theSource;
      this.script = theScript;
      this.exprs = theExprs;
   }

   @Override
   public String asString() {
      StringBuilder strb = new StringBuilder();
      int e = 0;

      for (TemplateEngine.Block block : this.source) {
         if (block.getType() == TemplateEngine.BlockType.DIRECTIVE) {
            strb.append(this.prefix);
            strb.append(block.getBody());
         } else {
            this.exprs[e++].asString(strb);
         }
      }

      return strb.toString();
   }

   @Override
   public void evaluate(JexlContext context, Writer writer) {
      this.evaluate(context, writer, (Object[])null);
   }

   @Override
   public void evaluate(JexlContext context, Writer writer, Object... args) {
      Engine jexl = this.jxlt.getEngine();
      JexlOptions options = jexl.evalOptions(this.script, context);
      Frame frame = this.script.createFrame(args);
      TemplateInterpreter.Arguments targs = new TemplateInterpreter.Arguments(jexl)
         .context(context)
         .options(options)
         .frame(frame)
         .expressions(this.exprs)
         .writer(writer);
      Interpreter interpreter = jexl.createTemplateInterpreter(targs);
      interpreter.interpret(this.script);
   }

   TemplateEngine.TemplateExpression[] getExpressions() {
      return this.exprs;
   }

   @Override
   public String[] getParameters() {
      return this.script.getParameters();
   }

   @Override
   public Map<String, Object> getPragmas() {
      return this.script.getPragmas();
   }

   ASTJexlScript getScript() {
      return this.script;
   }

   @Override
   public Set<List<String>> getVariables() {
      Engine.VarCollector collector = this.jxlt.getEngine().varCollector();

      for (TemplateEngine.TemplateExpression expr : this.exprs) {
         expr.getVariables(collector);
      }

      return collector.collected();
   }

   public TemplateScript prepare(JexlContext context) {
      return this.prepare(context, (Object[])null);
   }

   public TemplateScript prepare(JexlContext context, Object... args) {
      Engine jexl = this.jxlt.getEngine();
      JexlOptions options = jexl.evalOptions(this.script, context);
      Frame frame = this.script.createFrame(args);
      TemplateInterpreter.Arguments targs = new TemplateInterpreter.Arguments(this.jxlt.getEngine()).context(context).options(options).frame(frame);
      Interpreter interpreter = jexl.createTemplateInterpreter(targs);
      TemplateEngine.TemplateExpression[] prepared = new TemplateEngine.TemplateExpression[this.exprs.length];

      for (int e = 0; e < this.exprs.length; e++) {
         try {
            prepared[e] = this.exprs[e].prepare(interpreter);
         } catch (JexlException xjexl) {
            JexlException xuel = TemplateEngine.createException(xjexl.getInfo(), "prepare", this.exprs[e], xjexl);
            if (jexl.isSilent()) {
               if (jexl.logger.isWarnEnabled()) {
                  jexl.logger.warn(xuel.getMessage(), xuel.getCause());
               }

               return null;
            }

            throw xuel;
         }
      }

      return new TemplateScript(this.jxlt, this.prefix, this.source, this.script, prepared);
   }

   @Override
   public String toString() {
      StringBuilder strb = new StringBuilder();

      for (TemplateEngine.Block block : this.source) {
         block.toString(strb, this.prefix);
      }

      return strb.toString();
   }
}
