package com.typesafe.config.impl;

import com.typesafe.config.Config;
import com.typesafe.config.ConfigException;
import com.typesafe.config.ConfigIncluder;
import com.typesafe.config.ConfigMemorySize;
import com.typesafe.config.ConfigObject;
import com.typesafe.config.ConfigOrigin;
import com.typesafe.config.ConfigParseOptions;
import com.typesafe.config.ConfigParseable;
import com.typesafe.config.ConfigValue;
import java.io.File;
import java.lang.ref.WeakReference;
import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Map.Entry;
import java.util.concurrent.Callable;

public class ConfigImpl {
   private static final String ENV_VAR_OVERRIDE_PREFIX = "CONFIG_FORCE_";
   private static final ConfigOrigin defaultValueOrigin = SimpleConfigOrigin.newSimple("hardcoded value");
   private static final ConfigBoolean defaultTrueValue = new ConfigBoolean(defaultValueOrigin, true);
   private static final ConfigBoolean defaultFalseValue = new ConfigBoolean(defaultValueOrigin, false);
   private static final ConfigNull defaultNullValue = new ConfigNull(defaultValueOrigin);
   private static final SimpleConfigList defaultEmptyList = new SimpleConfigList(defaultValueOrigin, Collections.emptyList());
   private static final SimpleConfigObject defaultEmptyObject = SimpleConfigObject.empty(defaultValueOrigin);

   public static Config computeCachedConfig(ClassLoader loader, String key, Callable<Config> updater) {
      ConfigImpl.LoaderCache cache;
      try {
         cache = ConfigImpl.LoaderCacheHolder.cache;
      } catch (ExceptionInInitializerError e) {
         throw ConfigImplUtil.extractInitializerError(e);
      }

      return cache.getOrElseUpdate(loader, key, updater);
   }

   public static ConfigObject parseResourcesAnySyntax(Class<?> klass, String resourceBasename, ConfigParseOptions baseOptions) {
      SimpleIncluder.NameSource source = new ConfigImpl.ClasspathNameSourceWithClass(klass);
      return SimpleIncluder.fromBasename(source, resourceBasename, baseOptions);
   }

   public static ConfigObject parseResourcesAnySyntax(String resourceBasename, ConfigParseOptions baseOptions) {
      SimpleIncluder.NameSource source = new ConfigImpl.ClasspathNameSource();
      return SimpleIncluder.fromBasename(source, resourceBasename, baseOptions);
   }

   public static ConfigObject parseFileAnySyntax(File basename, ConfigParseOptions baseOptions) {
      SimpleIncluder.NameSource source = new ConfigImpl.FileNameSource();
      return SimpleIncluder.fromBasename(source, basename.getPath(), baseOptions);
   }

   static AbstractConfigObject emptyObject(String originDescription) {
      ConfigOrigin origin = originDescription != null ? SimpleConfigOrigin.newSimple(originDescription) : null;
      return emptyObject(origin);
   }

   public static Config emptyConfig(String originDescription) {
      return emptyObject(originDescription).toConfig();
   }

   static AbstractConfigObject empty(ConfigOrigin origin) {
      return emptyObject(origin);
   }

   private static SimpleConfigList emptyList(ConfigOrigin origin) {
      return origin != null && origin != defaultValueOrigin ? new SimpleConfigList(origin, Collections.emptyList()) : defaultEmptyList;
   }

   private static AbstractConfigObject emptyObject(ConfigOrigin origin) {
      return origin == defaultValueOrigin ? defaultEmptyObject : SimpleConfigObject.empty(origin);
   }

   private static ConfigOrigin valueOrigin(String originDescription) {
      return originDescription == null ? defaultValueOrigin : SimpleConfigOrigin.newSimple(originDescription);
   }

   public static ConfigValue fromAnyRef(Object object, String originDescription) {
      ConfigOrigin origin = valueOrigin(originDescription);
      return fromAnyRef(object, origin, FromMapMode.KEYS_ARE_KEYS);
   }

   public static ConfigObject fromPathMap(Map<String, ? extends Object> pathMap, String originDescription) {
      ConfigOrigin origin = valueOrigin(originDescription);
      return (ConfigObject)fromAnyRef(pathMap, origin, FromMapMode.KEYS_ARE_PATHS);
   }

