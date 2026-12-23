package crash_assistant_relocated_libs.jexl3.internal;

import crash_assistant_relocated_libs.jexl3.JexlArithmetic;
import crash_assistant_relocated_libs.jexl3.JexlContext;
import crash_assistant_relocated_libs.jexl3.JexlEngine;
import crash_assistant_relocated_libs.jexl3.JexlException;
import crash_assistant_relocated_libs.jexl3.JexlOperator;
import crash_assistant_relocated_libs.jexl3.JexlOptions;
import crash_assistant_relocated_libs.jexl3.introspection.JexlMethod;
import crash_assistant_relocated_libs.jexl3.introspection.JexlPropertyGet;
import crash_assistant_relocated_libs.jexl3.introspection.JexlPropertySet;
import crash_assistant_relocated_libs.jexl3.introspection.JexlUberspect;
import crash_assistant_relocated_libs.jexl3.parser.ASTArrayAccess;
import crash_assistant_relocated_libs.jexl3.parser.ASTAssignment;
import crash_assistant_relocated_libs.jexl3.parser.ASTFunctionNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTIdentifier;
import crash_assistant_relocated_libs.jexl3.parser.ASTIdentifierAccess;
import crash_assistant_relocated_libs.jexl3.parser.ASTMethodNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTNullpNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTReference;
import crash_assistant_relocated_libs.jexl3.parser.ASTTernaryNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTVar;
import crash_assistant_relocated_libs.jexl3.parser.JexlNode;
import crash_assistant_relocated_libs.jexl3.parser.ParserVisitor;
import crash_assistant_relocated_libs.logging.Log;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicBoolean;

public abstract class InterpreterBase extends ParserVisitor {
   protected static final Object[] EMPTY_PARAMS = new Object[0];
   protected final Engine jexl;
   protected final Log logger;
   protected final JexlUberspect uberspect;
   protected final JexlArithmetic arithmetic;
   protected final JexlContext context;
   protected final JexlOptions options;
   protected final boolean cache;
   protected final AtomicBoolean cancelled;
   protected final JexlContext.NamespaceResolver ns;
   protected final JexlUberspect.ClassNameResolver fqcnSolver;
   protected final JexlOperator.Uberspect operators;
   protected final Map<String, Object> functions;
   protected Map<String, Object> functors;

   protected static String stringifyPropertyValue(JexlNode node) {
      return node != null ? new Debugger().depth(1).data(node) : "???";
   }

   protected InterpreterBase(Engine engine, JexlOptions opts, JexlContext aContext) {
      this.jexl = engine;
      this.logger = this.jexl.logger;
      this.uberspect = this.jexl.uberspect;
      this.context = aContext != null ? aContext : JexlEngine.EMPTY_CONTEXT;
      this.cache = engine.cache != null;
      JexlArithmetic jexla = this.jexl.arithmetic;
      this.options = opts == null ? engine.evalOptions(aContext) : opts;
      this.arithmetic = jexla.options(this.options);
      if (this.arithmetic != jexla && !this.arithmetic.getClass().equals(jexla.getClass()) && this.logger.isWarnEnabled()) {
         this.logger.warn("expected arithmetic to be " + jexla.getClass().getSimpleName() + ", got " + this.arithmetic.getClass().getSimpleName());
      }

      if (this.context instanceof JexlContext.NamespaceResolver) {
         this.ns = (JexlContext.NamespaceResolver)this.context;
      } else {
         this.ns = JexlEngine.EMPTY_NS;
      }

      AtomicBoolean acancel = null;
      if (this.context instanceof JexlContext.CancellationHandle) {
         acancel = ((JexlContext.CancellationHandle)this.context).getCancellation();
      }

      this.cancelled = acancel != null ? acancel : new AtomicBoolean();
      this.functions = this.options.getNamespaces();
      this.functors = null;
      JexlOperator.Uberspect ops = this.uberspect.getOperator(this.arithmetic);
      if (ops == null) {
         ops = new Operator(this.uberspect, this.arithmetic);
      }

      this.operators = ops;
      this.fqcnSolver = engine.createConstantResolver(this.options.getImports());
   }

