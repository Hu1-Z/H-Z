package org.mozilla.javascript;

public class ArrowFunction extends BaseFunction {
   private static final long serialVersionUID = -7377989503697220633L;
   private final Callable targetFunction;
   private final Scriptable boundThis;

   public ArrowFunction(Context cx, Scriptable scope, Callable targetFunction, Scriptable boundThis) {
      this.targetFunction = targetFunction;
      this.boundThis = boundThis;
      ScriptRuntime.setFunctionProtoAndParent(this, scope);
      Function thrower = ScriptRuntime.typeErrorThrower(cx);
      NativeObject throwing = new NativeObject();
      throwing.put("get", throwing, thrower);
      throwing.put("set", throwing, thrower);
      throwing.put("enumerable", throwing, Boolean.FALSE);
      throwing.put("configurable", throwing, Boolean.FALSE);
      throwing.preventExtensions();
      this.defineOwnProperty(cx, "caller", throwing, false);
      this.defineOwnProperty(cx, "arguments", throwing, false);
   }

   @Override
   public Object call(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
      Scriptable callThis = this.boundThis != null ? this.boundThis : ScriptRuntime.getTopCallScope(cx);
      return this.targetFunction.call(cx, scope, callThis, args);
   }

   @Override
   public Scriptable construct(Context cx, Scriptable scope, Object[] args) {
      throw ScriptRuntime.typeError1("msg.not.ctor", this.decompile(0, 0));
   }

   @Override
   public boolean hasInstance(Scriptable instance) {
      if (this.targetFunction instanceof Function) {
         return ((Function)this.targetFunction).hasInstance(instance);
      } else {
         throw ScriptRuntime.typeError0("msg.not.ctor");
      }
   }

   @Override
   public int getLength() {
      return this.targetFunction instanceof BaseFunction ? ((BaseFunction)this.targetFunction).getLength() : 0;
   }

   @Override
   public int getArity() {
      return this.getLength();
   }

   @Override
   String decompile(int indent, int flags) {
      return this.targetFunction instanceof BaseFunction ? ((BaseFunction)this.targetFunction).decompile(indent, flags) : super.decompile(indent, flags);
   }

   static boolean equalObjectGraphs(ArrowFunction f1, ArrowFunction f2, EqualObjectGraphs eq) {
      return eq.equalGraphs(f1.boundThis, f2.boundThis) && eq.equalGraphs(f1.targetFunction, f2.targetFunction);
   }
}
