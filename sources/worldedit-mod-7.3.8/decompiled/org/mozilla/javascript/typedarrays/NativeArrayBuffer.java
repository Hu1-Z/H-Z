package org.mozilla.javascript.typedarrays;

import org.mozilla.javascript.Context;
import org.mozilla.javascript.IdFunctionObject;
import org.mozilla.javascript.IdScriptableObject;
import org.mozilla.javascript.ScriptRuntime;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.Undefined;

public class NativeArrayBuffer extends IdScriptableObject {
   private static final long serialVersionUID = 3110411773054879549L;
   public static final String CLASS_NAME = "ArrayBuffer";
   private static final byte[] EMPTY_BUF = new byte[0];
   final byte[] buffer;
   private static final int Id_constructor = 1;
   private static final int Id_slice = 2;
   private static final int MAX_PROTOTYPE_ID = 2;
   private static final int ConstructorId_isView = -1;
   private static final int Id_byteLength = 1;
   private static final int MAX_INSTANCE_ID = 1;

   @Override
   public String getClassName() {
      return "ArrayBuffer";
   }

   public static void init(Context cx, Scriptable scope, boolean sealed) {
      NativeArrayBuffer na = new NativeArrayBuffer();
      na.exportAsJSClass(2, scope, sealed);
   }

   public NativeArrayBuffer() {
      this.buffer = EMPTY_BUF;
   }

   public NativeArrayBuffer(double len) {
      if (len >= 2.147483647E9) {
         throw ScriptRuntime.rangeError("length parameter (" + len + ") is too large ");
      }

      if (len == Double.NEGATIVE_INFINITY) {
         throw ScriptRuntime.rangeError("Negative array length " + len);
      }

      if (len <= -1.0) {
         throw ScriptRuntime.rangeError("Negative array length " + len);
      }

      int intLen = ScriptRuntime.toInt32(len);
      if (intLen < 0) {
         throw ScriptRuntime.rangeError("Negative array length " + len);
      }

      if (intLen == 0) {
         this.buffer = EMPTY_BUF;
      } else {
         this.buffer = new byte[intLen];
      }
   }

   public int getLength() {
      return this.buffer.length;
   }

   public byte[] getBuffer() {
      return this.buffer;
   }

   public NativeArrayBuffer slice(double s, double e) {
      int end = ScriptRuntime.toInt32(Math.max(0.0, Math.min(this.buffer.length, e < 0.0 ? this.buffer.length + e : e)));
      int start = ScriptRuntime.toInt32(Math.min(end, Math.max(0.0, s < 0.0 ? this.buffer.length + s : s)));
      int len = end - start;
      NativeArrayBuffer newBuf = new NativeArrayBuffer(len);
      System.arraycopy(this.buffer, start, newBuf.buffer, 0, len);
      return newBuf;
   }

   @Override
   public Object execIdCall(IdFunctionObject f, Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
      if (!f.hasTag("ArrayBuffer")) {
         return super.execIdCall(f, cx, scope, thisObj, args);
      }

      int id = f.methodId();
      switch (id) {
         case -1:
            return isArg(args, 0) && args[0] instanceof NativeArrayBufferView;
         case 0:
         default:
            throw new IllegalArgumentException(String.valueOf(id));
         case 1:
            double length = isArg(args, 0) ? ScriptRuntime.toNumber(args[0]) : 0.0;
            return new NativeArrayBuffer(length);
         case 2:
            NativeArrayBuffer self = realThis(thisObj, f);
            double start = isArg(args, 0) ? ScriptRuntime.toNumber(args[0]) : 0.0;
            double end = isArg(args, 1) ? ScriptRuntime.toNumber(args[1]) : self.buffer.length;
            return self.slice(start, end);
      }
   }

   private static NativeArrayBuffer realThis(Scriptable thisObj, IdFunctionObject f) {
      if (!(thisObj instanceof NativeArrayBuffer)) {
         throw incompatibleCallError(f);
      } else {
         return (NativeArrayBuffer)thisObj;
      }
   }

   private static boolean isArg(Object[] args, int i) {
      return args.length > i && !Undefined.instance.equals(args[i]);
   }

   @Override
   protected void initPrototypeId(int id) {
      String s;
      int arity;
      switch (id) {
         case 1:
            arity = 1;
            s = "constructor";
            break;
         case 2:
            arity = 2;
            s = "slice";
            break;
         default:
            throw new IllegalArgumentException(String.valueOf(id));
      }

      this.initPrototypeMethod("ArrayBuffer", id, s, arity);
   }

   @Override
   protected int findPrototypeId(String s) {
      int id = 0;
      String X = null;
      int s_length = s.length();
      if (s_length == 5) {
         X = "slice";
         id = 2;
      } else if (s_length == 11) {
         X = "constructor";
         id = 1;
      }

      if (X != null && X != s && !X.equals(s)) {
         id = 0;
      }

      return id;
   }

   @Override
   protected void fillConstructorProperties(IdFunctionObject ctor) {
      this.addIdFunctionProperty(ctor, "ArrayBuffer", -1, "isView", 1);
   }

   @Override
   protected int getMaxInstanceId() {
      return 1;
   }

   @Override
   protected String getInstanceIdName(int id) {
      return id == 1 ? "byteLength" : super.getInstanceIdName(id);
   }

   @Override
   protected Object getInstanceIdValue(int id) {
      return id == 1 ? ScriptRuntime.wrapInt(this.buffer.length) : super.getInstanceIdValue(id);
   }

   @Override
   protected int findInstanceIdInfo(String s) {
      return "byteLength".equals(s) ? instanceIdInfo(5, 1) : super.findInstanceIdInfo(s);
   }
}
