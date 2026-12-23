package crash_assistant_relocated_libs.jexl3.internal;

import java.util.Arrays;

public class Frame {
   private final Scope scope;
   protected final Object[] stack;
   private final int curried;

   protected Frame(Scope s, Object[] r, int c) {
      String[] symbols = s.getSymbols();
      if (symbols.length != r.length) {
         throw new IllegalArgumentException("Scope and stack frame size mismatch: " + symbols.length + " != " + r.length);
      }

      this.scope = s;
      this.stack = r;
      this.curried = c;
   }

   Frame assign(Object... values) {
      if (this.stack != null) {
         int nparm = this.scope.getArgCount();
         Object[] copy = (Object[])this.stack.clone();
         int ncopy = 0;
         if (values != null && values.length > 0) {
            ncopy = Math.min(nparm - this.curried, Math.min(nparm, values.length));
            System.arraycopy(values, 0, copy, this.curried, ncopy);
         }

         Arrays.fill(copy, this.curried + ncopy, nparm, null);
         return this.newFrame(this.scope, copy, this.curried + ncopy);
      } else {
         return this;
      }
   }

   Frame newFrame(Scope s, Object[] r, int c) {
      return new Frame(s, r, c);
   }

   Object capture(int s, boolean lexical) {
      return this.stack[s];
   }

   Object get(int s) {
      return this.stack[s];
   }

   void set(int r, Object value) {
      this.stack[r] = value;
   }

   public Scope getScope() {
      return this.scope;
   }

   public String[] getUnboundParameters() {
      return this.scope.getParameters(this.curried);
   }

   boolean has(int s) {
      return s >= 0 && s < this.stack.length && this.stack[s] != Scope.UNDECLARED;
   }

   Object[] nocycleStack(Closure closure) {
      Object[] ns = this.stack;

      for (int i = 0; i < this.stack.length; i++) {
         if (this.stack[i] == closure) {
            if (ns == this.stack) {
               ns = (Object[])this.stack.clone();
            }

            ns[i] = Closure.class.hashCode() + i;
         }
      }

      return ns;
   }
}
