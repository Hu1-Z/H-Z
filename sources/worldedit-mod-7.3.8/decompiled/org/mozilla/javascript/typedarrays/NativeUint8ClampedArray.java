package org.mozilla.javascript.typedarrays;

import org.mozilla.javascript.Context;
import org.mozilla.javascript.IdFunctionObject;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.Undefined;

public class NativeUint8ClampedArray extends NativeTypedArrayView<Integer> {
   private static final long serialVersionUID = -3349419704390398895L;
   private static final String CLASS_NAME = "Uint8ClampedArray";

   public NativeUint8ClampedArray() {
   }

   public NativeUint8ClampedArray(NativeArrayBuffer ab, int off, int len) {
      super(ab, off, len, len);
   }

   public NativeUint8ClampedArray(int len) {
      this(new NativeArrayBuffer(len), 0, len);
   }

   @Override
   public String getClassName() {
      return "Uint8ClampedArray";
   }

   public static void init(Context cx, Scriptable scope, boolean sealed) {
      NativeUint8ClampedArray a = new NativeUint8ClampedArray();
      a.exportAsJSClass(6, scope, sealed);
   }

   protected NativeUint8ClampedArray construct(NativeArrayBuffer ab, int off, int len) {
      return new NativeUint8ClampedArray(ab, off, len);
   }

   @Override
   public int getBytesPerElement() {
      return 1;
   }

   protected NativeUint8ClampedArray realThis(Scriptable thisObj, IdFunctionObject f) {
      if (!(thisObj instanceof NativeUint8ClampedArray)) {
         throw incompatibleCallError(f);
      } else {
         return (NativeUint8ClampedArray)thisObj;
      }
   }

   @Override
   protected Object js_get(int index) {
      return this.checkIndex(index) ? Undefined.instance : ByteIo.readUint8(this.arrayBuffer.buffer, index + this.offset);
   }

   @Override
   protected Object js_set(int index, Object c) {
      if (this.checkIndex(index)) {
         return Undefined.instance;
      }

      int val = Conversions.toUint8Clamp(c);
      ByteIo.writeUint8(this.arrayBuffer.buffer, index + this.offset, val);
      return null;
   }

   public Integer get(int i) {
      if (this.checkIndex(i)) {
         throw new IndexOutOfBoundsException();
      } else {
         return (Integer)this.js_get(i);
      }
   }

   public Integer set(int i, Integer aByte) {
      if (this.checkIndex(i)) {
         throw new IndexOutOfBoundsException();
      } else {
         return (Integer)this.js_set(i, aByte);
      }
   }
}
