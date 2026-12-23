package org.luaj.vm2.lib;

import java.util.Random;
import org.luaj.vm2.LuaDouble;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;

public class MathLib extends TwoArgFunction {
   public static MathLib MATHLIB = null;

   public MathLib() {
      MATHLIB = this;
   }

   @Override
   public LuaValue call(LuaValue modname, LuaValue env) {
      LuaTable math = new LuaTable(0, 30);
      math.set("abs", new MathLib.abs());
      math.set("ceil", new MathLib.ceil());
      math.set("cos", new MathLib.cos());
      math.set("deg", new MathLib.deg());
      math.set("exp", new MathLib.exp(this));
      math.set("floor", new MathLib.floor());
      math.set("fmod", new MathLib.fmod());
      math.set("frexp", new MathLib.frexp());
      math.set("huge", LuaDouble.POSINF);
      math.set("ldexp", new MathLib.ldexp());
      math.set("max", new MathLib.max());
      math.set("min", new MathLib.min());
      math.set("modf", new MathLib.modf());
      math.set("pi", (double)Math.PI);
      math.set("pow", new MathLib.pow());
      MathLib.random r;
      math.set("random", r = new MathLib.random());
      math.set("randomseed", new MathLib.randomseed(r));
      math.set("rad", new MathLib.rad());
      math.set("sin", new MathLib.sin());
      math.set("sqrt", new MathLib.sqrt());
      math.set("tan", new MathLib.tan());
      env.set("math", math);
      if (!env.get("package").isnil()) {
         env.get("package").get("loaded").set("math", math);
      }

      return math;
   }

   public static LuaValue dpow(double a, double b) {
      return LuaDouble.valueOf(MATHLIB != null ? MATHLIB.dpow_lib(a, b) : dpow_default(a, b));
   }

   public static double dpow_d(double a, double b) {
      return MATHLIB != null ? MATHLIB.dpow_lib(a, b) : dpow_default(a, b);
   }

   public double dpow_lib(double a, double b) {
      return dpow_default(a, b);
   }

   protected static double dpow_default(double a, double b) {
      if (b < 0.0) {
         return 1.0 / dpow_default(a, -b);
      }

      double p = 1.0;
      int whole = (int)b;

      for (double v = a; whole > 0; v *= v) {
         if ((whole & 1) != 0) {
            p *= v;
         }

         whole >>= 1;
      }

      if ((b = b - whole) > 0.0) {
         for (int frac = (int)(65536.0 * b); (frac & 65535) != 0; frac <<= 1) {
            a = Math.sqrt(a);
            if ((frac & 32768) != 0) {
               p *= a;
            }
         }
      }

      return p;
   }

   protected abstract static class BinaryOp extends TwoArgFunction {
      @Override
      public LuaValue call(LuaValue x, LuaValue y) {
         return valueOf(this.call(x.checkdouble(), y.checkdouble()));
      }

      protected abstract double call(double var1, double var3);
   }

   protected abstract static class UnaryOp extends OneArgFunction {
      @Override
      public LuaValue call(LuaValue arg) {
         return valueOf(this.call(arg.checkdouble()));
      }

      protected abstract double call(double var1);
   }

   static final class abs extends MathLib.UnaryOp {
      @Override
      protected double call(double d) {
         return Math.abs(d);
      }
   }

   static final class ceil extends MathLib.UnaryOp {
      @Override
      protected double call(double d) {
         return Math.ceil(d);
      }
   }

   static final class cos extends MathLib.UnaryOp {
      @Override
      protected double call(double d) {
         return Math.cos(d);
      }
   }

   static final class deg extends MathLib.UnaryOp {
      @Override
      protected double call(double d) {
         return Math.toDegrees(d);
      }
   }

   static final class exp extends MathLib.UnaryOp {
      final MathLib mathlib;

      exp(MathLib mathlib) {
         this.mathlib = mathlib;
      }

      @Override
      protected double call(double d) {
         return this.mathlib.dpow_lib(Math.E, d);
      }
   }

