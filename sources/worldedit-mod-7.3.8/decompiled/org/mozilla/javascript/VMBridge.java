package org.mozilla.javascript;

import java.lang.reflect.AccessibleObject;

public abstract class VMBridge {
   static final VMBridge instance = makeInstance();

   private static VMBridge makeInstance() {
      String[] classNames = new String[]{"org.mozilla.javascript.VMBridge_custom", "org.mozilla.javascript.jdk18.VMBridge_jdk18"};

      for (int i = 0; i != classNames.length; i++) {
         String className = classNames[i];
         Class<?> cl = Kit.classOrNull(className);
         if (cl != null) {
            VMBridge bridge = (VMBridge)Kit.newInstanceOrNull(cl);
            if (bridge != null) {
               return bridge;
            }
         }
      }

      throw new IllegalStateException("Failed to create VMBridge instance");
   }

   protected abstract Object getThreadContextHelper();

   protected abstract Context getContext(Object var1);

   protected abstract void setContext(Object var1, Context var2);

   protected abstract boolean tryToMakeAccessible(AccessibleObject var1);

   protected abstract Object getInterfaceProxyHelper(ContextFactory var1, Class<?>[] var2);

   protected abstract Object newInterfaceProxy(Object var1, ContextFactory var2, InterfaceAdapter var3, Object var4, Scriptable var5);
}
