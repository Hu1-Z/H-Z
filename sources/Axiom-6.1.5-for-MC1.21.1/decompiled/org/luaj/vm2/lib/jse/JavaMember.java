package org.luaj.vm2.lib.jse;

import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

abstract class JavaMember extends VarArgFunction {
   static final int METHOD_MODIFIERS_VARARGS = 128;
   final CoerceLuaToJava.Coercion[] fixedargs;
   final CoerceLuaToJava.Coercion varargs;

   protected JavaMember(Class[] params, int modifiers) {
      boolean isvarargs = (modifiers & 128) != 0;
      this.fixedargs = new CoerceLuaToJava.Coercion[isvarargs ? params.length - 1 : params.length];

      for (int i = 0; i < this.fixedargs.length; i++) {
         this.fixedargs[i] = CoerceLuaToJava.getCoercion(params[i]);
      }

      this.varargs = isvarargs ? CoerceLuaToJava.getCoercion(params[params.length - 1]) : null;
   }

   int score(Varargs args) {
      int n = args.narg();
      int s = n > this.fixedargs.length ? CoerceLuaToJava.SCORE_WRONG_TYPE * (n - this.fixedargs.length) : 0;

      for (int j = 0; j < this.fixedargs.length; j++) {
         s += this.fixedargs[j].score(args.arg(j + 1));
      }

      if (this.varargs != null) {
         for (int k = this.fixedargs.length; k < n; k++) {
            s += this.varargs.score(args.arg(k + 1));
         }
      }

      return s;
   }

   protected Object[] convertArgs(Varargs args) {
      Object[] a;
      if (this.varargs == null) {
         a = new Object[this.fixedargs.length];

         for (int i = 0; i < a.length; i++) {
            a[i] = this.fixedargs[i].coerce(args.arg(i + 1));
         }
      } else {
         int n = Math.max(this.fixedargs.length, args.narg());
         a = new Object[n];

         for (int i = 0; i < this.fixedargs.length; i++) {
            a[i] = this.fixedargs[i].coerce(args.arg(i + 1));
         }

         for (int i = this.fixedargs.length; i < n; i++) {
            a[i] = this.varargs.coerce(args.arg(i + 1));
         }
      }

      return a;
   }
}
