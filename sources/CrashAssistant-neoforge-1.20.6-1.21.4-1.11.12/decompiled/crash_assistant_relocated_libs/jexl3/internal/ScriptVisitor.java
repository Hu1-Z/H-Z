package crash_assistant_relocated_libs.jexl3.internal;

import crash_assistant_relocated_libs.jexl3.JexlExpression;
import crash_assistant_relocated_libs.jexl3.JexlScript;
import crash_assistant_relocated_libs.jexl3.parser.ASTAddNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTAndNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTAnnotatedStatement;
import crash_assistant_relocated_libs.jexl3.parser.ASTAnnotation;
import crash_assistant_relocated_libs.jexl3.parser.ASTArguments;
import crash_assistant_relocated_libs.jexl3.parser.ASTArrayAccess;
import crash_assistant_relocated_libs.jexl3.parser.ASTArrayLiteral;
import crash_assistant_relocated_libs.jexl3.parser.ASTAssignment;
import crash_assistant_relocated_libs.jexl3.parser.ASTBitwiseAndNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTBitwiseComplNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTBitwiseOrNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTBitwiseXorNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTBlock;
import crash_assistant_relocated_libs.jexl3.parser.ASTBreak;
import crash_assistant_relocated_libs.jexl3.parser.ASTCaseExpression;
import crash_assistant_relocated_libs.jexl3.parser.ASTCaseStatement;
import crash_assistant_relocated_libs.jexl3.parser.ASTConstructorNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTContinue;
import crash_assistant_relocated_libs.jexl3.parser.ASTDecrementGetNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTDefineVars;
import crash_assistant_relocated_libs.jexl3.parser.ASTDivNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTDoWhileStatement;
import crash_assistant_relocated_libs.jexl3.parser.ASTEQNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTEQSNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTERNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTEWNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTEmptyFunction;
import crash_assistant_relocated_libs.jexl3.parser.ASTExtendedLiteral;
import crash_assistant_relocated_libs.jexl3.parser.ASTFalseNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTForeachStatement;
import crash_assistant_relocated_libs.jexl3.parser.ASTFunctionNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTGENode;
import crash_assistant_relocated_libs.jexl3.parser.ASTGTNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTGetDecrementNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTGetIncrementNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTIdentifier;
import crash_assistant_relocated_libs.jexl3.parser.ASTIdentifierAccess;
import crash_assistant_relocated_libs.jexl3.parser.ASTIfStatement;
import crash_assistant_relocated_libs.jexl3.parser.ASTIncrementGetNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTInstanceOf;
import crash_assistant_relocated_libs.jexl3.parser.ASTJexlScript;
import crash_assistant_relocated_libs.jexl3.parser.ASTJxltLiteral;
import crash_assistant_relocated_libs.jexl3.parser.ASTLENode;
import crash_assistant_relocated_libs.jexl3.parser.ASTLTNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTMapEntry;
import crash_assistant_relocated_libs.jexl3.parser.ASTMapLiteral;
import crash_assistant_relocated_libs.jexl3.parser.ASTMethodNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTModNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTMulNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTNENode;
import crash_assistant_relocated_libs.jexl3.parser.ASTNESNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTNEWNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTNRNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTNSWNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTNotInstanceOf;
import crash_assistant_relocated_libs.jexl3.parser.ASTNotNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTNullLiteral;
import crash_assistant_relocated_libs.jexl3.parser.ASTNullpNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTNumberLiteral;
import crash_assistant_relocated_libs.jexl3.parser.ASTOrNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTQualifiedIdentifier;
import crash_assistant_relocated_libs.jexl3.parser.ASTRangeNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTReference;
import crash_assistant_relocated_libs.jexl3.parser.ASTReferenceExpression;
import crash_assistant_relocated_libs.jexl3.parser.ASTRegexLiteral;
import crash_assistant_relocated_libs.jexl3.parser.ASTReturnStatement;
import crash_assistant_relocated_libs.jexl3.parser.ASTSWNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTSetAddNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTSetAndNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTSetDivNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTSetLiteral;
import crash_assistant_relocated_libs.jexl3.parser.ASTSetModNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTSetMultNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTSetOrNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTSetShiftLeftNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTSetShiftRightNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTSetShiftRightUnsignedNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTSetSubNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTSetXorNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTShiftLeftNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTShiftRightNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTShiftRightUnsignedNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTSizeFunction;
import crash_assistant_relocated_libs.jexl3.parser.ASTStringLiteral;
import crash_assistant_relocated_libs.jexl3.parser.ASTSubNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTSwitchExpression;
import crash_assistant_relocated_libs.jexl3.parser.ASTSwitchStatement;
import crash_assistant_relocated_libs.jexl3.parser.ASTTernaryNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTThrowStatement;
import crash_assistant_relocated_libs.jexl3.parser.ASTTrueNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTTryResources;
import crash_assistant_relocated_libs.jexl3.parser.ASTTryStatement;
import crash_assistant_relocated_libs.jexl3.parser.ASTUnaryMinusNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTUnaryPlusNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTVar;
import crash_assistant_relocated_libs.jexl3.parser.ASTWhileStatement;
import crash_assistant_relocated_libs.jexl3.parser.JexlNode;
import crash_assistant_relocated_libs.jexl3.parser.ParserVisitor;

