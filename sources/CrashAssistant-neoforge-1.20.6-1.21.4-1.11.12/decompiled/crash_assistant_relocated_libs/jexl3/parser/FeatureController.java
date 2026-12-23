package crash_assistant_relocated_libs.jexl3.parser;

import crash_assistant_relocated_libs.jexl3.JexlException;
import crash_assistant_relocated_libs.jexl3.JexlFeatures;
import crash_assistant_relocated_libs.jexl3.JexlInfo;
import crash_assistant_relocated_libs.jexl3.internal.Debugger;
import crash_assistant_relocated_libs.jexl3.internal.ScriptVisitor;

public class FeatureController extends ScriptVisitor {
   private JexlFeatures features;

   public FeatureController(JexlFeatures features) {
      this.features = features;
   }

   public void controlNode(JexlNode node) {
      node.jjtAccept(this, null);
   }

   private Object controlSideEffect(JexlNode node, Object data) {
      JexlNode lv = node.jjtGetChild(0);
      if (!this.features.supportsSideEffectGlobal() && lv.isGlobalVar()) {
         this.throwFeatureException(4, lv);
      }

      if (this.features.supportsConstCapture() && lv instanceof ASTIdentifier && ((ASTIdentifier)lv).isCaptured()) {
         this.throwFeatureException(23, lv);
      }

      if (!this.features.supportsSideEffect()) {
         this.throwFeatureException(3, lv);
      }

      return data;
   }

   public JexlFeatures getFeatures() {
      return this.features;
   }

   private boolean isArrayReferenceLiteral(JexlNode child) {
      return child instanceof ASTStringLiteral ? true : child instanceof ASTNumberLiteral && ((ASTNumberLiteral)child).isInteger();
   }

   public void setFeatures(JexlFeatures fdesc) {
      this.features = fdesc;
   }

   public void throwFeatureException(int feature, JexlNode node) {
      JexlInfo dbgInfo = node.jexlInfo();
      Debugger dbg = new Debugger().depth(1);
      String msg = dbg.data(node);
      throw new JexlException.Feature(dbgInfo, feature, msg);
   }

   @Override
   protected Object visit(ASTAnnotation node, Object data) {
      if (!this.features.supportsAnnotation()) {
         this.throwFeatureException(12, node);
      }

      return data;
   }

   @Override
   protected Object visit(ASTArrayAccess node, Object data) {
      if (!this.features.supportsArrayReferenceExpr()) {
         for (int i = 0; i < node.jjtGetNumChildren(); i++) {
            JexlNode child = node.jjtGetChild(i);
            if (!this.isArrayReferenceLiteral(child)) {
               this.throwFeatureException(5, child);
            }
         }
      }

      return data;
   }

   @Override
   protected Object visit(ASTArrayLiteral node, Object data) {
      if (!this.features.supportsStructuredLiteral()) {
         this.throwFeatureException(10, node);
      }

      return data;
   }

   @Override
   protected Object visit(ASTAssignment node, Object data) {
      return this.controlSideEffect(node, data);
   }

   @Override
   protected Object visit(ASTConstructorNode node, Object data) {
      if (!this.features.supportsNewInstance()) {
         this.throwFeatureException(6, node);
      }

      return data;
   }

   @Override
   protected Object visit(ASTDecrementGetNode node, Object data) {
      return this.controlSideEffect(node, data);
   }

   @Override
   protected Object visit(ASTDoWhileStatement node, Object data) {
      if (!this.features.supportsLoops()) {
         this.throwFeatureException(7, node);
      }

      return data;
   }

   @Override
   protected Object visit(ASTForeachStatement node, Object data) {
      if (!this.features.supportsLoops()) {
         this.throwFeatureException(7, node);
      }

      return data;
   }

   @Override
   protected Object visit(ASTGetDecrementNode node, Object data) {
      return this.controlSideEffect(node, data);
   }

   @Override
   protected Object visit(ASTGetIncrementNode node, Object data) {
      return this.controlSideEffect(node, data);
   }

   @Override
   protected Object visit(ASTIncrementGetNode node, Object data) {
      return this.controlSideEffect(node, data);
   }

   @Override
   protected Object visit(ASTMapLiteral node, Object data) {
      if (!this.features.supportsStructuredLiteral()) {
         this.throwFeatureException(10, node);
      }

      return data;
   }

   @Override
   protected Object visit(ASTMethodNode node, Object data) {
      if (!this.features.supportsMethodCall()) {
         this.throwFeatureException(9, node);
      }

      return data;
   }

   @Override
   protected Object visit(ASTRangeNode node, Object data) {
      if (!this.features.supportsStructuredLiteral()) {
         this.throwFeatureException(10, node);
      }

      return data;
   }

   @Override
   protected Object visit(ASTSetAddNode node, Object data) {
      return this.controlSideEffect(node, data);
   }

   @Override
   protected Object visit(ASTSetAndNode node, Object data) {
      return this.controlSideEffect(node, data);
   }

   @Override
   protected Object visit(ASTSetDivNode node, Object data) {
      return this.controlSideEffect(node, data);
   }

   @Override
   protected Object visit(ASTSetLiteral node, Object data) {
      if (!this.features.supportsStructuredLiteral()) {
         this.throwFeatureException(10, node);
      }

      return data;
   }

   @Override
   protected Object visit(ASTSetModNode node, Object data) {
      return this.controlSideEffect(node, data);
   }

   @Override
   protected Object visit(ASTSetMultNode node, Object data) {
      return this.controlSideEffect(node, data);
   }

   @Override
   protected Object visit(ASTSetOrNode node, Object data) {
      return this.controlSideEffect(node, data);
   }

   @Override
   protected Object visit(ASTSetShiftLeftNode node, Object data) {
      return this.controlSideEffect(node, data);
   }

   @Override
   protected Object visit(ASTSetShiftRightNode node, Object data) {
      return this.controlSideEffect(node, data);
   }

   @Override
   protected Object visit(ASTSetShiftRightUnsignedNode node, Object data) {
      return this.controlSideEffect(node, data);
   }

   @Override
   protected Object visit(ASTSetSubNode node, Object data) {
      return this.controlSideEffect(node, data);
   }

   @Override
   protected Object visit(ASTSetXorNode node, Object data) {
      return this.controlSideEffect(node, data);
   }

   @Override
   protected Object visit(ASTTryStatement node, Object data) {
      return data;
   }

   @Override
   protected Object visit(ASTWhileStatement node, Object data) {
      if (!this.features.supportsLoops()) {
         this.throwFeatureException(7, node);
      }

      return data;
   }

   @Override
   protected Object visitNode(JexlNode node, Object data) {
      return data;
   }
}