   static final class floor extends MathLib.UnaryOp {
      @Override
      protected double call(double d) {
         return Math.floor(d);
      }
   }

   static final class fmod extends TwoArgFunction {
      @Override
      public LuaValue call(LuaValue xv, LuaValue yv) {
         if (yv.checkdouble() == 0.0) {
            return LuaDouble.NAN;
         } else {
            return xv.islong() && yv.islong() ? valueOf(xv.tolong() % yv.tolong()) : valueOf(xv.checkdouble() % yv.checkdouble());
         }
      }
   }

   static class frexp extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         double x = args.checkdouble(1);
         if (x == 0.0) {
            return varargsOf(ZERO, ZERO);
         }

         long bits = Double.doubleToLongBits(x);
         double m = ((bits & 4503599627370495L) + 4503599627370496L) * (bits >= 0L ? 1.110223E-16F : -1.110223E-16F);
         double e = ((int)(bits >> 52) & 2047) - 1022;
         return varargsOf(valueOf(m), valueOf(e));
      }
   }

   static final class ldexp extends MathLib.BinaryOp {
      @Override
      protected double call(double x, double y) {
         return x * Double.longBitsToDouble((long)y + 1023L << 52);
      }
   }

   static class max extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         LuaValue m = args.checknumber(1);
         int i = 2;

         for (int n = args.narg(); i <= n; i++) {
            LuaValue v = args.checknumber(i);
            if (m.lt_b(v)) {
               m = v;
            }
         }

         return m;
      }
   }

   static class min extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         LuaValue m = args.checknumber(1);
         int i = 2;

         for (int n = args.narg(); i <= n; i++) {
            LuaValue v = args.checknumber(i);
            if (v.lt_b(m)) {
               m = v;
            }
         }

         return m;
      }
   }

   static class modf extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         LuaValue n = args.arg1();
         if (n.islong()) {
            return varargsOf(n.tonumber(), valueOf(0.0));
         }

         double x = n.checkdouble();
         double intPart = x > 0.0 ? Math.floor(x) : Math.ceil(x);
         double fracPart = x == intPart ? 0.0 : x - intPart;
         return varargsOf(valueOf(intPart), valueOf(fracPart));
      }
   }

   static final class pow extends MathLib.BinaryOp {
      @Override
      protected double call(double x, double y) {
         return MathLib.dpow_default(x, y);
      }
   }

   static final class rad extends MathLib.UnaryOp {
      @Override
      protected double call(double d) {
         return Math.toRadians(d);
      }
   }

   static class random extends LibFunction {
      Random random = new Random();

      @Override
      public LuaValue call() {
         return valueOf(this.random.nextDouble());
      }

      @Override
      public LuaValue call(LuaValue a) {
         int m = a.checkint();
         if (m < 1) {
            argerror(1, "interval is empty");
         }

         return valueOf(1 + this.random.nextInt(m));
      }

      @Override
      public LuaValue call(LuaValue a, LuaValue b) {
         int m = a.checkint();
         int n = b.checkint();
         if (n < m) {
            argerror(2, "interval is empty");
         }

         return valueOf(m + this.random.nextInt(n + 1 - m));
      }
   }

   static class randomseed extends OneArgFunction {
      final MathLib.random random;

      randomseed(MathLib.random random) {
         this.random = random;
      }

      @Override
      public LuaValue call(LuaValue arg) {
         long seed = arg.checklong();
         this.random.random = new Random(seed);
         return NONE;
      }
   }

   static final class sin extends MathLib.UnaryOp {
      @Override
      protected double call(double d) {
         return Math.sin(d);
      }
   }

   static final class sqrt extends MathLib.UnaryOp {
      @Override
      protected double call(double d) {
         return Math.sqrt(d);
      }
   }

   static final class tan extends MathLib.UnaryOp {
      @Override
      protected double call(double d) {
         return Math.tan(d);
      }
   }
}
