package org.luaj.vm2.lib.jse;

import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.MathLib;
import org.luaj.vm2.lib.TwoArgFunction;

public class JseMathLib extends MathLib {
   @Override
   public LuaValue call(LuaValue modname, LuaValue env) {
      super.call(modname, env);
      LuaValue math = env.get("math");
      math.set("acos", new JseMathLib.acos());
      math.set("asin", new JseMathLib.asin());
      math.set("atan", new JseMathLib.atan());
      math.set("atan2", new JseMathLib.atan2());
      math.set("cosh", new JseMathLib.cosh());
      math.set("exp", new JseMathLib.exp());
      math.set("log", new JseMathLib.log());
      math.set("pow", new JseMathLib.pow());
      math.set("sinh", new JseMathLib.sinh());
      math.set("tanh", new JseMathLib.tanh());
      return math;
   }

   @Override
   public double dpow_lib(double a, double b) {
      return Math.pow(a, b);
   }

   static final class acos extends MathLib.UnaryOp {
      @Override
      protected double call(double d) {
         return Math.acos(d);
      }
   }

   static final class asin extends MathLib.UnaryOp {
      @Override
      protected double call(double d) {
         return Math.asin(d);
      }
   }

   static final class atan extends TwoArgFunction {
      @Override
      public LuaValue call(LuaValue x, LuaValue y) {
         return valueOf(Math.atan2(x.checkdouble(), y.optdouble(1.0)));
      }
   }

   static final class atan2 extends TwoArgFunction {
      @Override
      public LuaValue call(LuaValue x, LuaValue y) {
         return valueOf(Math.atan2(x.checkdouble(), y.checkdouble()));
      }
   }

   static final class cosh extends MathLib.UnaryOp {
      @Override
      protected double call(double d) {
         return Math.cosh(d);
      }
   }

   static final class exp extends MathLib.UnaryOp {
      @Override
      protected double call(double d) {
         return Math.exp(d);
      }
   }

   static final class log extends TwoArgFunction {
      @Override
      public LuaValue call(LuaValue x, LuaValue base) {
         double nat = Math.log(x.checkdouble());
         double b = base.optdouble(Math.E);
         if (b != Math.E) {
            nat /= Math.log(b);
         }

         return valueOf(nat);
      }
   }

   static final class pow extends MathLib.BinaryOp {
      @Override
      protected double call(double x, double y) {
         return Math.pow(x, y);
      }
   }

   static final class sinh extends MathLib.UnaryOp {
      @Override
      protected double call(double d) {
         return Math.sinh(d);
      }
   }

   static final class tanh extends MathLib.UnaryOp {
      @Override
      protected double call(double d) {
         return Math.tanh(d);
      }
   }
}
