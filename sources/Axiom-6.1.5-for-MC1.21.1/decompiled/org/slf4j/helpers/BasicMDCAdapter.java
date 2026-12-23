package org.slf4j.helpers;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.slf4j.spi.MDCAdapter;

public class BasicMDCAdapter implements MDCAdapter {
   private InheritableThreadLocal<Map<String, String>> inheritableThreadLocal = new InheritableThreadLocal<>();
   static boolean IS_JDK14 = isJDK14();

   static boolean isJDK14() {
      try {
         String javaVersion = System.getProperty("java.version");
         return javaVersion.startsWith("1.4");
      } catch (SecurityException se) {
         return false;
      }
   }

   @Override
   public void put(String key, String val) {
      if (key == null) {
         throw new IllegalArgumentException("key cannot be null");
      }

      Map<String, String> map = this.inheritableThreadLocal.get();
      if (map == null) {
         map = Collections.synchronizedMap(new HashMap<>());
         this.inheritableThreadLocal.set(map);
      }

      map.put(key, val);
   }

   @Override
   public String get(String key) {
      Map<String, String> Map = this.inheritableThreadLocal.get();
      return Map != null && key != null ? Map.get(key) : null;
   }

   @Override
   public void remove(String key) {
      Map<String, String> map = this.inheritableThreadLocal.get();
      if (map != null) {
         map.remove(key);
      }
   }

   @Override
   public void clear() {
      Map<String, String> map = this.inheritableThreadLocal.get();
      if (map != null) {
         map.clear();
         if (isJDK14()) {
            this.inheritableThreadLocal.set(null);
         } else {
            this.inheritableThreadLocal.remove();
         }
      }
   }

   public Set<String> getKeys() {
      Map<String, String> map = this.inheritableThreadLocal.get();
      return map != null ? map.keySet() : null;
   }

   @Override
   public Map<String, String> getCopyOfContextMap() {
      Map<String, String> oldMap = this.inheritableThreadLocal.get();
      if (oldMap != null) {
         Map<String, String> newMap = Collections.synchronizedMap(new HashMap<>());
         synchronized (oldMap) {
            newMap.putAll(oldMap);
            return newMap;
         }
      } else {
         return null;
      }
   }

   @Override
   public void setContextMap(Map<String, String> contextMap) {
      Map<String, String> map = Collections.synchronizedMap(new HashMap<>(contextMap));
      this.inheritableThreadLocal.set(map);
   }
}
