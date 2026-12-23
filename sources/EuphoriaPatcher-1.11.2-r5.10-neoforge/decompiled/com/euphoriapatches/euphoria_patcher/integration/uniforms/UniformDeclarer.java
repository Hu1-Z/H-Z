package com.euphoriapatches.euphoria_patcher.integration.uniforms;

import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;

public interface UniformDeclarer {
   void uniform1b(String var1, BooleanSupplier var2);

   void uniform1i(String var1, IntSupplier var2);

   void uniform1f(String var1, DoubleSupplier var2);

   void uniform2f(String var1, DoubleSupplier var2, DoubleSupplier var3);

   void uniform2i(String var1, IntSupplier var2, IntSupplier var3);

   void uniform3f(String var1, DoubleSupplier var2, DoubleSupplier var3, DoubleSupplier var4);

   void uniform3i(String var1, IntSupplier var2, IntSupplier var3, IntSupplier var4);

   void uniform3d(String var1, DoubleSupplier var2, DoubleSupplier var3, DoubleSupplier var4);

   void uniform4f(String var1, DoubleSupplier var2, DoubleSupplier var3, DoubleSupplier var4, DoubleSupplier var5);

   default void uniform1b(String name, BooleanSupplier value, UniformDeclarer.Frequency freq) {
      this.uniform1b(name, value);
   }

   default void uniform1i(String name, IntSupplier value, UniformDeclarer.Frequency freq) {
      this.uniform1i(name, value);
   }

   default void uniform1f(String name, DoubleSupplier value, UniformDeclarer.Frequency freq) {
      this.uniform1f(name, value);
   }

   default void uniform2f(String name, DoubleSupplier x, DoubleSupplier y, UniformDeclarer.Frequency freq) {
      this.uniform2f(name, x, y);
   }

   default void uniform2i(String name, IntSupplier x, IntSupplier y, UniformDeclarer.Frequency freq) {
      this.uniform2i(name, x, y);
   }

   default void uniform3f(String name, DoubleSupplier x, DoubleSupplier y, DoubleSupplier z, UniformDeclarer.Frequency freq) {
      this.uniform3f(name, x, y, z);
   }

   default void uniform3i(String name, IntSupplier x, IntSupplier y, IntSupplier z, UniformDeclarer.Frequency freq) {
      this.uniform3i(name, x, y, z);
   }

   default void uniform3d(String name, DoubleSupplier x, DoubleSupplier y, DoubleSupplier z, UniformDeclarer.Frequency freq) {
      this.uniform3d(name, x, y, z);
   }

   default void uniform4f(String name, DoubleSupplier x, DoubleSupplier y, DoubleSupplier z, DoubleSupplier w, UniformDeclarer.Frequency freq) {
      this.uniform4f(name, x, y, z, w);
   }

   enum Frequency {
      ONCE,
      PER_TICK,
      PER_FRAME;
   }
}