   static AbstractConfigValue fromAnyRef(Object object, ConfigOrigin origin, FromMapMode mapMode) {
      if (origin == null) {
         throw new ConfigException.BugOrBroken("origin not supposed to be null");
      }

      if (object == null) {
         return origin != defaultValueOrigin ? new ConfigNull(origin) : defaultNullValue;
      }

      if (object instanceof AbstractConfigValue) {
         return (AbstractConfigValue)object;
      }

      if (object instanceof Boolean) {
         if (origin != defaultValueOrigin) {
            return new ConfigBoolean(origin, (Boolean)object);
         } else {
            return (Boolean)object ? defaultTrueValue : defaultFalseValue;
         }
      } else {
         if (object instanceof String) {
            return new ConfigString.Quoted(origin, (String)object);
         }

         if (object instanceof Number) {
            if (object instanceof Double) {
               return new ConfigDouble(origin, (Double)object, null);
            } else if (object instanceof Integer) {
               return new ConfigInt(origin, (Integer)object, null);
            } else {
               return object instanceof Long
                  ? new ConfigLong(origin, (Long)object, null)
                  : ConfigNumber.newNumber(origin, ((Number)object).doubleValue(), null);
            }
         } else {
            if (object instanceof Duration) {
               return new ConfigLong(origin, ((Duration)object).toMillis(), null);
            }

            if (object instanceof Map) {
               if (((Map)object).isEmpty()) {
                  return emptyObject(origin);
               }

               if (mapMode == FromMapMode.KEYS_ARE_KEYS) {
                  Map<String, AbstractConfigValue> values = new HashMap<>();

                  for (Entry<?, ?> entry : ((Map)object).entrySet()) {
                     Object key = entry.getKey();
                     if (!(key instanceof String)) {
                        throw new ConfigException.BugOrBroken("bug in method caller: not valid to create ConfigObject from map with non-String key: " + key);
                     }

                     AbstractConfigValue value = fromAnyRef(entry.getValue(), origin, mapMode);
                     values.put((String)key, value);
                  }

                  return new SimpleConfigObject(origin, values);
               } else {
                  return PropertiesParser.fromPathMap(origin, (Map<?, ?>)object);
               }
            } else if (!(object instanceof Iterable)) {
               if (object instanceof ConfigMemorySize) {
                  return new ConfigLong(origin, ((ConfigMemorySize)object).toBytes(), null);
               } else {
                  throw new ConfigException.BugOrBroken("bug in method caller: not valid to create ConfigValue from: " + object);
               }
            } else {
               Iterator<?> i = ((Iterable)object).iterator();
               if (!i.hasNext()) {
                  return emptyList(origin);
               }

               List<AbstractConfigValue> values = new ArrayList<>();

               while (i.hasNext()) {
                  AbstractConfigValue v = fromAnyRef(i.next(), origin, mapMode);
                  values.add(v);
               }

               return new SimpleConfigList(origin, values);
            }
         }
      }
   }

   static ConfigIncluder defaultIncluder() {
      try {
         return ConfigImpl.DefaultIncluderHolder.defaultIncluder;
      } catch (ExceptionInInitializerError e) {
         throw ConfigImplUtil.extractInitializerError(e);
      }
   }

   private static Properties getSystemProperties() {
      Properties systemProperties = System.getProperties();
      Properties systemPropertiesCopy = new Properties();
      synchronized (systemProperties) {
         for (Entry<Object, Object> entry : systemProperties.entrySet()) {
            if (!entry.getKey().toString().startsWith("java.version.")) {
               systemPropertiesCopy.put(entry.getKey(), entry.getValue());
            }
         }

         return systemPropertiesCopy;
      }
   }

   private static AbstractConfigObject loadSystemProperties() {
      return (AbstractConfigObject)Parseable.newProperties(getSystemProperties(), ConfigParseOptions.defaults().setOriginDescription("system properties"))
         .parse();
   }

   static AbstractConfigObject systemPropertiesAsConfigObject() {
      try {
         return ConfigImpl.SystemPropertiesHolder.systemProperties;
      } catch (ExceptionInInitializerError e) {
         throw ConfigImplUtil.extractInitializerError(e);
      }
   }

   public static Config systemPropertiesAsConfig() {
      return systemPropertiesAsConfigObject().toConfig();
   }

