package crash_assistant_relocated_libs.jexl3.parser;

import crash_assistant_relocated_libs.jexl3.JexlFeatures;
import crash_assistant_relocated_libs.jexl3.internal.Frame;
import crash_assistant_relocated_libs.jexl3.internal.Scope;
import java.util.Map;

public class ASTJexlScript extends JexlLexicalNode {
   private static final long serialVersionUID = 202112111533L;
   private Map<String, Object> pragmas;
   private transient JexlFeatures features;
   private transient Scope scope;

   public ASTJexlScript(int id) {
      super(id);
   }

   public ASTJexlScript(Parser p, int id) {
      super(id);
   }

   public Frame createFrame(Frame caller, Object... values) {
      return this.scope != null ? this.scope.createFrame(this.features.supportsReferenceCapture(), caller, values) : null;
   }

   public Frame createFrame(Object... values) {
      return this.createFrame(null, values);
   }

   public int getArgCount() {
      return this.scope != null ? this.scope.getArgCount() : 0;
   }

   public String[] getCapturedVariables() {
      return this.scope != null ? this.scope.getCapturedVariables() : new String[0];
   }

   public JexlFeatures getFeatures() {
      return this.features;
   }

   public String[] getLocalVariables() {
      return this.scope != null ? this.scope.getLocalVariables() : new String[0];
   }

   public String[] getParameters() {
      return this.scope != null ? this.scope.getParameters() : new String[0];
   }

   public Map<String, Object> getPragmas() {
      return this.pragmas;
   }

   public Scope getScope() {
      return this.scope;
   }

   public String[] getSymbols() {
      return this.scope != null ? this.scope.getSymbols() : null;
   }

   public boolean isCapturedSymbol(int symbol) {
      return this.scope != null && this.scope.isCapturedSymbol(symbol);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }

   public ASTJexlScript script() {
      if (this.scope == null && this.jjtGetNumChildren() == 1 && this.jjtGetChild(0) instanceof ASTJexlLambda) {
         ASTJexlLambda lambda = (ASTJexlLambda)this.jjtGetChild(0);
         lambda.jjtSetParent(null);
         lambda.setFeatures(this.getFeatures());
         return lambda;
      } else {
         return this;
      }
   }

   public void setFeatures(JexlFeatures theFeatures) {
      this.features = theFeatures;
   }

   public void setPragmas(Map<String, Object> thePragmas) {
      this.pragmas = thePragmas;
   }

   public void setScope(Scope theScope) {
      this.scope = theScope;
      if (theScope != null) {
         for (int a = 0; a < theScope.getArgCount(); a++) {
            this.declareSymbol(a);
         }
      }
   }
}