   protected InterpreterBase(InterpreterBase ii, JexlArithmetic jexla) {
      this.jexl = ii.jexl;
      this.logger = ii.logger;
      this.uberspect = ii.uberspect;
      this.arithmetic = jexla;
      this.context = ii.context;
      this.options = ii.options.copy();
      this.cache = ii.cache;
      this.ns = ii.ns;
      this.operators = ii.operators;
      this.cancelled = ii.cancelled;
      this.functions = ii.functions;
      this.functors = ii.functors;
      this.fqcnSolver = ii.fqcnSolver;
   }

   protected Object annotationError(JexlNode node, String annotation, Throwable cause) {
      if (this.isStrictEngine()) {
         throw new JexlException.Annotation(node, annotation, cause);
      }

      if (this.logger.isDebugEnabled()) {
         this.logger.debug(JexlException.annotationError(node, annotation), cause);
      }

      return null;
   }

   protected Object[] callArguments(Object target, boolean narrow, Object[] args) {
      Object[] nargv = new Object[args.length + 1];
      if (narrow) {
         nargv[0] = this.functionArgument(true, target);

         for (int a = 1; a <= args.length; a++) {
            nargv[a] = this.functionArgument(true, args[a - 1]);
         }
      } else {
         nargv[0] = target;
         System.arraycopy(args, 0, nargv, 1, args.length);
      }

      return nargv;
   }

   protected boolean cancel() {
      return this.cancelled.compareAndSet(false, true);
   }

   protected void cancelCheck(JexlNode node) {
      if (this.isCancelled()) {
         throw new JexlException.Cancel(node);
      }
   }

   protected void closeIfSupported(Object closeable) {
      if (closeable != null) {
         JexlMethod mclose = this.uberspect.getMethod(closeable, "close", EMPTY_PARAMS);
         if (mclose != null) {
            try {
               mclose.invoke(closeable, EMPTY_PARAMS);
            } catch (Exception xignore) {
               this.logger.warn(xignore);
            }
         }
      }
   }

   protected void closeIfSupported(Queue<Object> closeables) {
      for (Object closeable : closeables) {
         this.closeIfSupported(closeable);
      }
   }

   protected Object constVariable(JexlNode node, String variable) {
      return this.variableError(node, variable, JexlException.VariableIssue.CONST);
   }

   protected boolean defineVariable(ASTVar variable, LexicalFrame frame) {
      int symbol = variable.getSymbol();
      if (symbol < 0) {
         return false;
      } else {
         return variable.isRedefined() ? false : frame.defineSymbol(symbol, variable.isCaptured());
      }
   }

   protected JexlNode findNullOperand(JexlNode node, Object left, Object right) {
      if (left == null) {
         return node.jjtGetChild(0);
      } else {
         return right == null ? node.jjtGetChild(1) : node;
      }
   }

   @Deprecated
   protected JexlNode findNullOperand(RuntimeException xrt, JexlNode node, Object left, Object right) {
      return this.findNullOperand(node, left, right);
   }

   protected Object functionArgument(boolean narrow, Object arg) {
      return narrow && arg instanceof Number ? this.arithmetic.narrow((Number)arg) : arg;
   }

   protected Object[] functionArguments(Object target, boolean narrow, Object[] args) {
      if (target != null && target != this.context) {
         Object[] nargv = new Object[args.length + 1];
         if (narrow) {
            nargv[0] = this.functionArgument(true, target);

            for (int a = 1; a <= args.length; a++) {
               nargv[a] = this.functionArgument(true, args[a - 1]);
            }
         } else {
            nargv[0] = target;
            System.arraycopy(args, 0, nargv, 1, args.length);
         }

         return nargv;
      } else {
         if (narrow) {
            this.arithmetic.narrowArguments(args);
         }

         return args;
      }
   }

