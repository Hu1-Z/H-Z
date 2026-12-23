package crash_assistant_relocated_libs.jexl3.internal;

class ReferenceFrame extends Frame {
   ReferenceFrame(Scope s, Object[] r, int c) {
      super(s, r, c);
   }

   @Override
   Frame newFrame(Scope s, Object[] r, int c) {
      return new ReferenceFrame(s, r, c);
   }

   @Override
   Object capture(int s, boolean lexical) {
      Object o = this.stack[s];
      if (o instanceof CaptureReference) {
         CaptureReference ref = (CaptureReference)o;
         return lexical ? (this.stack[s] = new CaptureReference(ref.get())) : ref;
      } else {
         return this.stack[s] = new CaptureReference(o);
      }
   }

   @Override
   Object get(int s) {
      Object o = this.stack[s];
      return o instanceof CaptureReference ? ((CaptureReference)o).get() : o;
   }

   @Override
   void set(int r, Object value) {
      Object o = this.stack[r];
      if (o instanceof CaptureReference) {
         if (value != Scope.UNDEFINED && value != Scope.UNDECLARED) {
            ((CaptureReference)o).set(value);
         }
      } else {
         this.stack[r] = value;
      }
   }
}
