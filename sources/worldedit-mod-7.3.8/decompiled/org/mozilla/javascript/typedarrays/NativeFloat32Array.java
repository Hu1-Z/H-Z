package org.mozilla.javascript.typedarrays;

import org.mozilla.javascript.Context;
import org.mozilla.javascript.IdFunctionObject;
import org.mozilla.javascript.ScriptRuntime;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.Undefined;

public class NativeFloat32Array extends NativeTypedArrayView<Float> {
   private static final long serialVersionUID = -8963461831950499340L;
   private static final String CLASS_NAME = "Float32Array";
   private static final int BYTES_PER_ELEMENT = 4;

   public NativeFloat32Array() {
   }

   public NativeFloat32Array(NativeArrayBuffer ab, int off, int len) {
      super(ab, off, len, len * 4);
   }

   public NativeFloat32Array(int len) {
      this(new NativeArrayBuffer(len * 4.0), 0, len);
   }

   @Override
   public String getClassName() {
      return "Float32Array";
   }

   public static void init(Context cx, Scriptable scope, boolean sealed) {
      NativeFloat32Array a = new NativeFloat32Array();
      a.exportAsJSClass(6, scope, sealed);
   }

   protected NativeFloat32Array construct(NativeArrayBuffer ab, int off, int len) {
      return new NativeFloat32Array(ab, off, len);
   }

   @Override
   public int getBytesPerElement() {
      return 4;
   }

   protected NativeFloat32Array realThis(Scriptable thisObj, IdFunctionObject f) {
      if (!(thisObj instanceof NativeFloat32Array)) {
         throw incompatibleCallError(f);
      } else {
         return (NativeFloat32Array)thisObj;
      }
   }

   @Override
   protected Object js_get(int index) {
      return this.checkIndex(index) ? Undefined.instance : ByteIo.readFloat32(this.arrayBuffer.buffer, index * 4 + this.offset, useLittleEndian());
   }

   @Override
   protected Object js_set(int index, Object c) {
      if (this.checkIndex(index)) {
         return Undefined.instance;
      }

      double val = ScriptRuntime.toNumber(c);
      ByteIo.writeFloat32(this.arrayBuffer.buffer, index * 4 + this.offset, val, useLittleEndian());
      return null;
   }

   public Float get(int i) {
      if (this.checkIndex(i)) {
         throw new IndexOutOfBoundsException();
      } else {
         return (Float)this.js_get(i);
      }
   }

   public Float set(int i, Float aByte) {
      if (this.checkIndex(i)) {
         throw new IndexOutOfBoundsException();
      } else {
         return (Float)this.js_set(i, aByte);
      }
   }
}
