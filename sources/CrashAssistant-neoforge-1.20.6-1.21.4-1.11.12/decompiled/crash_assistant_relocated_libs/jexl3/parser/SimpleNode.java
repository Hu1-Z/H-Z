package crash_assistant_relocated_libs.jexl3.parser;

public class SimpleNode implements Node {
   private static final long serialVersionUID = 1L;
   private JexlNode parent;
   private JexlNode[] children;
   protected final int id;
   private transient volatile Object value;

   public SimpleNode(int i) {
      this.id = i;
   }

   @Deprecated
   public SimpleNode(Parser p, int i) {
      this(i);
   }

   public Object childrenAccept(ParserVisitor visitor, Object data) {
      if (this.children != null) {
         for (JexlNode child : this.children) {
            child.jjtAccept(visitor, data);
         }
      }

      return data;
   }

   public void dump(String prefix) {
      this.dumpOut(this.toString(prefix));
      if (this.children != null) {
         for (SimpleNode n : this.children) {
            if (n != null) {
               n.dump(prefix + " ");
            }
         }
      }
   }

   protected void dumpOut(String str) {
   }

   @Override
   public int getId() {
      return this.id;
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }

   @Override
   public void jjtAddChild(Node n, int i) {
      if (this.children == null) {
         this.children = new JexlNode[i + 1];
      } else if (i >= this.children.length) {
         JexlNode[] c = new JexlNode[i + 1];
         System.arraycopy(this.children, 0, c, 0, this.children.length);
         this.children = c;
      }

      this.children[i] = (JexlNode)n;
   }

   @Override
   public void jjtClose() {
   }

   public JexlNode jjtGetChild(int i) {
      return this.children[i];
   }

   @Override
   public int jjtGetNumChildren() {
      return this.children == null ? 0 : this.children.length;
   }

   public JexlNode jjtGetParent() {
      return this.parent;
   }

   public Object jjtGetValue() {
      return this.value;
   }

   @Override
   public void jjtOpen() {
   }

   void jjtSetChildren(JexlNode[] jexlNodes) {
      this.children = jexlNodes;
   }

   @Override
   public void jjtSetParent(Node n) {
      this.parent = (JexlNode)n;
   }

   public void jjtSetValue(Object value) {
      this.value = value;
   }

   @Override
   public String toString() {
      return ParserTreeConstants.jjtNodeName[this.id];
   }

   public String toString(String prefix) {
      return prefix + this.toString();
   }
}
