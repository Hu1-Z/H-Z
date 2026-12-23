package com.euphoriapatches.euphoria_patcher.integration.uniforms;

import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.Constructor;

public class IrisVectorBridge {
   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[IrisVectorBridge] " + message);
   }

   public static class ReusableVector2f {
      private static Class<?> resolvedForClass;
      private static Constructor<?> constructor;
      private static MethodHandle setterX;
      private static MethodHandle setterY;
      private static boolean ready = false;
      private final Object actualVector;

      private static synchronized void ensureResolved(Class<?> vectorClass) {
         if (resolvedForClass != vectorClass) {
            resolvedForClass = vectorClass;
            ready = false;
            if (vectorClass != null) {
               try {
                  constructor = vectorClass.getConstructor();
                  Lookup lookup = MethodHandles.lookup();
                  setterX = lookup.unreflectSetter(vectorClass.getField("x"));
                  setterY = lookup.unreflectSetter(vectorClass.getField("y"));
                  ready = true;
                  IrisVectorBridge.debugLog("Cached Vector2f binding for class: " + vectorClass.getName());
               } catch (Exception e) {
                  IrisVectorBridge.debugLog("Failed Vector2f bind: " + e.getMessage());
               }
            }
         }
      }

      public ReusableVector2f(Class<?> vectorClass) {
         ensureResolved(vectorClass);

         try {
            this.actualVector = ready ? constructor.newInstance() : null;
         } catch (Exception e) {
            throw new RuntimeException(e);
         }
      }

      public void update(float x, float y) {
         if (ready) {
            try {
               setterX.invoke((Object)this.actualVector, (float)x);
               setterY.invoke((Object)this.actualVector, (float)y);
            } catch (Throwable var4) {
            }
         }
      }

      public Object getActualIrisVector() {
         return this.actualVector;
      }
   }

   public static class ReusableVector2i {
      private static Class<?> resolvedForClass;
      private static Constructor<?> constructor;
      private static MethodHandle setterX;
      private static MethodHandle setterY;
      private static boolean ready = false;
      private final Object actualVector;

      private static synchronized void ensureResolved(Class<?> vectorClass) {
         if (resolvedForClass != vectorClass) {
            resolvedForClass = vectorClass;
            ready = false;
            if (vectorClass != null) {
               try {
                  constructor = vectorClass.getConstructor();
                  Lookup lookup = MethodHandles.lookup();
                  setterX = lookup.unreflectSetter(vectorClass.getField("x"));
                  setterY = lookup.unreflectSetter(vectorClass.getField("y"));
                  ready = true;
                  IrisVectorBridge.debugLog("Cached Vector2i binding for class: " + vectorClass.getName());
               } catch (Exception e) {
                  IrisVectorBridge.debugLog("Failed Vector2i bind: " + e.getMessage());
               }
            }
         }
      }

      public ReusableVector2i(Class<?> vectorClass) {
         ensureResolved(vectorClass);

         try {
            this.actualVector = ready ? constructor.newInstance() : null;
         } catch (Exception e) {
            throw new RuntimeException(e);
         }
      }

      public void update(int x, int y) {
         if (ready) {
            try {
               setterX.invoke((Object)this.actualVector, (int)x);
               setterY.invoke((Object)this.actualVector, (int)y);
            } catch (Throwable var4) {
            }
         }
      }

      public Object getActualIrisVector() {
         return this.actualVector;
      }
   }

   public static class ReusableVector3d {
      private static Class<?> resolvedForClass;
      private static Constructor<?> constructor;
      private static MethodHandle setterX;
      private static MethodHandle setterY;
      private static MethodHandle setterZ;
      private static boolean ready = false;
      private final Object actualVector;

      private static synchronized void ensureResolved(Class<?> vectorClass) {
         if (resolvedForClass != vectorClass) {
            resolvedForClass = vectorClass;
            ready = false;
            if (vectorClass != null) {
               try {
                  constructor = vectorClass.getConstructor();
                  Lookup lookup = MethodHandles.lookup();
                  setterX = lookup.unreflectSetter(vectorClass.getField("x"));
                  setterY = lookup.unreflectSetter(vectorClass.getField("y"));
                  setterZ = lookup.unreflectSetter(vectorClass.getField("z"));
                  ready = true;
                  IrisVectorBridge.debugLog("Cached Vector3d binding for class: " + vectorClass.getName());
               } catch (Exception e) {
                  IrisVectorBridge.debugLog("Failed Vector3d bind: " + e.getMessage());
               }
            }
         }
      }

      public ReusableVector3d(Class<?> vectorClass) {
         ensureResolved(vectorClass);

         try {
            this.actualVector = ready ? constructor.newInstance() : null;
         } catch (Exception e) {
            throw new RuntimeException(e);
         }
      }

      public void update(double x, double y, double z) {
         if (ready) {
            try {
               setterX.invoke((Object)this.actualVector, (double)x);
               setterY.invoke((Object)this.actualVector, (double)y);
               setterZ.invoke((Object)this.actualVector, (double)z);
            } catch (Throwable var8) {
            }
         }
      }

      public Object getActualIrisVector() {
         return this.actualVector;
      }
   }

   public static class ReusableVector3f {
      private static Class<?> resolvedForClass;
      private static Constructor<?> constructor;
      private static MethodHandle setterX;
      private static MethodHandle setterY;
      private static MethodHandle setterZ;
      private static boolean ready = false;
      private final Object actualVector;

      private static synchronized void ensureResolved(Class<?> vectorClass) {
         if (resolvedForClass != vectorClass) {
            resolvedForClass = vectorClass;
            ready = false;
            if (vectorClass != null) {
               try {
                  constructor = vectorClass.getConstructor();
                  Lookup lookup = MethodHandles.lookup();
                  setterX = lookup.unreflectSetter(vectorClass.getField("x"));
                  setterY = lookup.unreflectSetter(vectorClass.getField("y"));
                  setterZ = lookup.unreflectSetter(vectorClass.getField("z"));
                  ready = true;
                  IrisVectorBridge.debugLog("Cached Vector3f binding for class: " + vectorClass.getName());
               } catch (Exception e) {
                  IrisVectorBridge.debugLog("Failed Vector3f bind: " + e.getMessage());
               }
            }
         }
      }

      public ReusableVector3f(Class<?> vectorClass) {
         ensureResolved(vectorClass);

         try {
            this.actualVector = ready ? constructor.newInstance() : null;
         } catch (Exception e) {
            throw new RuntimeException(e);
         }
      }

      public void update(float x, float y, float z) {
         if (ready) {
            try {
               setterX.invoke((Object)this.actualVector, (float)x);
               setterY.invoke((Object)this.actualVector, (float)y);
               setterZ.invoke((Object)this.actualVector, (float)z);
            } catch (Throwable var5) {
            }
         }
      }

      public Object getActualIrisVector() {
         return this.actualVector;
      }
   }

   public static class ReusableVector3i {
      private static Class<?> resolvedForClass;
      private static Constructor<?> constructor;
      private static MethodHandle setterX;
      private static MethodHandle setterY;
      private static MethodHandle setterZ;
      private static boolean ready = false;
      private final Object actualVector;

      private static synchronized void ensureResolved(Class<?> vectorClass) {
         if (resolvedForClass != vectorClass) {
            resolvedForClass = vectorClass;
            ready = false;
            if (vectorClass != null) {
               try {
                  constructor = vectorClass.getConstructor();
                  Lookup lookup = MethodHandles.lookup();
                  setterX = lookup.unreflectSetter(vectorClass.getField("x"));
                  setterY = lookup.unreflectSetter(vectorClass.getField("y"));
                  setterZ = lookup.unreflectSetter(vectorClass.getField("z"));
                  ready = true;
                  IrisVectorBridge.debugLog("Cached Vector3i binding for class: " + vectorClass.getName());
               } catch (Exception e) {
                  IrisVectorBridge.debugLog("Failed Vector3i bind: " + e.getMessage());
               }
            }
         }
      }

      public ReusableVector3i(Class<?> vectorClass) {
         ensureResolved(vectorClass);

         try {
            this.actualVector = ready ? constructor.newInstance() : null;
         } catch (Exception e) {
            throw new RuntimeException(e);
         }
      }

      public void update(int x, int y, int z) {
         if (ready) {
            try {
               setterX.invoke((Object)this.actualVector, (int)x);
               setterY.invoke((Object)this.actualVector, (int)y);
               setterZ.invoke((Object)this.actualVector, (int)z);
            } catch (Throwable var5) {
            }
         }
      }

      public Object getActualIrisVector() {
         return this.actualVector;
      }
   }

   public static class ReusableVector4f {
      private static Class<?> resolvedForClass;
      private static Constructor<?> constructor;
      private static MethodHandle setterX;
      private static MethodHandle setterY;
      private static MethodHandle setterZ;
      private static MethodHandle setterW;
      private static boolean ready = false;
      private final Object actualVector;

      private static synchronized void ensureResolved(Class<?> vectorClass) {
         if (resolvedForClass != vectorClass) {
            resolvedForClass = vectorClass;
            ready = false;
            if (vectorClass != null) {
               try {
                  constructor = vectorClass.getConstructor();
                  Lookup lookup = MethodHandles.lookup();
                  setterX = lookup.unreflectSetter(vectorClass.getField("x"));
                  setterY = lookup.unreflectSetter(vectorClass.getField("y"));
                  setterZ = lookup.unreflectSetter(vectorClass.getField("z"));
                  setterW = lookup.unreflectSetter(vectorClass.getField("w"));
                  ready = true;
                  IrisVectorBridge.debugLog("Cached Vector4f binding for class: " + vectorClass.getName());
               } catch (Exception e) {
                  IrisVectorBridge.debugLog("Failed Vector4f bind: " + e.getMessage());
               }
            }
         }
      }

      public ReusableVector4f(Class<?> vectorClass) {
         ensureResolved(vectorClass);

         try {
            this.actualVector = ready ? constructor.newInstance() : null;
         } catch (Exception e) {
            throw new RuntimeException(e);
         }
      }

      public void update(float x, float y, float z, float w) {
         if (ready) {
            try {
               setterX.invoke((Object)this.actualVector, (float)x);
               setterY.invoke((Object)this.actualVector, (float)y);
               setterZ.invoke((Object)this.actualVector, (float)z);
               setterW.invoke((Object)this.actualVector, (float)w);
            } catch (Throwable var6) {
            }
         }
      }

      public Object getActualIrisVector() {
         return this.actualVector;
      }
   }
}