   public static void reloadSystemPropertiesConfig() {
      ConfigImpl.SystemPropertiesHolder.systemProperties = loadSystemProperties();
   }

   private static AbstractConfigObject loadEnvVariables() {
      return PropertiesParser.fromStringMap(newSimpleOrigin("env variables"), System.getenv());
   }

   static AbstractConfigObject envVariablesAsConfigObject() {
      try {
         return ConfigImpl.EnvVariablesHolder.envVariables;
      } catch (ExceptionInInitializerError e) {
         throw ConfigImplUtil.extractInitializerError(e);
      }
   }

   public static Config envVariablesAsConfig() {
      return envVariablesAsConfigObject().toConfig();
   }

   public static void reloadEnvVariablesConfig() {
      ConfigImpl.EnvVariablesHolder.envVariables = loadEnvVariables();
   }

   private static AbstractConfigObject loadEnvVariablesOverrides() {
      Map<String, String> env = new HashMap<>(System.getenv());
      Map<String, String> result = new HashMap<>();

      for (String key : env.keySet()) {
         if (key.startsWith("CONFIG_FORCE_")) {
            result.put(ConfigImplUtil.envVariableAsProperty(key, "CONFIG_FORCE_"), env.get(key));
         }
      }

      return PropertiesParser.fromStringMap(newSimpleOrigin("env variables overrides"), result);
   }

   static AbstractConfigObject envVariablesOverridesAsConfigObject() {
      try {
         return ConfigImpl.EnvVariablesOverridesHolder.envVariables;
      } catch (ExceptionInInitializerError e) {
         throw ConfigImplUtil.extractInitializerError(e);
      }
   }

   public static Config envVariablesOverridesAsConfig() {
      return envVariablesOverridesAsConfigObject().toConfig();
   }

   public static void reloadEnvVariablesOverridesConfig() {
      ConfigImpl.EnvVariablesOverridesHolder.envVariables = loadEnvVariablesOverrides();
   }

   public static Config defaultReference(ClassLoader loader) {
      return computeCachedConfig(loader, "defaultReference", new Callable<Config>() {
         public Config call() {
            Config unresolvedResources = ConfigImpl.unresolvedReference(loader);
            return ConfigImpl.systemPropertiesAsConfig().withFallback(unresolvedResources).resolve();
         }
      });
   }

   private static Config unresolvedReference(ClassLoader loader) {
      return computeCachedConfig(loader, "unresolvedReference", new Callable<Config>() {
         public Config call() {
            return Parseable.newResources("reference.conf", ConfigParseOptions.defaults().setClassLoader(loader)).parse().toConfig();
         }
      });
   }

   public static Config defaultReferenceUnresolved(ClassLoader loader) {
      try {
         defaultReference(loader);
      } catch (ConfigException.UnresolvedSubstitution e) {
         throw e.addExtraDetail(
            "Could not resolve substitution in reference.conf to a value: %s. All reference.conf files are required to be fully, independently resolvable, and should not require the presence of values for substitutions from further up the hierarchy."
         );
      }

      return unresolvedReference(loader);
   }

   public static boolean traceLoadsEnabled() {
      try {
         return ConfigImpl.DebugHolder.traceLoadsEnabled();
      } catch (ExceptionInInitializerError e) {
         throw ConfigImplUtil.extractInitializerError(e);
      }
   }

   public static boolean traceSubstitutionsEnabled() {
      try {
         return ConfigImpl.DebugHolder.traceSubstitutionsEnabled();
      } catch (ExceptionInInitializerError e) {
         throw ConfigImplUtil.extractInitializerError(e);
      }
   }

   public static void trace(String message) {
      System.err.println(message);
   }

   public static void trace(int indentLevel, String message) {
      while (indentLevel > 0) {
         System.err.print("  ");
         indentLevel--;
      }

      System.err.println(message);
   }

   static ConfigException.NotResolved improveNotResolved(Path what, ConfigException.NotResolved original) {
      String newMessage = what.render() + " has not been resolved, you need to call Config#resolve(), see API docs for Config#resolve()";
      return newMessage.equals(original.getMessage()) ? original : new ConfigException.NotResolved(newMessage, original);
   }

   public static ConfigOrigin newSimpleOrigin(String description) {
      return description == null ? defaultValueOrigin : SimpleConfigOrigin.newSimple(description);
   }

