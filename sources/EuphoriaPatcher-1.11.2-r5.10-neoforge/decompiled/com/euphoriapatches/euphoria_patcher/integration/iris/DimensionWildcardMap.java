package com.euphoriapatches.euphoria_patcher.integration.iris;

import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.regex.Pattern;

public class DimensionWildcardMap implements Map<Object, Object> {
   private static final ThreadLocal<DimensionWildcardMap> BUILDER = new ThreadLocal<>();
   private static final DimensionWildcardMap.PatternEntry NO_MATCH = new DimensionWildcardMap.PatternEntry(null, null, null, null, null);
   private final List<DimensionWildcardMap.PatternEntry> entries = new ArrayList<>();
   private final Map<String, DimensionWildcardMap.PatternEntry> matchCache = new HashMap<>();

   public static void beginBuilding() {
      BUILDER.set(new DimensionWildcardMap());
   }

   public static DimensionWildcardMap currentBuilder() {
      return BUILDER.get();
   }

   public static void finishBuilding() {
      BUILDER.remove();
   }

   @Override
   public Object put(Object key, Object value) {
      String[] parts = extractNamespaceAndName(key);
      if (parts == null) {
         debugLog("Ignoring dimensionMap entry, key had no readable getNamespace()/getName(): " + key);
         return null;
      } else {
         this.registerEntry(parts[0], parts[1], value);
         return null;
      }
   }

   public void registerEntry(String rawPart, Object value) {
      int colonIdx = rawPart.indexOf(58);
      String namespace = colonIdx == -1 ? "minecraft" : rawPart.substring(0, colonIdx);
      String name = colonIdx == -1 ? rawPart : rawPart.substring(colonIdx + 1);
      this.registerEntry(namespace, name, value);
   }

   public void registerEntry(String namespace, String name, Object value) {
      this.entries.add(new DimensionWildcardMap.PatternEntry(namespace, name, toPattern(namespace), toPattern(name), value));
      this.matchCache.clear();
      debugLog("Registered dimension entry " + namespace + ":" + name + " -> " + value);
   }

   @Override
   public Object get(Object key) {
      DimensionWildcardMap.PatternEntry match = this.findMatch(key);
      return match == null ? null : match.value;
   }

   @Override
   public boolean containsKey(Object key) {
      return this.findMatch(key) != null;
   }

   private DimensionWildcardMap.PatternEntry findMatch(Object key) {
      String[] parts = extractNamespaceAndName(key);
      if (parts == null) {
         return null;
      }

      String cacheKey = parts[0] + ':' + parts[1];
      DimensionWildcardMap.PatternEntry cached = this.matchCache.get(cacheKey);
      if (cached != null) {
         return cached == NO_MATCH ? null : cached;
      }

      for (int i = this.entries.size() - 1; i >= 0; i--) {
         DimensionWildcardMap.PatternEntry entry = this.entries.get(i);
         if (!entry.isUniversalCatchAll && entry.namespacePattern.matcher(parts[0]).matches() && entry.namePattern.matcher(parts[1]).matches()) {
            debugLog("Matched " + parts[0] + ":" + parts[1] + " against " + entry.rawNamespace + ":" + entry.rawName + " -> " + entry.value);
            this.matchCache.put(cacheKey, entry);
            return entry;
         }
      }

      for (int i = this.entries.size() - 1; i >= 0; i--) {
         DimensionWildcardMap.PatternEntry entry = this.entries.get(i);
         if (entry.isUniversalCatchAll) {
            debugLog("Matched " + parts[0] + ":" + parts[1] + " against catch-all * -> " + entry.value);
            this.matchCache.put(cacheKey, entry);
            return entry;
         }
      }

      debugLog("No dimension entry matched " + parts[0] + ":" + parts[1] + " (checked " + this.entries.size() + " entries)");
      this.matchCache.put(cacheKey, NO_MATCH);
      return null;
   }

   private static String[] extractNamespaceAndName(Object key) {
      if (key == null) {
         return null;
      }

      try {
         Method getNamespace = key.getClass().getMethod("getNamespace");
         Method getName = key.getClass().getMethod("getName");
         String namespace = (String)getNamespace.invoke(key);
         String name = (String)getName.invoke(key);
         return namespace != null && name != null ? new String[]{namespace, name} : null;
      } catch (ReflectiveOperationException | ClassCastException e) {
         debugLog("Failed to read getNamespace()/getName() off " + key.getClass().getName() + ": " + e);
         return null;
      }
   }

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[DimensionWildcardMap] " + message);
   }

   private static Pattern toPattern(String raw) {
      if (raw.indexOf(42) < 0) {
         return Pattern.compile(Pattern.quote(raw));
      }

      String[] segments = raw.split("\\*", -1);
      StringBuilder regex = new StringBuilder();

      for (int i = 0; i < segments.length; i++) {
         if (i > 0) {
            regex.append(".*");
         }

         regex.append(Pattern.quote(segments[i]));
      }

      return Pattern.compile(regex.toString());
   }

   @Override
   public int size() {
      return this.entries.size();
   }

   @Override
   public boolean isEmpty() {
      return this.entries.isEmpty();
   }

   @Override
   public boolean containsValue(Object value) {
      for (DimensionWildcardMap.PatternEntry entry : this.entries) {
         if (Objects.equals(entry.value, value)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public Object remove(Object key) {
      return null;
   }

   @Override
   public void putAll(Map<?, ?> m) {
      for (Entry<?, ?> entry : m.entrySet()) {
         this.put(entry.getKey(), entry.getValue());
      }
   }

   @Override
   public void clear() {
      this.entries.clear();
      this.matchCache.clear();
   }

   @Override
   public Set<Object> keySet() {
      return Collections.emptySet();
   }

   @Override
   public Collection<Object> values() {
      List<Object> values = new ArrayList<>(this.entries.size());

      for (DimensionWildcardMap.PatternEntry entry : this.entries) {
         values.add(entry.value);
      }

      return values;
   }

   @Override
   public Set<Entry<Object, Object>> entrySet() {
      return Collections.emptySet();
   }

   private static final class PatternEntry {
      final String rawNamespace;
      final String rawName;
      final Pattern namespacePattern;
      final Pattern namePattern;
      final Object value;
      final boolean isUniversalCatchAll;

      PatternEntry(String rawNamespace, String rawName, Pattern namespacePattern, Pattern namePattern, Object value) {
         this.rawNamespace = rawNamespace;
         this.rawName = rawName;
         this.namespacePattern = namespacePattern;
         this.namePattern = namePattern;
         this.value = value;
         this.isUniversalCatchAll = "*".equals(rawNamespace) && "*".equals(rawName);
      }
   }
}
