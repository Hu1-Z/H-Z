package org.mozilla.javascript.optimizer;

import org.mozilla.javascript.Node;
import org.mozilla.javascript.ObjArray;
import org.mozilla.javascript.ast.ScriptNode;

class Optimizer {
   static final int NoType = 0;
   static final int NumberType = 1;
   static final int AnyType = 3;
   private boolean inDirectCallFunction;
   OptFunctionNode theFunction;
   private boolean parameterUsedInNumberContext;

   void optimize(ScriptNode scriptOrFn) {
      int functionCount = scriptOrFn.getFunctionCount();

      for (int i = 0; i != functionCount; i++) {
         OptFunctionNode f = OptFunctionNode.get(scriptOrFn, i);
         this.optimizeFunction(f);
      }
   }

   private void optimizeFunction(OptFunctionNode theFunction) {
      if (!theFunction.fnode.requiresActivation()) {
         this.inDirectCallFunction = theFunction.isTargetOfDirectCall();
         this.theFunction = theFunction;
         ObjArray statementsArray = new ObjArray();
         buildStatementList_r(theFunction.fnode, statementsArray);
         Node[] theStatementNodes = new Node[statementsArray.size()];
         statementsArray.toArray(theStatementNodes);
         Block.runFlowAnalyzes(theFunction, theStatementNodes);
         if (!theFunction.fnode.requiresActivation()) {
            this.parameterUsedInNumberContext = false;

            for (Node theStatementNode : theStatementNodes) {
               this.rewriteForNumberVariables(theStatementNode, 1);
            }

            theFunction.setParameterNumberContext(this.parameterUsedInNumberContext);
         }
      }
   }

   private void markDCPNumberContext(Node n) {
      if (this.inDirectCallFunction && n.getType() == 55) {
         int varIndex = this.theFunction.getVarIndex(n);
         if (this.theFunction.isParameter(varIndex)) {
            this.parameterUsedInNumberContext = true;
         }
      }
   }

   private boolean convertParameter(Node n) {
      if (this.inDirectCallFunction && n.getType() == 55) {
         int varIndex = this.theFunction.getVarIndex(n);
         if (this.theFunction.isParameter(varIndex)) {
            n.removeProp(8);
            return true;
         }
      }

      return false;
   }

