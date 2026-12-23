package org.mozilla.javascript.ast;

public class XmlString extends XmlFragment {
   private String xml;

   public XmlString() {
   }

   public XmlString(int pos) {
      super(pos);
   }

   public XmlString(int pos, String s) {
      super(pos);
      this.setXml(s);
   }

   public void setXml(String s) {
      this.assertNotNull(s);
      this.xml = s;
      this.setLength(s.length());
   }

   public String getXml() {
      return this.xml;
   }

   @Override
   public String toSource(int depth) {
      return this.makeIndent(depth) + this.xml;
   }

   @Override
   public void visit(NodeVisitor v) {
      v.visit(this);
   }
}
