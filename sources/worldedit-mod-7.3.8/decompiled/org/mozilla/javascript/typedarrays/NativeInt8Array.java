package org.mozilla.javascript.typedarrays;

import org.mozilla.javascript.Context;
import org.mozilla.javascript.IdFunctionObject;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.Undefined;

public class NativeInt8Array extends NativeTypedArrayView<Byte> {
   private static final long serialVersionUID = -3349419704390398895L;
   private static final String CLASS_NAME = "Int8Array";

   public NativeInt8Array() {
   }

   public NativeInt8Array(NativeArrayBuffer ab, int off, int len) {
      super(ab, off, len, len);
   }

   public NativeInt8Array(int len) {
      this(new NativeArrayBuffer(len), 0, len);
   }

   @Override
   public String getClassName() {
      return "Int8Array";
   }

   public static void init(Context cx, Scriptable scope, boolean sealed) {
      NativeInt8Array a = new NativeInt8Array();
      a.exportAsJSClass(6, scope, sealed);
   }

   protected NativeInt8Array construct(NativeArrayBuffer ab, int off, int len) {
      return new NativeInt8Array(ab, off, len);
   }

   @Override
   public int getBytesPerElement() {
      return 1;
   }

   protected NativeInt8Array realThis(Scriptable thisObj, IdFunctionObject f) {
      if (!(thisObj instanceof NativeInt8Array)) {
         throw incompatibleCallError(f);
      } else {
         return (NativeInt8Array)thisObj;
      }
   }

   @Override
   protected Object js_get(int index) {
      return this.checkIndex(index) ? Undefined.instance : ByteIo.readInt8(this.arrayBuffer.buffer, index + this.offset);
   }

   @Override
   protected Object js_set(int index, Object c) {
      if (this.checkIndex(index)) {
         return Undefined.instance;
      }

      int val = Conversions.toInt8(c);
      ByteIo.writeInt8(this.arrayBuffer.buffer, index + this.offset, val);
      return null;
   }

   public Byte get(int i) {
      if (this.checkIndex(i)) {
         throw new IndexOutOfBoundsException();
      } else {
         return (Byte)this.js_get(i);
      }
   }

   public Byte set(int i, Byte aByte) {
      if (this.checkIndex(i)) {
         throw new IndexOutOfBoundsException();
      } else {
         return (Byte)this.js_set(i, aByte);
      }
   }
}