   private int rewriteForNumberVariables(Node n, int desired) {
      switch (n.getType()) {
         case 9:
         case 10:
         case 11:
         case 18:
         case 19:
         case 22:
         case 23:
         case 24:
         case 25:
            Node lChildx = n.getFirstChild();
            Node rChildx = lChildx.getNext();
            int lType = this.rewriteForNumberVariables(lChildx, 1);
            int rTypex = this.rewriteForNumberVariables(rChildx, 1);
            this.markDCPNumberContext(lChildx);
            this.markDCPNumberContext(rChildx);
            if (lType == 1) {
               if (rTypex == 1) {
                  n.putIntProp(8, 0);
                  return 1;
               }

               if (!this.convertParameter(rChildx)) {
                  n.removeChild(rChildx);
                  n.addChildToBack(new Node(151, rChildx));
                  n.putIntProp(8, 0);
               }

               return 1;
            } else {
               if (rTypex == 1) {
                  if (!this.convertParameter(lChildx)) {
                     n.removeChild(lChildx);
                     n.addChildToFront(new Node(151, lChildx));
                     n.putIntProp(8, 0);
                  }

                  return 1;
               }

               if (!this.convertParameter(lChildx)) {
                  n.removeChild(lChildx);
                  n.addChildToFront(new Node(151, lChildx));
               }

               if (!this.convertParameter(rChildx)) {
                  n.removeChild(rChildx);
                  n.addChildToBack(new Node(151, rChildx));
               }

               n.putIntProp(8, 0);
               return 1;
            }
         case 14:
         case 15:
         case 16:
         case 17:
            Node lChildx = n.getFirstChild();
            Node rChildx = lChildx.getNext();
            int lType = this.rewriteForNumberVariables(lChildx, 1);
            int rTypex = this.rewriteForNumberVariables(rChildx, 1);
            this.markDCPNumberContext(lChildx);
            this.markDCPNumberContext(rChildx);
            if (this.convertParameter(lChildx)) {
               if (this.convertParameter(rChildx)) {
                  return 0;
               }

               if (rTypex == 1) {
                  n.putIntProp(8, 2);
               }
            } else if (this.convertParameter(rChildx)) {
               if (lType == 1) {
                  n.putIntProp(8, 1);
               }
            } else if (lType == 1) {
               if (rTypex == 1) {
                  n.putIntProp(8, 0);
               } else {
                  n.putIntProp(8, 1);
               }
            } else if (rTypex == 1) {
               n.putIntProp(8, 2);
            }

            return 0;
         case 21:
            Node lChildx = n.getFirstChild();
            Node rChildx = lChildx.getNext();
            int lType = this.rewriteForNumberVariables(lChildx, 1);
            int rTypex = this.rewriteForNumberVariables(rChildx, 1);
            if (this.convertParameter(lChildx)) {
               if (this.convertParameter(rChildx)) {
                  return 0;
               }

               if (rTypex == 1) {
                  n.putIntProp(8, 2);
               }
            } else if (this.convertParameter(rChildx)) {
               if (lType == 1) {
                  n.putIntProp(8, 1);
               }
            } else if (lType == 1) {
               if (rTypex == 1) {
                  n.putIntProp(8, 0);
                  return 1;
               }

               n.putIntProp(8, 1);
            } else if (rTypex == 1) {
               n.putIntProp(8, 2);
            }

            return 0;
         case 36:
            Node arrayBase = n.getFirstChild();
            Node arrayIndex = arrayBase.getNext();
            int baseType = this.rewriteForNumberVariables(arrayBase, 1);
            if (baseType == 1 && !this.convertParameter(arrayBase)) {
               n.removeChild(arrayBase);
               n.addChildToFront(new Node(150, arrayBase));
            }

            int indexType = this.rewriteForNumberVariables(arrayIndex, 1);
            if (indexType == 1 && !this.convertParameter(arrayIndex)) {
               n.putIntProp(8, 2);
            }

            return 0;
         case 37:
         case 141:
            Node arrayBase = n.getFirstChild();
            Node arrayIndex = arrayBase.getNext();
            Node rValue = arrayIndex.getNext();
            int baseType = this.rewriteForNumberVariables(arrayBase, 1);
            if (baseType == 1 && !this.convertParameter(arrayBase)) {
               n.removeChild(arrayBase);
               n.addChildToFront(new Node(150, arrayBase));
            }

            int indexType = this.rewriteForNumberVariables(arrayIndex, 1);
            if (indexType == 1 && !this.convertParameter(arrayIndex)) {
               n.putIntProp(8, 1);
            }

            int rValueType = this.rewriteForNumberVariables(rValue, 1);
            if (rValueType == 1 && !this.convertParameter(rValue)) {
               n.removeChild(rValue);
               n.addChildToBack(new Node(150, rValue));
            }

            return 0;
         case 38:
            Node childx = n.getFirstChild();
            this.rewriteAsObjectChildren(childx, childx.getFirstChild());
            childx = childx.getNext();
            OptFunctionNode target = (OptFunctionNode)n.getProp(9);
            if (target != null) {
               for (; childx != null; childx = childx.getNext()) {
                  int typex = this.rewriteForNumberVariables(childx, 1);
                  if (typex == 1) {
                     this.markDCPNumberContext(childx);
                  }
               }
            } else {
               this.rewriteAsObjectChildren(n, childx);
            }

            return 0;
         case 40:
            n.putIntProp(8, 0);
            return 1;
         case 55:
            int varIndexx = this.theFunction.getVarIndex(n);
            if (this.inDirectCallFunction && this.theFunction.isParameter(varIndexx) && desired == 1) {
               n.putIntProp(8, 0);
               return 1;
            } else {
               if (this.theFunction.isNumberVar(varIndexx)) {
                  n.putIntProp(8, 0);
                  return 1;
               }

               return 0;
            }
         case 56:
         case 157:
            Node lChild = n.getFirstChild();
            Node rChild = lChild.getNext();
            int rType = this.rewriteForNumberVariables(rChild, 1);
            int varIndex = this.theFunction.getVarIndex(n);
            if (this.inDirectCallFunction && this.theFunction.isParameter(varIndex)) {
               if (rType == 1) {
                  if (!this.convertParameter(rChild)) {
                     n.putIntProp(8, 0);
                     return 1;
                  }

                  this.markDCPNumberContext(rChild);
                  return 0;
               }

               return rType;
            } else {
               if (this.theFunction.isNumberVar(varIndex)) {
                  if (rType != 1) {
                     n.removeChild(rChild);
                     n.addChildToBack(new Node(151, rChild));
                  }

                  n.putIntProp(8, 0);
                  this.markDCPNumberContext(rChild);
                  return 1;
               }

               if (rType == 1 && !this.convertParameter(rChild)) {
                  n.removeChild(rChild);
                  n.addChildToBack(new Node(150, rChild));
               }

               return 0;
            }
         case 107:
         case 108:
            Node child = n.getFirstChild();
            int type = this.rewriteForNumberVariables(child, 1);
            if (child.getType() == 55) {
               if (type == 1 && !this.convertParameter(child)) {
                  n.putIntProp(8, 0);
                  this.markDCPNumberContext(child);
                  return 1;
               }

               return 0;
            } else {
               if (child.getType() != 36 && child.getType() != 33) {
                  return 0;
               }

               return type;
            }
         case 134:
            Node child = n.getFirstChild();
            int type = this.rewriteForNumberVariables(child, 1);
            if (type == 1) {
               n.putIntProp(8, 0);
            }

            return 0;
         default:
            this.rewriteAsObjectChildren(n, n.getFirstChild());
            return 0;
      }
   }

   private void rewriteAsObjectChildren(Node n, Node child) {
      while (child != null) {
         Node nextChild = child.getNext();
         int type = this.rewriteForNumberVariables(child, 0);
         if (type == 1 && !this.convertParameter(child)) {
            n.removeChild(child);
            Node nuChild = new Node(150, child);
            if (nextChild == null) {
               n.addChildToBack(nuChild);
            } else {
               n.addChildBefore(nuChild, nextChild);
            }
         }

         child = nextChild;
      }
   }

   private static void buildStatementList_r(Node node, ObjArray statements) {
      int type = node.getType();
      if (type != 130 && type != 142 && type != 133 && type != 110) {
         statements.add(node);
      } else {
         for (Node child = node.getFirstChild(); child != null; child = child.getNext()) {
            buildStatementList_r(child, statements);
         }
      }
   }
}
