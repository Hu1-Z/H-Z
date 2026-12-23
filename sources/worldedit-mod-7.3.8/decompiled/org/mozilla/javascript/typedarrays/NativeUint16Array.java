package org.mozilla.javascript.typedarrays;

import org.mozilla.javascript.Context;
import org.mozilla.javascript.IdFunctionObject;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.Undefined;

public class NativeUint16Array extends NativeTypedArrayView<Integer> {
   private static final long serialVersionUID = 7700018949434240321L;
   private static final String CLASS_NAME = "Uint16Array";
   private static final int BYTES_PER_ELEMENT = 2;

   public NativeUint16Array() {
   }

   public NativeUint16Array(NativeArrayBuffer ab, int off, int len) {
      super(ab, off, len, len * 2);
   }

   public NativeUint16Array(int len) {
      this(new NativeArrayBuffer(len * 2.0), 0, len);
   }

   @Override
   public String getClassName() {
      return "Uint16Array";
   }

   public static void init(Context cx, Scriptable scope, boolean sealed) {
      NativeUint16Array a = new NativeUint16Array();
      a.exportAsJSClass(6, scope, sealed);
   }

   protected NativeUint16Array construct(NativeArrayBuffer ab, int off, int len) {
      return new NativeUint16Array(ab, off, len);
   }

   @Override
   public int getBytesPerElement() {
      return 2;
   }

   protected NativeUint16Array realThis(Scriptable thisObj, IdFunctionObject f) {
      if (!(thisObj instanceof NativeUint16Array)) {
         throw incompatibleCallError(f);
      } else {
         return (NativeUint16Array)thisObj;
      }
   }

   @Override
   protected Object js_get(int index) {
      return this.checkIndex(index) ? Undefined.instance : ByteIo.readUint16(this.arrayBuffer.buffer, index * 2 + this.offset, useLittleEndian());
   }

   @Override
   protected Object js_set(int index, Object c) {
      if (this.checkIndex(index)) {
         return Undefined.instance;
      }

      int val = Conversions.toUint16(c);
      ByteIo.writeUint16(this.arrayBuffer.buffer, index * 2 + this.offset, val, useLittleEndian());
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
