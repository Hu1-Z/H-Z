package com.euphoriapatches.euphoria_patcher.integration.uniforms;

import com.euphoriapatches.euphoria_patcher.integration.Target;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public class IrisUniformBridge implements UniformDeclarer {
   private static boolean initialized = false;
   private static final Object[] irisFrequencies = new Object[UniformDeclarer.Frequency.values().length];
   private static final Map<String, Method> methodCache = new HashMap<>();
   private static final Map<String, Class<?>> vectorClasses = new HashMap<>();
   private final Object uniforms;

   public IrisUniformBridge(Object uniforms) {
      this.uniforms = uniforms;
   }

   public static void addEuphoriaUniforms(Object uniforms, Target target) {
      if (!initialized) {
         init(uniforms, target);
      }

      EuphoriaUniforms.declareAll(new IrisUniformBridge(uniforms));
      debugLog("Declared Euphoria uniforms for " + target);
   }

   private static void init(Object uniforms, Target target) {
      try {
         String packageName = target == Target.IRIS_LEGACY ? "net.coderbot.iris" : "net.irisshaders.iris";
         Class<?> enumClass = Class.forName(packageName + ".gl.uniform.UniformUpdateFrequency");
         Object[] constants = enumClass.getEnumConstants();

         for (Object constant : constants) {
            String name = ((Enum)constant).name();

            try {
               UniformDeclarer.Frequency freq = UniformDeclarer.Frequency.valueOf(name);
               irisFrequencies[freq.ordinal()] = constant;
            } catch (IllegalArgumentException var15) {
            }
         }

         for (Method method : uniforms.getClass().getMethods()) {
            String name = method.getName();
            if (name.startsWith("uniform") && method.getParameterCount() == 3) {
               Class<?> paramType = method.getParameterTypes()[2];
               String signature = name + "_" + paramType.getSimpleName();
               methodCache.put(signature, method);
               if (paramType == Supplier.class) {
                  Type genericParameterType = method.getGenericParameterTypes()[2];
                  if (genericParameterType instanceof ParameterizedType) {
                     Type[] actualTypeArguments = ((ParameterizedType)genericParameterType).getActualTypeArguments();
                     if (actualTypeArguments.length == 1 && actualTypeArguments[0] instanceof Class) {
                        Class<?> vectorClass = (Class<?>)actualTypeArguments[0];
                        vectorClasses.put(name, vectorClass);
                     }
                  }
               }
            }
         }

         initialized = true;
         debugLog("Initialized full uniform reflection cache for " + target);
      } catch (Exception e) {
         debugLog("Failed to initialize uniform reflection cache: " + e.getMessage());
      }
   }

   private void invoke(String methodName, String supplierTypeName, UniformDeclarer.Frequency freq, String name, Object supplier) {
      Object irisFreq = irisFrequencies[freq.ordinal()];
      if (irisFreq != null) {
         Method targetMethod = methodCache.get(methodName + "_" + supplierTypeName);
         if (targetMethod != null) {
            try {
               targetMethod.invoke(this.uniforms, irisFreq, name, supplier);
            } catch (Exception e) {
               debugLog("Failed to invoke " + methodName + " for uniform '" + name + "': " + e.getMessage());
            }
         } else {
            debugLog("Method not found in cache: " + methodName + " with parameter " + supplierTypeName);
         }
      }
   }

   @Override
   public void uniform1i(String name, IntSupplier value, UniformDeclarer.Frequency freq) {
      this.invoke("uniform1i", "IntSupplier", freq, name, value);
   }

   @Override
   public void uniform1b(String name, BooleanSupplier value, UniformDeclarer.Frequency freq) {
      this.invoke("uniform1b", "BooleanSupplier", freq, name, value);
   }

   @Override
   public void uniform1f(String name, DoubleSupplier value, UniformDeclarer.Frequency freq) {
      this.invoke("uniform1f", "DoubleSupplier", freq, name, value);
   }

   public void uniform1f(String name, IntSupplier value, UniformDeclarer.Frequency freq) {
      this.invoke("uniform1f", "IntSupplier", freq, name, value);
   }

   @Override
   public void uniform2f(String name, DoubleSupplier x, DoubleSupplier y, UniformDeclarer.Frequency freq) {
      IrisVectorBridge.ReusableVector2f bridge = new IrisVectorBridge.ReusableVector2f(vectorClasses.get("uniform2f"));
      Supplier<Object> runtimeSupplier = () -> {
         bridge.update((float)x.getAsDouble(), (float)y.getAsDouble());
         return bridge.getActualIrisVector();
      };
      this.invoke("uniform2f", "Supplier", freq, name, runtimeSupplier);
   }

   @Override
   public void uniform2i(String name, IntSupplier x, IntSupplier y, UniformDeclarer.Frequency freq) {
      IrisVectorBridge.ReusableVector2i bridge = new IrisVectorBridge.ReusableVector2i(vectorClasses.get("uniform2i"));
      Supplier<Object> runtimeSupplier = () -> {
         bridge.update(x.getAsInt(), y.getAsInt());
         return bridge.getActualIrisVector();
      };
      this.invoke("uniform2i", "Supplier", freq, name, runtimeSupplier);
   }

   @Override
   public void uniform3f(String name, DoubleSupplier x, DoubleSupplier y, DoubleSupplier z, UniformDeclarer.Frequency freq) {
      IrisVectorBridge.ReusableVector3f bridge = new IrisVectorBridge.ReusableVector3f(vectorClasses.get("uniform3f"));
      Supplier<Object> runtimeSupplier = () -> {
         bridge.update((float)x.getAsDouble(), (float)y.getAsDouble(), (float)z.getAsDouble());
         return bridge.getActualIrisVector();
      };
      this.invoke("uniform3f", "Supplier", freq, name, runtimeSupplier);
   }

   @Override
   public void uniform3i(String name, IntSupplier x, IntSupplier y, IntSupplier z, UniformDeclarer.Frequency freq) {
      IrisVectorBridge.ReusableVector3i bridge = new IrisVectorBridge.ReusableVector3i(vectorClasses.get("uniform3i"));
      Supplier<Object> runtimeSupplier = () -> {
         bridge.update(x.getAsInt(), y.getAsInt(), z.getAsInt());
         return bridge.getActualIrisVector();
      };
      this.invoke("uniform3i", "Supplier", freq, name, runtimeSupplier);
   }

   @Override
   public void uniform3d(String name, DoubleSupplier x, DoubleSupplier y, DoubleSupplier z, UniformDeclarer.Frequency freq) {
      IrisVectorBridge.ReusableVector3d bridge = new IrisVectorBridge.ReusableVector3d(vectorClasses.get("uniform3d"));
      Supplier<Object> runtimeSupplier = () -> {
         bridge.update(x.getAsDouble(), y.getAsDouble(), z.getAsDouble());
         return bridge.getActualIrisVector();
      };
      this.invoke("uniform3d", "Supplier", freq, name, runtimeSupplier);
   }

   @Override
   public void uniform4f(String name, DoubleSupplier x, DoubleSupplier y, DoubleSupplier z, DoubleSupplier w, UniformDeclarer.Frequency freq) {
      IrisVectorBridge.ReusableVector4f bridge = new IrisVectorBridge.ReusableVector4f(vectorClasses.get("uniform4f"));
      Supplier<Object> runtimeSupplier = () -> {
         bridge.update((float)x.getAsDouble(), (float)y.getAsDouble(), (float)z.getAsDouble(), (float)w.getAsDouble());
         return bridge.getActualIrisVector();
      };
      this.invoke("uniform4f", "Supplier", freq, name, runtimeSupplier);
   }

   @Override
   public void uniform1b(String name, BooleanSupplier value) {
      this.uniform1b(name, value, UniformDeclarer.Frequency.PER_FRAME);
   }

   @Override
   public void uniform1i(String name, IntSupplier value) {
      this.uniform1i(name, value, UniformDeclarer.Frequency.PER_FRAME);
   }

   @Override
   public void uniform1f(String name, DoubleSupplier value) {
      this.uniform1f(name, value, UniformDeclarer.Frequency.PER_FRAME);
   }

   @Override
   public void uniform2f(String name, DoubleSupplier x, DoubleSupplier y) {
      this.uniform2f(name, x, y, UniformDeclarer.Frequency.PER_FRAME);
   }

   @Override
   public void uniform2i(String name, IntSupplier x, IntSupplier y) {
      this.uniform2i(name, x, y, UniformDeclarer.Frequency.PER_FRAME);
   }

   @Override
   public void uniform3f(String name, DoubleSupplier x, DoubleSupplier y, DoubleSupplier z) {
      this.uniform3f(name, x, y, z, UniformDeclarer.Frequency.PER_FRAME);
   }

   @Override
   public void uniform3i(String name, IntSupplier x, IntSupplier y, IntSupplier z) {
      this.uniform3i(name, x, y, z, UniformDeclarer.Frequency.PER_FRAME);
   }

   @Override
   public void uniform3d(String name, DoubleSupplier x, DoubleSupplier y, DoubleSupplier z) {
      this.uniform3d(name, x, y, z, UniformDeclarer.Frequency.PER_FRAME);
   }

   @Override
   public void uniform4f(String name, DoubleSupplier x, DoubleSupplier y, DoubleSupplier z, DoubleSupplier w) {
      this.uniform4f(name, x, y, z, w, UniformDeclarer.Frequency.PER_FRAME);
   }

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[IrisUniformBridge] " + message);
   }
}
