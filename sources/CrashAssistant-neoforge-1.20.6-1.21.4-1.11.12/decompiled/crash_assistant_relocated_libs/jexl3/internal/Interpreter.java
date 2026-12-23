package crash_assistant_relocated_libs.jexl3.internal;

import crash_assistant_relocated_libs.jexl3.JexlArithmetic;
import crash_assistant_relocated_libs.jexl3.JexlContext;
import crash_assistant_relocated_libs.jexl3.JexlEngine;
import crash_assistant_relocated_libs.jexl3.JexlException;
import crash_assistant_relocated_libs.jexl3.JexlOperator;
import crash_assistant_relocated_libs.jexl3.JexlOptions;
import crash_assistant_relocated_libs.jexl3.JexlScript;
import crash_assistant_relocated_libs.jexl3.JxltEngine;
import crash_assistant_relocated_libs.jexl3.introspection.JexlMethod;
import crash_assistant_relocated_libs.jexl3.introspection.JexlPropertyGet;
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
import crash_assistant_relocated_libs.jexl3.parser.ASTIdentifierAccessJxlt;
import crash_assistant_relocated_libs.jexl3.parser.ASTIfStatement;
import crash_assistant_relocated_libs.jexl3.parser.ASTIncrementGetNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTInstanceOf;
import crash_assistant_relocated_libs.jexl3.parser.ASTJexlLambda;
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
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class Interpreter extends InterpreterBase {
   protected static final ThreadLocal<Interpreter> INTER = new ThreadLocal<>();
   protected int fp;
   protected final Frame frame;
   protected LexicalFrame block;

   protected Interpreter(Engine engine, JexlOptions opts, JexlContext aContext, Frame eFrame) {
      super(engine, opts, aContext);
      this.frame = eFrame;
   }

   protected Interpreter(Interpreter ii, JexlArithmetic jexla) {
      super(ii, jexla);
      this.frame = ii.frame;
      this.block = ii.block != null ? new LexicalFrame(ii.block) : null;
   }

   protected Object call(JexlNode node, Object target, Object funcNode, ASTArguments argNode) {
      this.cancelCheck(node);
      Object[] argv = this.visit(argNode, null);
      boolean cacheable = this.cache;
      boolean isavar = false;
      Object functor = funcNode;
      String methodName;
      if (functor instanceof ASTIdentifier) {
         ASTIdentifier methodIdentifier = (ASTIdentifier)functor;
         int symbol = methodIdentifier.getSymbol();
         methodName = methodIdentifier.getName();
         functor = null;
         if (target == this.context) {
            if (this.frame != null && this.frame.has(symbol)) {
               functor = this.frame.get(symbol);
               isavar = functor != null;
            } else if (this.context.has(methodName)) {
               functor = this.context.get(methodName);
               isavar = functor != null;
            }

            cacheable &= !isavar;
         }
      } else if (functor instanceof ASTIdentifierAccess) {
         methodName = ((ASTIdentifierAccess)functor).getName();
         functor = null;
         cacheable = true;
      } else {
         if (functor == null) {
            if (!node.isSafeLhs(this.isSafe())) {
               return this.unsolvableMethod(node, "?(...)");
            }

            return null;
         }

         methodName = null;
         cacheable = false;
      }

      InterpreterBase.CallDispatcher call = new InterpreterBase.CallDispatcher(node, cacheable);

      try {
         Object eval = call.tryEval(target, methodName, argv);
         if (JexlEngine.TRY_FAILED != eval) {
            return eval;
         }

         boolean functorp = false;
         boolean narrow = false;

         while (true) {
            call.narrow = narrow;
            if (functor == null || functorp) {
               if (call.isTargetMethod(target, methodName, argv)) {
                  return call.eval(methodName);
               }

               if (target == this.context) {
                  Object namespace = this.resolveNamespace(null, node);
                  if (namespace != null && namespace != this.context && call.isTargetMethod(namespace, methodName, argv)) {
                     return call.eval(methodName);
                  }

                  if (call.isArithmeticMethod(methodName, argv)) {
                     return call.eval(methodName);
                  }
               } else {
                  Object[] pargv = this.functionArguments(target, narrow, argv);
                  if (call.isContextMethod(methodName, pargv)) {
                     return call.eval(methodName);
                  }

                  if (call.isArithmeticMethod(methodName, pargv)) {
                     return call.eval(methodName);
                  }

                  if (!narrow) {
                     JexlPropertyGet get = this.uberspect.getPropertyGet(target, methodName);
                     if (get != null) {
                        functor = get.tryInvoke(target, methodName);
                        functorp = functor != null;
                     }
                  }
               }
            }

            if (functor != null) {
               if (functor instanceof JexlScript) {
                  return ((JexlScript)functor).execute(this.context, argv);
               }

               if (functor instanceof JexlMethod) {
                  return ((JexlMethod)functor).invoke(target, argv);
               }

               String mCALL = "call";
               if (call.isTargetMethod(functor, "call", argv)) {
                  return call.eval("call");
               }

               if (isavar) {
                  if (call.isContextMethod(methodName, argv)) {
                     return call.eval(methodName);
                  }

                  if (call.isArithmeticMethod(methodName, argv)) {
                     return call.eval(methodName);
                  }
               }

               Object[] pargv = this.functionArguments(functor, narrow, argv);
               if (call.isContextMethod("call", pargv)) {
                  return call.eval("call");
               }

               if (call.isArithmeticMethod("call", pargv)) {
                  return call.eval("call");
               }
            }

            if (narrow || !this.arithmetic.narrowArguments(argv)) {
               break;
            }

            narrow = true;
         }
      } catch (JexlException.TryFailed xany) {
         throw this.invocationException(node, methodName, xany);
      } catch (JexlException xthru) {
         if (xthru.getInfo() != null) {
            throw xthru;
         }
      } catch (Exception xany) {
         throw this.invocationException(node, methodName, xany);
      }

      return node.isSafeLhs(this.isSafe()) ? null : this.unsolvableMethod(node, methodName, argv);
   }

   private Object evalCatch(ASTReference catchVar, JexlNode catchBody, JexlException caught, Object data) {
      ASTIdentifier catchVariable = (ASTIdentifier)catchVar.jjtGetChild(0);
      int symbol = catchVariable.getSymbol();
      boolean lexical = catchVariable.isLexical() || this.options.isLexical();
      if (lexical) {
         LexicalFrame locals = new LexicalFrame(this.frame, this.block);
         boolean trySymbol = symbol >= 0 && catchVariable instanceof ASTVar;
         if (trySymbol && !this.defineVariable((ASTVar)catchVariable, locals)) {
            return this.redefinedVariable(catchVar.jjtGetParent(), catchVariable.getName());
         }

         this.block = locals;
      }

      if (symbol < 0) {
         this.setContextVariable(catchVar.jjtGetParent(), catchVariable.getName(), caught);
      } else {
         Throwable cause = caught.getCause();
         this.frame.set(symbol, cause == null ? caught : cause);
      }

      try {
         return catchBody.jjtAccept(this, data);
      } finally {
         if (lexical) {
            this.block = this.block.pop();
         }
      }
   }

   @Override
   protected Object visit(ASTJxltLiteral node, Object data) {
      return this.evalJxltHandle(node);
   }

   private Object evalIdentifier(ASTIdentifierAccess node) {
      if (!(node instanceof ASTIdentifierAccessJxlt)) {
         return node.getIdentifier();
      }

      ASTIdentifierAccessJxlt jxltNode = (ASTIdentifierAccessJxlt)node;
      Throwable cause = null;

      try {
         Object name = this.evalJxltHandle(jxltNode);
         if (name != null) {
            return name;
         }
      } catch (JxltEngine.Exception xjxlt) {
         cause = xjxlt;
      }

      return node.isSafe() ? null : this.unsolvableProperty(jxltNode, jxltNode.getExpressionSource(), true, cause);
   }

   private <NODE extends JexlNode & JexlNode.JxltHandle> Object evalJxltHandle(NODE node) {
      JxltEngine.Expression expr = node.getExpression();
      if (expr instanceof TemplateEngine.TemplateExpression) {
         Object eval = ((TemplateEngine.TemplateExpression)expr).evaluate(this.context, this.frame, this.options);
         if (eval != null) {
            String inter = eval.toString();
            if (this.options.isStrictInterpolation()) {
               return inter;
            }

            Integer id = JexlArithmetic.parseIdentifier(inter);
            return id != null ? id : eval;
         }
      }

      return null;
   }

   protected Object executeAssign(JexlNode node, JexlOperator assignop, Object data) {
      this.cancelCheck(node);
      JexlNode left = node.jjtGetChild(0);
      Object object = null;
      ASTIdentifier variable;
      int symbol;
      if (left instanceof ASTIdentifier) {
         variable = (ASTIdentifier)left;
         symbol = variable.getSymbol();
         if (symbol >= 0) {
            if (variable.isLexical() || this.options.isLexical()) {
               if (variable instanceof ASTVar) {
                  if (!this.defineVariable((ASTVar)variable, this.block)) {
                     return this.redefinedVariable(variable, variable.getName());
                  }
               } else if (variable.isShaded() && (variable.isLexical() || this.options.isLexicalShade())) {
                  return this.undefinedVariable(variable, variable.getName());
               }
            }

            if (variable.isCaptured() && this.options.isConstCapture()) {
               return this.constVariable(variable, variable.getName());
            }
         }
      } else {
         variable = null;
         symbol = -1;
      }

      boolean antish = this.options.isAntish();
      int last = left.jjtGetNumChildren() - 1;
      Object right = node.jjtGetNumChildren() < 2 ? null : node.jjtGetChild(1).jjtAccept(this, data);
      Object actual = right;
      if (variable != null) {
         if (symbol >= 0) {
            if (last < 0) {
               if (assignop == null) {
                  if (right instanceof Closure) {
                     Closure closure = (Closure)right;
                     closure.captureSelfIfRecursive(this.frame, symbol);
                  }

                  this.frame.set(symbol, right);
               } else {
                  Object self = this.getVariable(this.frame, this.block, variable);
                  Consumer<Object> f = r -> this.frame.set(symbol, r);
                  actual = this.operators.tryAssignOverload(node, assignop, f, self, right);
               }

               return actual;
            }

            object = this.getVariable(this.frame, this.block, variable);
            antish = false;
         } else {
            String name = variable.getName();
            if (last < 0) {
               if (assignop == null) {
                  this.setContextVariable(node, name, right);
               } else {
                  Object self = this.context.get(name);
                  Consumer<Object> f = r -> this.setContextVariable(node, name, r);
                  actual = this.operators.tryAssignOverload(node, assignop, f, self, right);
               }

               return actual;
            }

            object = this.context.get(name);
            if (object != null) {
               antish = false;
            }
         }
      } else if (!(left instanceof ASTReference)) {
         throw new JexlException(left, "illegal assignment form 0");
      }

      JexlNode objectNode = null;
      StringBuilder ant = null;
      int v = 1;

      label175:
      for (int c = symbol >= 0 ? 1 : 0; c < last; c++) {
         objectNode = left.jjtGetChild(c);
         object = objectNode.jjtAccept(this, object);
         if (object != null) {
            antish = false;
         } else {
            if (!antish) {
               throw new JexlException(objectNode, "illegal assignment form");
            }

            if (ant == null) {
               JexlNode first = left.jjtGetChild(0);
               ASTIdentifier firstId = first instanceof ASTIdentifier ? (ASTIdentifier)first : null;
               if (firstId == null || firstId.getSymbol() >= 0) {
                  antish = false;
                  break;
               }

               ant = new StringBuilder(firstId.getName());
            }

            while (v <= c) {
               JexlNode child = left.jjtGetChild(v);
               ASTIdentifierAccess aid = child instanceof ASTIdentifierAccess ? (ASTIdentifierAccess)child : null;
               if (aid == null || aid.isSafe() || aid.isExpression()) {
                  antish = false;
                  break label175;
               }

               ant.append('.');
               ant.append(aid.getName());
               v++;
            }

            object = this.context.get(ant.toString());
         }
      }

      JexlNode propertyNode = left.jjtGetChild(last);
      ASTIdentifierAccess propertyId = propertyNode instanceof ASTIdentifierAccess ? (ASTIdentifierAccess)propertyNode : null;
      Object property;
      if (propertyId != null) {
         if (antish && ant != null && object == null && !propertyId.isSafe() && !propertyId.isExpression()) {
            ant.append('.');
            ant.append(propertyId.getName());
            String name = ant.toString();
            if (assignop == null) {
               this.setContextVariable(propertyNode, name, right);
            } else {
               Object self = this.context.get(ant.toString());
               JexlNode pnode = propertyNode;
               Consumer<Object> assign = r -> this.setContextVariable(pnode, name, r);
               actual = this.operators.tryAssignOverload(node, assignop, assign, self, right);
            }

            return actual;
         }

         property = this.evalIdentifier(propertyId);
      } else {
         if (!(propertyNode instanceof ASTArrayAccess)) {
            throw new JexlException(objectNode, "illegal assignment form");
         }

         int numChildren = propertyNode.jjtGetNumChildren() - 1;

         for (int i = 0; i < numChildren; i++) {
            JexlNode nindex = propertyNode.jjtGetChild(i);
            Object index = nindex.jjtAccept(this, null);
            object = this.getAttribute(object, index, nindex);
         }

         propertyNode = propertyNode.jjtGetChild(numChildren);
         property = propertyNode.jjtAccept(this, null);
      }

      if (object == null) {
         return this.unsolvableProperty(objectNode, "<null>.<?>", true, null);
      }

      if (assignop == null) {
         this.setAttribute(object, property, right, propertyNode);
      } else {
         Object self = this.getAttribute(object, property, propertyNode);
         Object o = object;
         JexlNode n = propertyNode;
         Consumer<Object> assign = r -> this.setAttribute(o, property, r, n);
         actual = this.operators.tryAssignOverload(node, assignop, assign, self, right);
      }

      return actual;
   }

   private Object forIterator(ASTForeachStatement node, Object data) {
      Object result = null;
      ASTReference loopReference = (ASTReference)node.jjtGetChild(0);
      ASTIdentifier loopVariable = (ASTIdentifier)loopReference.jjtGetChild(0);
      int symbol = loopVariable.getSymbol();
      boolean lexical = loopVariable.isLexical() || this.options.isLexical();
      LexicalFrame locals = lexical ? new LexicalFrame(this.frame, this.block) : null;
      boolean loopSymbol = symbol >= 0 && loopVariable instanceof ASTVar;
      if (lexical) {
         if (loopSymbol && !this.defineVariable((ASTVar)loopVariable, locals)) {
            return this.redefinedVariable(node, loopVariable.getName());
         }

         this.block = locals;
      }

      Object forEach = null;

      try {
         Object iterableValue = node.jjtGetChild(1).jjtAccept(this, data);
         if (iterableValue == null) {
            return null;
         }

         int numChildren = node.jjtGetNumChildren();
         JexlNode statement = numChildren >= 3 ? node.jjtGetChild(numChildren - 1) : null;
         forEach = this.operators.tryOverload(node, JexlOperator.FOR_EACH, iterableValue);
         Iterator<?> itemsIterator = forEach instanceof Iterator ? (Iterator)forEach : this.uberspect.getIterator(iterableValue);
         if (itemsIterator == null) {
            return null;
         }

         int cnt = 0;

         while (itemsIterator.hasNext()) {
            this.cancelCheck(node);
            if (lexical && cnt++ > 0) {
               this.block.pop();
               if (loopSymbol && !this.defineVariable((ASTVar)loopVariable, locals)) {
                  return this.redefinedVariable(node, loopVariable.getName());
               }
            }

            Object value = itemsIterator.next();
            if (symbol < 0) {
               this.setContextVariable(node, loopVariable.getName(), value);
            } else {
               this.frame.set(symbol, value);
            }

            if (statement != null) {
               try {
                  result = statement.jjtAccept(this, data);
               } catch (JexlException.Break stmtBreak) {
                  break;
               } catch (JexlException.Continue var23) {
               }
            }
         }
      } finally {
         this.closeIfSupported(forEach);
         if (lexical) {
            this.block = this.block.pop();
         }
      }

      return result;
   }

   private Object forLoop(ASTForeachStatement node, Object data) {
      Object result = null;
      int form = node.getLoopForm();
      int nc;
      LexicalFrame locals;
      if ((form & 1) != 0) {
         nc = 1;
         JexlNode init = node.jjtGetChild(0);
         ASTVar loopVariable = null;
         if (init instanceof ASTAssignment) {
            JexlNode child = init.jjtGetChild(0);
            if (child instanceof ASTVar) {
               loopVariable = (ASTVar)child;
            }
         } else if (init instanceof ASTVar) {
            loopVariable = (ASTVar)init;
         }

         if (loopVariable == null) {
            locals = null;
         } else {
            boolean lexical = loopVariable.isLexical() || this.options.isLexical();
            locals = lexical ? new LexicalFrame(this.frame, this.block) : null;
            if (locals != null) {
               this.block = locals;
            }
         }

         init.jjtAccept(this, data);

         for (JexlNode moreAssignment = node.jjtGetChild(nc); moreAssignment instanceof ASTAssignment; moreAssignment = node.jjtGetChild(++nc)) {
            moreAssignment.jjtAccept(this, data);
         }
      } else {
         locals = null;
         nc = 0;
      }

      try {
         JexlNode predicate = (form & 2) != 0 ? node.jjtGetChild(nc++) : null;
         JexlNode step = (form & 4) != 0 ? node.jjtGetChild(nc++) : null;
         JexlNode statement = (form & 8) != 0 ? node.jjtGetChild(nc) : null;

         while (predicate == null || this.testPredicate(predicate, predicate.jjtAccept(this, data))) {
            this.cancelCheck(node);
            if (statement != null) {
               try {
                  result = statement.jjtAccept(this, data);
               } catch (JexlException.Break stmtBreak) {
                  break;
               } catch (JexlException.Continue var16) {
               }
            }

            if (step != null) {
               step.jjtAccept(this, data);
            }
         }
      } finally {
         if (locals != null) {
            this.block = this.block.pop();
         }
      }

      return result;
   }

   public Object interpret(JexlNode node) {
      JexlContext.ThreadLocal tcontext = null;
      JexlEngine tjexl = null;
      Interpreter tinter = null;

      try {
         tinter = this.putThreadInterpreter(this);
         if (tinter != null) {
            this.fp = tinter.fp + 1;
         }

         if (this.context instanceof JexlContext.ThreadLocal) {
            tcontext = this.jexl.putThreadLocal((JexlContext.ThreadLocal)this.context);
         }

         tjexl = this.jexl.putThreadEngine(this.jexl);
         if (this.fp > this.jexl.stackOverflow) {
            throw new JexlException.StackOverflow(node.jexlInfo(), "jexl (" + this.jexl.stackOverflow + ")", null);
         }

         this.cancelCheck(node);
         return this.arithmetic.controlReturn(node.jjtAccept(this, null));
      } catch (StackOverflowError xstack) {
         JexlException xjexl = new JexlException.StackOverflow(node.jexlInfo(), "jvm", xstack);
         if (!this.isSilent()) {
            throw xjexl.clean();
         }

         if (this.logger.isWarnEnabled()) {
            this.logger.warn(xjexl.getMessage(), xjexl.getCause());
         }
      } catch (JexlException.Return xreturn) {
         return xreturn.getValue();
      } catch (JexlException.Cancel xcancel) {
         this.cancelled.weakCompareAndSet(false, Thread.interrupted());
         if (this.isCancellable()) {
            throw xcancel.clean();
         }
      } catch (JexlException xjexl) {
         if (!this.isSilent()) {
            throw xjexl.clean();
         }

         if (this.logger.isWarnEnabled()) {
            this.logger.warn(xjexl.getMessage(), xjexl.getCause());
         }
      } finally {
         if (this.fp == 0) {
            synchronized (this) {
               if (this.functors != null) {
                  for (Object functor : this.functors.values()) {
                     this.closeIfSupported(functor);
                  }

                  this.functors.clear();
                  this.functors = null;
               }
            }
         }

         this.jexl.putThreadEngine(tjexl);
         if (this.context instanceof JexlContext.ThreadLocal) {
            this.jexl.putThreadLocal(tcontext);
         }

         if (tinter != null) {
            this.fp = tinter.fp - 1;
         }

         this.putThreadInterpreter(tinter);
      }

      return null;
   }

   private boolean isInstance(Object object, Object clazz) {
      if (object != null && clazz != null) {
         Class<?> c = clazz instanceof Class ? (Class)clazz : this.uberspect.getClassByName(this.resolveClassName(clazz.toString()));
         return c != null && c.isInstance(object);
      } else {
         return false;
      }
   }

   protected Object processAnnotation(ASTAnnotatedStatement stmt, int index, Object data) {
      int last = stmt.jjtGetNumChildren() - 1;
      if (index == last) {
         JexlNode cblock = stmt.jjtGetChild(last);
         JexlArithmetic jexla = this.arithmetic.options(this.context);
         if (jexla == this.arithmetic) {
            return cblock.jjtAccept(this, data);
         }

         if (!this.arithmetic.getClass().equals(jexla.getClass()) && this.logger.isWarnEnabled()) {
            this.logger.warn("expected arithmetic to be " + this.arithmetic.getClass().getSimpleName() + ", got " + jexla.getClass().getSimpleName());
         }

         Interpreter ii = new Interpreter(this, jexla);
         Object r = cblock.jjtAccept(ii, data);
         if (ii.isCancelled()) {
            this.cancel();
         }

         return r;
      } else {
         Interpreter.AnnotatedCall jstmt = new Interpreter.AnnotatedCall(stmt, index + 1, data);
         ASTAnnotation anode = (ASTAnnotation)stmt.jjtGetChild(index);
         String aname = anode.getName();
         Object[] argv = anode.jjtGetNumChildren() > 0 ? this.visit((ASTArguments)anode.jjtGetChild(0), null) : null;

         Object result;
         try {
            result = this.processAnnotation(aname, argv, jstmt);
            if (!jstmt.isProcessed()) {
               return this.annotationError(anode, aname, null);
            }
         } catch (JexlException xany) {
            throw xany;
         } catch (Exception xany) {
            return this.annotationError(anode, aname, xany);
         }

         if (result instanceof JexlException) {
            throw (JexlException)result;
         } else {
            return result;
         }
      }
   }

   protected Object processAnnotation(String annotation, Object[] args, Callable<Object> stmt) throws Exception {
      return this.context instanceof JexlContext.AnnotationProcessor
         ? ((JexlContext.AnnotationProcessor)this.context).processAnnotation(annotation, args, stmt)
         : stmt.call();
   }

   protected Interpreter putThreadInterpreter(Interpreter inter) {
      Interpreter pinter = INTER.get();
      INTER.set(inter);
      return pinter;
   }

   private String resolveClassName(String name) {
      String fqcn = this.fqcnSolver.resolveClassName(name);
      if (fqcn != null) {
         return fqcn;
      }

      if (this.context instanceof JexlContext.ClassNameResolver) {
         JexlContext.ClassNameResolver resolver = (JexlContext.ClassNameResolver)this.context;
         fqcn = resolver.resolveClassName(name);
         if (fqcn != null) {
            return fqcn;
         }
      }

      return name;
   }

   protected Object runClosure(Closure closure) {
      ASTJexlScript script = closure.getScript();
      int numChildren = script.jjtGetNumChildren();
      if (numChildren == 0) {
         return null;
      }

      this.block = new LexicalFrame(this.frame, this.block).defineArgs();

      try {
         JexlNode body = script instanceof ASTJexlLambda ? script.jjtGetChild(numChildren - 1) : script;
         return this.interpret(body);
      } finally {
         this.block = this.block.pop();
      }
   }

   private boolean testPredicate(JexlNode node, Object condition) {
      Object predicate = this.operators.tryOverload(node, JexlOperator.CONDITION, condition);
      return this.arithmetic.testPredicate(predicate != JexlEngine.TRY_FAILED ? predicate : condition);
   }

   @Override
   protected Object visit(ASTAddNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.ADD, left, right);
         return result != JexlEngine.TRY_FAILED ? result : this.arithmetic.add(left, right);
      } catch (ArithmeticException xrt) {
         throw new JexlException(this.findNullOperand(node, left, right), "+ error", xrt);
      }
   }

   private Object shortCircuit(boolean check, JexlNode node, Object data) {
      int last = node.jjtGetNumChildren();
      Object argument = null;
      boolean result = false;

      for (int c = 0; c < last; c++) {
         argument = node.jjtGetChild(c).jjtAccept(this, data);

         try {
            result = this.arithmetic.toBoolean(argument);
            if (result == check) {
               break;
            }
         } catch (ArithmeticException xrt) {
            throw new JexlException(node.jjtGetChild(0), "boolean coercion error", xrt);
         }
      }

      return this.options.isBooleanLogical() ? result : argument;
   }

   @Override
   protected Object visit(ASTAndNode node, Object data) {
      return this.shortCircuit(false, node, data);
   }

   @Override
   protected Object visit(ASTOrNode node, Object data) {
      return this.shortCircuit(true, node, data);
   }

   @Override
   protected Object visit(ASTAnnotatedStatement node, Object data) {
      return this.processAnnotation(node, 0, data);
   }

   @Override
   protected Object visit(ASTAnnotation node, Object data) {
      throw new UnsupportedOperationException(ASTAnnotation.class.getName() + ": Not supported.");
   }

   protected Object[] visit(ASTArguments node, Object data) {
      int argc = node.jjtGetNumChildren();
      Object[] argv = new Object[argc];

      for (int i = 0; i < argc; i++) {
         argv[i] = node.jjtGetChild(i).jjtAccept(this, data);
      }

      return argv;
   }

   @Override
   protected Object visit(ASTArrayAccess node, Object data) {
      Object object = data;
      int numChildren = node.jjtGetNumChildren();

      for (int i = 0; i < numChildren; i++) {
         JexlNode nindex = node.jjtGetChild(i);
         if (object == null) {
            return node.isSafeChild(i) ? null : this.unsolvableProperty(nindex, this.stringifyProperty(nindex), false, null);
         }

         Object index = nindex.jjtAccept(this, null);
         this.cancelCheck(node);
         object = this.getAttribute(object, index, nindex);
      }

      return object;
   }

   @Override
   protected Object visit(ASTArrayLiteral node, Object data) {
      int childCount = node.jjtGetNumChildren();
      JexlArithmetic.ArrayBuilder ab = this.arithmetic.arrayBuilder(childCount, node.isExtended());
      boolean extended = false;

      for (int i = 0; i < childCount; i++) {
         this.cancelCheck(node);
         JexlNode child = node.jjtGetChild(i);
         if (child instanceof ASTExtendedLiteral) {
            extended = true;
         } else {
            Object entry = node.jjtGetChild(i).jjtAccept(this, data);
            ab.add(entry);
         }
      }

      return ab.create(extended);
   }

   @Override
   protected Object visit(ASTAssignment node, Object data) {
      return this.executeAssign(node, null, data);
   }

   @Override
   protected Object visit(ASTBitwiseAndNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.AND, left, right);
         return result != JexlEngine.TRY_FAILED ? result : this.arithmetic.and(left, right);
      } catch (ArithmeticException xrt) {
         throw new JexlException(this.findNullOperand(node, left, right), "& error", xrt);
      }
   }

   @Override
   protected Object visit(ASTBitwiseComplNode node, Object data) {
      Object arg = node.jjtGetChild(0).jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.COMPLEMENT, arg);
         return result != JexlEngine.TRY_FAILED ? result : this.arithmetic.complement(arg);
      } catch (ArithmeticException xrt) {
         throw new JexlException(node, "~ error", xrt);
      }
   }

   @Override
   protected Object visit(ASTBitwiseOrNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.OR, left, right);
         return result != JexlEngine.TRY_FAILED ? result : this.arithmetic.or(left, right);
      } catch (ArithmeticException xrt) {
         throw new JexlException(this.findNullOperand(node, left, right), "| error", xrt);
      }
   }

   @Override
   protected Object visit(ASTBitwiseXorNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.XOR, left, right);
         return result != JexlEngine.TRY_FAILED ? result : this.arithmetic.xor(left, right);
      } catch (ArithmeticException xrt) {
         throw new JexlException(this.findNullOperand(node, left, right), "^ error", xrt);
      }
   }

   @Override
   protected Object visit(ASTBlock node, Object data) {
      int cnt = node.getSymbolCount();
      if (cnt <= 0) {
         return this.visitBlock(node, data);
      }

      try {
         this.block = new LexicalFrame(this.frame, this.block);
         return this.visitBlock(node, data);
      } finally {
         this.block = this.block.pop();
      }
   }

   @Override
   protected Object visit(ASTBreak node, Object data) {
      throw new JexlException.Break(node);
   }

   @Override
   protected Object visit(ASTConstructorNode node, Object data) {
      if (this.isCancelled()) {
         throw new JexlException.Cancel(node);
      }

      Object target = node.jjtGetChild(0).jjtAccept(this, data);
      int argc = node.jjtGetNumChildren() - 1;
      Object[] argv = new Object[argc];

      for (int i = 0; i < argc; i++) {
         argv[i] = node.jjtGetChild(i + 1).jjtAccept(this, data);
      }

      try {
         boolean cacheable = this.cache;
         if (cacheable) {
            Object cached = node.jjtGetValue();
            if (cached instanceof InterpreterBase.Funcall) {
               Object eval = ((InterpreterBase.Funcall)cached).tryInvoke(this, null, target, argv);
               if (JexlEngine.TRY_FAILED != eval) {
                  return eval;
               }
            }
         }

         boolean narrow = false;
         InterpreterBase.Funcall funcall = null;

         JexlMethod ctor;
         while (true) {
            ctor = this.uberspect.getConstructor(target, argv);
            if (ctor != null) {
               if (cacheable && ctor.isCacheable()) {
                  funcall = new InterpreterBase.Funcall(ctor, narrow);
               }
               break;
            }

            Object[] nargv = this.callArguments(this.context, narrow, argv);
            ctor = this.uberspect.getConstructor(target, nargv);
            if (ctor != null) {
               if (cacheable && ctor.isCacheable()) {
                  funcall = new InterpreterBase.ContextualCtor(ctor, narrow);
               }

               argv = nargv;
               break;
            }

            if (narrow || !this.arithmetic.narrowArguments(argv)) {
               break;
            }

            narrow = true;
         }

         if (ctor != null) {
            Object eval = ctor.invoke(target, argv);
            if (funcall != null) {
               node.jjtSetValue(funcall);
            }

            return eval;
         } else {
            String tstr = Objects.toString(target, "?");
            return this.unsolvableMethod(node, tstr, argv);
         }
      } catch (JexlException.Method xmethod) {
         throw xmethod;
      } catch (Exception xany) {
         String tstr = Objects.toString(target, "?");
         throw this.invocationException(node, tstr, xany);
      }
   }

   @Override
   protected Object visit(ASTCaseStatement node, Object data) {
      int argc = node.jjtGetNumChildren();
      Object result = null;

      for (int i = 0; i < argc; i++) {
         result = node.jjtGetChild(i).jjtAccept(this, data);
      }

      return result;
   }

   @Override
   protected Object visit(ASTCaseExpression node, Object data) {
      return node.jjtGetChild(0).jjtAccept(this, data);
   }

   @Override
   protected Object visit(ASTContinue node, Object data) {
      throw new JexlException.Continue(node);
   }

   @Override
   protected Object visit(ASTDecrementGetNode node, Object data) {
      return this.executeAssign(node, JexlOperator.DECREMENT_AND_GET, data);
   }

   @Override
   protected Object visit(ASTDefineVars node, Object data) {
      int argc = node.jjtGetNumChildren();
      Object result = null;

      for (int i = 0; i < argc; i++) {
         result = node.jjtGetChild(i).jjtAccept(this, data);
      }

      return result;
   }

   @Override
   protected Object visit(ASTDivNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.DIVIDE, left, right);
         return result != JexlEngine.TRY_FAILED ? result : this.arithmetic.divide(left, right);
      } catch (ArithmeticException xrt) {
         if (!this.arithmetic.isStrict()) {
            return 0.0;
         } else {
            throw new JexlException(this.findNullOperand(node, left, right), "/ error", xrt);
         }
      }
   }

   @Override
   protected Object visit(ASTDoWhileStatement node, Object data) {
      Object result = null;
      int nc = node.jjtGetNumChildren();
      JexlNode condition = node.jjtGetChild(nc - 1);

      do {
         this.cancelCheck(node);
         if (nc > 1) {
            try {
               result = node.jjtGetChild(0).jjtAccept(this, data);
            } catch (JexlException.Break stmtBreak) {
               break;
            } catch (JexlException.Continue var8) {
            }
         }
      } while (this.testPredicate(condition, condition.jjtAccept(this, data)));

      return result;
   }

   @Override
   protected Object visit(ASTEmptyFunction node, Object data) {
      JexlNode arg = node.jjtGetChild(0);
      Supplier<Object> eval = () -> arg.jjtAccept(this, data);
      Object value = this.arithmetic.evaluate(this.logger, eval);
      return value == JexlEngine.TRY_FAILED ? true : this.operators.empty(node, value);
   }

   @Override
   protected Object visit(ASTEQNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.EQ, left, right);
         return result != JexlEngine.TRY_FAILED ? result : this.arithmetic.equals(left, right);
      } catch (ArithmeticException xrt) {
         throw new JexlException(this.findNullOperand(node, left, right), "== error", xrt);
      }
   }

   @Override
   protected Object visit(ASTEQSNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.EQSTRICT, left, right);
         return result != JexlEngine.TRY_FAILED ? result : this.arithmetic.strictEquals(left, right);
      } catch (ArithmeticException xrt) {
         throw new JexlException(this.findNullOperand(node, left, right), "=== error", xrt);
      }
   }

   @Override
   protected Object visit(ASTERNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);
      return this.operators.contains(node, JexlOperator.CONTAINS, right, left);
   }

   @Override
   protected Object visit(ASTEWNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);
      return this.operators.endsWith(node, JexlOperator.ENDSWITH, left, right);
   }

   @Override
   protected Object visit(ASTExtendedLiteral node, Object data) {
      return node;
   }

   @Override
   protected Object visit(ASTFalseNode node, Object data) {
      return Boolean.FALSE;
   }

   @Override
   protected Object visit(ASTForeachStatement node, Object data) {
      return node.getLoopForm() == 0 ? this.forIterator(node, data) : this.forLoop(node, data);
   }

   @Override
   protected Object visit(ASTFunctionNode node, Object data) {
      ASTIdentifier functionNode = (ASTIdentifier)node.jjtGetChild(0);
      String nsid = functionNode.getNamespace();
      Object namespace = nsid != null ? this.resolveNamespace(nsid, node) : this.context;
      ASTArguments argNode = (ASTArguments)node.jjtGetChild(1);
      return this.call(node, namespace, functionNode, argNode);
   }

   @Override
   protected Object visit(ASTGENode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.GTE, left, right);
         return result != JexlEngine.TRY_FAILED ? result : this.arithmetic.greaterThanOrEqual(left, right);
      } catch (ArithmeticException xrt) {
         throw new JexlException(this.findNullOperand(node, left, right), ">= error", xrt);
      }
   }

   @Override
   protected Object visit(ASTGetDecrementNode node, Object data) {
      return this.executeAssign(node, JexlOperator.GET_AND_DECREMENT, data);
   }

   @Override
   protected Object visit(ASTGetIncrementNode node, Object data) {
      return this.executeAssign(node, JexlOperator.GET_AND_INCREMENT, data);
   }

   @Override
   protected Object visit(ASTGTNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.GT, left, right);
         return result != JexlEngine.TRY_FAILED ? result : this.arithmetic.greaterThan(left, right);
      } catch (ArithmeticException xrt) {
         throw new JexlException(this.findNullOperand(node, left, right), "> error", xrt);
      }
   }

   @Override
   protected Object visit(ASTIdentifier identifier, Object data) {
      this.cancelCheck(identifier);
      return data != null ? this.getAttribute(data, identifier.getName(), identifier) : this.getVariable(this.frame, this.block, identifier);
   }

   @Override
   protected Object visit(ASTIdentifierAccess node, Object data) {
      if (data == null) {
         return null;
      }

      Object id = this.evalIdentifier(node);
      return this.getAttribute(data, id, node);
   }

   @Override
   protected Object visit(ASTIfStatement node, Object data) {
      int n = 0;
      int numChildren = node.jjtGetNumChildren();

      try {
         Object result = null;

         for (int ifElse = 0; ifElse < numChildren - 1; ifElse += 2) {
            JexlNode testNode = node.jjtGetChild(ifElse);
            Object condition = testNode.jjtAccept(this, null);
            if (this.testPredicate(testNode, condition)) {
               return node.jjtGetChild(ifElse + 1).jjtAccept(this, null);
            }
         }

         if ((numChildren & 1) == 1) {
            result = node.jjtGetChild(numChildren - 1).jjtAccept(this, null);
         }

         return result;
      } catch (ArithmeticException xrt) {
         throw new JexlException(node.jjtGetChild(0), "if error", xrt);
      }
   }

   @Override
   protected Object visit(ASTIncrementGetNode node, Object data) {
      return this.executeAssign(node, JexlOperator.INCREMENT_AND_GET, data);
   }

   @Override
   protected Object visit(ASTInstanceOf node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);
      return this.isInstance(left, right);
   }

   @Override
   protected Object visit(ASTJexlScript script, Object data) {
      if (script instanceof ASTJexlLambda && !((ASTJexlLambda)script).isTopLevel()) {
         Closure closure = new Closure(this, (ASTJexlLambda)script);
         JexlNode child0 = script.jjtGetChild(0);
         if (child0 instanceof ASTVar) {
            ASTVar variable = (ASTVar)child0;
            this.visit(variable, data);
            int symbol = variable.getSymbol();
            this.frame.set(symbol, closure);
            closure.captureSelfIfRecursive(this.frame, symbol);
         }

         return closure;
      } else {
         this.block = new LexicalFrame(this.frame, this.block).defineArgs();

         try {
            return this.runScript(script, data);
         } finally {
            this.block = this.block.pop();
         }
      }
   }

   protected final Object runScript(ASTJexlScript script, Object data) {
      int numChildren = script.jjtGetNumChildren();
      Object result = null;

      for (int i = 0; i < numChildren; i++) {
         JexlNode child = script.jjtGetChild(i);
         result = child.jjtAccept(this, data);
         this.cancelCheck(child);
      }

      return result;
   }

   @Override
   protected Object visit(ASTLENode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.LTE, left, right);
         return result != JexlEngine.TRY_FAILED ? result : this.arithmetic.lessThanOrEqual(left, right);
      } catch (ArithmeticException xrt) {
         throw new JexlException(this.findNullOperand(node, left, right), "<= error", xrt);
      }
   }

   @Override
   protected Object visit(ASTLTNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.LT, left, right);
         return result != JexlEngine.TRY_FAILED ? result : this.arithmetic.lessThan(left, right);
      } catch (ArithmeticException xrt) {
         throw new JexlException(this.findNullOperand(node, left, right), "< error", xrt);
      }
   }

   @Override
   protected Object visit(ASTMapEntry node, Object data) {
      Object key = node.jjtGetChild(0).jjtAccept(this, data);
      Object value = node.jjtGetChild(1).jjtAccept(this, data);
      return new Object[]{key, value};
   }

   @Override
   protected Object visit(ASTMapLiteral node, Object data) {
      int childCount = node.jjtGetNumChildren();
      JexlArithmetic.MapBuilder mb = this.arithmetic.mapBuilder(childCount, node.isExtended());

      for (int i = 0; i < childCount; i++) {
         this.cancelCheck(node);
         JexlNode child = node.jjtGetChild(i);
         if (!(child instanceof ASTExtendedLiteral)) {
            Object[] entry = (Object[])child.jjtAccept(this, data);
            mb.put(entry[0], entry[1]);
         }
      }

      return mb.create();
   }

   @Override
   protected Object visit(ASTMethodNode node, Object data) {
      return this.visit(node, null, data);
   }

   private Object visit(ASTMethodNode node, Object antish, Object data) {
      Object object = antish;
      JexlNode methodNode = node.jjtGetChild(0);
      Object method;
      if (methodNode instanceof ASTIdentifierAccess) {
         method = methodNode;
         if (object == null) {
            object = data;
            if (object == null) {
               return node.isSafeLhs(this.isSafe()) ? null : this.unsolvableMethod(methodNode, "<null>.<?>(...)");
            }
         } else {
            method = object;
         }
      } else {
         method = methodNode.jjtAccept(this, data);
      }

      Object result = method;

      for (int a = 1; a < node.jjtGetNumChildren(); a++) {
         if (result == null) {
            return node.isSafeLhs(this.isSafe()) ? null : this.unsolvableMethod(methodNode, "<?>.<null>(...)");
         }

         ASTArguments argNode = (ASTArguments)node.jjtGetChild(a);
         result = this.call(node, object, result, argNode);
         object = result;
      }

      return result;
   }

   @Override
   protected Object visit(ASTModNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.MOD, left, right);
         return result != JexlEngine.TRY_FAILED ? result : this.arithmetic.mod(left, right);
      } catch (ArithmeticException xrt) {
         if (!this.arithmetic.isStrict()) {
            return 0.0;
         } else {
            throw new JexlException(this.findNullOperand(node, left, right), "% error", xrt);
         }
      }
   }

   @Override
   protected Object visit(ASTMulNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.MULTIPLY, left, right);
         return result != JexlEngine.TRY_FAILED ? result : this.arithmetic.multiply(left, right);
      } catch (ArithmeticException xrt) {
         throw new JexlException(this.findNullOperand(node, left, right), "* error", xrt);
      }
   }

   @Override
   protected Object visit(ASTNENode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.EQ, left, right);
         return result != JexlEngine.TRY_FAILED ? !this.arithmetic.toBoolean(result) : !this.arithmetic.equals(left, right);
      } catch (ArithmeticException xrt) {
         throw new JexlException(this.findNullOperand(node, left, right), "!= error", xrt);
      }
   }

   @Override
   protected Object visit(ASTNESNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.EQSTRICT, left, right);
         return result != JexlEngine.TRY_FAILED ? !this.arithmetic.toBoolean(result) : !this.arithmetic.strictEquals(left, right);
      } catch (ArithmeticException xrt) {
         throw new JexlException(this.findNullOperand(node, left, right), "!== error", xrt);
      }
   }

   @Override
   protected Object visit(ASTNEWNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);
      return this.operators.endsWith(node, JexlOperator.NOT_ENDSWITH, left, right);
   }

   @Override
   protected Object visit(ASTNotInstanceOf node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);
      return !this.isInstance(left, right);
   }

   @Override
   protected Object visit(ASTNotNode node, Object data) {
      Object val = node.jjtGetChild(0).jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.NOT, val);
         return result != JexlEngine.TRY_FAILED ? result : this.arithmetic.not(val);
      } catch (ArithmeticException xrt) {
         throw new JexlException(node, "! error", xrt);
      }
   }

   @Override
   protected Object visit(ASTNRNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);
      return this.operators.contains(node, JexlOperator.NOT_CONTAINS, right, left);
   }

   @Override
   protected Object visit(ASTNSWNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);
      return this.operators.startsWith(node, JexlOperator.NOT_STARTSWITH, left, right);
   }

   @Override
   protected Object visit(ASTNullLiteral node, Object data) {
      return null;
   }

   @Override
   protected Object visit(ASTNullpNode node, Object data) {
      Object lhs;
      try {
         lhs = node.jjtGetChild(0).jjtAccept(this, data);
      } catch (JexlException xany) {
         if (!(xany.getCause() instanceof JexlArithmetic.NullOperand)) {
            throw xany;
         }

         lhs = null;
      }

      return lhs != null ? lhs : node.jjtGetChild(1).jjtAccept(this, data);
   }

   @Override
   protected Object visit(ASTNumberLiteral node, Object data) {
      return data != null && node.isInteger() ? this.getAttribute(data, node.getLiteral(), node) : node.getLiteral();
   }

   @Override
   protected Object visit(ASTQualifiedIdentifier node, Object data) {
      return this.resolveClassName(node.getName());
   }

   @Override
   protected Object visit(ASTRangeNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);

      try {
         return this.arithmetic.createRange(left, right);
      } catch (ArithmeticException xrt) {
         throw new JexlException(this.findNullOperand(node, left, right), ".. error", xrt);
      }
   }

   @Override
   protected Object visit(ASTReference node, Object data) {
      this.cancelCheck(node);
      int numChildren = node.jjtGetNumChildren();
      JexlNode parent = node.jjtGetParent();
      Object object = null;
      JexlNode objectNode = null;
      JexlNode ptyNode = null;
      StringBuilder ant = null;
      boolean antish = !(parent instanceof ASTReference) && this.options.isAntish();
      int v = 1;

      label127:
      for (int c = 0; c < numChildren; c++) {
         objectNode = node.jjtGetChild(c);
         if (objectNode instanceof ASTMethodNode) {
            antish = false;
            if (object == null) {
               if (ant == null) {
                  break;
               }

               JexlNode child = objectNode.jjtGetChild(0);
               if (!(child instanceof ASTIdentifierAccess)) {
                  break;
               }

               int alen = ant.length();
               ant.append('.');
               ant.append(((ASTIdentifierAccess)child).getName());
               object = this.context.get(ant.toString());
               if (object == null) {
                  ant.delete(alen, ant.length());
                  ptyNode = objectNode;
                  break;
               }

               object = this.visit((ASTMethodNode)objectNode, object, this.context);
               continue;
            }
         } else if (objectNode instanceof ASTArrayAccess) {
            antish = false;
            if (object == null) {
               ptyNode = objectNode;
               break;
            }
         }

         object = objectNode.jjtAccept(this, object);
         this.cancelCheck(node);
         if (object != null) {
            antish = false;
         } else if (antish) {
            if (ant == null) {
               JexlNode first = node.jjtGetChild(0);
               if (!(first instanceof ASTIdentifier)) {
                  ptyNode = objectNode;
                  break;
               }

               ASTIdentifier afirst = (ASTIdentifier)first;
               ant = new StringBuilder(afirst.getName());
            } else {
               while (v <= c) {
                  JexlNode child = node.jjtGetChild(v);
                  if (!(child instanceof ASTIdentifierAccess)) {
                     ptyNode = objectNode;
                     break label127;
                  }

                  ASTIdentifierAccess achild = (ASTIdentifierAccess)child;
                  if (achild.isSafe() || achild.isExpression()) {
                     break label127;
                  }

                  ant.append('.');
                  ant.append(achild.getName());
                  v++;
               }

               object = this.context.get(ant.toString());
            }
         } else if (c != numChildren - 1) {
            ptyNode = c == 0 && numChildren > 1 ? node.jjtGetChild(1) : objectNode;
            break;
         }
      }

      if (object == null) {
         if (ptyNode != null) {
            if (ptyNode.isSafeLhs(this.isSafe())) {
               return null;
            }

            if (ant != null) {
               String aname = ant.toString();
               boolean defined = this.isVariableDefined(this.frame, this.block, aname);
               return this.unsolvableVariable(node, aname, !defined);
            }

            return this.unsolvableProperty(node, this.stringifyProperty(ptyNode), ptyNode == objectNode, null);
         }

         if (antish) {
            if (node.isSafeLhs(this.isSafe())) {
               return null;
            }

            String aname = Objects.toString(ant, "?");
            boolean defined = this.isVariableDefined(this.frame, this.block, aname);
            if (defined && !this.isStrictOperand(node)) {
               return null;
            }

            return this.unsolvableVariable(node, aname, !defined);
         }
      }

      return object;
   }

   @Override
   protected Object visit(ASTReferenceExpression node, Object data) {
      return node.jjtGetChild(0).jjtAccept(this, data);
   }

   @Override
   protected Object visit(ASTRegexLiteral node, Object data) {
      return node.getLiteral();
   }

   @Override
   protected Object visit(ASTReturnStatement node, Object data) {
      Object val = node.jjtGetNumChildren() == 1 ? node.jjtGetChild(0).jjtAccept(this, data) : null;
      this.cancelCheck(node);
      JexlNode parent = node.jjtGetParent();
      if (parent instanceof ASTJexlScript && parent.jjtGetChild(parent.jjtGetNumChildren() - 1) == node) {
         return val;
      } else {
         throw new JexlException.Return(node, null, val);
      }
   }

   @Override
   protected Object visit(ASTSetAddNode node, Object data) {
      return this.executeAssign(node, JexlOperator.SELF_ADD, data);
   }

   @Override
   protected Object visit(ASTSetAndNode node, Object data) {
      return this.executeAssign(node, JexlOperator.SELF_AND, data);
   }

   @Override
   protected Object visit(ASTSetDivNode node, Object data) {
      return this.executeAssign(node, JexlOperator.SELF_DIVIDE, data);
   }

   @Override
   protected Object visit(ASTSetLiteral node, Object data) {
      int childCount = node.jjtGetNumChildren();
      JexlArithmetic.SetBuilder mb = this.arithmetic.setBuilder(childCount, node.isExtended());

      for (int i = 0; i < childCount; i++) {
         this.cancelCheck(node);
         JexlNode child = node.jjtGetChild(i);
         if (!(child instanceof ASTExtendedLiteral)) {
            Object entry = child.jjtAccept(this, data);
            mb.add(entry);
         }
      }

      return mb.create();
   }

   @Override
   protected Object visit(ASTSetModNode node, Object data) {
      return this.executeAssign(node, JexlOperator.SELF_MOD, data);
   }

   @Override
   protected Object visit(ASTSetMultNode node, Object data) {
      return this.executeAssign(node, JexlOperator.SELF_MULTIPLY, data);
   }

   @Override
   protected Object visit(ASTSetOrNode node, Object data) {
      return this.executeAssign(node, JexlOperator.SELF_OR, data);
   }

   @Override
   protected Object visit(ASTSetShiftLeftNode node, Object data) {
      return this.executeAssign(node, JexlOperator.SELF_SHIFTLEFT, data);
   }

   @Override
   protected Object visit(ASTSetShiftRightNode node, Object data) {
      return this.executeAssign(node, JexlOperator.SELF_SHIFTRIGHT, data);
   }

   @Override
   protected Object visit(ASTSetShiftRightUnsignedNode node, Object data) {
      return this.executeAssign(node, JexlOperator.SELF_SHIFTRIGHTU, data);
   }

   @Override
   protected Object visit(ASTSetSubNode node, Object data) {
      return this.executeAssign(node, JexlOperator.SELF_SUBTRACT, data);
   }

   @Override
   protected Object visit(ASTSetXorNode node, Object data) {
      return this.executeAssign(node, JexlOperator.SELF_XOR, data);
   }

   @Override
   protected Object visit(ASTShiftLeftNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.SHIFTLEFT, left, right);
         return result != JexlEngine.TRY_FAILED ? result : this.arithmetic.shiftLeft(left, right);
      } catch (ArithmeticException xrt) {
         throw new JexlException(this.findNullOperand(node, left, right), "<< error", xrt);
      }
   }

   @Override
   protected Object visit(ASTShiftRightNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.SHIFTRIGHT, left, right);
         return result != JexlEngine.TRY_FAILED ? result : this.arithmetic.shiftRight(left, right);
      } catch (ArithmeticException xrt) {
         throw new JexlException(this.findNullOperand(node, left, right), ">> error", xrt);
      }
   }

   @Override
   protected Object visit(ASTShiftRightUnsignedNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.SHIFTRIGHTU, left, right);
         return result != JexlEngine.TRY_FAILED ? result : this.arithmetic.shiftRightUnsigned(left, right);
      } catch (ArithmeticException xrt) {
         throw new JexlException(this.findNullOperand(node, left, right), ">>> error", xrt);
      }
   }

   @Override
   protected Object visit(ASTSizeFunction node, Object data) {
      JexlNode arg = node.jjtGetChild(0);
      Supplier<Object> eval = () -> arg.jjtAccept(this, data);
      Object value = this.arithmetic.evaluate(this.logger, eval);
      return value == JexlEngine.TRY_FAILED ? 0 : this.operators.size(node, value);
   }

   @Override
   protected Object visit(ASTStringLiteral node, Object data) {
      return data != null ? this.getAttribute(data, node.getLiteral(), node) : node.getLiteral();
   }

   @Override
   protected Object visit(ASTSubNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.SUBTRACT, left, right);
         return result != JexlEngine.TRY_FAILED ? result : this.arithmetic.subtract(left, right);
      } catch (ArithmeticException xrt) {
         throw new JexlException(this.findNullOperand(node, left, right), "- error", xrt);
      }
   }

   @Override
   protected Object visit(ASTSWNode node, Object data) {
      Object left = node.jjtGetChild(0).jjtAccept(this, data);
      Object right = node.jjtGetChild(1).jjtAccept(this, data);
      return this.operators.startsWith(node, JexlOperator.STARTSWITH, left, right);
   }

   @Override
   protected Object visit(ASTSwitchExpression node, Object data) {
      Object value = node.jjtGetChild(0).jjtAccept(this, data);
      int index = node.switchIndex(value);
      if (index >= 0) {
         return node.jjtGetChild(index).jjtAccept(this, data);
      } else if (this.isStrictEngine()) {
         throw new JexlException(node, "no case in switch expression for: " + value);
      } else {
         return null;
      }
   }

   @Override
   protected Object visit(ASTSwitchStatement node, Object data) {
      int count = node.jjtGetNumChildren();
      Object value = node.jjtGetChild(0).jjtAccept(this, data);
      int index = node.switchIndex(value);
      if (index <= 0) {
         if (this.isStrictEngine()) {
            throw new JexlException(node, "no case in switch statement for: " + value);
         } else {
            return null;
         }
      } else {
         if (!node.isStatement()) {
            return node.jjtGetChild(index).jjtAccept(this, data);
         }

         for (int i = index; i < count; i++) {
            try {
               value = node.jjtGetChild(i).jjtAccept(this, data);
            } catch (JexlException.Break xbreak) {
               break;
            } catch (JexlException.Continue var9) {
            }
         }

         return value;
      }
   }

   @Override
   protected Object visit(ASTTernaryNode node, Object data) {
      Object condition;
      try {
         condition = node.jjtGetChild(0).jjtAccept(this, data);
      } catch (JexlException xany) {
         if (!(xany.getCause() instanceof JexlArithmetic.NullOperand)) {
            throw xany;
         }

         condition = null;
      }

      if (node.jjtGetNumChildren() == 3) {
         return condition != null && this.arithmetic.testPredicate(condition)
            ? node.jjtGetChild(1).jjtAccept(this, data)
            : node.jjtGetChild(2).jjtAccept(this, data);
      } else {
         return condition != null && this.arithmetic.testPredicate(condition) ? condition : node.jjtGetChild(1).jjtAccept(this, data);
      }
   }

   @Override
   protected Object visit(ASTThrowStatement node, Object data) {
      Object thrown = node.jjtGetChild(0).jjtAccept(this, data);
      throw new JexlException.Throw(node, thrown);
   }

   @Override
   protected Object visit(ASTTrueNode node, Object data) {
      return Boolean.TRUE;
   }

   @Override
   protected Object visit(ASTTryResources node, Object data) {
      int bodyChild = node.jjtGetNumChildren() - 1;
      JexlNode tryBody = node.jjtGetChild(bodyChild);
      Queue<Object> tryResult = new ArrayDeque<>(bodyChild);
      LexicalFrame locals;
      if (node.getSymbolCount() > 0) {
         locals = new LexicalFrame(this.frame, this.block);
         this.block = locals;
      } else {
         locals = null;
      }

      try {
         for (int c = 0; c < bodyChild; c++) {
            JexlNode tryResource = node.jjtGetChild(c);
            Object result = tryResource.jjtAccept(this, data);
            if (result != null) {
               tryResult.add(result);
            }
         }

         return tryBody.jjtAccept(this, data);
      } finally {
         this.closeIfSupported(tryResult);
         if (locals != null) {
            this.block = this.block.pop();
         }
      }
   }

   @Override
   protected Object visit(ASTTryStatement node, Object data) {
      int nc = 0;
      JexlNode tryBody = node.jjtGetChild(nc++);
      JexlException rethrow = null;
      JexlException flowControl = null;
      Object result = null;

      try {
         result = tryBody.jjtAccept(this, data);
      } catch (JexlException.Return | JexlException.Cancel | JexlException.Break | JexlException.Continue xflow) {
         flowControl = xflow;
      } catch (JexlException xany) {
         rethrow = xany;
      }

      JexlException thrownByCatch = null;
      if (rethrow != null && node.hasCatchClause()) {
         ASTReference catchVar = (ASTReference)node.jjtGetChild(nc++);
         JexlNode catchBody = node.jjtGetChild(nc++);

         try {
            result = this.evalCatch(catchVar, catchBody, rethrow, data);
            rethrow = null;
         } catch (JexlException.Return | JexlException.Cancel | JexlException.Break | JexlException.Continue alterFlow) {
            flowControl = alterFlow;
         } catch (JexlException exception) {
            thrownByCatch = exception;
            rethrow = exception;
         }
      }

      if (node.hasFinallyClause()) {
         JexlNode finallyBody = node.jjtGetChild(node.jjtGetNumChildren() - 1);

         try {
            finallyBody.jjtAccept(this, data);
         } catch (JexlException.Break | JexlException.Continue | JexlException.Return flowException) {
            if (!(flowControl instanceof JexlException.Cancel)) {
               flowControl = flowException;
            }
         } catch (JexlException.Cancel cancelException) {
            flowControl = cancelException;
         } catch (JexlException exception) {
            if (this.jexl.logger.isDebugEnabled()) {
               this.jexl.logger.debug("exception thrown in finally", exception);
            }

            rethrow = exception;
         }
      }

      if (flowControl != null) {
         if (thrownByCatch != null && this.jexl.logger.isDebugEnabled()) {
            this.jexl.logger.debug("finally swallowed exception thrown by catch", thrownByCatch);
         }

         throw flowControl;
      } else if (rethrow != null) {
         throw rethrow;
      } else {
         return result;
      }
   }

   @Override
   protected Object visit(ASTUnaryMinusNode node, Object data) {
      Object value = node.jjtGetValue();
      if (value instanceof Number) {
         return value;
      }

      JexlNode valNode = node.jjtGetChild(0);
      Object val = valNode.jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.NEGATE, val);
         if (result != JexlEngine.TRY_FAILED) {
            return result;
         }

         Object number = this.arithmetic.negate(val);
         if (number instanceof Number && valNode instanceof ASTNumberLiteral) {
            number = this.arithmetic.narrowNumber((Number)number, ((ASTNumberLiteral)valNode).getLiteralClass());
            if (this.arithmetic.isNegateStable()) {
               node.jjtSetValue(number);
            }
         }

         return number;
      } catch (ArithmeticException xrt) {
         throw new JexlException(valNode, "- error", xrt);
      }
   }

   @Override
   protected Object visit(ASTUnaryPlusNode node, Object data) {
      Object value = node.jjtGetValue();
      if (value instanceof Number) {
         return value;
      }

      JexlNode valNode = node.jjtGetChild(0);
      Object val = valNode.jjtAccept(this, data);

      try {
         Object result = this.operators.tryOverload(node, JexlOperator.POSITIVIZE, val);
         if (result != JexlEngine.TRY_FAILED) {
            return result;
         }

         Object number = this.arithmetic.positivize(val);
         if (valNode instanceof ASTNumberLiteral && number instanceof Number && this.arithmetic.isPositivizeStable()) {
            node.jjtSetValue(number);
         }

         return number;
      } catch (ArithmeticException xrt) {
         throw new JexlException(valNode, "+ error", xrt);
      }
   }

   @Override
   protected Object visit(ASTVar node, Object data) {
      int symbol = node.getSymbol();
      if (!this.options.isLexical() && !node.isLexical()) {
         if (this.frame.has(symbol)) {
            return this.frame.get(symbol);
         }
      } else if (!this.defineVariable(node, this.block)) {
         return this.redefinedVariable(node, node.getName());
      }

      this.frame.set(symbol, null);
      return null;
   }

   @Override
   protected Object visit(ASTWhileStatement node, Object data) {
      Object result = null;
      JexlNode condition = node.jjtGetChild(0);

      while (this.testPredicate(condition, condition.jjtAccept(this, data))) {
         this.cancelCheck(node);
         if (node.jjtGetNumChildren() > 1) {
            try {
               result = node.jjtGetChild(1).jjtAccept(this, data);
            } catch (JexlException.Break stmtBreak) {
               break;
            } catch (JexlException.Continue var7) {
            }
         }
      }

      return result;
   }

   private Object visitBlock(ASTBlock node, Object data) {
      int numChildren = node.jjtGetNumChildren();
      Object result = null;

      for (int i = 0; i < numChildren; i++) {
         this.cancelCheck(node);
         result = node.jjtGetChild(i).jjtAccept(this, data);
      }

      return result;
   }

   protected Object visitLexicalNode(JexlNode node, Object data) {
      this.block = new LexicalFrame(this.frame, null);

      try {
         return node.jjtAccept(this, data);
      } finally {
         this.block = this.block.pop();
      }
   }

   public class AnnotatedCall implements Callable<Object> {
      private final ASTAnnotatedStatement stmt;
      private final int index;
      private final Object data;
      private boolean processed;

      AnnotatedCall(final ASTAnnotatedStatement astmt, final int aindex, final Object adata) {
         this.stmt = astmt;
         this.index = aindex;
         this.data = adata;
      }

      @Override
      public Object call() throws Exception {
         this.processed = true;

         try {
            return Interpreter.this.processAnnotation(this.stmt, this.index, this.data);
         } catch (JexlException.Return | JexlException.Break | JexlException.Continue xreturn) {
            return xreturn;
         }
      }

      public Object getStatement() {
         return this.stmt;
      }

      public boolean isProcessed() {
         return this.processed;
      }
   }
}