   protected Object getAttribute(Object object, Object attribute, JexlNode node) {
      if (object == null) {
         throw new JexlException(node, "object is null");
      }

      this.cancelCheck(node);
      Exception xcause = null;

      try {
         JexlOperator operator;
         if (node != null) {
            if (this.cache) {
               Object cached = node.jjtGetValue();
               if (cached instanceof JexlPropertyGet) {
                  JexlPropertyGet vg = (JexlPropertyGet)cached;
                  Object value = vg.tryInvoke(object, attribute);
                  if (!vg.tryFailed(value)) {
                     return value;
                  }
               }
            }

            operator = node.jjtGetParent() instanceof ASTArrayAccess ? JexlOperator.ARRAY_GET : JexlOperator.PROPERTY_GET;
            Object result = this.operators.tryOverload(node, operator, object, attribute);
            if (result != JexlEngine.TRY_FAILED) {
               return result;
            }
         } else {
            operator = JexlOperator.PROPERTY_GET;
         }

         List<JexlUberspect.PropertyResolver> resolvers = this.uberspect.getResolvers(operator, object);
         JexlPropertyGet vg = this.uberspect.getPropertyGet(resolvers, object, attribute);
         if (vg != null) {
            Object value = vg.invoke(object);
            if (node != null && this.cache && vg.isCacheable()) {
               node.jjtSetValue(vg);
            }

            return value;
         }
      } catch (Exception xany) {
         xcause = xany;
      }

      if (node == null) {
         String error = "unable to get object property, class: " + object.getClass().getName() + ", property: " + attribute;
         throw new UnsupportedOperationException(error, xcause);
      }

      boolean safe = node instanceof ASTIdentifierAccess && ((ASTIdentifierAccess)node).isSafe();
      if (safe) {
         return null;
      }

      String attrStr = Objects.toString(attribute, null);
      return this.unsolvableProperty(node, attrStr, true, xcause);
   }

   protected Object getVariable(Frame frame, LexicalScope block, ASTIdentifier identifier) {
      int symbol = identifier.getSymbol();
      String name = identifier.getName();
      if ((this.options.isLexicalShade() || identifier.isLexical()) && identifier.isShaded()) {
         return this.undefinedVariable(identifier, name);
      }

      if (symbol >= 0 && frame.has(symbol)) {
         Object value = frame.get(symbol);
         if (value != Scope.UNDEFINED) {
            if (value == null && this.isStrictOperand(identifier)) {
               return this.unsolvableVariable(identifier, name, false);
            }

            return value;
         }
      }

      Object value = this.context.get(name);
      if (value == null) {
         if (!this.context.has(name)) {
            boolean ignore = identifier.jjtGetParent() instanceof ASTReference
               || this.isSafe() && (symbol >= 0 || identifier.jjtGetParent() instanceof ASTAssignment);
            if (!ignore) {
               return this.undefinedVariable(identifier, name);
            }
         } else if (this.isStrictOperand(identifier)) {
            return this.unsolvableVariable(identifier, name, false);
         }
      }

      return value;
   }

   protected JexlException invocationException(JexlNode node, String methodName, Throwable xany) {
      Throwable cause = xany.getCause();
      if (cause instanceof JexlException) {
         return (JexlException)cause;
      } else {
         return cause instanceof InterruptedException ? new JexlException.Cancel(node) : new JexlException(node, methodName, xany);
      }
   }

   protected boolean isCancellable() {
      return this.options.isCancellable();
   }

   protected boolean isCancelled() {
      return this.cancelled.get() || Thread.currentThread().isInterrupted();
   }

   protected boolean isSafe() {
      return this.options.isSafe();
   }

   protected boolean isSilent() {
      return this.options.isSilent();
   }

   protected boolean isStrictEngine() {
      return this.options.isStrict();
   }

   protected boolean isStrictOperand(JexlNode node) {
      return node.jjtGetParent().isStrictOperator(this.arithmetic);
   }

   protected boolean isTernaryProtected(JexlNode startNode) {
      JexlNode node = startNode;
      JexlNode walk = node.jjtGetParent();

      while (walk != null) {
         if (!(walk instanceof ASTTernaryNode) && !(walk instanceof ASTNullpNode)) {
            if (walk instanceof ASTReference || walk instanceof ASTArrayAccess) {
               node = walk;
               walk = walk.jjtGetParent();
               continue;
            }
            break;
         }

         return node == walk.jjtGetChild(0);
      }

      return false;
   }

   protected boolean isVariableDefined(Frame frame, LexicalScope block, String name) {
      if (frame != null && block != null) {
         Integer ref = frame.getScope().getSymbol(name);
         int symbol = ref != null ? ref : -1;
         if (symbol >= 0 && block.hasSymbol(symbol)) {
            Object value = frame.get(symbol);
            return value != Scope.UNDEFINED && value != Scope.UNDECLARED;
         }
      }

      return this.context.has(name);
   }