   public static ConfigOrigin newFileOrigin(String filename) {
      return SimpleConfigOrigin.newFile(filename);
   }

   public static ConfigOrigin newURLOrigin(URL url) {
      return SimpleConfigOrigin.newURL(url);
   }

   static class ClasspathNameSource implements SimpleIncluder.NameSource {
      @Override
      public ConfigParseable nameToParseable(String name, ConfigParseOptions parseOptions) {
         return Parseable.newResources(name, parseOptions);
      }
   }

   static class ClasspathNameSourceWithClass implements SimpleIncluder.NameSource {
      private final Class<?> klass;

      public ClasspathNameSourceWithClass(Class<?> klass) {
         this.klass = klass;
      }

      @Override
      public ConfigParseable nameToParseable(String name, ConfigParseOptions parseOptions) {
         return Parseable.newResources(this.klass, name, parseOptions);
      }
   }

   private static class DebugHolder {
      private static String LOADS = "loads";
      private static String SUBSTITUTIONS = "substitutions";
      private static final Map<String, Boolean> diagnostics = loadDiagnostics();
      private static final boolean traceLoadsEnabled = diagnostics.get(LOADS);
      private static final boolean traceSubstitutionsEnabled = diagnostics.get(SUBSTITUTIONS);

      private static Map<String, Boolean> loadDiagnostics() {
         Map<String, Boolean> result = new HashMap<>();
         result.put(LOADS, false);
         result.put(SUBSTITUTIONS, false);
         String s = System.getProperty("config.trace");
         if (s == null) {
            return result;
         }

         String[] keys = s.split(",");

         for (String k : keys) {
            if (k.equals(LOADS)) {
               result.put(LOADS, true);
            } else if (k.equals(SUBSTITUTIONS)) {
               result.put(SUBSTITUTIONS, true);
            } else {
               System.err.println("config.trace property contains unknown trace topic '" + k + "'");
            }
         }

         return result;
      }

      static boolean traceLoadsEnabled() {
         return traceLoadsEnabled;
      }

      static boolean traceSubstitutionsEnabled() {
         return traceSubstitutionsEnabled;
      }
   }

   private static class DefaultIncluderHolder {
      static final ConfigIncluder defaultIncluder = new SimpleIncluder(null);
   }

   private static class EnvVariablesHolder {
      static volatile AbstractConfigObject envVariables = ConfigImpl.loadEnvVariables();
   }

   private static class EnvVariablesOverridesHolder {
      static volatile AbstractConfigObject envVariables = ConfigImpl.loadEnvVariablesOverrides();
   }

   static class FileNameSource implements SimpleIncluder.NameSource {
      @Override
      public ConfigParseable nameToParseable(String name, ConfigParseOptions parseOptions) {
         return Parseable.newFile(new File(name), parseOptions);
      }
   }

   private static class LoaderCache {
      private Config currentSystemProperties = null;
      private WeakReference<ClassLoader> currentLoader = new WeakReference<>(null);
      private Map<String, Config> cache = new HashMap<>();

      LoaderCache() {
      }

      synchronized Config getOrElseUpdate(ClassLoader loader, String key, Callable<Config> updater) {
         if (loader != this.currentLoader.get()) {
            this.cache.clear();
            this.currentLoader = new WeakReference<>(loader);
         }

         Config systemProperties = ConfigImpl.systemPropertiesAsConfig();
         if (systemProperties != this.currentSystemProperties) {
            this.cache.clear();
            this.currentSystemProperties = systemProperties;
         }

         Config config = this.cache.get(key);
         if (config == null) {
            try {
               config = updater.call();
            } catch (RuntimeException e) {
               throw e;
            } catch (Exception e) {
               throw new ConfigException.Generic(e.getMessage(), e);
            }

            if (config == null) {
               throw new ConfigException.BugOrBroken("null config from cache updater");
            }

            this.cache.put(key, config);
         }

         return config;
      }
   }

   private static class LoaderCacheHolder {
      static final ConfigImpl.LoaderCache cache = new ConfigImpl.LoaderCache();
   }

   private static class SystemPropertiesHolder {
      static volatile AbstractConfigObject systemProperties = ConfigImpl.loadSystemProperties();
   }
}
