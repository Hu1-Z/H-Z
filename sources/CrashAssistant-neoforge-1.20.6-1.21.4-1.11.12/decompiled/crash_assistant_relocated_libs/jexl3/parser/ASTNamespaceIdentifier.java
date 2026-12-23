package crash_assistant_relocated_libs.jexl3.parser;

public class ASTNamespaceIdentifier extends ASTIdentifier {
   private static final long serialVersionUID = 1L;
   private String namespace;

   public ASTNamespaceIdentifier(int id) {
      super(id);
   }

   @Override
   public String getNamespace() {
      return this.namespace;
   }

   public void setNamespace(String ns, String id) {
      this.namespace = ns;
      this.name = id;
   }
}