public class ScriptVisitor extends ParserVisitor {
   @Override
   protected Object visit(ASTAddNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTAndNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTAnnotatedStatement node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTAnnotation node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTArguments node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTArrayAccess node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTArrayLiteral node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTAssignment node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTBitwiseAndNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTBitwiseComplNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTBitwiseOrNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTBitwiseXorNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTBlock node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTBreak node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTConstructorNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTSwitchStatement node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTCaseStatement node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTSwitchExpression node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTCaseExpression node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTContinue node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTDecrementGetNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTDefineVars node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTDivNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTDoWhileStatement node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTEmptyFunction node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTEQNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTEQSNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTERNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTEWNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTExtendedLiteral node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTFalseNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTForeachStatement node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTFunctionNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTGENode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTGetDecrementNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTGetIncrementNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTGTNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTIdentifier node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTIdentifierAccess node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTIfStatement node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTIncrementGetNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTInstanceOf node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTJexlScript node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTJxltLiteral node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTLENode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTLTNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTMapEntry node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTMapLiteral node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTMethodNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTModNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTMulNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTNENode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTNESNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTNEWNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTNotInstanceOf node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTNotNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTNRNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTNSWNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTNullLiteral node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTNullpNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTNumberLiteral node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTOrNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTQualifiedIdentifier node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTRangeNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTReference node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTReferenceExpression node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTRegexLiteral node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTReturnStatement node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTSetAddNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTSetAndNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTSetDivNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTSetLiteral node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTSetModNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTSetMultNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTSetOrNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTSetShiftLeftNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTSetShiftRightNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTSetShiftRightUnsignedNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTSetSubNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTSetXorNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTShiftLeftNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTShiftRightNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTShiftRightUnsignedNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTSizeFunction node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTStringLiteral node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTSubNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTSWNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTTernaryNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTThrowStatement node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTTrueNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTTryResources node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTTryStatement node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTUnaryMinusNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTUnaryPlusNode node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTVar node, Object data) {
      return this.visitNode(node, data);
   }

   @Override
   protected Object visit(ASTWhileStatement node, Object data) {
      return this.visitNode(node, data);
   }

   public Object visitExpression(JexlExpression jscript, Object data) {
      return jscript instanceof Script ? ((Script)jscript).getScript().jjtAccept(this, data) : null;
   }

   protected Object visitNode(JexlNode node, Object data) {
      return node.childrenAccept(this, data);
   }

   public Object visitScript(JexlScript jscript, Object data) {
      return jscript instanceof Script ? ((Script)jscript).getScript().jjtAccept(this, data) : null;
   }
}