   protected Object operatorError(JexlNode node, JexlOperator operator, Throwable cause) {
      if (this.isStrictEngine()) {
         throw new JexlException.Operator(node, operator.getOperatorSymbol(), cause);
      }

      if (this.logger.isDebugEnabled()) {
         this.logger.debug(JexlException.operatorError(node, operator.getOperatorSymbol()), cause);
      }

      return null;
   }

   protected Object redefinedVariable(JexlNode node, String variable) {
      return this.variableError(node, variable, JexlException.VariableIssue.REDEFINED);
   }

   protected Object resolveNamespace(String prefix, JexlNode node) {
      synchronized (this) {
         if (this.functors != null) {
            Object namespace = this.functors.get(prefix);
            if (namespace != null) {
               return namespace;
            }
         }
      }

      Object namespace = this.ns.resolveNamespace(prefix);
      if (namespace == null) {
         namespace = this.functions.get(prefix);
         if (namespace == null) {
            namespace = this.jexl.getNamespace(prefix);
         }

         if (prefix != null && namespace == null) {
            throw new JexlException(node, "no such function namespace " + prefix, null);
         }
      }

      Object functor = null;
      if (namespace instanceof Class || namespace instanceof String) {
         ASTIdentifier nsNode = (ASTIdentifier)node.jjtGetChild(0);
         boolean cacheable = this.cache && prefix != null;
         Object cached = cacheable ? nsNode.jjtGetValue() : null;
         if (cached instanceof Class) {
            return cached;
         }

         if (cached instanceof JexlContext.NamespaceFunctor) {
            Object eval = ((JexlContext.NamespaceFunctor)cached).createFunctor(this.context);
            if (JexlEngine.TRY_FAILED != eval) {
               functor = eval;
               namespace = cached;
            }
         }

         if (functor == null) {
            for (int tried = 0; tried < 2; tried++) {
               boolean withContext = tried == 0;
               JexlMethod ctor = withContext ? this.uberspect.getConstructor(namespace, this.context) : this.uberspect.getConstructor(namespace);
               if (ctor != null) {
                  try {
                     functor = withContext ? ctor.invoke(namespace, this.context) : ctor.invoke(namespace);
                     if (functor != null) {
                        Object nsFinal = namespace;
                        namespace = (JexlContext.NamespaceFunctor)context -> withContext
                           ? ctor.tryInvoke(null, nsFinal, context)
                           : ctor.tryInvoke(null, nsFinal);
                        if (cacheable && ctor.isCacheable()) {
                           nsNode.jjtSetValue(namespace);
                        }
                        break;
                     }
                  } catch (Exception xinst) {
                     throw new JexlException(node, "unable to instantiate namespace " + prefix, xinst);
                  }
               }
            }

            if (functor == null) {
               try {
                  if (namespace instanceof String) {
                     namespace = this.uberspect.getClassLoader().loadClass((String)namespace);
                  }

                  if (cacheable) {
                     nsNode.jjtSetValue(namespace);
                  }
               } catch (ClassNotFoundException e) {
                  throw new JexlException(node, "no such class namespace " + prefix, e);
               }
            }
         }
      }

      if (functor == null && namespace instanceof JexlContext.NamespaceFunctor) {
         functor = ((JexlContext.NamespaceFunctor)namespace).createFunctor(this.context);
      }

      if (functor != null) {
         synchronized (this) {
            if (this.functors == null) {
               this.functors = new HashMap<>();
            }

            this.functors.put(prefix, functor);
            return functor;
         }
      } else {
         return namespace;
      }
   }

