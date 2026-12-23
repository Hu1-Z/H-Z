package org.mozilla.javascript;

public class JavaScriptException extends RhinoException {
   private static final long serialVersionUID = -7666130513694669293L;
   private Object value;

   @Deprecated
   public JavaScriptException(Object value) {
      this(value, "", 0);
   }

   public JavaScriptException(Object value, String sourceName, int lineNumber) {
      this.recordErrorOrigin(sourceName, lineNumber, null, 0);
      this.value = value;
      if (value instanceof NativeError && Context.getContext().hasFeature(10)) {
         NativeError error = (NativeError)value;
         if (!error.has("fileName", error)) {
            error.put("fileName", error, sourceName);
         }

         if (!error.has("lineNumber", error)) {
            error.put("lineNumber", error, lineNumber);
         }

         error.setStackProvider(this);
      }
   }

   @Override
   public String details() {
      if (this.value == null) {
         return "null";
      }

      if (this.value instanceof NativeError) {
         return this.value.toString();
      }

      try {
         return ScriptRuntime.toString(this.value);
      } catch (RuntimeException rte) {
         return this.value instanceof Scriptable ? ScriptRuntime.defaultObjectToString((Scriptable)this.value) : this.value.toString();
      }
   }

   public Object getValue() {
      return this.value;
   }

   @Deprecated
   public String getSourceName() {
      return this.sourceName();
   }

   @Deprecated
   public int getLineNumber() {
      return this.lineNumber();
   }
}
