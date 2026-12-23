package crash_assistant_relocated_libs.jexl3.parser;

import crash_assistant_relocated_libs.jexl3.internal.LexicalScope;

public abstract class JexlLexicalNode extends JexlNode implements JexlParser.LexicalUnit {
   private static final long serialVersionUID = 1L;
   private LexicalScope lexicalScope;

   public JexlLexicalNode(int id) {
      super(id);
   }

   @Override
   public boolean declareSymbol(int symbol) {
      if (this.lexicalScope == null) {
         this.lexicalScope = new LexicalScope();
      }

      return this.lexicalScope.addSymbol(symbol);
   }

   @Override
   public LexicalScope getLexicalScope() {
      return this.lexicalScope;
   }

   @Override
   public int getSymbolCount() {
      return this.lexicalScope == null ? 0 : this.lexicalScope.getSymbolCount();
   }

   @Override
   public boolean hasSymbol(int symbol) {
      return this.lexicalScope != null && this.lexicalScope.hasSymbol(symbol);
   }

   @Override
   public boolean isConstant(int symbol) {
      return this.lexicalScope != null && this.lexicalScope.isConstant(symbol);
   }

   @Override
   public void jjtClose() {
   }

   @Override
   public void setConstant(int symbol) {
      this.lexicalScope.addConstant(symbol);
   }
}