   protected void setAttribute(Object object, Object attribute, Object value, JexlNode node) {
      this.cancelCheck(node);
      Exception xcause = null;

      try {
         JexlOperator operator;
         if (node != null) {
            if (this.cache) {
               Object cached = node.jjtGetValue();
               if (cached instanceof JexlPropertySet) {
                  JexlPropertySet setter = (JexlPropertySet)cached;
                  Object eval = setter.tryInvoke(object, attribute, value);
                  if (!setter.tryFailed(eval)) {
                     return;
                  }
               }
            }

            operator = node.jjtGetParent() instanceof ASTArrayAccess ? JexlOperator.ARRAY_SET : JexlOperator.PROPERTY_SET;
            Object result = this.operators.tryOverload(node, operator, object, attribute, value);
            if (result != JexlEngine.TRY_FAILED) {
               return;
            }
         } else {
            operator = JexlOperator.PROPERTY_SET;
         }

         List<JexlUberspect.PropertyResolver> resolvers = this.uberspect.getResolvers(operator, object);
         JexlPropertySet vs = this.uberspect.getPropertySet(resolvers, object, attribute, value);
         if (vs == null) {
            Object[] narrow = new Object[]{value};
            if (this.arithmetic.narrowArguments(narrow)) {
               vs = this.uberspect.getPropertySet(resolvers, object, attribute, narrow[0]);
            }
         }

         if (vs != null) {
            vs.invoke(object, value);
            if (node != null && this.cache && vs.isCacheable()) {
               node.jjtSetValue(vs);
            }

            return;
         }
      } catch (Exception xany) {
         xcause = xany;
      }

      if (node == null) {
         String error = "unable to set object property, class: "
            + object.getClass().getName()
            + ", property: "
            + attribute
            + ", argument: "
            + value.getClass().getSimpleName();
         throw new UnsupportedOperationException(error, xcause);
      }

      String attrStr = Objects.toString(attribute, null);
      this.unsolvableProperty(node, attrStr, true, xcause);
   }

   protected void setContextVariable(JexlNode node, String name, Object value) {
      boolean lexical = this.options.isLexicalShade();
      if (!lexical && node instanceof ASTIdentifier) {
         lexical = ((ASTIdentifier)node).isLexical();
      }

      if (lexical && !this.context.has(name)) {
         throw new JexlException.Variable(node, name, true);
      }

      try {
         this.context.set(name, value);
      } catch (UnsupportedOperationException xsupport) {
         throw new JexlException(node, "context is readonly", xsupport);
      }
   }

   protected String stringifyProperty(JexlNode node) {
      if (node instanceof ASTArrayAccess) {
         return "[" + stringifyPropertyValue(node.jjtGetChild(0)) + "]";
      } else if (node instanceof ASTMethodNode) {
         return stringifyPropertyValue(node.jjtGetChild(0));
      } else if (node instanceof ASTFunctionNode) {
         return stringifyPropertyValue(node.jjtGetChild(0));
      } else if (node instanceof ASTIdentifier) {
         return ((ASTIdentifier)node).getName();
      } else {
         return node instanceof ASTReference ? this.stringifyProperty(node.jjtGetChild(0)) : stringifyPropertyValue(node);
      }
   }

   protected Object undefinedVariable(JexlNode node, String variable) {
      return this.variableError(node, variable, JexlException.VariableIssue.UNDEFINED);
   }

   protected Object unsolvableMethod(JexlNode node, String method) {
      return this.unsolvableMethod(node, method, null);
   }

   protected Object unsolvableMethod(JexlNode node, String method, Object[] args) {
      if (this.isStrictEngine()) {
         throw new JexlException.Method(node, method, args);
      }

      if (this.logger.isDebugEnabled()) {
         this.logger.debug(JexlException.methodError(node, method, args));
      }

      return null;
   }

   protected Object unsolvableProperty(JexlNode node, String property, boolean undef, Throwable cause) {
      if (this.isStrictEngine() && !this.isTernaryProtected(node)) {
         throw new JexlException.Property(node, property, undef, cause);
      }

      if (this.logger.isDebugEnabled()) {
         this.logger.debug(JexlException.propertyError(node, property, undef));
      }

      return null;
   }

   protected Object unsolvableVariable(JexlNode node, String variable, boolean undef) {
      return this.variableError(node, variable, undef ? JexlException.VariableIssue.UNDEFINED : JexlException.VariableIssue.NULLVALUE);
   }

   protected Object variableError(JexlNode node, String variable, JexlException.VariableIssue issue) {
      if (this.isStrictEngine() && !this.isTernaryProtected(node)) {
         throw new JexlException.Variable(node, variable, issue);
      }

      if (this.logger.isDebugEnabled()) {
         this.logger.debug(JexlException.variableError(node, variable, issue));
      }

      return null;
   }

   protected static class ArithmeticFuncall extends InterpreterBase.Funcall {
      protected ArithmeticFuncall(JexlMethod jme, boolean flag) {
         super(jme, flag);
      }

