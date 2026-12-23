package org.admany.taczt.platform.fabric.v21.client.gpu;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import java.util.List;
import net.minecraft.class_290;
import net.minecraft.class_293;
import net.minecraft.class_296;
import org.admany.taczt.platform.fabric.v21.TacztForge;

public final class IrisGpuBridge {
   private static boolean checked;
   private static IrisGpuBridge bridge;
   public final class_293 format;
   public final class_293 transformFeedbackFormat;
   private final MethodHandle active;
   private final MethodHandle entity;
   private final MethodHandle blockEntity;
   private final MethodHandle item;
   private final MethodHandle packName;

   private IrisGpuBridge() throws ReflectiveOperationException {
      ClassLoader loader = IrisGpuBridge.class.getClassLoader();
      Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi", true, loader);
      Object instance = api.getMethod("getInstance").invoke(null);
      Lookup lookup = MethodHandles.publicLookup();
      this.active = lookup.findVirtual(api, "isShaderPackInUse", MethodType.methodType(boolean.class)).bindTo(instance);
      this.packName = lookup.findStatic(Class.forName("net.irisshaders.iris.Iris", true, loader), "getCurrentPackName", MethodType.methodType(String.class));
      Class<?> state = Class.forName("net.irisshaders.iris.uniforms.CapturedRenderingState", true, loader);
      Object captured = state.getField("INSTANCE").get(null);
      this.entity = lookup.findVirtual(state, "getCurrentRenderedEntity", MethodType.methodType(int.class)).bindTo(captured);
      this.blockEntity = lookup.findVirtual(state, "getCurrentRenderedBlockEntity", MethodType.methodType(int.class)).bindTo(captured);
      this.item = lookup.findVirtual(state, "getCurrentRenderedItem", MethodType.methodType(int.class)).bindTo(captured);
      this.format = (class_293)Class.forName("net.irisshaders.iris.vertices.IrisVertexFormats", true, loader).getField("ENTITY").get(null);
      if (!supportsEntityFormat(this.format)) {
         throw new IllegalStateException("Unsupported Iris entity layout: " + this.format);
      }

      this.transformFeedbackFormat = paddedTransformFeedbackFormat(this.format);
   }

   static boolean supportsEntityFormat(class_293 format) {
      if (format != null && format.method_1357().size() >= class_290.field_1580.method_1357().size()) {
         for (int i = 0; i < class_290.field_1580.method_1357().size(); i++) {
            if (!((class_296)format.method_1357().get(i)).equals(class_290.field_1580.method_1357().get(i))) {
               return false;
            }
         }

         int[] sizes = new int[3];
         int[] offsets = new int[3];
         List<String> names = format.method_34445();
         String[] extended = new String[]{"iris_Entity", "mc_midTexCoord", "at_tangent"};

         for (int i = 0; i < sizes.length; i++) {
            int index = names.indexOf(extended[i]);
            if (index < 0) {
               return false;
            }

            class_296 element = (class_296)format.method_1357().get(index);
            sizes[i] = elementSize(element);
            offsets[i] = elementOffset(format, index);
         }

         return supportsIrisEntityLayout(format.method_1362(), format.method_1357().size(), format.method_34445(), sizes, offsets);
      } else {
         return false;
      }
   }

   static boolean supportsIrisEntityLayout(int stride, int elementCount, List<String> names, int[] sizes, int[] offsets) {
      if (names != null && names.size() == elementCount) {
         boolean compact = stride == 54 && elementCount == 9;
         boolean padded = stride == 56 && elementCount == 11 && "Padding".equals(names.get(6)) && "Padding2".equals(names.get(10));
         if (!compact && !padded) {
            return false;
         }

         int first = padded ? 7 : 6;
         return "iris_Entity".equals(names.get(first))
            && "mc_midTexCoord".equals(names.get(first + 1))
            && "at_tangent".equals(names.get(first + 2))
            && sizes.length == 3
            && offsets.length == 3
            && sizes[0] == 6
            && sizes[1] == 8
            && sizes[2] == 4
            && offsets[0] == 36
            && offsets[1] == 42
            && offsets[2] == 50;
      } else {
         return false;
      }
   }

   static class_293 paddedTransformFeedbackFormat(class_293 format) {
      if (!supportsEntityFormat(format)) {
         throw new IllegalArgumentException("Unsupported Iris entity layout: " + format);
      }

      class_293 result = IrisVertexFormats.feedbackFormat(format);
      if (result.method_1362() != 56) {
         throw new IllegalStateException("Unexpected Iris feedback stride: " + result.method_1362());
      }

      for (int i = 0; i < format.method_1357().size(); i++) {
         if (elementOffset(result, i) != elementOffset(format, i)) {
            throw new IllegalStateException("Iris feedback offset changed for " + (String)format.method_34445().get(i));
         }
      }

      return result;
   }

   private static int elementSize(class_296 element) {
      return element.method_60847();
   }

   private static int elementOffset(class_293 format, int index) {
      return IrisVertexFormats.elementOffset(format, index);
   }

   public static IrisGpuBridge activeBridge() {
      if (!checked) {
         checked = true;

         try {
            bridge = new IrisGpuBridge();
         } catch (ClassNotFoundException var1) {
         } catch (ReflectiveOperationException | RuntimeException failure) {
            TacztForge.logBenchmark("IRIS_GPU_UNAVAILABLE " + failure);
         }
      }

      return bridge != null && bridge.active() ? bridge : null;
   }

   public static boolean available() {
      activeBridge();
      return bridge != null;
   }

   private boolean active() {
      try {
         return (boolean)this.active.invokeExact();
      } catch (Throwable failure) {
         throw new IllegalStateException("Cannot query Iris shader state", failure);
      }
   }

   public int entity() {
      return id(this.entity);
   }

   public int blockEntity() {
      return id(this.blockEntity);
   }

   public int item() {
      return id(this.item);
   }

   public String packName() {
      try {
         return (String)this.packName.invokeExact();
      } catch (Throwable failure) {
         throw new IllegalStateException("Cannot query Iris pack name", failure);
      }
   }

   private static int id(MethodHandle handle) {
      try {
         return (int)handle.invokeExact();
      } catch (Throwable failure) {
         throw new IllegalStateException("Cannot read Iris entity id", failure);
      }
   }
}
