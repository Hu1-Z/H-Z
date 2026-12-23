package org.admany.taczt.platform.v21.client.gpu;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import java.util.List;
import org.admany.taczt.platform.v21.TacztForge;

public final class IrisGpuBridge {
   private static boolean checked;
   private static IrisGpuBridge bridge;
   public final VertexFormat format;
   public final VertexFormat transformFeedbackFormat;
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
      this.format = (VertexFormat)Class.forName("net.irisshaders.iris.vertices.IrisVertexFormats", true, loader).getField("ENTITY").get(null);
      if (!supportsEntityFormat(this.format)) {
         throw new IllegalStateException("Unsupported Iris entity layout: " + this.format);
      }

      this.transformFeedbackFormat = paddedTransformFeedbackFormat(this.format);
   }

   static boolean supportsEntityFormat(VertexFormat format) {
      if (format != null && format.getElements().size() >= DefaultVertexFormat.NEW_ENTITY.getElements().size()) {
         for (int i = 0; i < DefaultVertexFormat.NEW_ENTITY.getElements().size(); i++) {
            if (!((VertexFormatElement)format.getElements().get(i)).equals(DefaultVertexFormat.NEW_ENTITY.getElements().get(i))) {
               return false;
            }
         }

         int[] sizes = new int[3];
         int[] offsets = new int[3];
         List<String> names = format.getElementAttributeNames();
         String[] extended = new String[]{"iris_Entity", "mc_midTexCoord", "at_tangent"};

         for (int i = 0; i < sizes.length; i++) {
            int index = names.indexOf(extended[i]);
            if (index < 0) {
               return false;
            }

            VertexFormatElement element = (VertexFormatElement)format.getElements().get(index);
            sizes[i] = elementSize(element);
            offsets[i] = elementOffset(format, index);
         }

         return supportsIrisEntityLayout(format.getVertexSize(), format.getElements().size(), format.getElementAttributeNames(), sizes, offsets);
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

   static VertexFormat paddedTransformFeedbackFormat(VertexFormat format) {
      if (!supportsEntityFormat(format)) {
         throw new IllegalArgumentException("Unsupported Iris entity layout: " + format);
      }

      VertexFormat result = IrisVertexFormats.feedbackFormat(format);
      if (result.getVertexSize() != 56) {
         throw new IllegalStateException("Unexpected Iris feedback stride: " + result.getVertexSize());
      }

      for (int i = 0; i < format.getElements().size(); i++) {
         if (elementOffset(result, i) != elementOffset(format, i)) {
            throw new IllegalStateException("Iris feedback offset changed for " + (String)format.getElementAttributeNames().get(i));
         }
      }

      return result;
   }

   private static int elementSize(VertexFormatElement element) {
      return element.byteSize();
   }

   private static int elementOffset(VertexFormat format, int index) {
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