      @Override
      protected Object tryInvoke(InterpreterBase ii, String name, Object target, Object[] args) {
         return this.me.tryInvoke(name, ii.arithmetic, ii.functionArguments(target, this.narrow, args));
      }
   }

   protected class CallDispatcher {
      final JexlNode node;
      final boolean cacheable;
      boolean narrow;
      JexlMethod vm;
      Object target;
      Object[] argv;
      InterpreterBase.Funcall funcall;

      CallDispatcher(final JexlNode anode, final boolean acacheable) {
         this.node = anode;
         this.cacheable = acacheable;
      }

      protected Object eval(String methodName) throws Exception {
         if (this.vm != null) {
            Object eval = this.vm.invoke(this.target, this.argv);
            if (this.funcall != null) {
               this.node.jjtSetValue(this.funcall);
            }

            return eval;
         } else {
            return InterpreterBase.this.unsolvableMethod(this.node, methodName, this.argv);
         }
      }

      protected boolean isArithmeticMethod(String methodName, Object[] arguments) {
         this.vm = InterpreterBase.this.uberspect.getMethod(InterpreterBase.this.arithmetic, methodName, arguments);
         if (this.vm != null) {
            this.argv = arguments;
            this.target = InterpreterBase.this.arithmetic;
            if (this.cacheable && this.vm.isCacheable()) {
               this.funcall = new InterpreterBase.ArithmeticFuncall(this.vm, this.narrow);
            }

            return true;
         } else {
            return false;
         }
      }

      protected boolean isContextMethod(String methodName, Object[] arguments) {
         this.vm = InterpreterBase.this.uberspect.getMethod(InterpreterBase.this.context, methodName, arguments);
         if (this.vm != null) {
            this.argv = arguments;
            this.target = InterpreterBase.this.context;
            if (this.cacheable && this.vm.isCacheable()) {
               this.funcall = new InterpreterBase.ContextFuncall(this.vm, this.narrow);
            }

            return true;
         } else {
            return false;
         }
      }

      protected boolean isTargetMethod(Object ntarget, String methodName, Object[] arguments) {
         this.vm = InterpreterBase.this.uberspect.getMethod(ntarget, methodName, arguments);
         if (this.vm != null) {
            this.argv = arguments;
            this.target = ntarget;
            if (this.cacheable && this.vm.isCacheable()) {
               this.funcall = new InterpreterBase.Funcall(this.vm, this.narrow);
            }

            return true;
         } else {
            return false;
         }
      }

      protected Object tryEval(Object ntarget, String methodName, Object[] arguments) {
         if (methodName != null && this.cacheable && ntarget != null) {
            Object cached = this.node.jjtGetValue();
            if (cached instanceof InterpreterBase.Funcall) {
               return ((InterpreterBase.Funcall)cached).tryInvoke(InterpreterBase.this, methodName, ntarget, arguments);
            }
         }

         return JexlEngine.TRY_FAILED;
      }
   }

   protected static class ContextFuncall extends InterpreterBase.Funcall {
      protected ContextFuncall(JexlMethod jme, boolean flag) {
         super(jme, flag);
      }

      @Override
      protected Object tryInvoke(InterpreterBase ii, String name, Object target, Object[] args) {
         return this.me.tryInvoke(name, ii.context, ii.functionArguments(target, this.narrow, args));
      }
   }

   protected static class ContextualCtor extends InterpreterBase.Funcall {
      protected ContextualCtor(JexlMethod jme, boolean flag) {
         super(jme, flag);
      }

      @Override
      protected Object tryInvoke(InterpreterBase ii, String name, Object target, Object[] args) {
         return this.me.tryInvoke(name, target, ii.callArguments(ii.context, this.narrow, args));
      }
   }

   protected static class Funcall implements JexlNode.Funcall {
      protected final boolean narrow;
      protected final JexlMethod me;

      protected Funcall(JexlMethod jme, boolean flag) {
         this.me = jme;
         this.narrow = flag;
      }

      protected Object tryInvoke(InterpreterBase ii, String name, Object target, Object[] args) {
         return this.me.tryInvoke(name, target, ii.functionArguments(null, this.narrow, args));
      }
   }
}
