package org.mozilla.javascript.typedarrays;

import org.mozilla.javascript.Context;
import org.mozilla.javascript.IdFunctionObject;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.Undefined;

public class NativeUint32Array extends NativeTypedArrayView<Long> {
   private static final long serialVersionUID = -7987831421954144244L;
   private static final String CLASS_NAME = "Uint32Array";
   private static final int BYTES_PER_ELEMENT = 4;

   public NativeUint32Array() {
   }

   public NativeUint32Array(NativeArrayBuffer ab, int off, int len) {
      super(ab, off, len, len * 4);
   }

   public NativeUint32Array(int len) {
      this(new NativeArrayBuffer(len * 4.0), 0, len);
   }

   @Override
   public String getClassName() {
      return "Uint32Array";
   }

   public static void init(Context cx, Scriptable scope, boolean sealed) {
      NativeUint32Array a = new NativeUint32Array();
      a.exportAsJSClass(6, scope, sealed);
   }

   protected NativeUint32Array construct(NativeArrayBuffer ab, int off, int len) {
      return new NativeUint32Array(ab, off, len);
   }

   @Override
   public int getBytesPerElement() {
      return 4;
   }

   protected NativeUint32Array realThis(Scriptable thisObj, IdFunctionObject f) {
      if (!(thisObj instanceof NativeUint32Array)) {
         throw incompatibleCallError(f);
      } else {
         return (NativeUint32Array)thisObj;
      }
   }

   @Override
   protected Object js_get(int index) {
      return this.checkIndex(index) ? Undefined.instance : ByteIo.readUint32(this.arrayBuffer.buffer, index * 4 + this.offset, useLittleEndian());
   }

   @Override
   protected Object js_set(int index, Object c) {
      if (this.checkIndex(index)) {
         return Undefined.instance;
      }

      long val = Conversions.toUint32(c);
      ByteIo.writeUint32(this.arrayBuffer.buffer, index * 4 + this.offset, val, useLittleEndian());
      return null;
   }

   public Long get(int i) {
      if (this.checkIndex(i)) {
         throw new IndexOutOfBoundsException();
      } else {
         return (Long)this.js_get(i);
      }
   }

   public Long set(int i, Long aByte) {
      if (this.checkIndex(i)) {
         throw new IndexOutOfBoundsException();
      } else {
         return (Long)this.js_set(i, aByte);
      }
   }
}
